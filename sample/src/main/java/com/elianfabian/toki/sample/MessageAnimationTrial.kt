package com.elianfabian.toki.sample

import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiMessage
import com.elianfabian.toki.TokiMessagingStyle
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.TokiPerson
import com.elianfabian.toki.getMessagingStyle

internal const val MESSAGE_ANIMATION_KEY = "demo/message-animation"
internal const val MESSAGE_ANIMATION_DELAY_MS = 6_000L

internal enum class MessageAnimationMode(val label: String) {
	RecoverStyle("Recover active style"),
	StableTimestamps("Rebuild with original timestamps"),
	ChangedTimestamps("Rebuild with changed timestamps"),
}

internal class MessageAnimationTrial(timestamp: Long) {
	private val sender = TokiPerson(name = "Ada", key = "ada")
	private val initialStyle = TokiMessagingStyle(
		user = TokiPerson(name = "You", key = "self"),
		messages = listOf(
			TokiMessage(text = "A · The first message", timestamp = timestamp - 120_000L, sender = sender),
			TokiMessage(text = "B · The second message", timestamp = timestamp - 60_000L, sender = sender),
		),
	)
	private val incoming = TokiMessage(text = "C · The new message", timestamp = timestamp, sender = sender)

	val initial = TokiNotification(
		channelId = chatsChannel.id,
		smallIcon = R.drawable.ic_chat,
		title = "Message animation",
		text = initialStyle.messages.last().text,
		style = initialStyle,
		onlyAlertOnce = true,
	)

	fun postUpdate(toki: Toki, mode: MessageAnimationMode): Toki.PostResult {
		return toki.post(key = MESSAGE_ANIMATION_KEY) { active ->
			val style = when (mode) {
				MessageAnimationMode.RecoverStyle -> {
					val recovered = active?.notification?.getMessagingStyle()?.takeIf { style ->
						style.messages.map { it.timestamp } == initialStyle.messages.map { it.timestamp }
					}
					recovered ?: initialStyle
				}

				MessageAnimationMode.StableTimestamps -> initialStyle
				MessageAnimationMode.ChangedTimestamps -> initialStyle.copy(
					messages = initialStyle.messages.map { it.copy(timestamp = it.timestamp + 1_000L) },
				)
			}
			initial.copy(text = incoming.text, style = style.copy(messages = style.messages + incoming))
		}
	}
}
