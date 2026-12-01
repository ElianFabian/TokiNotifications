package com.elianfabian.toki

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** A change Android reports when an app, channel, or group is blocked or unblocked. */
public sealed interface TokiBlockStateChange {
	public val blocked: Boolean

	public data class App(override val blocked: Boolean) : TokiBlockStateChange

	public data class Channel(public val channelId: String, override val blocked: Boolean) : TokiBlockStateChange

	public data class Group(public val groupId: String, override val blocked: Boolean) : TokiBlockStateChange
}

@RequiresApi(28)
internal fun notificationBlockStateChanges(context: Context): Flow<TokiBlockStateChange> {
	return callbackFlow {
		val filter = IntentFilter().apply {
			addAction(NotificationManager.ACTION_APP_BLOCK_STATE_CHANGED)
			addAction(NotificationManager.ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED)
			addAction(NotificationManager.ACTION_NOTIFICATION_CHANNEL_GROUP_BLOCK_STATE_CHANGED)
		}
		val receiver = object : BroadcastReceiver() {
			override fun onReceive(context: Context, intent: Intent) {
				if (!intent.hasExtra(NotificationManager.EXTRA_BLOCKED_STATE)) {
					return
				}
				val blocked = intent.getBooleanExtra(NotificationManager.EXTRA_BLOCKED_STATE, false)
				val change = when (intent.action) {
					NotificationManager.ACTION_APP_BLOCK_STATE_CHANGED -> TokiBlockStateChange.App(blocked = blocked)
					NotificationManager.ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED -> {
						val id = intent.getStringExtra(NotificationManager.EXTRA_NOTIFICATION_CHANNEL_ID) ?: return
						TokiBlockStateChange.Channel(channelId = id, blocked = blocked)
					}
					NotificationManager.ACTION_NOTIFICATION_CHANNEL_GROUP_BLOCK_STATE_CHANGED -> {
						val id = intent.getStringExtra(NotificationManager.EXTRA_NOTIFICATION_CHANNEL_GROUP_ID) ?: return
						TokiBlockStateChange.Group(groupId = id, blocked = blocked)
					}
					else -> return
				}
				trySend(change)
			}
		}
		ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
		awaitClose {
			context.unregisterReceiver(receiver)
		}
	}
}
