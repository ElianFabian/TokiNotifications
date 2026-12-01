package com.elianfabian.toki

import android.app.Notification
import android.content.Context
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

/** Creates an empty framework notification. Supply [extras] to inspect archived metadata with Toki readers. */
public fun createTokiAndroidNotification(extras: Bundle? = null): Notification {
	return Notification().apply {
		if (extras != null) {
			this.extras = Bundle(extras)
		}
	}
}

/** Builds this notification with an app-supplied framework extender. */
@RequiresApi(24)
public fun TokiNotification.toAndroidNotification(context: Context, extender: Notification.Extender): Notification =
	toAndroidNotificationBuilder(context).extend(extender).build()

/** Builds this notification with an app-supplied AndroidX extender. */
public fun TokiNotification.toAndroidNotificationCompat(
	context: Context,
	extender: NotificationCompat.Extender,
): Notification = toAndroidNotificationCompatBuilder(context).extend(extender).build()

/** Builds this action with an app-supplied framework extender. */
public fun TokiAction.toAndroidAction(context: Context, extender: Notification.Action.Extender): Notification.Action =
	toAndroidAction(context).toAndroidActionBuilder().extend(extender).build()

/** Builds this action with an app-supplied AndroidX extender. */
public fun TokiAction.toAndroidActionCompat(
	context: Context,
	extender: NotificationCompat.Action.Extender,
): NotificationCompat.Action = toAndroidActionCompatBuilder(context).extend(extender).build()

/** Returns a copy with the selected Android flag bits set or cleared. Android still controls posting. */
public fun Notification.withAndroidFlags(mask: Int, enabled: Boolean): Notification {
	return clone().apply {
		flags = if (enabled) {
			flags or mask
		}
		else {
			flags and mask.inv()
		}
	}
}

/** Returns a Toki draft with its notification-level people removed. */
public fun TokiNotification.withoutPeople(): TokiNotification = copy(people = emptyList())

/** Applies AndroidX's 5,120-code-unit limit while preserving spans. Android can shorten the result further. */
public fun CharSequence.limitToAndroidXNotificationLength(): CharSequence {
	return if (length <= 5_120) {
		this
	}
	else {
		subSequence(0, 5_120)
	}
}
