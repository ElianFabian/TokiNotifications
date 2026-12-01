package com.elianfabian.toki

import android.app.Notification
import androidx.core.app.NotificationCompat

/** Returns the request carried by this notification. Android decides whether it is promoted. */
public fun Notification.isPromotionRequested(): Boolean = NotificationCompat.isRequestPromotedOngoing(this)

/** Checks the notification's promotable characteristics on API 36+. Earlier versions return false. */
public fun Notification.hasPromotionCharacteristics(): Boolean = NotificationCompat.hasPromotableCharacteristics(this)

/** Returns the short status text carried by this notification, when present. */
public fun Notification.getTokiShortCriticalText(): String? = NotificationCompat.getShortCriticalText(this)
