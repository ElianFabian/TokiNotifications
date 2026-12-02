package com.elianfabian.toki.sample

import android.service.notification.NotificationListenerService
import com.elianfabian.toki.TokiStatusBarNotification
import com.elianfabian.toki.toTokiStatusBarNotification

internal class LatencyNotificationListener : NotificationListenerService() {

	override fun onListenerConnected() {
		connected = this
	}

	override fun onDestroy() {
		if (connected === this) {
			connected = null
		}
		super.onDestroy()
	}

	internal companion object {
		@Volatile
		private var connected: LatencyNotificationListener? = null

		fun readActiveNotifications(): List<TokiStatusBarNotification>? {
			val listener = connected ?: return null
			return listener.activeNotifications
				?.filter { it.packageName == listener.packageName }
				?.map { it.toTokiStatusBarNotification() }
		}
	}
}
