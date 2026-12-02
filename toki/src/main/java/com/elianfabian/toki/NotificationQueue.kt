package com.elianfabian.toki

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
