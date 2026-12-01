package com.elianfabian.toki

import android.app.Notification
import androidx.core.app.NotificationCompat

/** Reads people attached to the notification. Before API 28 Android retains only their URIs. */
public fun Notification.getTokiPeople(): List<TokiPerson> = NotificationCompat.getPeople(this).map { it.toTokiPerson() }

/** Reads the notification shortcut ID on API 26+. */
public fun Notification.getTokiShortcutId(): String? = NotificationCompat.getShortcutId(this)

/** Reads the identifier used to correlate this notification with other app state on API 29+. */
public fun Notification.getTokiLocusId(): String? = NotificationCompat.getLocusId(this)?.id
