package com.elianfabian.toki

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews
import androidx.annotation.ColorInt
import androidx.annotation.DimenRes

public enum class TokiVisibility { Public, Private, Secret }

public enum class TokiGroupAlertBehavior { All, Summary, Children }

/** How this notification participates in a group in the notification shade. */
public data class TokiNotificationGroup(
	/** Notifications with the same key appear together. */
	public val key: String,
	/** Marks this notification as the group's summary. */
	public val isSummary: Boolean = false,
	/** Controls whether this notification alerts as a summary or group member. */
	public val alertBehavior: TokiGroupAlertBehavior = TokiGroupAlertBehavior.All,
)

public enum class TokiBadgeIconType { None, Small, Large }

/** Custom content for each notification surface. Android controls the surrounding template. */
public data class TokiCustomViews(
	public val collapsed: RemoteViews? = null,
	public val expanded: RemoteViews? = null,
	public val headsUp: RemoteViews? = null,
	/** Supplies a collapsed layout through the legacy AndroidX content-view path. */
	public val legacyCollapsed: RemoteViews? = null,
) {
	init {
		require(collapsed != null || expanded != null || headsUp != null || legacyCollapsed != null) {
			"At least one custom notification view is required"
		}
	}
}

/** Requests a full-screen activity for an urgent notification, such as a ringing alarm or incoming call. */
public data class TokiFullScreenIntent(
	/** An activity, activity stack, or activity PendingIntent. */
	public val target: TokiTarget,
	public val highPriority: Boolean = true,
)

/** Alert settings used on API 21–25. From API 26, Android uses the notification channel. */
public data class TokiLegacyAlerts(
	public val sound: Uri? = null,
	/** A legacy AudioManager stream type, when a sound is supplied. */
	public val audioStreamType: Int? = null,
	/** Alternating silence and vibration intervals in milliseconds, starting with silence. */
	public val vibrationTimingsMillis: List<Long>? = null,
	public val lights: TokiNotificationLights? = null,
	public val defaults: Set<TokiAlertDefault> = emptySet(),
) {
	init {
		require(audioStreamType == null || sound != null) { "An audio stream type requires a notification sound" }
		require(vibrationTimingsMillis == null || (vibrationTimingsMillis.isNotEmpty() && vibrationTimingsMillis.all { it >= 0 })) {
			"Notification vibration timings must be nonempty and nonnegative"
		}
	}
}

public data class TokiNotificationLights(
	@param:ColorInt @get:ColorInt public val color: Int,
	public val onMillis: Int,
	public val offMillis: Int,
) {
	init {
		require(onMillis >= 0 && offMillis >= 0) { "Notification light timings must be nonnegative" }
	}
}

public enum class TokiAlertDefault { Sound, Vibration, Lights }

/** The event time, chronometer start, or countdown deadline for a notification. */
public data class TokiNotificationTime(
	public val epochMillis: Long,
	public val display: TokiTimeDisplay = TokiTimeDisplay.Timestamp,
)

public enum class TokiTimeDisplay {
	Hidden,
	Timestamp,
	CountUp,

	/** Shows the deadline as a timestamp on API 21–23. */
	CountDown,
}

/** An activity bubble or a bubble resolved from a published conversation shortcut. */
public sealed interface TokiBubbleOptions {
	public val shortcutId: String
	public val onDismiss: TokiTarget?
	public val suppressible: Boolean
}

/** Metadata for opening a conversation in a floating window on API 29+. */
public data class TokiBubble(
	override val shortcutId: String,
	public val activityIntent: Intent,
	public val icon: TokiIcon,
	public val desiredHeightDp: Int = 0,
	public val autoExpand: Boolean = false,
	public val suppressNotification: Boolean = false,
	/** Height as a dimension resource. Choose this or [desiredHeightDp]. */
	@param:DimenRes @get:DimenRes public val desiredHeightResId: Int? = null,
	/** Target invoked when the user dismisses the bubble. */
	override val onDismiss: TokiTarget? = null,
	/** On API 31+, allows Android to hide the bubble when the matching locus is visible in the app. */
	override val suppressible: Boolean = false,
) : TokiBubbleOptions {
	init {
		require(shortcutId.isNotBlank()) { "Bubble shortcut ID must not be blank" }
		require(activityIntent.component != null) { "Bubble requires an explicit activity intent" }
		validateBubbleHeight(desiredHeightDp, desiredHeightResId)
	}
}

/** Uses the activity and icon of a published conversation shortcut on API 30+. */
public data class TokiShortcutBubble(
	override val shortcutId: String,
	public val desiredHeightDp: Int = 0,
	public val autoExpand: Boolean = false,
	public val suppressNotification: Boolean = false,
	@param:DimenRes @get:DimenRes public val desiredHeightResId: Int? = null,
	override val onDismiss: TokiTarget? = null,
	/** On API 31+, allows Android to hide the bubble when the matching locus is visible in the app. */
	override val suppressible: Boolean = false,
) : TokiBubbleOptions {
	init {
		require(shortcutId.isNotBlank()) { "Bubble shortcut ID must not be blank" }
		validateBubbleHeight(desiredHeightDp, desiredHeightResId)
	}
}

private fun validateBubbleHeight(desiredHeightDp: Int, desiredHeightResId: Int?) {
	require(desiredHeightDp >= 0) { "Bubble height must be nonnegative" }
	require(desiredHeightResId == null || (desiredHeightDp == 0 && desiredHeightResId != 0)) {
		"Choose a dimension resource or a height in dp for the bubble"
	}
}

public data class TokiMessage(
	/** Text to display when Android cannot render the attachment. */
	public val text: CharSequence,
	public val timestamp: Long,
	/** Null identifies a message sent by the local participant. */
	public val sender: TokiPerson?,
	public val attachment: TokiMessageAttachment? = null,
	public val extras: Bundle? = null,
)

/** Binary content and its MIME type. System UI needs permission to read the URI. */
public data class TokiMessageAttachment(public val mimeType: String, public val uri: Uri)

/** The local participant and messages shown in the conversation notification. */
public data class TokiMessagingStyle(
	public val user: TokiPerson,
	public val messages: List<TokiMessage>,
	public val conversationTitle: CharSequence? = null,
	public val isGroupConversation: Boolean = false,
	public val historicMessages: List<TokiMessage> = emptyList(),
) : TokiNotificationStyle {
	init {
		require(!user.name.isNullOrEmpty()) { "The local participant must have a name" }
	}
}
