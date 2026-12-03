package com.elianfabian.toki.listener

import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiStatusBarNotification
import kotlinx.coroutines.flow.StateFlow

/**
 * The app's notification listener. Android connects the service after the user grants notification
 * access in system Settings. See [android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS].
 */
public val Toki.notificationListener: TokiNotificationListener
	get() = notificationListenerStore

public interface TokiNotificationListener {
	/** The current access and connection status of the listener. */
	public val status: StateFlow<Status>

	/**
	 * The active notifications Android makes visible to the listener, including those from other
	 * apps. Emits null while the list is unavailable and an empty list when the list is available
	 * with no entries. Requires notification access granted by the user in system Settings.
	 */
	public val activeNotifications: StateFlow<List<TokiStatusBarNotification>?>

	/**
	 * The active notifications in Android's ranking order. Entries without ranking follow in
	 * active-list order. Updates when Android changes the ranking of existing notifications.
	 * Null while the list is unavailable and empty when there are no active entries.
	 */
	public val rankedNotifications: StateFlow<List<TokiRankedNotification>?>

	public enum class Status {
		/** The user must grant notification access in system Settings. */
		AccessRequired,

		/** The service has no current list. It may still be starting or reconnecting. */
		Disconnected,

		/** The service is connected and has loaded the current list. */
		Connected,
	}
}
