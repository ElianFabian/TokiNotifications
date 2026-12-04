package com.elianfabian.toki

import android.os.Bundle
import android.os.Parcel
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.util.Log

internal class NotificationQueue(
	private val publish: (key: String, id: Int, notification: TokiNotification) -> Unit,
) {
	private val handler by lazy {
		val worker = HandlerThread("Toki notification queue")
		worker.start()
		Handler(worker.looper)
	}

	// Serialize publication and cancellation so an in-flight queued post finishes first.
	private val lock = Any()
	private val pending = linkedMapOf<NotificationIdentity, TokiNotification>()
	private var nextPublicationAt = 0L
	private var scheduled = false

	fun enqueue(key: String, notification: TokiNotification) {
		synchronized(lock) {
			pending[NotificationIdentity(key = key, id = DEFAULT_NOTIFICATION_ID)] = notification
			schedule()
		}
	}

	fun enqueueAll(entries: List<Toki.Post>) {
		synchronized(lock) {
			entries.forEach {
				pending[NotificationIdentity(key = it.key, id = it.id)] = it.notification
			}
			schedule()
		}
	}

	fun <Result> publishImmediately(key: String, id: Int, publishNow: () -> Result): Result {
		synchronized(lock) {
			val result = publishNow()
			pending.remove(NotificationIdentity(key = key, id = id))
			return result
		}
	}

	fun cancel(key: String, id: Int, cancelPublished: () -> Unit) {
		synchronized(lock) {
			pending.remove(NotificationIdentity(key = key, id = id))
			cancelPublished()
		}
	}

	fun cancelAll(cancelPublished: () -> Unit) {
		synchronized(lock) {
			pending.clear()
			cancelPublished()
		}
	}

	private fun schedule() {
		if (scheduled || pending.isEmpty()) {
			return
		}
		scheduled = handler.postAtTime({ publishNext() }, nextPublicationAt.coerceAtLeast(SystemClock.uptimeMillis()))
	}

	private fun publishNext() {
		synchronized(lock) {
			scheduled = false
			val next = pending.iterator()
			if (!next.hasNext()) {
				return
			}
			val (identity, notification) = next.next()
			next.remove()
			try {
				publish(identity.key, identity.id, notification)
			}
			catch (failure: RuntimeException) {
				Log.e("Toki", "Could not publish a queued notification", failure)
			}
			finally {
				nextPublicationAt = SystemClock.uptimeMillis() + PUBLICATION_INTERVAL_MILLIS
				schedule()
			}
		}
	}

	private data class NotificationIdentity(val key: String, val id: Int)

	private companion object {
		const val PUBLICATION_INTERVAL_MILLIS = 350L
	}
}

/** Snapshot app metadata before the caller can reuse it. Resolve PendingIntents only at publication. */
internal fun TokiNotification.snapshotForQueue(): TokiNotification = copy(
	extras = extras?.snapshotForQueue(),
	publicVersion = publicVersion?.snapshotForQueue(),
	actions = actions.map { it.snapshotForQueue() },
	invisibleActions = invisibleActions.map { it.snapshotForQueue() },
	wearable = wearable?.copy(actions = wearable.actions.map { it.snapshotForQueue() }),
	car = car?.copy(unreadConversation = car.unreadConversation?.let { conversation ->
		conversation.copy(messages = conversation.messages.toList(), reply = conversation.reply?.let { it.copy(input = it.input.snapshotForQueue()) })
	}),
	style = style.mapTemplate { template ->
		when (template) {
			is TokiMessagingStyle -> template.copy(
				messages = template.messages.map { it.copy(extras = it.extras?.snapshotForQueue()) },
				historicMessages = template.historicMessages.map { it.copy(extras = it.extras?.snapshotForQueue()) },
			)
			else -> template
		}
	},
)

private fun TokiAction.snapshotForQueue(): TokiAction = copy(
	extras = extras?.snapshotForQueue(),
	input = input?.snapshotForQueue(),
	inputs = inputs.map { it.snapshotForQueue() },
)

private fun TokiTextInput.snapshotForQueue(): TokiTextInput =
	copy(extras = extras?.snapshotForQueue(), choices = choices.toList(), allowedDataTypes = allowedDataTypes.toSet())

private fun Bundle.snapshotForQueue(): Bundle {
	val parcel = Parcel.obtain()
	try {
		parcel.writeBundle(this)
		parcel.setDataPosition(0)
		return checkNotNull(parcel.readBundle(classLoader))
	}
	finally {
		parcel.recycle()
	}
}
