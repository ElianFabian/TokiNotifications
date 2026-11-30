package com.elianfabian.toki

import android.content.Intent
import android.net.Uri
import android.os.Bundle

public enum class TokiVisibility { Public, Private, Secret }

public enum class TokiGroupAlertBehavior { All, Summary, Children }

public enum class TokiBadgeIconType { None, Small, Large }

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

/** Metadata for opening a conversation in a floating window on API 29+. */
public data class TokiBubble(
    public val shortcutId: String,
    public val activityIntent: Intent,
    public val icon: TokiIcon,
    public val desiredHeightDp: Int = 0,
    public val autoExpand: Boolean = false,
    public val suppressNotification: Boolean = false,
) {
    init {
        require(shortcutId.isNotBlank()) { "Bubble shortcut ID must not be blank" }
        require(activityIntent.component != null) { "Bubble requires an explicit activity intent" }
        require(desiredHeightDp >= 0) { "Bubble height must be nonnegative" }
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
