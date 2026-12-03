package com.elianfabian.toki.listener

import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Looper
import android.os.Process
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.elianfabian.toki.Toki
import com.elianfabian.toki.listener.TokiNotificationListener.Status
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowNotificationListenerService

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [21, 24, 35], shadows = [ListenerSnapshotShadow::class, ListenerRankingMapShadow::class, ListenerRankingShadow::class])
public class TokiListenerTest {
	@Test
	public fun connectionLoadsAndUpdatesTheListUntilAccessIsRevoked() {
		val app = RuntimeEnvironment.getApplication()
		val listener = Toki.getInstance().notificationListener
		val controller = Robolectric.buildService(TokiListenerService::class.java).create()
		val service = controller.get()
		val platform = Shadow.extract<ListenerSnapshotShadow>(service)

		setAccess(app, granted = false)
		TokiListenerInitializer().create(app)
		assertEquals(Status.AccessRequired, listener.status.value)
		assertNull(listener.activeNotifications.value)
		assertNull(listener.rankedNotifications.value)
		assertEquals(0, platform.reads)

		setAccess(app, granted = true)
		notificationListenerStore.refreshAccess(granted = hasNotificationListenerAccess(app))
		assertEquals(Status.Disconnected, listener.status.value)

		val own = entry(packageName = app.packageName, id = 1, title = "Own")
		val other = entry(packageName = "example.other", id = 1, title = "Other")
		platform.entries = arrayOf(own)
		service.onListenerConnected()
		shadowOf(Looper.getMainLooper()).idle()
		assertEquals(Status.Connected, listener.status.value)
		assertEquals(listOf(own.key), currentKeys(listener))

		val updated = entry(packageName = app.packageName, id = 1, title = "Updated")
		platform.entries = arrayOf(updated, other)
		service.onNotificationPosted(updated)
		service.onNotificationPosted(other)
		shadowOf(Looper.getMainLooper()).idle()
		assertEquals(listOf(own.key, other.key), currentKeys(listener))
		val entries = checkNotNull(listener.activeNotifications.value)
		assertEquals("Updated", entries.first().notification.extras.getCharSequence(Notification.EXTRA_TITLE))
		assertEquals(2, platform.reads)

		platform.entries = emptyArray()
		service.onNotificationRemoved(updated)
		service.onNotificationRemoved(other)
		shadowOf(Looper.getMainLooper()).idle()
		assertEquals(emptyList<String>(), currentKeys(listener))
		assertEquals(emptyList<TokiRankedNotification>(), listener.rankedNotifications.value)
		assertEquals(emptyList<String>(), runBlocking { listener.activeNotifications.first()?.map { it.systemKey } })

		platform.entries = null
		service.onNotificationPosted(other)
		shadowOf(Looper.getMainLooper()).idle()
		assertEquals(Status.Disconnected, listener.status.value)
		assertNull(listener.activeNotifications.value)

		if (Build.VERSION.SDK_INT >= 24) {
			platform.entries = arrayOf(other)
			service.onNotificationPosted(other)
			shadowOf(Looper.getMainLooper()).idle()
			assertEquals(listOf(other.key), currentKeys(listener))
			service.onListenerDisconnected()
			shadowOf(Looper.getMainLooper()).idle()
			assertEquals(Status.Disconnected, listener.status.value)
			assertNull(listener.activeNotifications.value)
			platform.entries = arrayOf(other)
			service.onListenerConnected()
			shadowOf(Looper.getMainLooper()).idle()
			assertEquals(listOf(other.key), currentKeys(listener))
		}

		setAccess(app, granted = false)
		controller.destroy()
		service.onNotificationPosted(other)
		shadowOf(Looper.getMainLooper()).idle()
		assertEquals(Status.AccessRequired, listener.status.value)
		assertNull(listener.activeNotifications.value)
		assertNull(listener.rankedNotifications.value)
		assertNull(runBlocking { listener.activeNotifications.first() })
	}

	@Test
	public fun rankingUpdatesReorderEntriesAndKeepMissingRanksAtTheEnd() {
		val app = RuntimeEnvironment.getApplication()
		setAccess(app, granted = true)
		TokiListenerInitializer().create(app)
		val listener = Toki.getInstance().notificationListener
		val controller = Robolectric.buildService(TokiListenerService::class.java).create()
		try {
			val service = controller.get()
			val platform = Shadow.extract<ListenerSnapshotShadow>(service)
			val first = entry(packageName = app.packageName, id = 1, title = "First")
			val second = entry(packageName = "example.other", id = 1, title = "Second")
			val missing = entry(packageName = app.packageName, id = 2, title = "No ranking")
			val removed = entry(packageName = app.packageName, id = 3, title = "Removed")
			platform.entries = arrayOf(missing, first, second)
			platform.ranking = rankingMap(
				first.key to RankingValue(rank = 0, importance = NotificationManager.IMPORTANCE_HIGH, matchesFilter = true),
				second.key to RankingValue(rank = 1, importance = NotificationManager.IMPORTANCE_LOW, matchesFilter = false),
			)
			service.onListenerConnected()
			shadowOf(Looper.getMainLooper()).idle()

			val initial = checkNotNull(listener.rankedNotifications.value)
			assertEquals(listOf(first.key, second.key, missing.key), initial.map { it.notification.systemKey })
			assertEquals(0, initial[0].ranking?.rank)
			assertEquals(true, initial[0].ranking?.matchesInterruptionFilter)
			assertEquals(importanceFromApi24(TokiNotificationImportance.High), initial[0].ranking?.importance)
			assertNull(initial[2].ranking)

			val update = rankingMap(
				second.key to RankingValue(rank = 0, importance = NotificationManager.IMPORTANCE_UNSPECIFIED, matchesFilter = true),
				removed.key to RankingValue(rank = 1, importance = NotificationManager.IMPORTANCE_DEFAULT, matchesFilter = true),
				first.key to RankingValue(rank = 2, importance = Int.MAX_VALUE, matchesFilter = false),
			)
			platform.ranking = update
			service.onNotificationRankingUpdate(update)
			shadowOf(Looper.getMainLooper()).idle()

			val updated = checkNotNull(listener.rankedNotifications.value)
			assertEquals(listOf(second.key, first.key, missing.key), updated.map { it.notification.systemKey })
			assertEquals(0, updated[0].ranking?.rank)
			assertEquals(importanceFromApi24(TokiNotificationImportance.Unspecified), updated[0].ranking?.importance)
			assertEquals(2, updated[1].ranking?.rank)
			assertEquals(false, updated[1].ranking?.matchesInterruptionFilter)
			assertEquals(importanceFromApi24(TokiNotificationImportance.Unknown), updated[1].ranking?.importance)
			assertNull(updated[2].ranking)
			assertEquals(listOf(missing.key, first.key, second.key), currentKeys(listener))
			assertEquals(1, platform.reads)

			setAccess(app, granted = false)
			notificationListenerStore.refreshAccess(granted = false)
			service.onNotificationRankingUpdate(update)
			shadowOf(Looper.getMainLooper()).idle()
			assertNull(listener.rankedNotifications.value)
		}
		finally {
			controller.destroy()
		}
	}

	private fun importanceFromApi24(importance: TokiNotificationImportance): TokiNotificationImportance? {
		return if (Build.VERSION.SDK_INT >= 24) {
			importance
		}
		else {
			null
		}
	}

	private fun rankingMap(vararg values: Pair<String, RankingValue>): NotificationListenerService.RankingMap {
		val map = Shadow.newInstanceOf(NotificationListenerService.RankingMap::class.java)
		Shadow.extract<ListenerRankingMapShadow>(map).rankings = mapOf(*values)
		return map
	}

	private fun currentKeys(listener: TokiNotificationListener): List<String> =
		checkNotNull(listener.activeNotifications.value).map { it.systemKey }

	private fun setAccess(context: Context, granted: Boolean) {
		val component = ComponentName(context, TokiListenerService::class.java)
		if (Build.VERSION.SDK_INT >= 27) {
			val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
			shadowOf(manager).setNotificationListenerAccessGranted(component, granted)
		}
		else {
			Settings.Secure.putString(
				context.contentResolver,
				"enabled_notification_listeners",
				if (granted) {
					component.flattenToString()
				}
				else {
					""
				},
			)
		}
	}

	@Suppress("DEPRECATION")
	private fun entry(packageName: String, id: Int, title: String): StatusBarNotification {
		val notification = Notification().apply { extras.putCharSequence(Notification.EXTRA_TITLE, title) }
		return StatusBarNotification(
			packageName, packageName, id, null, 0, 0, 0, notification, Process.myUserHandle(), 0L,
		)
	}
}

@Implements(NotificationListenerService::class)
public class ListenerSnapshotShadow : ShadowNotificationListenerService() {
	public var entries: Array<StatusBarNotification>? = null
	public var ranking: NotificationListenerService.RankingMap? = null
	public var reads: Int = 0
		private set

	@Implementation
	protected fun getActiveNotifications(): Array<StatusBarNotification>? {
		reads++
		return entries
	}

	@Implementation
	override fun getCurrentRanking(): NotificationListenerService.RankingMap? = ranking
}

public data class RankingValue(
	public val rank: Int,
	public val importance: Int,
	public val matchesFilter: Boolean,
)

@Implements(NotificationListenerService.RankingMap::class)
public class ListenerRankingMapShadow {
	public var rankings: Map<String, RankingValue> = emptyMap()

	@Implementation
	protected fun getRanking(key: String, outRanking: NotificationListenerService.Ranking): Boolean {
		val ranking = rankings[key] ?: return false
		Shadow.extract<ListenerRankingShadow>(outRanking).ranking = ranking
		return true
	}
}

@Implements(NotificationListenerService.Ranking::class)
public class ListenerRankingShadow {
	public lateinit var ranking: RankingValue

	@Implementation
	protected fun getRank(): Int = ranking.rank

	@Implementation(minSdk = 24)
	protected fun getImportance(): Int = ranking.importance

	@Implementation
	protected fun matchesInterruptionFilter(): Boolean = ranking.matchesFilter
}
