package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.annotation.ColorInt
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.os.BundleCompat

/** Call controls Android shows automatically for each call state. */
public sealed interface TokiCallActions {
	public data class Incoming(public val decline: TokiTarget, public val answer: TokiTarget) : TokiCallActions
	public data class Ongoing(public val hangUp: TokiTarget) : TokiCallActions
	public data class Screening(public val hangUp: TokiTarget, public val answer: TokiTarget) : TokiCallActions
}

/** Uses Android's call presentation from API 31 and the AndroidX fallback on earlier versions. */
public data class TokiCallStyle(
	public val caller: TokiPerson,
	public val call: TokiCallActions,
	public val isVideo: Boolean = false,
	@param:ColorInt @get:ColorInt public val answerButtonColor: Int? = null,
	@param:ColorInt @get:ColorInt public val declineButtonColor: Int? = null,
	public val verificationIcon: TokiIcon? = null,
	public val verificationText: CharSequence? = null,
) : TokiNotificationStyle {
	init {
		require(!caller.name.isNullOrBlank()) { "A call notification requires a named caller" }
	}

	internal fun validateTargets() {
		when (val controls = call) {
			is TokiCallActions.Incoming -> {
				validateTarget(controls.decline)
				validateTarget(controls.answer)
			}
			is TokiCallActions.Ongoing -> validateTarget(controls.hangUp)
			is TokiCallActions.Screening -> {
				validateTarget(controls.hangUp)
				validateTarget(controls.answer)
			}
		}
	}
}

/** Converts the call template for an AndroidX notification builder. */
public fun TokiCallStyle.toAndroidCallStyleCompat(context: Context): NotificationCompat.CallStyle {
	validateTargets()
	val person = caller.toAndroidPersonCompat(context)
	val style = when (val controls = call) {
		is TokiCallActions.Incoming -> NotificationCompat.CallStyle.forIncomingCall(person, context.token(controls.decline), context.token(controls.answer))
		is TokiCallActions.Ongoing -> NotificationCompat.CallStyle.forOngoingCall(person, context.token(controls.hangUp))
		is TokiCallActions.Screening -> NotificationCompat.CallStyle.forScreeningCall(person, context.token(controls.hangUp), context.token(controls.answer))
	}
	style.setIsVideo(isVideo)
	if (answerButtonColor != null) {
		style.setAnswerButtonColorHint(answerButtonColor)
	}
	if (declineButtonColor != null) {
		style.setDeclineButtonColorHint(declineButtonColor)
	}
	if (verificationText != null) {
		style.setVerificationText(verificationText)
	}
	if (verificationIcon != null) {
		if (Build.VERSION.SDK_INT >= 23) {
			style.setVerificationIcon(verificationIcon.toAndroidIcon(context))
		}
		else {
			val bitmap = verificationIcon.loadBitmap(context)
			if (bitmap != null) {
				style.setVerificationIcon(bitmap)
			}
		}
	}
	return style
}

/** Converts the call template and attaches it to an existing AndroidX builder. */
public fun TokiCallStyle.toAndroidCallStyleCompat(
	context: Context,
	builder: NotificationCompat.Builder,
): NotificationCompat.CallStyle = toAndroidCallStyleCompat(context).also { builder.setStyle(it) }

/** Converts the call template to Android's framework style. */
@RequiresApi(31)
public fun TokiCallStyle.toAndroidCallStyle(context: Context): Notification.CallStyle {
	validateTargets()
	val person = caller.toAndroidPerson(context)
	val style = when (val controls = call) {
		is TokiCallActions.Incoming -> Notification.CallStyle.forIncomingCall(person, context.token(controls.decline), context.token(controls.answer))
		is TokiCallActions.Ongoing -> Notification.CallStyle.forOngoingCall(person, context.token(controls.hangUp))
		is TokiCallActions.Screening -> Notification.CallStyle.forScreeningCall(person, context.token(controls.hangUp), context.token(controls.answer))
	}
	style.setIsVideo(isVideo)
	if (answerButtonColor != null) {
		style.setAnswerButtonColorHint(answerButtonColor)
	}
	if (declineButtonColor != null) {
		style.setDeclineButtonColorHint(declineButtonColor)
	}
	if (verificationText != null) {
		style.setVerificationText(verificationText)
	}
	if (verificationIcon != null) {
		style.setVerificationIcon(verificationIcon.toAndroidIcon(context))
	}
	return style
}

/** Reconstructs a call style when its caller and required controls are present in the notification. */
public fun Notification.getTokiCallStyle(context: Context): TokiCallStyle? {
	val metadata = extras ?: return null
	val caller = metadata.readTokiCaller(context) ?: return null
	if (caller.name.isNullOrBlank()) {
		return null
	}
	val controls = when (metadata.getInt(NotificationCompat.EXTRA_CALL_TYPE)) {
		NotificationCompat.CallStyle.CALL_TYPE_INCOMING -> TokiCallActions.Incoming(
			decline = metadata.readCallTarget(NotificationCompat.EXTRA_DECLINE_INTENT) ?: return null,
			answer = metadata.readCallTarget(NotificationCompat.EXTRA_ANSWER_INTENT) ?: return null,
		)
		NotificationCompat.CallStyle.CALL_TYPE_ONGOING -> TokiCallActions.Ongoing(
			hangUp = metadata.readCallTarget(NotificationCompat.EXTRA_HANG_UP_INTENT) ?: return null,
		)
		NotificationCompat.CallStyle.CALL_TYPE_SCREENING -> TokiCallActions.Screening(
			hangUp = metadata.readCallTarget(NotificationCompat.EXTRA_HANG_UP_INTENT) ?: return null,
			answer = metadata.readCallTarget(NotificationCompat.EXTRA_ANSWER_INTENT) ?: return null,
		)
		else -> return null
	}
	return TokiCallStyle(
		caller = caller,
		call = controls,
		isVideo = metadata.getBoolean(NotificationCompat.EXTRA_CALL_IS_VIDEO),
		answerButtonColor = metadata.readCallColor(NotificationCompat.EXTRA_ANSWER_COLOR),
		declineButtonColor = metadata.readCallColor(NotificationCompat.EXTRA_DECLINE_COLOR),
		verificationText = metadata.getCharSequence(NotificationCompat.EXTRA_VERIFICATION_TEXT),
		verificationIcon = metadata.readTokiVerificationIcon(context),
	)
}

private fun Bundle.readCallTarget(key: String): TokiTarget? =
	BundleCompat.getParcelable(this, key, PendingIntent::class.java)?.let { TokiTarget.pendingIntent(it) }

private fun Bundle.readCallColor(key: String): Int? {
	return if (containsKey(key)) {
		getInt(key)
	}
	else {
		null
	}
}

private fun Bundle.readTokiCaller(context: Context): TokiPerson? {
	if (Build.VERSION.SDK_INT >= 28) {
		BundleCompat.getParcelable(this, NotificationCompat.EXTRA_CALL_PERSON, android.app.Person::class.java)
			?.let { return it.toTokiPerson(context) }
	}
	return getBundle(NotificationCompat.EXTRA_CALL_PERSON_COMPAT)?.let { TokiPerson.fromBundle(it) }
}

private fun Bundle.readTokiVerificationIcon(context: Context): TokiIcon? {
	if (Build.VERSION.SDK_INT >= 23) {
		BundleCompat.getParcelable(this, NotificationCompat.EXTRA_VERIFICATION_ICON, Icon::class.java)
			?.let { return it.toTokiIcon(context) }
	}
	return getBundle(NotificationCompat.EXTRA_VERIFICATION_ICON_COMPAT)?.let { IconCompat.createFromBundle(it) }
		?.let { TokiIcon.fromAndroidIcon(icon = it) }
}
