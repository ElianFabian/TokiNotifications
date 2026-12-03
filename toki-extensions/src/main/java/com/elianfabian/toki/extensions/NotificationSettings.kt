package com.elianfabian.toki.extensions

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Looper
import android.provider.Settings
import androidx.annotation.MainThread
import androidx.annotation.RequiresApi
import androidx.lifecycle.Lifecycle
import com.elianfabian.activity_provider.ActivityProvider
import com.elianfabian.toki.Toki

/** Opens this app's notification settings on API 26+. Returns whether Android accepted the launch. */
@MainThread
public fun Toki.openAppNotificationSettings(): Boolean {
	return Build.VERSION.SDK_INT >= 26 && openAppNotificationSettings(
		action = Settings.ACTION_APP_NOTIFICATION_SETTINGS,
	)
}

/** Opens notification settings for a nonblank [channelId] on API 26+. Returns whether Android accepted the launch. */
@MainThread
public fun Toki.openChannelNotificationSettings(channelId: String): Boolean {
	return Build.VERSION.SDK_INT >= 26 && channelId.isNotBlank() && openAppNotificationSettings(
		action = Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS,
		channelId = channelId,
	)
}

/** Opens this app's bubble settings on API 29+. Returns whether Android accepted the launch. */
@MainThread
public fun Toki.openAppBubbleSettings(): Boolean {
	return Build.VERSION.SDK_INT >= 29 && openAppNotificationSettings(
		action = Settings.ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS,
	)
}

/** Opens notification settings for all apps on API 33+. Returns whether Android accepted the launch. */
@MainThread
public fun Toki.openAllAppsNotificationSettings(): Boolean =
	Build.VERSION.SDK_INT >= 33 && openGlobalNotificationSettings(action = Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS)

/** Opens this app's promoted notification settings on API 36+. Returns whether Android accepted the launch. */
@MainThread
public fun Toki.openAppNotificationPromotionSettings(): Boolean {
	return Build.VERSION.SDK_INT >= 36 && openAppNotificationSettings(
		action = Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS,
	)
}

@RequiresApi(26)
private fun openAppNotificationSettings(action: String, channelId: String? = null): Boolean {
	return launchNotificationSettings { packageName ->
		val intent = Intent(action).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
		if (channelId != null) {
			intent.putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
		}
		intent
	}
}

@RequiresApi(26)
private fun openGlobalNotificationSettings(action: String): Boolean =
	launchNotificationSettings { Intent(action) }

@RequiresApi(26)
private fun launchNotificationSettings(createIntent: (packageName: String) -> Intent): Boolean {
	if (Looper.myLooper() != Looper.getMainLooper()) {
		return false
	}
	val activity = ActivityProvider.getActivityOrNull() ?: return false
	if (activity.lifecycle.currentState != Lifecycle.State.RESUMED || activity.isFinishing || activity.isDestroyed) {
		return false
	}

	val intent = createIntent(activity.packageName)
	return try {
		activity.startActivity(intent)
		true
	}
	catch (_: ActivityNotFoundException) {
		false
	}
	catch (_: SecurityException) {
		false
	}
}
