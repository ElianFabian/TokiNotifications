package com.elianfabian.toki.listener

import android.app.NotificationManager
import android.os.Build
import android.service.notification.NotificationListenerService.Ranking
import android.service.notification.NotificationListenerService.RankingMap
import androidx.annotation.RequiresApi
import com.elianfabian.toki.TokiStatusBarNotification

/** A visible notification with the ranking Android currently supplies for it. */
public data class TokiRankedNotification(
	public val notification: TokiStatusBarNotification,
	/** Null when the current ranking has no entry for this notification. */
	public val ranking: TokiNotificationRanking?,
)

/** Android's current presentation information for a notification. */
public data class TokiNotificationRanking(
	/** The zero-based position Android assigned within its active notifications. */
	public val rank: Int,
	/** This notification's effective importance. Null before API 24. */
	public val importance: TokiNotificationImportance?,
	public val matchesInterruptionFilter: Boolean,
)

public enum class TokiNotificationImportance {
	Unspecified,
	None,
	Min,
	Low,
	Default,
	High,
	Unknown,
}

internal fun RankingMap?.rankNotifications(entries: List<TokiStatusBarNotification>): List<TokiRankedNotification> {
	val current = Ranking()
	return entries.map { entry ->
		val ranking = if (this != null && getRanking(entry.systemKey, current)) {
			TokiNotificationRanking(
				rank = current.rank,
				importance = if (Build.VERSION.SDK_INT >= 24) {
					current.importance.toTokiNotificationImportance()
				}
				else {
					null
				},
				matchesInterruptionFilter = current.matchesInterruptionFilter(),
			)
		}
		else {
			null
		}
		TokiRankedNotification(notification = entry, ranking = ranking)
	}.sortedBy { it.ranking?.rank ?: Int.MAX_VALUE }
}

@RequiresApi(24)
private fun Int.toTokiNotificationImportance(): TokiNotificationImportance {
	return when (this) {
		NotificationManager.IMPORTANCE_UNSPECIFIED -> TokiNotificationImportance.Unspecified
		NotificationManager.IMPORTANCE_NONE -> TokiNotificationImportance.None
		NotificationManager.IMPORTANCE_MIN -> TokiNotificationImportance.Min
		NotificationManager.IMPORTANCE_LOW -> TokiNotificationImportance.Low
		NotificationManager.IMPORTANCE_DEFAULT -> TokiNotificationImportance.Default
		NotificationManager.IMPORTANCE_HIGH -> TokiNotificationImportance.High
		else -> TokiNotificationImportance.Unknown
	}
}
