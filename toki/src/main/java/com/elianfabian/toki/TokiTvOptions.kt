package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import androidx.core.app.NotificationCompat

/** Makes this notification eligible for presentation on TV, with optional TV-specific overrides. */
public data class TokiTvOptions(
	public val channelId: String? = null,
	public val open: TokiTarget? = null,
	public val onDismiss: TokiTarget? = null,
	public val suppressShowOverApps: Boolean = false,
) {
	init {
		require(channelId == null || channelId.isNotBlank()) { "TV channel ID must not be blank" }
	}
}

public data class TokiTvSnapshot(
	public val channelId: String?,
	public val open: PendingIntent?,
	public val onDismiss: PendingIntent?,
	public val suppressShowOverApps: Boolean,
)

/** Reads TV-specific overrides. Returns null below API 26 or when no TV extension is present. */
public fun Notification.getTokiTvOptions(): TokiTvSnapshot? {
	val tv = NotificationCompat.TvExtender(this)
	if (!tv.isAvailableOnTv) {
		return null
	}
	return TokiTvSnapshot(
		channelId = tv.channelId,
		open = tv.contentIntent,
		onDismiss = tv.deleteIntent,
		suppressShowOverApps = tv.isSuppressShowOverApps,
	)
}
