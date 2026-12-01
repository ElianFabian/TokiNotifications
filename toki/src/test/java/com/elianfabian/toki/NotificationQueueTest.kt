package com.elianfabian.toki

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Looper
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [21, 35])
public class NotificationQueueTest {
	private val mainLooper = shadowOf(Looper.getMainLooper())

	@Test
	public fun spacesPublicationsAndKeepsThePositionOfReplacedEntries() {
		val published = mutableListOf<String>()
		val queue = NotificationQueue(publish = { _, value -> published.add(value.title.toString()) })

		queue.enqueue(key = "first", notification = notification(title = "First"))
		mainLooper.idle()
		queue.enqueue(key = "second", notification = notification(title = "Second"))
		queue.enqueue(key = "third", notification = notification(title = "Third"))
		queue.enqueue(key = "second", notification = notification(title = "Latest second"))

		mainLooper.idleFor(Duration.ofMillis(349))
		assertEquals(listOf("First"), published)
		mainLooper.idleFor(Duration.ofMillis(1))
		assertEquals(listOf("First", "Latest second"), published)
		mainLooper.idleFor(Duration.ofMillis(350))
		assertEquals(listOf("First", "Latest second", "Third"), published)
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
		toki.post(key = "download", notification = notification(title = "Started"))
		assertEquals("Started", manager.getNotification("download", DEFAULT_NOTIFICATION_ID).extras.getCharSequence(Notification.EXTRA_TITLE))

		toki.enqueue(key = "download", notification = notification(title = "Latest"))
		toki.cancelNative(tag = "download", id = 2)
		mainLooper.idle()
		assertEquals("Latest", manager.getNotification("download", DEFAULT_NOTIFICATION_ID).extras.getCharSequence(Notification.EXTRA_TITLE))

		toki.enqueue(key = "download", notification = notification(title = "Pending"))
		toki.cancel(key = "download")
		mainLooper.idleFor(Duration.ofMillis(350))
		assertNull(manager.getNotification("download", DEFAULT_NOTIFICATION_ID))

		toki.enqueue(key = "download", notification = notification(title = "New pending entry"))
		toki.cancelAll()
		mainLooper.idleFor(Duration.ofMillis(350))
		assertNull(manager.getNotification("download", DEFAULT_NOTIFICATION_ID))
	}

	private fun notification(title: String): TokiNotification {
		return TokiNotification(channelId = "updates", smallIcon = android.R.drawable.ic_dialog_info, title = title)
	}
}
