package com.elianfabian.toki

import android.app.Notification
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi

/** Identifies the origin of a notification forwarded by an authorized Android bridge app. */
public data class TokiBridgedNotificationMetadata(
	public val originDeviceName: String,
	public val packageName: String,
	public val channelId: String,
	public val appIcon: TokiIcon,
)

/** Converts the metadata for an authorized bridge integration on API 37+. */
@RequiresApi(37)
public fun TokiBridgedNotificationMetadata.toAndroidBridgedNotificationMetadata(
	context: Context,
): Notification.BridgedNotificationMetadata =
	Notification.BridgedNotificationMetadata(originDeviceName, packageName, channelId, appIcon.toAndroidIcon(context))

/** Converts the framework metadata to a Toki value. */
@RequiresApi(37)
public fun Notification.BridgedNotificationMetadata.toTokiBridgedNotificationMetadata(
	context: Context,
): TokiBridgedNotificationMetadata {
	return TokiBridgedNotificationMetadata(
		originDeviceName = originDeviceName,
		packageName = packageName,
		channelId = channelId,
		appIcon = TokiIcon.fromAndroidIcon(icon = appIcon, context = context),
	)
}

/** Reads the origin metadata on API 37+. Returns null if the notification has no bridge metadata. */
public fun Notification.getTokiBridgedNotificationMetadata(context: Context): TokiBridgedNotificationMetadata? {
	return if (Build.VERSION.SDK_INT >= 37) {
		bridgedNotificationMetadata?.toTokiBridgedNotificationMetadata(context)
	}
	else {
		null
	}
}
