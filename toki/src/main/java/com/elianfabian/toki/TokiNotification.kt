package com.elianfabian.toki

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import kotlin.time.Duration

public enum class TokiImportance { Min, Low, Default, High }

/** Per-notification priority on API 21–25. */
public enum class TokiPriority { Min, Low, Default, High, Max }

public data class TokiChannel(
    public val id: String,
    public val name: CharSequence,
    public val importance: TokiImportance = TokiImportance.Default,
    public val description: String? = null,
    /** Register this group before creating the channel. */
    public val groupId: String? = null,
    /** Initial channel bubble setting on Android 10. */
    public val allowBubblesOnAndroid10: Boolean? = null,
)

/**
 * Android matches targets by operation, intent identity and optional request code. Extras are payload.
 */
public sealed class TokiTarget {
    internal sealed class Managed(internal val requestCode: Int) : TokiTarget()
    internal class Activity(requestCode: Int, internal val intents: List<Intent>, internal val options: Bundle?) :
        Managed(requestCode = requestCode)
    internal class Broadcast(requestCode: Int, internal val intent: Intent) : Managed(requestCode = requestCode)
    internal class Service(requestCode: Int, internal val intent: Intent, internal val foreground: Boolean) :
        Managed(requestCode = requestCode)
    internal class Native(internal val token: PendingIntent) : TokiTarget()

    public companion object {
        public fun activity(intent: Intent, requestCode: Int = 0, options: Bundle? = null): TokiTarget =
            Activity(requestCode = requestCode, intents = listOf(Intent(intent)), options = options?.let(::Bundle))

        public fun activities(intents: List<Intent>, requestCode: Int = 0, options: Bundle? = null): TokiTarget {
            require(intents.isNotEmpty()) { "Activity stack must contain at least one intent" }
            return Activity(requestCode = requestCode, intents = intents.map { Intent(it) }, options = options?.let(::Bundle))
        }

        public fun broadcast(intent: Intent, requestCode: Int = 0): TokiTarget = Broadcast(requestCode = requestCode, intent = Intent(intent))

        public fun service(intent: Intent, requestCode: Int = 0): TokiTarget = Service(requestCode = requestCode, intent = Intent(intent), foreground = false)

        public fun foregroundService(intent: Intent, requestCode: Int = 0): TokiTarget = Service(requestCode = requestCode, intent = Intent(intent), foreground = true)

        public fun pendingIntent(token: PendingIntent): TokiTarget = Native(token = token)
    }
}

public data class TokiAction(
    public val id: String,
    public val label: CharSequence,
    public val target: TokiTarget,
    public val input: TokiTextInput? = null,
    public val icon: TokiIcon? = null,
    public val semanticAction: TokiSemanticAction = TokiSemanticAction.None,
    public val allowGeneratedReplies: Boolean = true,
    public val isContextual: Boolean = false,
    /** Android requires an unlocked device to send the action on API 31+. */
    public val authenticationRequired: Boolean = false,
    public val showsUserInterface: Boolean = true,
    public val extras: Bundle? = null,
    /** Additional inputs after [input], each with a distinct result key. */
    public val inputs: List<TokiTextInput> = emptyList(),
)

public enum class TokiSemanticAction(internal val value: Int) {
    None(value = NotificationCompat.Action.SEMANTIC_ACTION_NONE),
    Reply(value = NotificationCompat.Action.SEMANTIC_ACTION_REPLY),
    MarkAsRead(value = NotificationCompat.Action.SEMANTIC_ACTION_MARK_AS_READ),
    MarkAsUnread(value = NotificationCompat.Action.SEMANTIC_ACTION_MARK_AS_UNREAD),
    Delete(value = NotificationCompat.Action.SEMANTIC_ACTION_DELETE),
    Archive(value = NotificationCompat.Action.SEMANTIC_ACTION_ARCHIVE),
    Mute(value = NotificationCompat.Action.SEMANTIC_ACTION_MUTE),
    Unmute(value = NotificationCompat.Action.SEMANTIC_ACTION_UNMUTE),
    ThumbsUp(value = NotificationCompat.Action.SEMANTIC_ACTION_THUMBS_UP),
    ThumbsDown(value = NotificationCompat.Action.SEMANTIC_ACTION_THUMBS_DOWN),
    Call(value = NotificationCompat.Action.SEMANTIC_ACTION_CALL),
}

/** A notification to build and publish. */
public data class TokiNotification(
    public val channelId: String,

    @get:DrawableRes
    @param:DrawableRes
    public val smallIcon: Int,

    public val title: CharSequence,
    public val text: CharSequence? = null,
    public val open: TokiTarget? = null,
    public val onDismiss: TokiTarget? = null,
    public val actions: List<TokiAction> = emptyList(),
    public val style: TokiNotificationStyle? = null,
    /** Groups entries in the notification shade, independently of channel groups. */
    public val groupKey: String? = null,
    public val onlyAlertOnce: Boolean = false,
    public val progress: TokiProgress? = null,
    public val autoCancel: Boolean = false,
    public val silent: Boolean = false,
    public val visibility: TokiVisibility = TokiVisibility.Private,
    public val publicVersion: TokiNotification? = null,
    public val groupSummary: Boolean = false,
    public val groupAlertBehavior: TokiGroupAlertBehavior = TokiGroupAlertBehavior.All,
    public val bubble: TokiBubble? = null,
    public val priority: TokiPriority = TokiPriority.Default,
    /** Time before Android removes the notification on API 26+. Null leaves expiry unset. */
    public val expiresAfter: Duration? = null,
    public val ongoing: Boolean = false,
    public val category: String? = null,

    @get:ColorInt
    @param:ColorInt
    public val color: Int? = null,

    public val subtext: CharSequence? = null,
    public val largeIcon: TokiIcon? = null,
    public val time: TokiNotificationTime? = null,
    public val number: Int? = null,
    /** Requests background colorization on API 26+ where the system allows it. */
    public val colorized: Boolean? = null,
    /** Selects a level when [smallIcon] is a level-list drawable. */
    public val smallIconLevel: Int? = null,
    /** Replaces the resource icon on API 23+. Earlier devices use [smallIcon] and [smallIconLevel]. */
    public val smallIconOverride: TokiIcon? = null,
    /** Auxiliary text for legacy templates. Modern templates generally use [subtext]. */
    public val contentInfo: CharSequence? = null,
    /** Actions for surfaces such as Android Auto. Their icons must be resource icons. */
    public val invisibleActions: List<TokiAction> = emptyList(),
    public val allowSystemGeneratedContextualActions: Boolean? = null,
    /** Recent replies shown while the app updates the conversation on API 24+. */
    public val remoteInputHistory: List<CharSequence> = emptyList(),
    /** Controls the order among notifications from the same app. */
    public val sortKey: String? = null,
    /** Hints to Android that this notification should stay on the current device. */
    public val localOnly: Boolean = false,
    /** Selects which icon a launcher can show for this notification on API 26+. */
    public val badgeIconType: TokiBadgeIconType? = null,
    /** Label for the app's notification preferences link on API 26+. */
    public val settingsText: CharSequence? = null,
    /** App metadata carried with the notification. Use app-specific keys. */
    public val extras: Bundle? = null,
) {
    init {
        require(expiresAfter == null || (expiresAfter.isFinite() && expiresAfter.inWholeMilliseconds > 0)) {
            "Notification expiry must be finite and at least one millisecond"
        }
    }
}

internal fun validateChannel(channel: TokiChannel) {
    require(channel.id.isNotBlank()) { "Channel ID must not be blank" }
    require(channel.groupId == null || channel.groupId.isNotBlank()) { "Channel group ID must not be blank" }
    require(channel.name.isNotBlank()) { "Channel name must not be blank" }
}
