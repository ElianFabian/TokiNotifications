package com.elianfabian.toki

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Parcelable
import android.util.Log
import androidx.core.content.IntentCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.lang.reflect.Modifier

/** Handles a typed notification action. Implementations must have a public no-argument constructor. */
public interface TokiCommandHandler<A : Parcelable> {
	/** Runs in the background with the application context. Finish within the broadcast deadline. */
	public suspend fun onNotificationAction(context: Context, action: A)
}

/** Handles a [TokiAction.textInput]. Implementations must have a public no-argument constructor. */
public interface TokiTextReplyHandler<A : Parcelable> {
	/** Runs in the background with the application context and the submitted text. */
	public suspend fun onNotificationTextInputAction(context: Context, action: A, text: String)
}

internal enum class ActionHandlerKind(internal val intentAction: String) {
	Command(intentAction = "com.elianfabian.toki.action.COMMAND"),
	TextReply(intentAction = "com.elianfabian.toki.action.TEXT_REPLY"),
}

internal const val ACTION_REPLY_RESULT_KEY = "com.elianfabian.toki.action.REPLY_TEXT"
private const val EXTRA_HANDLER = "com.elianfabian.toki.action.HANDLER"
private const val EXTRA_ACTION = "com.elianfabian.toki.action.PAYLOAD"

internal fun actionHandlerName(handler: Class<*>): String {
	require(Modifier.isPublic(handler.modifiers) && !Modifier.isAbstract(handler.modifiers)) {
		"${handler.name} must be a public, concrete notification action handler"
	}
	try {
		handler.getConstructor()
	}
	catch (failure: NoSuchMethodException) {
		throw IllegalArgumentException("${handler.name} must have a public no-argument constructor", failure)
	}
	return handler.name
}

internal fun TokiTarget.Handler.toActionIntent(context: Context): Intent {
	val segments = requireNotNull(identity) { "A typed action requires a notification key. Supply it when posting or converting the notification." }
	val uri = Uri.Builder()
		.scheme("toki-action")
		.authority(context.packageName)
	segments.forEach { uri.appendPath(it) }
	return Intent(context, TokiActionReceiver::class.java)
		.setAction(kind.intentAction)
		.setData(uri.build())
		.putExtra(EXTRA_HANDLER, handlerName)
		.putExtra(EXTRA_ACTION, action)
}

internal class TokiActionReceiver : BroadcastReceiver() {
	override fun onReceive(context: Context, intent: Intent) {
		val kind = ActionHandlerKind.entries.firstOrNull { it.intentAction == intent.action } ?: return
		val app = context.applicationContext
		val result = goAsync()
		CoroutineScope(context = Dispatchers.IO).launch {
			try {
				dispatch(app, intent, kind)
			}
			catch (failure: CancellationException) {
				throw failure
			}
			catch (failure: Exception) {
				Log.e("TokiActionReceiver", "Could not deliver a notification action", failure)
			}
			finally {
				result.finish()
			}
		}
	}

	private suspend fun dispatch(context: Context, intent: Intent, kind: ActionHandlerKind) {
		intent.setExtrasClassLoader(context.classLoader)
		val name = intent.getStringExtra(EXTRA_HANDLER) ?: return
		val action = IntentCompat.getParcelableExtra(intent, EXTRA_ACTION, Parcelable::class.java) ?: return
		val handlerClass = Class.forName(name, false, context.classLoader)
		// The factories bind the payload and handler types before Android parcels them.
		@Suppress("UNCHECKED_CAST")
		when (kind) {
			ActionHandlerKind.Command -> {
				val handler = handlerClass.asSubclass(TokiCommandHandler::class.java).getConstructor().newInstance()
				(handler as TokiCommandHandler<Parcelable>).onNotificationAction(context, action)
			}
			ActionHandlerKind.TextReply -> {
				val text = intent.getTokiInputResult(ACTION_REPLY_RESULT_KEY)?.text?.toString() ?: return
				val handler = handlerClass.asSubclass(TokiTextReplyHandler::class.java).getConstructor().newInstance()
				(handler as TokiTextReplyHandler<Parcelable>).onNotificationTextInputAction(context, action, text)
			}
		}
	}
}
