package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

/** An action recovered from a notification. Disabled native actions may lack a target. */
public class TokiActionSnapshot internal constructor(
	private val action: NotificationCompat.Action,
	public val inputs: List<TokiTextInput>,
	/** Null when the framework hint is unavailable or unrecognized. */
	public val emphasisHint: TokiActionEmphasis?,
	/** Null when the framework hint is unavailable or unrecognized. */
	public val styleHint: TokiActionStyle?,
) {
	public val label: CharSequence? = action.title
	public val pendingIntent: PendingIntent? = action.actionIntent
	public val icon: TokiIcon? = action.iconCompat?.let { TokiIcon.fromAndroidXIcon(icon = it) }
	public val semanticAction: TokiSemanticAction? = TokiSemanticAction.entries.firstOrNull { it.value == action.semanticAction }
	public val allowGeneratedReplies: Boolean = action.allowGeneratedReplies
	public val isContextual: Boolean = action.isContextual
	public val authenticationRequired: Boolean = action.isAuthenticationRequired
	public val showsUserInterface: Boolean = action.showsUserInterface
	public val wearable: TokiWearableActionOptions? = action.readWearableOptions()
	public val extras: Bundle get() = Bundle(action.extras)
}

/** Reads visible actions, including native data-only inputs from API 26. */
public fun Notification.getTokiActions(): List<TokiActionSnapshot> {
	return (0 until NotificationCompat.getActionCount(this)).mapNotNull { index ->
		val action = NotificationCompat.getAction(this, index) ?: return@mapNotNull null
		action.toSnapshot(actions?.getOrNull(index))
	}
}

/** Reads actions stored for surfaces such as Android Auto. */
public fun Notification.getTokiInvisibleActions(): List<TokiActionSnapshot> =
	NotificationCompat.getInvisibleActions(this).map { it.toSnapshot() }

/** Reads an AndroidX action, including its text and data-only inputs. */
public fun NotificationCompat.Action.toTokiActionSnapshot(): TokiActionSnapshot = toSnapshot()

/** Copies an AndroidX action into an editable builder, including data-only inputs. */
public fun NotificationCompat.Action.toAndroidActionCompatBuilder(): NotificationCompat.Action.Builder {
	return NotificationCompat.Action.Builder(this).also { builder ->
		dataOnlyRemoteInputs.orEmpty().forEach(builder::addRemoteInput)
	}
}

/** Copies a framework action into an editable builder, including data-only inputs on API 26+. */
public fun Notification.Action.toAndroidActionBuilder(): Notification.Action.Builder {
	return Notification.Action.Builder(this).also { builder ->
		if (Build.VERSION.SDK_INT >= 26) {
			val inputs = readDataOnlyRemoteInputs()
			if (inputs != null) {
				builder.extras.putParcelableArray(DATA_ONLY_INPUTS, inputs)
			}
		}
		if (Build.VERSION.SDK_INT >= 29) {
			builder.setContextual(isContextual)
		}
	}
}

/** Reads a framework action and keeps its native input metadata. */
public fun Notification.Action.toTokiActionSnapshot(): TokiActionSnapshot {
	// On API 21+, AndroidX's action accessor converts the specified framework action.
	val container = Notification().apply { actions = arrayOf(this@toTokiActionSnapshot) }
	return checkNotNull(NotificationCompat.getAction(container, 0)).toSnapshot(native = this)
}

/** An input selected for direct reply and the action that receives its result. */
public data class TokiReplyAction(public val input: TokiTextInput, public val action: TokiActionSnapshot)

/** Uses Android's direct-reply selection on API 30+. Earlier versions search the visible actions. */
public fun Notification.findTokiReplyAction(requiresFreeForm: Boolean = true): TokiReplyAction? {
	if (Build.VERSION.SDK_INT >= 30) {
		return findNativeTokiReplyAction(requiresFreeForm)
	}
	for (action in getTokiActions()) {
		val input = action.inputs.lastOrNull { !it.isDataOnly && (!requiresFreeForm || it.allowFreeFormInput) } ?: continue
		return TokiReplyAction(input = input, action = action)
	}
	return null
}

@RequiresApi(30)
private fun Notification.findNativeTokiReplyAction(requiresFreeForm: Boolean): TokiReplyAction? {
	return findRemoteInputActionPair(requiresFreeForm)?.let {
		TokiReplyAction(input = it.first.toTokiTextInput(), action = it.second.toTokiActionSnapshot())
	}
}

/** Reads the notification's contextual actions on API 30+. Earlier versions use the action metadata. */
public fun Notification.getTokiContextualActions(): List<TokiActionSnapshot> {
	return if (Build.VERSION.SDK_INT >= 30) {
		contextualActions.map { it.toTokiActionSnapshot() }
	}
	else {
		getTokiActions().filter { it.isContextual }
	}
}

internal fun NotificationCompat.Action.toSnapshot(native: Notification.Action? = null): TokiActionSnapshot {
	val nativeText = if (Build.VERSION.SDK_INT >= 26) {
		native?.remoteInputs.orEmpty().associate { it.resultKey to it.toTokiTextInput() }
	}
	else {
		emptyMap()
	}
	val nativeData = if (Build.VERSION.SDK_INT >= 26) {
		native?.readDataOnlyRemoteInputs().orEmpty().map { it.toTokiTextInput() }
	}
	else {
		emptyList()
	}
	val text = remoteInputs.orEmpty().map { it.toTokiTextInput() }
	val data = dataOnlyRemoteInputs.orEmpty().map { it.toTokiTextInput() }
	val inputs = (text.map { nativeText[it.resultKey] ?: it } + nativeData + data).distinctBy { it.resultKey }
	val emphasis = if (Build.VERSION.SDK_INT >= 37 && native != null) {
		TokiActionEmphasis.entries.firstOrNull { it.value == native.emphasisHint }
	}
	else {
		null
	}
	val style = if (Build.VERSION.SDK_INT >= 37 && native != null) {
		TokiActionStyle.entries.firstOrNull { it.value == native.styleHint }
	}
	else {
		null
	}
	return TokiActionSnapshot(action = this, inputs = inputs, emphasisHint = emphasis, styleHint = style)
}

private const val DATA_ONLY_INPUTS = "android.extra.DATA_ONLY_INPUTS"

@RequiresApi(26)
@Suppress("DEPRECATION")
private fun Notification.Action.readDataOnlyRemoteInputs(): Array<RemoteInput>? {
	return try {
		dataOnlyRemoteInputs
	}
	catch (_: ClassCastException) {
		// Older Android versions cast the whole array even when the parcel restores Parcelable[].
		extras.getParcelableArray(DATA_ONLY_INPUTS)?.filterIsInstance<RemoteInput>()?.toTypedArray()
	}
}
