package com.elianfabian.toki

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import android.os.Looper
import java.time.Duration
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [21, 35])
public class NotificationQueueTest {
	@Test
	public fun spacesPublicationsAndKeepsThePositionOfReplacedEntries() {
		val published = mutableListOf<String>()
		val publishedIds = mutableListOf<Int>()
		val publishLoopers = mutableListOf<Looper?>()
		val queue = NotificationQueue(publish = { _, id, value ->
			publishLoopers.add(Looper.myLooper())
			published.add(value.title.toString())
			publishedIds.add(id)
		})

		val existingLoopers = ShadowLooper.getAllLoopers().toSet()
		queue.enqueue(key = "first", notification = notification(title = "First"))
		val worker = publicationLooper(existingLoopers = existingLoopers)
		val workerShadow = shadowOf(worker)
		workerShadow.idle()
		queue.enqueueAll(
			entries = listOf(
				Toki.Post(key = "second", id = 17, notification = notification(title = "Second")),
				Toki.Post(key = "third", notification = notification(title = "Third")),
				Toki.Post(key = "second", id = 17, notification = notification(title = "Latest second")),
			)
		)
		queue.enqueue(key = "second", notification = notification(title = "Default second"))

		workerShadow.idleFor(Duration.ofMillis(349))
		assertEquals(listOf("First"), published)
		workerShadow.idleFor(Duration.ofMillis(1))
		assertEquals(listOf("First", "Latest second"), published)
		workerShadow.idleFor(Duration.ofMillis(350))
		assertEquals(listOf("First", "Latest second", "Third"), published)
		workerShadow.idleFor(Duration.ofMillis(350))
		assertEquals(listOf("First", "Latest second", "Third", "Default second"), published)
		assertEquals(listOf(DEFAULT_NOTIFICATION_ID, 17, DEFAULT_NOTIFICATION_ID, DEFAULT_NOTIFICATION_ID), publishedIds)
		publishLoopers.forEach { assertSame(worker, it) }
	}


	@Test
	public fun cancelsPendingEntriesUsingTheSameIdentityAsAndroid() {
		val app = RuntimeEnvironment.getApplication()
		TokiInitializer().create(app)
		shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
		val manager = shadowOf(app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
		val toki = Toki.getInstance()
		toki.registerChannel(TokiChannel(id = "updates", name = "Updates", importance = TokiImportance.Low))

		assertThrows(IllegalArgumentException::class.java) {
			toki.enqueue(key = " ", notification = notification(title = "Invalid"))
		}
		assertThrows(IllegalArgumentException::class.java) {
			toki.enqueueAll(
				entries = listOf(
					Toki.Post(key = "invalid-batch", notification = notification(title = "Valid first entry")),
					Toki.Post(key = " ", notification = notification(title = "Invalid second entry")),
				)
			)
		}
		toki.post(key = "download", notification = notification(title = "Started"))
		assertEquals("Started", manager.getNotification("download", DEFAULT_NOTIFICATION_ID).extras.getCharSequence(Notification.EXTRA_TITLE))

		val existingLoopers = ShadowLooper.getAllLoopers().toSet()
		toki.enqueue(key = "download", notification = notification(title = "Latest"))
		toki.cancelNative(tag = "download", id = 2)
		val worker = shadowOf(publicationLooper(existingLoopers = existingLoopers))
		worker.idle()
		assertEquals("Latest", manager.getNotification("download", DEFAULT_NOTIFICATION_ID).extras.getCharSequence(Notification.EXTRA_TITLE))
		assertNull(manager.getNotification("invalid-batch", DEFAULT_NOTIFICATION_ID))

		toki.enqueueAll(
			entries = listOf(
				Toki.Post(key = "download", id = 2, notification = notification(title = "Stale progress")),
				Toki.Post(key = "download", id = 3, notification = notification(title = "Other pending ID")),
			)
		)
		toki.post(key = "download", id = 2, notification = notification(title = "Finished"))
		worker.idleFor(Duration.ofMillis(350))
		assertEquals("Finished", manager.getNotification("download", 2).extras.getCharSequence(Notification.EXTRA_TITLE))
		assertEquals("Other pending ID", manager.getNotification("download", 3).extras.getCharSequence(Notification.EXTRA_TITLE))
		toki.cancelNative(tag = "download", id = 2)

		toki.enqueueAll(
			entries = listOf(
				Toki.Post(key = "download", id = 2, notification = notification(title = "Cancelled")),
				Toki.Post(key = "download", id = 3, notification = notification(title = "Other Android ID")),
			)
		)
		toki.cancelNative(tag = "download", id = 2)
		worker.idleFor(Duration.ofMillis(350))
		assertNull(manager.getNotification("download", 2))
		assertEquals("Other Android ID", manager.getNotification("download", 3).extras.getCharSequence(Notification.EXTRA_TITLE))

		toki.enqueue(key = "download", notification = notification(title = "Pending"))
		toki.cancel(key = "download")
		worker.idleFor(Duration.ofMillis(350))
		assertNull(manager.getNotification("download", DEFAULT_NOTIFICATION_ID))
		assertEquals("Other Android ID", manager.getNotification("download", 3).extras.getCharSequence(Notification.EXTRA_TITLE))

		toki.enqueue(key = "existing", notification = notification(title = "Already posted"))
		worker.idle()
		assertEquals("Already posted", manager.getNotification("existing", DEFAULT_NOTIFICATION_ID).extras.getCharSequence(Notification.EXTRA_TITLE))
		toki.enqueue(key = "existing", notification = notification(title = "Pending replacement"))
		toki.enqueue(key = "download", notification = notification(title = "New pending entry"))
		toki.cancelAll()
		worker.idleFor(Duration.ofMillis(700))
		assertNull(manager.getNotification("download", DEFAULT_NOTIFICATION_ID))
		assertNull(manager.getNotification("download", 3))
		assertNull(manager.getNotification("existing", DEFAULT_NOTIFICATION_ID))

		toki.enqueue(key = "download", notification = notification(title = "Restarted"))
		worker.idle()
		assertEquals("Restarted", manager.getNotification("download", DEFAULT_NOTIFICATION_ID).extras.getCharSequence(Notification.EXTRA_TITLE))

		val nested = Bundle().apply { putString("value", "original") }
		val spec = notification("Queued").copy(extras = Bundle().apply { putBundle("nested", nested) })
		toki.enqueue(key = "single", notification = spec)
		toki.enqueueAll(listOf(Toki.Post(key = "batch", notification = spec)))
		nested.putString("value", "changed")
		worker.idleFor(Duration.ofMillis(701))
		for (key in listOf("single", "batch")) {
			assertEquals("original", manager.getNotification(key, 1).extras.getBundle("nested")?.getString("value"))
		}
	}

	@Test
	public fun finishesAnInFlightQueuedPublicationBeforePostingImmediately() {
		val events = ConcurrentLinkedQueue<String>()
		val publicationStarted = CountDownLatch(1)
		val finishPublication = CountDownLatch(1)
		val directStarted = CountDownLatch(1)
		val directFinished = CountDownLatch(1)
		val queue = NotificationQueue(publish = { _, _, _ ->
			publicationStarted.countDown()
			check(finishPublication.await(5, TimeUnit.SECONDS))
			events.add("queued")
		})

		queue.enqueue(key = "download", notification = notification(title = "Progress"))
		try {
			assertTrue(publicationStarted.await(5, TimeUnit.SECONDS))
			thread(name = "Toki direct publication test") {
				directStarted.countDown()
				queue.publishImmediately(key = "download", id = DEFAULT_NOTIFICATION_ID) { events.add("direct") }
				directFinished.countDown()
			}
			assertTrue(directStarted.await(5, TimeUnit.SECONDS))
			assertFalse(directFinished.await(100, TimeUnit.MILLISECONDS))
		}
		finally {
			finishPublication.countDown()
		}
		assertTrue(directFinished.await(5, TimeUnit.SECONDS))
		assertEquals(listOf("queued", "direct"), events.toList())
	}

	@Test
	public fun finishesAnInFlightPublicationBeforeCancellingIt() {
		val events = ConcurrentLinkedQueue<String>()
		val publicationStarted = CountDownLatch(1)
		val finishPublication = CountDownLatch(1)
		val cancellationStarted = CountDownLatch(1)
		val cancellationFinished = CountDownLatch(1)
		val queue = NotificationQueue(publish = { _, _, _ ->
			publicationStarted.countDown()
			check(finishPublication.await(5, TimeUnit.SECONDS))
			events.add("published")
		})

		queue.enqueue(key = "download", notification = notification(title = "Latest"))
		try {
			assertTrue(publicationStarted.await(5, TimeUnit.SECONDS))
			thread(name = "Toki cancellation test") {
				cancellationStarted.countDown()
				queue.cancel(key = "download", id = DEFAULT_NOTIFICATION_ID) { events.add("cancelled") }
				cancellationFinished.countDown()
			}
			assertTrue(cancellationStarted.await(5, TimeUnit.SECONDS))
			assertFalse(cancellationFinished.await(100, TimeUnit.MILLISECONDS))
		}
		finally {
			finishPublication.countDown()
		}

		assertTrue(cancellationFinished.await(5, TimeUnit.SECONDS))
		assertEquals(listOf("published", "cancelled"), events.toList())
	}

	private fun publicationLooper(existingLoopers: Set<Looper>): Looper {
		return ShadowLooper.getAllLoopers().single { it !in existingLoopers && it.thread.name == "Toki notification queue" }
	}

	private fun notification(title: String): TokiNotification {
		return TokiNotification(channelId = "updates", smallIcon = android.R.drawable.ic_dialog_info, title = title)
	}
}
