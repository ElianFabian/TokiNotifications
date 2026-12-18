package com.elianfabian.toki

import android.app.Notification
import android.content.Context
import androidx.annotation.RestrictTo
import java.util.UUID

/**
 * Persistent IDs for WorkManager foreground notifications, shared with `toki-workmanager`.
 * Worker and service IDs come from the same reserved range, so this store stays in the main module.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP_PREFIX)
@Deprecated(message = "Internal Toki API for toki-workmanager.", level = DeprecationLevel.HIDDEN)
public class TokiForegroundWorkNotifications internal constructor(private val ids: ForegroundNotificationIds) {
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

	public companion object {
		@Suppress("DEPRECATION_ERROR")
		public fun getInstance(context: Context): TokiForegroundWorkNotifications {
			return TokiForegroundWorkNotifications(ids = ForegroundNotificationIds.getInstance(context = context))
		}
	}
}
