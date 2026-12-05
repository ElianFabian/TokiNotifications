package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.ColorInt

/** Optional Android Auto overrides for API 23+. */
public data class TokiCarOptions(
	@param:ColorInt @get:ColorInt public val color: Int? = null,
	public val largeIcon: Bitmap? = null,
	public val unreadConversation: TokiCarConversation? = null,
)

/** A one-to-one conversation that Android Auto can read aloud. */
public data class TokiCarConversation(
	public val participant: String,
	/** Unread messages in chronological order. */
	public val messages: List<String>,
	public val latestTimestampMillis: Long = 0,
	public val onRead: TokiTarget? = null,
	public val reply: TokiCarReply? = null,
) {
	init {
		require(participant.isNotBlank()) { "Car conversation participant must not be blank" }
	}
}

public data class TokiCarReply(
	public val target: TokiTarget,
	public val input: TokiTextInput,
)

public data class TokiCarSnapshot(
	@param:ColorInt @get:ColorInt public val color: Int,
	public val largeIcon: Bitmap?,
	public val unreadConversation: TokiCarConversationSnapshot?,
)

public data class TokiCarConversationSnapshot(
	public val participants: List<String>,
	public val messages: List<String>,
	public val latestTimestampMillis: Long,
	public val onRead: PendingIntent?,
	public val replyTarget: PendingIntent?,
	public val replyInput: TokiTextInput?,
) {
	public val participant: String? get() = participants.firstOrNull()
}

// Shared by the Android Auto extender and AndroidX invisible actions.
private const val CAR_EXTENSIONS = "android.car.EXTENSIONS"

/** Reads Android Auto metadata on API 23+. Null means no car extension is present. */
public fun Notification.getTokiCarOptions(): TokiCarSnapshot? {
	if (Build.VERSION.SDK_INT < 23 || extras?.getBundle(CAR_EXTENSIONS) == null) {
		return null
	}
	val car = Notification.CarExtender(this)
	return TokiCarSnapshot(
		color = car.color,
		largeIcon = car.largeIcon,
		unreadConversation = car.unreadConversation?.let {
			TokiCarConversationSnapshot(
				participants = it.participants.orEmpty().toList(),
				messages = it.messages.orEmpty().toList(),
				latestTimestampMillis = it.latestTimestamp,
				onRead = it.readPendingIntent,
				replyTarget = it.replyPendingIntent,
				replyInput = it.remoteInput?.toTokiTextInput(),
			)
		},
	)
}
