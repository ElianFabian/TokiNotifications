package com.elianfabian.toki

import android.app.Notification
import androidx.annotation.RestrictTo
import java.util.UUID

/** Shares foreground IDs with Toki's optional WorkManager integration. */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP_PREFIX)
public class TokiForegroundWorkNotifications internal constructor(private val ids: ForegroundNotificationIds) {
	public data class Prepared(public val id: Int, public val notification: Notification)

	public fun prepare(workId: UUID, notification: TokiNotification): Prepared {
		val id = ids.getOrCreate(kind = ForegroundNotificationIds.Kind.Worker, key = workId.toString())
		return Prepared(id = id, notification = notification.toAndroidNotification(key = "work/$workId", id = id))
	}

	public fun assignments(): Map<UUID, Int> = ids.workers().mapKeys { (key, _) -> UUID.fromString(key) }

	public fun forget(workId: UUID, id: Int) {
		ids.forgetWorker(key = workId.toString(), id = id)
	}
}
