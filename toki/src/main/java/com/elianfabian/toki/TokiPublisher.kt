package com.elianfabian.toki

/** The keyed operations a producer needs to publish and cancel its own notifications. */
public interface TokiPublisher {
	/** Submits a notification under the exact key and numeric ID. */
	public fun post(key: String, notification: TokiNotification, id: Int = DEFAULT_NOTIFICATION_ID): Toki.PostResult

	/** Cancels the same identity accepted by [post], including any pending queued publication. */
	public fun cancel(key: String, id: Int = DEFAULT_NOTIFICATION_ID)
}
