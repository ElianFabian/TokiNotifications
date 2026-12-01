package com.elianfabian.toki

import android.app.Notification
import androidx.core.app.NotificationCompat

/** Wear OS presentation. An empty [actions] list uses the notification's ordinary actions. */
public data class TokiWearableOptions(
	public val actions: List<TokiAction> = emptyList(),
	/** ID in [actions], or in the ordinary actions when [actions] is empty. */
	public val primaryActionId: String? = null,
	public val contentIntentAvailableOffline: Boolean = true,
	public val startScrollAtBottom: Boolean = false,
	/** Activity transition hint on API 24+. */
	public val contentIntentLaunchesActivity: Boolean = false,
	/** Links dismissal of matching notifications on API 24+. */
	public val dismissalId: String? = null,
	/** Identifies this notification to Wear OS bridging rules on API 26+. */
	public val bridgeTag: String? = null,
)

/** Hints for an action displayed on Wear OS. */
public data class TokiWearableActionOptions(
	public val availableOffline: Boolean = true,
	public val displayInline: Boolean = false,
	public val launchesActivity: Boolean = false,
)

public data class TokiWearableSnapshot(
	public val actions: List<TokiActionSnapshot>,
	public val primaryActionIndex: Int?,
	public val contentIntentAvailableOffline: Boolean,
	public val startScrollAtBottom: Boolean,
	public val contentIntentLaunchesActivity: Boolean,
	public val dismissalId: String?,
	public val bridgeTag: String?,
)

// The framework and AndroidX share this extension payload key. The extenders decode its contents.
private const val WEARABLE_EXTENSIONS = "android.wearable.EXTENSIONS"

/** Reads Wear OS metadata and any watch-specific actions. Returns null when no extension is present. */
public fun Notification.getTokiWearableOptions(): TokiWearableSnapshot? {
	if (extras?.getBundle(WEARABLE_EXTENSIONS) == null) {
		return null
	}
	val wearable = NotificationCompat.WearableExtender(this)
	val androidActions = Notification.WearableExtender(this).actions
	return TokiWearableSnapshot(
		actions = wearable.actions.mapIndexed { index, action -> action.toSnapshot(androidActions.getOrNull(index)) },
		primaryActionIndex = wearable.contentAction.takeIf { it >= 0 },
		contentIntentAvailableOffline = wearable.contentIntentAvailableOffline,
		startScrollAtBottom = wearable.startScrollBottom,
		contentIntentLaunchesActivity = wearable.hintContentIntentLaunchesActivity,
		dismissalId = wearable.dismissalId,
		bridgeTag = wearable.bridgeTag,
	)
}

internal fun NotificationCompat.Action.readWearableOptions(): TokiWearableActionOptions? {
	if (extras.getBundle(WEARABLE_EXTENSIONS) == null) {
		return null
	}
	val wearable = NotificationCompat.Action.WearableExtender(this)
	return TokiWearableActionOptions(
		availableOffline = wearable.isAvailableOffline,
		displayInline = wearable.hintDisplayActionInline,
		launchesActivity = wearable.hintLaunchesActivity,
	)
}
