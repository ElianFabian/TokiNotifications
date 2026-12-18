@file:Suppress("DEPRECATION_ERROR")

package com.elianfabian.toki

import android.app.Application
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.elianfabian.toki.ForegroundNotificationIds.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [21, 35])
public class ForegroundNotificationIdsTest {
	private val app: Application = RuntimeEnvironment.getApplication()

	@Test
	public fun failedPreparationPreservesOnlyPreviouslyCommittedAssignments() {
		TokiInitializer().create(app)
		withStore { ids ->
			val store = TokiForegroundWorkNotifications(ids = ids)
			val workId = UUID.randomUUID()
			val valid = TokiNotification(channelId = "exports", smallIcon = android.R.drawable.ic_dialog_info, title = "Export")
			val invalid = valid.copy(smallIcon = 0)
			assertThrows(IllegalArgumentException::class.java) { store.prepare(workId = workId, notification = invalid) }
			assertTrue(store.assignments().isEmpty())
			val existing = store.prepare(workId = workId, notification = valid)
			assertThrows(IllegalArgumentException::class.java) { store.prepare(workId = workId, notification = invalid) }
			assertEquals(mapOf(workId to existing.id), store.assignments())
		}
	}

	@Test
	public fun assignmentsSurviveReopeningAndSeparateServiceAndWorkerOwners() {
		val key = UUID.randomUUID().toString()
		val (serviceId, workerId) = withStore { ids ->
			ids.getOrCreate(kind = Kind.Service, key = key) to ids.getOrCreate(kind = Kind.Worker, key = key)
		}
		assertNotEquals(serviceId, workerId)
		assertTrue(serviceId in 0x60000000..0x6FFFFFFF)

		withStore { ids ->
			assertEquals(serviceId, ids.getOrCreate(kind = Kind.Service, key = key))
			assertEquals(workerId, ids.getOrCreate(kind = Kind.Worker, key = key))
			ids.forgetWorker(key = key, id = serviceId)
			assertEquals(mapOf(key to workerId), ids.workers())
			ids.forgetWorker(key = key, id = workerId)
			assertTrue(ids.workers().isEmpty())
			assertEquals(serviceId, ids.getOrCreate(kind = Kind.Service, key = key))
			val nextWorkerId = ids.getOrCreate(kind = Kind.Worker, key = UUID.randomUUID().toString())
			assertTrue(nextWorkerId > workerId)
		}
	}

	@Test
	@Config(sdk = [35])
	@SQLiteMode(SQLiteMode.Mode.NATIVE)
	public fun concurrentConnectionsAgreeOnSharedKeysAndAllocateUniqueWorkerIds() {
		val executor = Executors.newFixedThreadPool(2)
		val start = CountDownLatch(1)
		val connections = List(2) { ForegroundNotificationIds(context = app) }
		try {
			connections.forEach { it.writableDatabase }
			val jobs = connections.mapIndexed { index, ids ->
				executor.submit<Pair<Int, Int>> {
					start.await()
					ids.getOrCreate(kind = Kind.Service, key = "exports") to
						ids.getOrCreate(kind = Kind.Worker, key = "worker-$index")
				}
			}
			start.countDown()
			val results = jobs.map { it.get(15, TimeUnit.SECONDS) }
			assertEquals(1, results.map { it.first }.toSet().size)
			assertEquals(2, results.map { it.second }.toSet().size)
			assertTrue(results.none { (serviceId, workerId) -> serviceId == workerId })
		}
		finally {
			executor.shutdownNow()
			connections.forEach { it.close() }
		}
	}

	private fun <T> withStore(block: (ForegroundNotificationIds) -> T): T {
		val ids = ForegroundNotificationIds(context = app)
		try {
			return block(ids)
		}
		finally {
			ids.close()
		}
	}

	@Test
	public fun serviceUsesTheSameNativeIdWhenItUpdatesAndWhenItIsRecreated() {
		TokiInitializer().create(app)
		val toki = Toki.getInstance()
		val notice = TokiNotification(channelId = "exports", smallIcon = android.R.drawable.ic_dialog_info, title = "Exporting")
		val type = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
		val controller = Robolectric.buildService(ExportService::class.java).create()
		val service = controller.get()
		toki.startForeground(service = service, key = "exports", notification = notice, foregroundServiceType = type)
		val id = shadowOf(service).lastForegroundNotificationId
		toki.startForeground(service = service, key = "exports", notification = notice.copy(title = "Updated"), foregroundServiceType = type)
		assertEquals(id, shadowOf(service).lastForegroundNotificationId)
		assertEquals("Updated", NotificationCompat.getContentTitle(shadowOf(service).lastForegroundNotification))
		controller.destroy()

		val recreated = Robolectric.buildService(ExportService::class.java).create()
		try {
			toki.startForeground(service = recreated.get(), key = "exports", notification = notice, foregroundServiceType = type)
			assertEquals(id, shadowOf(recreated.get()).lastForegroundNotificationId)
		}
		finally {
			recreated.destroy()
		}
	}

	public class ExportService : Service() {
		override fun onBind(intent: Intent?): IBinder? = null
	}
}
