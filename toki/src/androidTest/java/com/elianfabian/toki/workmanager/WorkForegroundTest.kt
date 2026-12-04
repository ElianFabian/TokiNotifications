package com.elianfabian.toki.workmanager

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Bundle
import android.os.IBinder
import android.os.Process
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.elianfabian.toki.ForegroundNotificationIds
import com.elianfabian.toki.TokiForegroundWorkNotifications
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiForegroundServiceBehavior
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.TokiStatusBarNotification
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 33)
public class WorkForegroundTest {
	@get:Rule
	public val notificationPermission: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)

	@Test
	public fun serviceKeepsItsIdAfterItsActualProcessDies() {
		val context = InstrumentationRegistry.getInstrumentation().targetContext
		val toki = Toki.getInstance()
		toki.registerChannel(TokiChannel(id = SERVICE_CHANNEL_ID, name = "Foreground service test"))
		val intent = Intent(context, TestExportService::class.java)

		fun activeService(): TokiStatusBarNotification? {
			val active = toki.getActiveNotifications() as? Toki.ActiveNotifications.Available
			return active?.entries?.firstOrNull { NotificationCompat.getChannelId(it.notification) == SERVICE_CHANNEL_ID }
		}

		try {
			runBlocking {
				withTimeout(20_000) {
					suspend fun awaitNotification(): TokiStatusBarNotification {
						while (true) {
							activeService()?.let { return it }
							delay(50)
						}
					}

					ContextCompat.startForegroundService(context, intent)
					val first = awaitNotification()
					val firstPid = first.notification.extras.getInt(SERVICE_PID)
					assertTrue(firstPid > 0)
					assertNotEquals(Process.myPid(), firstPid)
					Process.killProcess(firstPid)
					while (activeService() != null) {
						delay(50)
					}

					ContextCompat.startForegroundService(context, intent)
					val restarted = awaitNotification()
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
	public fun concurrentWorkersUseDistinctIdsAndRemoveTheirAssignments() {
		val context = InstrumentationRegistry.getInstrumentation().targetContext
		val workManager = WorkManager.getInstance(context)
		val toki = Toki.getInstance()
		toki.registerChannel(TokiChannel(id = CHANNEL_ID, name = "Foreground work test"))
		val first = OneTimeWorkRequestBuilder<TestForegroundWorker>().build()
		val second = OneTimeWorkRequestBuilder<TestForegroundWorker>().build()
		val firstGate = CompletableDeferred<Unit>()
		val secondGate = CompletableDeferred<Unit>()
		workerGates[first.id] = firstGate
		workerGates[second.id] = secondGate

		try {
			workManager.enqueue(listOf(first, second)).result.get(10, TimeUnit.SECONDS)
			runBlocking {
				val store = TokiForegroundWorkNotifications(ids = ForegroundNotificationIds.getInstance(context = context))
				fun activeIds(): Set<Int> {
					val active = toki.getActiveNotifications() as? Toki.ActiveNotifications.Available
					return active?.entries.orEmpty().map { it.id }.toSet()
				}

				suspend fun await(step: String, condition: () -> Boolean) {
					val matched = withTimeoutOrNull(15_000) {
						while (!condition()) {
							delay(50)
						}
						true
					}
					assertTrue("$step. Active IDs: ${activeIds()}. Assignments: ${store.assignments()}", matched == true)
				}

				await("Both workers should be visible") {
					val assignments = store.assignments()
					val visible = activeIds()
					assignments[first.id] in visible && assignments[second.id] in visible
				}
				val assignments = store.assignments()
				val firstId = assignments.getValue(first.id)
				val secondId = assignments.getValue(second.id)
				assertNotEquals(firstId, secondId)

				firstGate.complete(Unit)
				await("Finishing the first worker should leave the second worker visible") {
					val visible = activeIds()
					val current = store.assignments()
					first.id !in current && current[second.id] == secondId && firstId !in visible && secondId in visible
				}

				workManager.cancelWorkById(second.id)
				await("Cancelling the second worker should remove its notification and assignment") {
					second.id !in store.assignments() && secondId !in activeIds()
				}
			}
		}
		finally {
			workerGates.remove(first.id)
			workerGates.remove(second.id)
			workManager.cancelWorkById(first.id)
			workManager.cancelWorkById(second.id)
		}
	}
}

public class TestForegroundWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(appContext = context, params = parameters) {
	override suspend fun doWork(): Result {
		Toki.getInstance().setForeground(
			worker = this,
			notification = TokiNotification(
				channelId = CHANNEL_ID,
				smallIcon = android.R.drawable.ic_dialog_info,
				title = "Foreground work",
				foregroundServiceBehavior = TokiForegroundServiceBehavior.Immediate,
			),
			foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
		)
		workerGates.getValue(id).await()
		return Result.success()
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
				extras = Bundle().apply { putInt(SERVICE_PID, Process.myPid()) },
			),
			foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
		)
		return START_NOT_STICKY
	}
}

private const val CHANNEL_ID = "foreground-work-test"
private const val SERVICE_CHANNEL_ID = "foreground-service-test"
private const val SERVICE_PID = "test.foreground.pid"
private val workerGates = ConcurrentHashMap<UUID, CompletableDeferred<Unit>>()
