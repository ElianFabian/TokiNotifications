package com.elianfabian.toki

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log

internal class NotificationQueue(
	private val publish: (key: String, notification: TokiNotification) -> Unit,
) {
	private val handler by lazy { Handler(Looper.getMainLooper()) }
	private val lock = Any()
	private val pending = linkedMapOf<String, TokiNotification>()
	private var nextPublicationAt = 0L
	private var scheduled = false

	fun enqueue(key: String, notification: TokiNotification) {
		synchronized(lock) {
			pending[key] = notification
			schedule()
		}
	}

	fun cancel(key: String, cancelPublished: () -> Unit) {
		synchronized(lock) {
			pending.remove(key)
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
			val (key, notification) = next.next()
			next.remove()
			try {
				publish(key, notification)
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

	private companion object {
		const val PUBLICATION_INTERVAL_MILLIS = 350L
	}
}
