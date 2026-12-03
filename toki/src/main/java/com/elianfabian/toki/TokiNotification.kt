package com.elianfabian.toki

import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import androidx.core.content.pm.ShortcutInfoCompat
import kotlin.reflect.KClass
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
	/** Null leaves Android's default sound. Specify a sound with a null URI for silence. */
	public val sound: TokiChannelSound? = null,
	public val vibration: TokiChannelVibration? = null,
	public val lightsEnabled: Boolean? = null,

	@get:ColorInt
	public val lightColor: Int? = null,

	public val showBadge: Boolean? = null,
	/** Requires Do Not Disturb policy access when registering. */
	public val bypassDnd: Boolean? = null,
	/** Initial visibility hint. Android controls whether registered channels can use it. */
	public val lockscreenVisibility: TokiVisibility? = null,
	/** On API 33+, allows users to block a channel when the app is otherwise fixed as enabled. */
	public val blockable: Boolean? = null,
	/** Links this channel to its parent and a conversation shortcut on API 30+. */
	public val conversation: TokiChannelConversation? = null,
)

/**
 * Android matches targets by operation, intent identity and optional request code. Extras are payload.
 */
public sealed class TokiTarget {
	internal sealed class Managed(
		internal val requestCode: Int,
		internal val tokenOptions: TokiPendingIntentOptions,
	) : TokiTarget()

	internal class Activity(
		requestCode: Int,
		tokenOptions: TokiPendingIntentOptions,
		internal val intents: List<Intent>,
		internal val options: Bundle?,
	) : Managed(requestCode = requestCode, tokenOptions = tokenOptions)

	internal class Broadcast(requestCode: Int, tokenOptions: TokiPendingIntentOptions, internal val intent: Intent) :
		Managed(requestCode = requestCode, tokenOptions = tokenOptions)

	internal class Handler(
		internal val kind: ActionHandlerKind,
		internal val handlerName: String,
		internal val action: Parcelable,
		internal val identity: List<String>? = null,
	) : Managed(requestCode = 0, tokenOptions = TokiPendingIntentOptions()) {
		internal val actionType: String get() = action.javaClass.name
	}

	internal class Service(
		requestCode: Int,
		tokenOptions: TokiPendingIntentOptions,
		internal val intent: Intent,
		internal val foreground: Boolean,
	) : Managed(requestCode = requestCode, tokenOptions = tokenOptions)

	internal class Native(internal val token: PendingIntent) : TokiTarget()

	public companion object {
		public fun activity(
			intent: Intent,
			requestCode: Int = 0,
			options: Bundle? = null,
			tokenOptions: TokiPendingIntentOptions = TokiPendingIntentOptions(),
		): TokiTarget {
			return Activity(
				requestCode = requestCode,
				tokenOptions = tokenOptions,
				intents = listOf(Intent(intent)),
				options = options?.let { Bundle(it) },
			)
		}

		public fun activities(
			intents: List<Intent>,
			requestCode: Int = 0,
			options: Bundle? = null,
			tokenOptions: TokiPendingIntentOptions = TokiPendingIntentOptions(),
		): TokiTarget {
			require(intents.isNotEmpty()) { "Activity stack must contain at least one intent" }
			return Activity(
				requestCode = requestCode,
				tokenOptions = tokenOptions,
				intents = intents.map { Intent(it) },
				options = options?.let { Bundle(it) },
			)
		}

		public fun broadcast(
			intent: Intent,
			requestCode: Int = 0,
			tokenOptions: TokiPendingIntentOptions = TokiPendingIntentOptions(),
		): TokiTarget = Broadcast(requestCode = requestCode, tokenOptions = tokenOptions, intent = Intent(intent))

		/** Creates a command target. Posting supplies the notification identity. */
		public fun <A : Parcelable> typedAction(
			handler: KClass<out TokiCommandHandler<A>>,
			action: A,
		): TokiTarget {
			return Handler(kind = ActionHandlerKind.Command, handlerName = actionHandlerName(handler.java), action = action)
		}

		/** Creates a typed destination for [TokiAction.textInput]. */
		@JvmName("typedTextAction")
		public fun <A : Parcelable> typedAction(
			handler: KClass<out TokiTextReplyHandler<A>>,
			action: A,
		): TokiTarget {
			return Handler(kind = ActionHandlerKind.TextReply, handlerName = actionHandlerName(handler.java), action = action)
		}

		public fun service(
			intent: Intent,
			requestCode: Int = 0,
			tokenOptions: TokiPendingIntentOptions = TokiPendingIntentOptions(),
		): TokiTarget = Service(requestCode = requestCode, tokenOptions = tokenOptions, intent = Intent(intent), foreground = false)

		public fun foregroundService(
			intent: Intent,
			requestCode: Int = 0,
			tokenOptions: TokiPendingIntentOptions = TokiPendingIntentOptions(),
		): TokiTarget = Service(requestCode = requestCode, tokenOptions = tokenOptions, intent = Intent(intent), foreground = true)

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
	public val wearable: TokiWearableActionOptions? = null,
	/** Relative importance hint for promoted notifications on API 37+. */
	public val emphasisHint: TokiActionEmphasis? = null,
	/** Preferred visual treatment for promoted notifications on API 37+. */
	public val styleHint: TokiActionStyle? = null,
) {
	public companion object {
		/** Creates a button from a [TokiTarget.typedAction] bound to a [TokiCommandHandler]. */
		public fun action(
			label: CharSequence,
			target: TokiTarget,
		): TokiAction {
			require(target is TokiTarget.Handler && target.kind == ActionHandlerKind.Command) {
				"An action button requires a typed command target"
			}
			return TokiAction(
				id = target.actionType,
				label = label,
				target = target,
				showsUserInterface = false,
			)
		}

		/** Creates a text input button from a [TokiTarget.typedAction] bound to a [TokiTextReplyHandler]. */
		public fun textInput(
			label: CharSequence,
			target: TokiTarget,
			placeholder: CharSequence = label,
			choices: List<CharSequence> = emptyList(),
			editChoicesBeforeSending: TokiEditChoices = TokiEditChoices.Automatic,
		): TokiAction {
			require(target is TokiTarget.Handler && target.kind == ActionHandlerKind.TextReply) {
				"A text input button requires a typed text input target"
			}
			return TokiAction(
				id = target.actionType,
				label = label,
				target = target,
				input = TokiTextInput(
					resultKey = ACTION_REPLY_RESULT_KEY,
					prompt = placeholder,
					choices = choices,
					editChoicesBeforeSending = editChoicesBeforeSending,
				),
				semanticAction = TokiSemanticAction.Reply,
				showsUserInterface = false,
			)
		}
	}
}

// The constants are inlined; Android reads and applies the hints only on API 37+.
@SuppressLint("InlinedApi")
public enum class TokiActionEmphasis(internal val value: Int) {
	Auto(value = Notification.Action.EMPHASIS_AUTO),
	Primary(value = Notification.Action.EMPHASIS_PRIMARY),
	Secondary(value = Notification.Action.EMPHASIS_SECONDARY),
}

@SuppressLint("InlinedApi")
public enum class TokiActionStyle(internal val value: Int) {
	Auto(value = Notification.Action.STYLE_AUTO),
	IconAndText(value = Notification.Action.STYLE_ICON_AND_TEXT),
	IconOnly(value = Notification.Action.STYLE_ICON_ONLY),
	TextOnly(value = Notification.Action.STYLE_TEXT_ONLY),
}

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

	// The constants are inlined and the framework receives them only on API 37+.
	@SuppressLint("InlinedApi")
	Play(value = Notification.Action.SEMANTIC_ACTION_PLAY),

	@SuppressLint("InlinedApi")
	Pause(value = Notification.Action.SEMANTIC_ACTION_PAUSE),

	@SuppressLint("InlinedApi")
	Stop(value = Notification.Action.SEMANTIC_ACTION_STOP),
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
	/** Uses an ordinary progress bar below API 36. Exclusive with [style] and [progress]. */
	public val progressStyle: TokiProgressStyle? = null,
	/** Optional request for promoted ongoing presentation. Android decides eligibility. */
	public val requestPromotedOngoing: Boolean? = null,
	/** Short status text for Android surfaces that support it. */
	public val shortCriticalText: String? = null,
	/** Associates the notification with an existing shortcut on API 26+. */
	public val shortcutId: String? = null,
	/** Correlates the notification with other app state on API 29+. */
	public val locusId: String? = null,
	/** People associated with the whole notification. Messaging style also has per-message senders. */
	public val people: List<TokiPerson> = emptyList(),
	public val customViews: TokiCustomViews? = null,
	/** Android decides whether to open the activity or show an ordinary notification. */
	public val fullScreenIntent: TokiFullScreenIntent? = null,
	public val legacyAlerts: TokiLegacyAlerts? = null,
	/** Accessibility or legacy ticker text. Android controls where it is shown. */
	public val tickerText: CharSequence? = null,
	/** TV presentation on API 26+. */
	public val tv: TokiTvOptions? = null,
	public val wearable: TokiWearableOptions? = null,
	/** Android Auto presentation on API 23+. */
	public val car: TokiCarOptions? = null,
	/** Shortcut-only bubble on API 30+. Exclusive with [bubble]. */
	public val shortcutBubble: TokiShortcutBubble? = null,
	/** Uses the shortcut's ID and, when [locusId] is absent, its locus ID. The app publishes the shortcut. */
	public val shortcut: ShortcutInfoCompat? = null,
	/** Marks the notification as containing summarized content on API 36.1+. */
	public val hasSummarizedContent: Boolean? = null,
	/** Projected-device presentation on API 37+. */
	public val projected: TokiProjectedOptions? = null,
	/** Metrics on API 37+. The standard title and text remain available on earlier versions. */
	public val metricStyle: TokiMetricStyle? = null,
	/** Controls visibility when an app uses this notification for a foreground service on API 31+. */
	public val foregroundServiceBehavior: TokiForegroundServiceBehavior = TokiForegroundServiceBehavior.Default,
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
	require(channel.conversation?.parentChannelId != channel.id) { "A conversation channel must have a different parent ID" }
}

/** Returns a copy with [additional] metadata. New values replace existing values with the same key. */
public fun TokiNotification.withAdditionalExtras(additional: Bundle): TokiNotification {
	return copy(extras = Bundle().apply {
		if (extras != null) {
			putAll(extras)
		}
		putAll(additional)
	})
}
