package com.elianfabian.toki

import org.junit.Assert.assertEquals
import org.junit.Test

class TokiMessagingStyleTest {
	@Test
	fun updateMessagesCopiesTheResultAndPreservesTheStyle() {
		val ada = TokiPerson(name = "Ada", key = "ada")
		val historic = TokiMessage(text = "Earlier message", timestamp = 1L, sender = ada)
		val first = TokiMessage(text = "First message", timestamp = 2L, sender = ada)
		val incoming = TokiMessage(text = "New message", timestamp = 3L, sender = ada)
		val original = TokiMessagingStyle(
			user = TokiPerson(name = "You"),
			messages = listOf(first),
			conversationTitle = "Group chat",
			isGroupConversation = true,
			historicMessages = listOf(historic),
		)
		val replacement = mutableListOf<TokiMessage>()

		val updated = original.updateMessages { messages ->
			replacement.addAll(messages)
			replacement.add(incoming)
			replacement
		}
		replacement.clear()

		assertEquals(listOf(first), original.messages)
		assertEquals(original.copy(messages = listOf(first, incoming)), updated)
	}
}
