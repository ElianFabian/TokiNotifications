package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.annotation.DimenRes
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

/** Bubble metadata attached to an Android notification. Shortcut-only bubbles can omit the icon and activity token. */
public data class TokiBubbleSnapshot(
	public val shortcutId: String?,
	public val activity: PendingIntent?,
	public val icon: TokiIcon?,
	public val desiredHeightDp: Int,
	@DimenRes public val desiredHeightResId: Int,
	public val autoExpand: Boolean,
	public val suppressNotification: Boolean,
	public val onDismiss: PendingIntent?,
	/** The system's bubble suppression flags. Null before API 31. */
	public val isBubbleSuppressible: Boolean?,
	public val isBubbleSuppressed: Boolean?,
)

/** Reads bubble metadata on API 29+. Returns null when the notification has no bubble metadata. */
public fun Notification.getTokiBubbleMetadata(context: Context): TokiBubbleSnapshot? {
	if (Build.VERSION.SDK_INT < 29) {
		return null
	}
	return bubbleMetadata?.toTokiBubbleSnapshot(context)
}

@RequiresApi(29)
public fun Notification.BubbleMetadata.toTokiBubbleSnapshot(context: Context): TokiBubbleSnapshot {
	return TokiBubbleSnapshot(
		shortcutId = if (Build.VERSION.SDK_INT >= 30) {
			shortcutId
		}
		else {
			null
		},
		activity = intent,
		icon = icon?.let { TokiIcon.fromAndroidIcon(icon = it, context = context) },
		desiredHeightDp = desiredHeight,
		desiredHeightResId = desiredHeightResId,
		autoExpand = autoExpandBubble,
		suppressNotification = isNotificationSuppressed,
		onDismiss = deleteIntent,
		isBubbleSuppressible = if (Build.VERSION.SDK_INT >= 31) {
			isBubbleSuppressable
		}
		else {
			null
		},
		isBubbleSuppressed = if (Build.VERSION.SDK_INT >= 31) {
			isBubbleSuppressed
		}
		else {
			null
		},
	)
}

/** Reads AndroidX bubble metadata. Framework suppression state is unavailable in this type. */
public fun NotificationCompat.BubbleMetadata.toTokiBubbleSnapshot(): TokiBubbleSnapshot {
	return TokiBubbleSnapshot(
		shortcutId = shortcutId,
		activity = intent,
		icon = icon?.let { TokiIcon.fromAndroidXIcon(icon = it) },
		desiredHeightDp = desiredHeight,
		desiredHeightResId = desiredHeightResId,
		autoExpand = autoExpandBubble,
		suppressNotification = isNotificationSuppressed,
		onDismiss = deleteIntent,
		isBubbleSuppressible = null,
		isBubbleSuppressed = null,
	)
}

/** Converts to AndroidX metadata. Shortcut-only targets require API 30. */
public fun TokiBubbleSnapshot.toAndroidBubbleMetadataCompat(context: Context): NotificationCompat.BubbleMetadata? {
	val builder = if (shortcutId != null) {
		if (Build.VERSION.SDK_INT < 30) {
			return null
		}
		NotificationCompat.BubbleMetadata.Builder(shortcutId)
	}
	else {
		NotificationCompat.BubbleMetadata.Builder(requireNotNull(activity), requireNotNull(icon).toAndroidIconCompat(context))
	}
	if (desiredHeightResId == 0) {
		builder.setDesiredHeight(desiredHeightDp)
	}
	else {
		builder.setDesiredHeightResId(desiredHeightResId)
	}
	return builder.setDeleteIntent(onDismiss)
		.setAutoExpandBubble(autoExpand)
		.setSuppressNotification(suppressNotification)
		.build()
}

/**
 * Converts to framework metadata where the bubble's target is supported.
 * Android owns the current suppressed state. The conversion restores only the suppression preference.
 */
@RequiresApi(29)
public fun TokiBubbleSnapshot.toAndroidBubbleMetadata(context: Context): Notification.BubbleMetadata? {
	val metadata = NotificationCompat.BubbleMetadata.toPlatform(toAndroidBubbleMetadataCompat(context)) ?: return null
	return if (Build.VERSION.SDK_INT >= 31 && isBubbleSuppressible == true) {
		metadata.toSuppressibleBubble()
	}
	else {
		metadata
	}
}
