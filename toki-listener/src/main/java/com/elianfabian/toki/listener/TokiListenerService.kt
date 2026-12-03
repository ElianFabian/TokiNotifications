package com.elianfabian.toki.listener

import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.elianfabian.toki.toTokiStatusBarNotification

internal class TokiListenerService : NotificationListenerService() {
	private val main = Handler(Looper.getMainLooper())
	private var connected = false
	private var destroyed = false
	private val refresh = Runnable { publishSnapshot() }
	private val refreshRanking = Runnable {
		if (connected && notificationListenerStore.canReadNotifications) {
			notificationListenerStore.updateRanking(currentRanking)
		}
	}

	override fun onListenerConnected() {
		main.post {
			if (!destroyed) {
				connected = true
				notificationListenerStore.refreshAccess(granted = hasNotificationListenerAccess(this))
				refresh.run()
			}
		}
	}

	override fun onNotificationPosted(sbn: StatusBarNotification) {
		scheduleRefresh()
	}

	override fun onNotificationRemoved(sbn: StatusBarNotification) {
		scheduleRefresh()
	}

	override fun onNotificationRankingUpdate(rankingMap: RankingMap) {
		main.removeCallbacks(refreshRanking)
		main.post(refreshRanking)
	}

	override fun onListenerDisconnected() {
		main.post {
			if (!destroyed) {
				disconnect()
			}
		}
	}

	override fun onDestroy() {
		destroyed = true
		main.removeCallbacksAndMessages(null)
		disconnect()
		super.onDestroy()
	}

	private fun scheduleRefresh() {
		main.removeCallbacks(refresh)
		main.removeCallbacks(refreshRanking)
		main.post(refresh)
	}

	private fun publishSnapshot() {
		if (!connected || !notificationListenerStore.canReadNotifications) {
			return
		}

		val entries = try {
			activeNotifications
		}
		catch (_: SecurityException) {
			// Android can revoke access between the callback and the query.
			null
		}
		if (entries == null) {
			notificationListenerStore.disconnect(granted = hasNotificationListenerAccess(this))
		}
		else {
			notificationListenerStore.publish(entries = entries.map { it.toTokiStatusBarNotification() }, ranking = currentRanking)
		}
	}

	private fun disconnect() {
		connected = false
		main.removeCallbacks(refresh)
		main.removeCallbacks(refreshRanking)
		notificationListenerStore.disconnect(granted = hasNotificationListenerAccess(this))
	}
}
