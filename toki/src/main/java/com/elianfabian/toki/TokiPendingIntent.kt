package com.elianfabian.toki

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Parcel
import android.os.UserHandle
import androidx.annotation.RequiresApi
import androidx.core.app.PendingIntentCompat

/** Controls how Android creates or reuses a token for a managed [TokiTarget]. */
public data class TokiPendingIntentOptions(
	public val existingToken: TokiExistingToken = TokiExistingToken.Update,
	/** Android cancels the token after its first successful send. */
	public val oneShot: Boolean = false,
)

/** Behavior when Android finds a matching token. */
public enum class TokiExistingToken(internal val flag: Int) {
	Keep(flag = 0),
	Update(flag = PendingIntent.FLAG_UPDATE_CURRENT),
	Replace(flag = PendingIntent.FLAG_CANCEL_CURRENT),
}

public enum class TokiPendingIntentKind { Activity, Broadcast, Service, ForegroundService }

public enum class TokiPendingIntentSendResult {
	/** Android accepted the send request. */
	Submitted,

	/** The token was canceled or had already been consumed. */
	Canceled,
}

/** Result reported when Android finishes sending a pending intent. */
public data class TokiPendingIntentDelivery(
	public val token: PendingIntent,
	public val intent: Intent?,
	public val resultCode: Int,
	public val resultData: String?,
	public val resultExtras: Bundle?,
)

/** Sends the original operation. Android reports completion only for a successfully submitted send. */
public fun PendingIntent.sendTokiPendingIntent(
	resultCode: Int = 0,
	handler: Handler? = null,
	onFinished: ((TokiPendingIntentDelivery) -> Unit)? = null,
): TokiPendingIntentSendResult {
	return pendingIntentSendResult {
		sendTokiPendingIntentOrThrow(resultCode, handler, onFinished)
	}
}

/** Sends the original operation and propagates Android's [PendingIntent.CanceledException]. */
@Throws(PendingIntent.CanceledException::class)
public fun PendingIntent.sendTokiPendingIntentOrThrow(
	resultCode: Int = 0,
	handler: Handler? = null,
	onFinished: ((TokiPendingIntentDelivery) -> Unit)? = null,
) {
	PendingIntentCompat.send(this, resultCode, onFinished?.toAndroidCallback(), handler)
}

/** Creates the Android cancellation exception for an adapter that reports a token as canceled. */
public fun createTokiPendingIntentCancellation(
	message: String? = null,
	cause: Exception? = null,
): PendingIntent.CanceledException {
	return when {
		message != null -> PendingIntent.CanceledException(message).apply {
			if (cause != null) {
				initCause(cause)
			}
		}
		cause != null -> PendingIntent.CanceledException(cause)
		else -> PendingIntent.CanceledException()
	}
}

/**
 * Sends with caller-supplied [fillIn] data. The token must allow the supplied fields.
 * Android applies [requiredPermission] to broadcast receivers. [options] apply on API 23+.
 */
public fun PendingIntent.sendTokiPendingIntent(
	context: Context,
	fillIn: Intent,
	resultCode: Int = 0,
	requiredPermission: String? = null,
	options: Bundle? = null,
	handler: Handler? = null,
	onFinished: ((TokiPendingIntentDelivery) -> Unit)? = null,
): TokiPendingIntentSendResult {
	return pendingIntentSendResult {
		PendingIntentCompat.send(this, context, resultCode, fillIn, onFinished?.toAndroidCallback(), handler, requiredPermission, options)
	}
}

/** Sends the original operation with additional options on API 34+. */
@RequiresApi(34)
public fun PendingIntent.sendTokiPendingIntent(options: Bundle): TokiPendingIntentSendResult =
	pendingIntentSendResult { send(options) }

private inline fun pendingIntentSendResult(send: () -> Unit): TokiPendingIntentSendResult {
	return try {
		send()
		TokiPendingIntentSendResult.Submitted
	}
	catch (_: PendingIntent.CanceledException) {
		TokiPendingIntentSendResult.Canceled
	}
}

private fun ((TokiPendingIntentDelivery) -> Unit).toAndroidCallback(): PendingIntent.OnFinished {
	return PendingIntent.OnFinished { token, intent, code, data, extras ->
		invoke(TokiPendingIntentDelivery(token = token, intent = intent, resultCode = code, resultData = data, resultExtras = extras))
	}
}

/** Information Android reports about a token. Kind and mutability are available on API 31+. */
public data class TokiPendingIntentSnapshot(
	public val creatorPackage: String?,
	public val creatorUid: Int,
	public val creatorUser: UserHandle?,
	public val intentSender: IntentSender,
	public val kind: TokiPendingIntentKind?,
	public val isImmutable: Boolean?,
)

public fun PendingIntent.toTokiPendingIntentSnapshot(): TokiPendingIntentSnapshot {
	val uid = creatorUid
	return TokiPendingIntentSnapshot(
		creatorPackage = creatorPackage,
		creatorUid = uid,
		creatorUser = if (Build.VERSION.SDK_INT >= 24) {
			UserHandle.getUserHandleForUid(uid)
		}
		else {
			creatorUserHandle
		},
		intentSender = intentSender,
		kind = if (Build.VERSION.SDK_INT >= 31) {
			when {
				isActivity -> TokiPendingIntentKind.Activity
				isBroadcast -> TokiPendingIntentKind.Broadcast
				isForegroundService -> TokiPendingIntentKind.ForegroundService
				isService -> TokiPendingIntentKind.Service
				else -> null
			}
		}
		else {
			null
		},
		isImmutable = if (Build.VERSION.SDK_INT >= 31) {
			isImmutable
		}
		else {
			null
		},
	)
}

/** Creates or reuses a token with the same rules as notification actions. */
public fun TokiTarget.toAndroidPendingIntent(context: Context, forReply: Boolean = false): PendingIntent {
	validateTarget(this, reply = forReply)
	return context.token(this, reply = forReply)
}

/** Creates a standalone token with a key distinct from other independently used targets. */
public fun TokiTarget.toAndroidPendingIntent(
	context: Context,
	key: String,
	id: Int = DEFAULT_NOTIFICATION_ID,
	forReply: Boolean = false,
): PendingIntent {
	val bound = NotificationActionIdentity(key = key, id = id).bindTarget(this, placement = listOf("standalone"))
	return bound.toAndroidPendingIntent(context, forReply)
}

/** Looks up a managed token without creating or changing it. An imported token is returned directly. */
public fun TokiTarget.findAndroidPendingIntent(context: Context, forReply: Boolean = false): PendingIntent? {
	validateTarget(this, reply = forReply)
	return context.resolveToken(this, reply = forReply, lookupOnly = true)
}

/** Looks up a standalone token under the key used to create it. */
public fun TokiTarget.findAndroidPendingIntent(
	context: Context,
	key: String,
	id: Int = DEFAULT_NOTIFICATION_ID,
	forReply: Boolean = false,
): PendingIntent? {
	val bound = NotificationActionIdentity(key = key, id = id).bindTarget(this, placement = listOf("standalone"))
	return bound.findAndroidPendingIntent(context, forReply)
}

/** Cancels the matching token if one already exists. Returns whether a token was found. */
public fun TokiTarget.cancelPendingIntent(context: Context, forReply: Boolean = false): Boolean {
	val token = findAndroidPendingIntent(context, forReply = forReply) ?: return false
	token.cancel()
	return true
}

/** Cancels a standalone token under the key used to create it. */
public fun TokiTarget.cancelPendingIntent(
	context: Context,
	key: String,
	id: Int = DEFAULT_NOTIFICATION_ID,
	forReply: Boolean = false,
): Boolean {
	val token = findAndroidPendingIntent(context, key = key, id = id, forReply = forReply) ?: return false
	token.cancel()
	return true
}

/** Writes a nullable token using Android's pending intent parcel format. */
public fun PendingIntent?.writeTokiPendingIntentToParcel(parcel: Parcel) {
	PendingIntent.writePendingIntentOrNullToParcel(this, parcel)
}

/** Reads a nullable token previously written in Android's pending intent parcel format. */
public fun Parcel.readTokiPendingIntent(): PendingIntent? = PendingIntent.readPendingIntentOrNullFromParcel(this)

internal fun validateTarget(target: TokiTarget?, reply: Boolean = false) {
	if (target == null) {
		return
	}
	if (target is TokiTarget.Service && target.foreground) {
		require(Build.VERSION.SDK_INT >= 26) { "Foreground service targets require API 26" }
	}
	if (target is TokiTarget.Handler) {
		require(!reply || target.kind == ActionHandlerKind.TextReply) { "A command cannot accept a reply input" }
		require(reply || target.kind != ActionHandlerKind.TextReply) { "A typed text input target requires a text input" }
		return
	}
	if (reply) {
		when (target) {
			is TokiTarget.Native -> require(Build.VERSION.SDK_INT < 31 || !target.token.isImmutable) {
				"Direct reply requires a mutable PendingIntent"
			}
			else -> require(target is TokiTarget.Broadcast && target.intent.component != null) {
				"Direct reply requires an explicit broadcast receiver"
			}
		}
	}
}

internal fun Context.token(target: TokiTarget, reply: Boolean = false): PendingIntent =
	checkNotNull(resolveToken(target, reply = reply, lookupOnly = false))

private fun Context.resolveToken(target: TokiTarget, reply: Boolean, lookupOnly: Boolean): PendingIntent? {
	return when (target) {
		is TokiTarget.Native -> target.token
		is TokiTarget.Managed -> resolveManagedToken(target, reply = reply, lookupOnly = lookupOnly)
	}
}

private fun Context.resolveManagedToken(target: TokiTarget.Managed, reply: Boolean, lookupOnly: Boolean): PendingIntent? {
	val mutability = when {
		reply && Build.VERSION.SDK_INT >= 31 -> PendingIntent.FLAG_MUTABLE
		!reply && Build.VERSION.SDK_INT >= 23 -> PendingIntent.FLAG_IMMUTABLE
		else -> 0
	}
	val reuse = if (lookupOnly) {
		PendingIntent.FLAG_NO_CREATE
	}
	else {
		target.tokenOptions.existingToken.flag
	}
	val lifetime = if (target.tokenOptions.oneShot) {
		PendingIntent.FLAG_ONE_SHOT
	}
	else {
		0
	}
	val flags = reuse or lifetime or mutability
	return when (target) {
		is TokiTarget.Activity -> if (target.intents.size == 1) {
			PendingIntent.getActivity(this, target.requestCode, target.intents.single(), flags, target.options)
		}
		else {
			PendingIntent.getActivities(this, target.requestCode, target.intents.toTypedArray(), flags, target.options)
		}
		is TokiTarget.Broadcast -> PendingIntent.getBroadcast(this, target.requestCode, target.intent, flags)
		is TokiTarget.Handler -> PendingIntent.getBroadcast(this, target.requestCode, target.toActionIntent(this), flags)
		is TokiTarget.Service -> if (target.foreground && Build.VERSION.SDK_INT >= 26) {
			PendingIntent.getForegroundService(this, target.requestCode, target.intent, flags)
		}
		else {
			PendingIntent.getService(this, target.requestCode, target.intent, flags)
		}
	}
}
