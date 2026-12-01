package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.annotation.ColorInt
import androidx.core.app.NotificationCompat
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Content and presentation metadata recovered from an Android notification. */
public class TokiNotificationSnapshot internal constructor(notification: Notification, context: Context) {
	private val savedExtras: Bundle = notification.extras?.let { Bundle(it) } ?: Bundle()

	/** Returns a copy of the metadata bundle supplied by Android. */
	public val extras: Bundle get() = Bundle(savedExtras)
	public val legacyMetadata: TokiLegacyNotificationMetadata? get() = savedExtras.getTokiLegacyNotificationMetadata()
	public val title: CharSequence? = NotificationCompat.getContentTitle(notification)
	public val text: CharSequence? = NotificationCompat.getContentText(notification)
	public val subtext: CharSequence? = NotificationCompat.getSubText(notification)
	public val contentInfo: CharSequence? = NotificationCompat.getContentInfo(notification)
	public val category: String? = NotificationCompat.getCategory(notification)
	public val tickerText: CharSequence? = notification.tickerText
	public val fullScreenIntent: PendingIntent? = notification.fullScreenIntent
	public val projectedOpen: PendingIntent? = notification.getTokiProjectedOpen()
	public val bridgedMetadata: TokiBridgedNotificationMetadata? = notification.getTokiBridgedNotificationMetadata(context)
	@get:ColorInt
	public val color: Int = NotificationCompat.getColor(notification)
	public val channelId: String? = NotificationCompat.getChannelId(notification)
	public val groupKey: String? = NotificationCompat.getGroup(notification)
	public val sortKey: String? = NotificationCompat.getSortKey(notification)
	public val groupSummary: Boolean = NotificationCompat.isGroupSummary(notification)

	/** Null below API 26 or for an unrecognized Android value. */
	public val groupAlertBehavior: TokiGroupAlertBehavior? = if (Build.VERSION.SDK_INT >= 26) {
		when (NotificationCompat.getGroupAlertBehavior(notification)) {
			NotificationCompat.GROUP_ALERT_ALL -> TokiGroupAlertBehavior.All
			NotificationCompat.GROUP_ALERT_SUMMARY -> TokiGroupAlertBehavior.Summary
			NotificationCompat.GROUP_ALERT_CHILDREN -> TokiGroupAlertBehavior.Children
			else -> null
		}
	}
	else {
		null
	}

	/** Null below API 26 or for an unrecognized Android value. */
	public val badgeIconType: TokiBadgeIconType? = if (Build.VERSION.SDK_INT >= 26) {
		when (NotificationCompat.getBadgeIconType(notification)) {
			NotificationCompat.BADGE_ICON_NONE -> TokiBadgeIconType.None
			NotificationCompat.BADGE_ICON_SMALL -> TokiBadgeIconType.Small
			NotificationCompat.BADGE_ICON_LARGE -> TokiBadgeIconType.Large
			else -> null
		}
	}
	else {
		null
	}
	public val autoCancel: Boolean = NotificationCompat.getAutoCancel(notification)
	public val ongoing: Boolean = NotificationCompat.getOngoing(notification)
	public val onlyAlertOnce: Boolean = NotificationCompat.getOnlyAlertOnce(notification)
	public val localOnly: Boolean = NotificationCompat.getLocalOnly(notification)
	public val showWhen: Boolean = NotificationCompat.getShowWhen(notification)
	public val usesChronometer: Boolean = NotificationCompat.getUsesChronometer(notification)
	public val timestampMillis: Long = notification.`when`

	/** Null for an unrecognized Android value. */
	public val visibility: TokiVisibility? = when (NotificationCompat.getVisibility(notification)) {
		NotificationCompat.VISIBILITY_PUBLIC -> TokiVisibility.Public
		NotificationCompat.VISIBILITY_PRIVATE -> TokiVisibility.Private
		NotificationCompat.VISIBILITY_SECRET -> TokiVisibility.Secret
		else -> null
	}

	/** The notification Android can display in a restricted context. */
	public val publicVersion: Notification? = NotificationCompat.getPublicVersion(notification)
	public val settingsText: CharSequence? = NotificationCompat.getSettingsText(notification)

	/** The time from posting until cancellation. Null if unset or below API 26. */
	public val expiresAfter: Duration? = NotificationCompat.getTimeoutAfter(notification).takeIf { it > 0 }?.milliseconds

	/** Null below API 29, where this preference is unavailable. */
	public val allowSystemGeneratedContextualActions: Boolean? = if (Build.VERSION.SDK_INT >= 29) {
		NotificationCompat.getAllowSystemGeneratedContextualActions(notification)
	}
	else {
		null
	}

	/** Null below API 31, where Android cannot report this information. */
	public val hasImage: Boolean? = if (Build.VERSION.SDK_INT >= 31) {
		notification.hasImage()
	}
	else {
		null
	}

	/** Null below API 36.1, where Android cannot report this information. */
	public val hasSummarizedContent: Boolean? =
		if (Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) {
			notification.hasSummarizedContent()
		}
		else {
			null
		}

	/** Null below API 23, where a notification only exposes a small icon resource ID. */
	public val smallIcon: TokiIcon? = if (Build.VERSION.SDK_INT >= 23) {
		notification.smallIcon?.let { TokiIcon.fromAndroidIcon(icon = it, context = context) }
	}
	else {
		null
	}

	@Suppress("DEPRECATION")
	public val largeIcon: TokiIcon? = if (Build.VERSION.SDK_INT >= 23) {
		notification.getLargeIcon()?.let { TokiIcon.fromAndroidIcon(icon = it, context = context) }
	}
	else {
		notification.largeIcon?.let { TokiIcon.Bitmap(bitmap = it) }
	}
}

/** Reads content and presentation metadata from a notification built or returned by Android. */
public fun Notification.toTokiNotificationSnapshot(context: Context): TokiNotificationSnapshot =
	TokiNotificationSnapshot(notification = this, context = context)
