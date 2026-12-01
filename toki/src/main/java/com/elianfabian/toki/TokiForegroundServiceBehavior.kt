package com.elianfabian.toki

import androidx.core.app.NotificationCompat

/** When Android should show the notification associated with a foreground service. */
public enum class TokiForegroundServiceBehavior(internal val androidValue: Int) {
	/** Lets Android choose when to display the notification. */
	Default(NotificationCompat.FOREGROUND_SERVICE_DEFAULT),

	/** Requests immediate display. */
	Immediate(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE),

	/** Requests delayed display when Android can defer it. */
	Deferred(NotificationCompat.FOREGROUND_SERVICE_DEFERRED),
}
