package com.elianfabian.toki

import android.app.Notification
import java.util.UUID

/** Persistent IDs for WorkManager foreground notifications. */
internal class TokiForegroundWorkNotifications(private val ids: ForegroundNotificationIds) {
	public data class Prepared(public val id: Int, public val notification: Notification)

	public fun prepare(workId: UUID, notification: TokiNotification): Prepared {
		return ids.withId(kind = ForegroundNotificationIds.Kind.Worker, key = workId.toString()) { id ->
			Prepared(id = id, notification = notification.toAndroidNotification(key = "work/$workId", id = id))
		}
	}

	public fun assignments(): Map<UUID, Int> = ids.workers().mapKeys { (key, _) -> UUID.fromString(key) }

	public fun forget(workId: UUID, id: Int) {
		ids.forgetWorker(key = workId.toString(), id = id)
	}
}
