package com.elianfabian.toki.workmanager

import android.Manifest
import android.app.ActivityManager
import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Process
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.elianfabian.toki.ForegroundNotificationIds
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiForegroundWorkNotifications
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiForegroundServiceBehavior
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.TokiStatusBarNotification
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 23)
public class WorkForegroundTest {
	@Before
	public fun grantNotificationPermission() {
		if (Build.VERSION.SDK_INT >= 33) {
			val instrumentation = InstrumentationRegistry.getInstrumentation()
			instrumentation.uiAutomation.grantRuntimePermission(instrumentation.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
		}
	}

	@Test
	@SdkSuppress(minSdkVersion = 33)
	public fun serviceKeepsItsIdAfterItsActualProcessDies() {
		val context = InstrumentationRegistry.getInstrumentation().targetContext
		val toki = Toki.getInstance()
		toki.registerChannel(TokiChannel(id = SERVICE_CHANNEL_ID, name = "Foreground service test"))
		val intent = Intent(context, TestExportService::class.java)
		val processes = context.getSystemService(ActivityManager::class.java)

		fun activeService(): TokiStatusBarNotification? {
			val active = toki.getActiveNotifications() as? Toki.ActiveNotifications.Available
			return active?.entries?.firstOrNull { NotificationCompat.getChannelId(it.notification) == SERVICE_CHANNEL_ID }
		}

		try {
			runBlocking {
				withTimeout(20_000) {
					suspend fun startAndAwaitNotification(): TokiStatusBarNotification {
						val launchId = UUID.randomUUID().toString()
						ContextCompat.startForegroundService(context, Intent(intent).putExtra(SERVICE_LAUNCH, launchId))
						while (true) {
							activeService()?.takeIf { it.notification.extras.getString(SERVICE_LAUNCH) == launchId }?.let { return it }
							delay(50)
						}
					}

					val first = startAndAwaitNotification()
					val firstPid = first.notification.extras.getInt(SERVICE_PID)
					assertTrue(firstPid > 0)
					assertNotEquals(Process.myPid(), firstPid)
					Process.killProcess(firstPid)
					while (processes.runningAppProcesses?.any { it.pid == firstPid } == true || activeService() != null) {
						delay(50)
					}

					val restarted = startAndAwaitNotification()
					val restartedPid = restarted.notification.extras.getInt(SERVICE_PID)
					assertTrue(restartedPid > 0)
					assertNotEquals(firstPid, restartedPid)
					assertEquals(first.id, restarted.id)
				}
			}
		}
		finally {
			context.stopService(intent)
		}
	}

	@Test
	public fun finishingTheSecondaryWorkerKeepsTheForegroundOwnersNotification() {
		exerciseConcurrentWorkers(finishOwner = false)
	}

	@Test
	public fun remainingWorkerKeepsItsLatestNotificationThroughForegroundHandoff() {
		exerciseConcurrentWorkers(finishOwner = true)
	}

	private fun exerciseConcurrentWorkers(finishOwner: Boolean) = withForegroundWorkers {
		val owner = start()
		val secondary = start()
		val finished = if (finishOwner) owner else secondary
		val survivor = if (finishOwner) secondary else owner
		assertNotEquals(finished.notificationId, survivor.notificationId)

		val latestTitle = "Progress before completion"
		update(survivor, latestTitle)
		finish(finished)
		awaitForeground(survivor, latestTitle)
		update(survivor, "Progress after completion")
		cancel(survivor)
	}

	@Test
	public fun cancellingTheOwnerPromotesTheNewestWorkerThenTheOlderWorker() = withForegroundWorkers {
		val owner = start()
		val older = start()
		val newest = start()
		update(newest, "Newest progress")
		// Updating an older worker must preserve the order of promotion.
		update(older, "Older progress")

		cancel(owner)
		awaitForeground(newest, "Newest progress")
		assertEquals("Older progress", visible()[older.notificationId]?.extras?.getCharSequence(Notification.EXTRA_TITLE))
		finish(newest)
		awaitForeground(older, "Older progress")
		cancel(older)
	}
}

private data class RunningWork(val id: UUID, val notificationId: Int)

private fun withForegroundWorkers(test: suspend ForegroundWorkers.() -> Unit) = runBlocking {
	val workers = ForegroundWorkers()
	try {
		workers.test()
	}
	finally {
		workers.cleanUp()
	}
}

private class ForegroundWorkers {
	private val context = InstrumentationRegistry.getInstrumentation().targetContext
	private val workManager = WorkManager.getInstance(context)
	private val toki = Toki.getInstance()
	private val store = TokiForegroundWorkNotifications(ids = ForegroundNotificationIds.getInstance(context = context))
	private val requested = mutableListOf<UUID>()

	init {
		toki.registerChannel(TokiChannel(id = CHANNEL_ID, name = "Foreground work test"))
	}

	suspend fun start(): RunningWork {
		val request = OneTimeWorkRequestBuilder<TestForegroundWorker>().build()
		requested.add(request.id)
		workerUpdates[request.id] = Channel(capacity = 1)
		workManager.enqueue(request).result.get(10, TimeUnit.SECONDS)
		await("Worker ${request.id} should become visible before starting another") { store.assignments()[request.id] in visible() }
		return RunningWork(id = request.id, notificationId = store.assignments().getValue(request.id))
	}

	suspend fun update(work: RunningWork, title: String) {
		// WorkManager can enqueue multiple notifications per update. Keep test progress below Android's package rate limit.
		delay(1_000L)
		workerUpdates.getValue(work.id).send(title)
		await("Progress should be visible under the original ID") {
			visible()[work.notificationId]?.extras?.getCharSequence(Notification.EXTRA_TITLE) == title
		}
	}

	suspend fun finish(work: RunningWork) {
		workerUpdates.getValue(work.id).close()
		awaitRemoval(work, WorkInfo.State.SUCCEEDED)
	}

	suspend fun cancel(work: RunningWork) {
		workManager.cancelWorkById(work.id).result.get(10, TimeUnit.SECONDS)
		awaitRemoval(work, WorkInfo.State.CANCELLED)
	}

	private suspend fun awaitRemoval(work: RunningWork, state: WorkInfo.State) {
		await("The stopped worker should release its assignment and notification") {
			work.id !in store.assignments() && work.notificationId !in visible()
		}
		assertEquals(state, workManager.getWorkInfoById(work.id).get(10, TimeUnit.SECONDS)?.state)
	}

	suspend fun awaitForeground(work: RunningWork, title: String) {
		// A promoted notification can appear briefly before Android processes WorkManager's queued cancellation.
		var visibleSince = 0L
		await("The worker should keep its latest foreground notification without reporting more progress") {
			val notification = visible()[work.notificationId]
			val now = SystemClock.elapsedRealtime()
			if (notification == null || notification.flags and Notification.FLAG_FOREGROUND_SERVICE == 0 ||
				notification.extras.getCharSequence(Notification.EXTRA_TITLE) != title
			) {
				visibleSince = 0L
			}
			else if (visibleSince == 0L) {
				visibleSince = now
			}
			visibleSince != 0L && now - visibleSince >= 1_000L
		}
		assertEquals(work.notificationId, store.assignments()[work.id])
		assertEquals(WorkInfo.State.RUNNING, workManager.getWorkInfoById(work.id).get(10, TimeUnit.SECONDS)?.state)
	}

	fun visible(): Map<Int, Notification> {
		val active = toki.getActiveNotifications() as? Toki.ActiveNotifications.Available
		return active?.entries.orEmpty().filter { it.tag == null }
			.associate { it.id to it.notification }
	}

	private suspend fun await(step: String, condition: () -> Boolean) {
		val matched = withTimeoutOrNull(15_000) {
			while (!condition()) delay(50)
			true
		}
		assertTrue("$step. Active IDs: ${visible().keys}. Assignments: ${store.assignments()}", matched == true)
	}

	fun cleanUp() {
		for (id in requested) {
			workManager.cancelWorkById(id).result.get(10, TimeUnit.SECONDS)
			workerUpdates.remove(id)?.close()
		}
	}
}

public class TestForegroundWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(appContext = context, params = parameters) {
	override suspend fun doWork(): Result {
		val updates = workerUpdates.getValue(id)
		publish("Foreground work")
		for (title in updates) publish(title)
		return Result.success()
	}

	private suspend fun publish(title: String) {
		Toki.getInstance().setForeground(
			worker = this,
			notification = TokiNotification(
				channelId = CHANNEL_ID,
				smallIcon = android.R.drawable.ic_dialog_info,
				title = title,
				foregroundServiceBehavior = TokiForegroundServiceBehavior.Immediate,
			),
			foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
		)
	}
}

public class TestExportService : Service() {
	override fun onBind(intent: Intent?): IBinder? = null

	override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
		Toki.getInstance().startForeground(
			service = this,
			key = "export-queue",
			notification = TokiNotification(
				channelId = SERVICE_CHANNEL_ID,
				smallIcon = android.R.drawable.ic_dialog_info,
				title = "Foreground service",
				foregroundServiceBehavior = TokiForegroundServiceBehavior.Immediate,
				extras = Bundle().apply {
					putInt(SERVICE_PID, Process.myPid())
					putString(SERVICE_LAUNCH, intent?.getStringExtra(SERVICE_LAUNCH))
				},
			),
			foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
		)
		return START_NOT_STICKY
	}
}

private const val CHANNEL_ID = "foreground-work-test"
private const val SERVICE_CHANNEL_ID = "foreground-service-test"
private const val SERVICE_LAUNCH = "test.foreground.launch"
private const val SERVICE_PID = "test.foreground.pid"
private val workerUpdates = ConcurrentHashMap<UUID, Channel<String>>()
