package com.elianfabian.toki

import android.app.Notification
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat.MessagingStyle

/** Builds an AndroidX messaging style with both current and historic messages. */
public fun TokiMessagingStyle.toAndroidMessagingStyleCompat(context: Context): MessagingStyle {
	return MessagingStyle(user.toAndroidPersonCompat(context))
		.setConversationTitle(conversationTitle)
		.setGroupConversation(isGroupConversation)
		.also { style ->
			messages.forEach { style.addMessage(it.toCompatMessage(context)) }
			historicMessages.forEach { style.addHistoricMessage(it.toCompatMessage(context)) }
		}
}

/** Encodes this conversation in the AndroidX messaging extras format. */
public fun TokiMessagingStyle.toAndroidMessagingExtras(context: Context): Bundle =
	Bundle().also(toAndroidMessagingStyleCompat(context)::addCompatExtras)

/** Decodes conversation details from Android or AndroidX notification extras. */
public fun Bundle.toTokiMessagingStyle(): TokiMessagingStyle? =
	createTokiAndroidNotification(extras = this).getMessagingStyle()

/** Converts to the framework template. API 24–27 use names and infer grouping from the conversation title. */
@RequiresApi(24)
@Suppress("DEPRECATION")
public fun TokiMessagingStyle.toAndroidMessagingStyle(context: Context): Notification.MessagingStyle {
	val style = if (Build.VERSION.SDK_INT >= 28) {
		Notification.MessagingStyle(user.toAndroidPerson(context))
			.setConversationTitle(conversationTitle)
			.setGroupConversation(isGroupConversation)
	}
	else {
		Notification.MessagingStyle(checkNotNull(user.name))
			.setConversationTitle(conversationTitle.takeIf { isGroupConversation })
	}
	messages.forEach { style.addMessage(it.toAndroidMessage(context)) }
	if (Build.VERSION.SDK_INT >= 26) {
		historicMessages.forEach { style.addHistoricMessage(it.toAndroidMessage(context)) }
	}
	return style
}

/** Reads a framework messaging style, preserving the metadata available on this Android version. */
@RequiresApi(24)
@Suppress("DEPRECATION")
public fun Notification.MessagingStyle.toTokiMessagingStyle(context: Context): TokiMessagingStyle? {
	val person = if (Build.VERSION.SDK_INT >= 28) {
		user?.toTokiPerson(context)
	}
	else {
		TokiPerson(name = userDisplayName)
	}
	if (person == null || person.name.isNullOrEmpty()) {
		return null
	}
	return TokiMessagingStyle(
		user = person,
		messages = messages.map { it.toTokiMessage(context) },
		conversationTitle = conversationTitle,
		isGroupConversation = if (Build.VERSION.SDK_INT >= 28) {
			isGroupConversation
		}
		else {
			conversationTitle != null
		},
		historicMessages = if (Build.VERSION.SDK_INT >= 26) {
			historicMessages.map { it.toTokiMessage(context) }
		}
		else {
			emptyList()
		},
	)
}

/** Converts a message and its attachment for a framework messaging style. */
@RequiresApi(24)
@Suppress("DEPRECATION")
public fun TokiMessage.toAndroidMessage(context: Context): Notification.MessagingStyle.Message {
	val message = if (Build.VERSION.SDK_INT >= 28) {
		Notification.MessagingStyle.Message(text, timestamp, sender?.toAndroidPerson(context))
	}
	else {
		Notification.MessagingStyle.Message(text, timestamp, sender?.name)
	}
	if (attachment != null) {
		message.setData(attachment.mimeType, attachment.uri)
	}
	if (Build.VERSION.SDK_INT >= 26) {
		if (extras != null) {
			message.extras.putAll(extras)
		}
	}
	return message
}

/** Reads a framework message. A message without a sender represents the local participant. */
@RequiresApi(24)
@Suppress("DEPRECATION")
public fun Notification.MessagingStyle.Message.toTokiMessage(context: Context): TokiMessage {
	val mimeType = dataMimeType
	val uri = dataUri
	return TokiMessage(
		text = text ?: "",
		timestamp = timestamp,
		sender = if (Build.VERSION.SDK_INT >= 28) {
			senderPerson?.toTokiPerson(context)
		}
		else {
			sender?.let { TokiPerson(name = it) }
		},
		attachment = if (mimeType != null && uri != null) {
			TokiMessageAttachment(mimeType = mimeType, uri = uri)
		}
		else {
			null
		},
		extras = if (Build.VERSION.SDK_INT >= 26) {
			extras.takeUnless { it.isEmpty }?.let { Bundle(it) }
		}
		else {
			null
		},
	)
}

/** Decodes the framework message parcels stored in current or historic messaging extras. */
@RequiresApi(30)
public fun readTokiMessages(bundles: Array<out Parcelable>?, context: Context): List<TokiMessage> =
	Notification.MessagingStyle.Message.getMessagesFromBundleArray(bundles).map { it.toTokiMessage(context) }

/** Returns the messaging style configured on this notification. */
public fun TokiNotification.getMessagingStyle(): TokiMessagingStyle? = style.template as? TokiMessagingStyle

/** Extracts messaging metadata from a platform or AndroidX-built notification. */
public fun Notification.getMessagingStyle(): TokiMessagingStyle? {
	val style = MessagingStyle.extractMessagingStyleFromNotification(this) ?: return null
	val user = style.user.toTokiPerson()
	if (user.name.isNullOrEmpty()) {
		return null
	}
	return TokiMessagingStyle(
		user = user,
		messages = style.messages.map { it.toTokiMessage() },
		conversationTitle = style.conversationTitle,
		isGroupConversation = style.isGroupConversation,
		historicMessages = style.historicMessages.map { it.toTokiMessage() },
	)
}

private fun TokiMessage.toCompatMessage(context: Context): MessagingStyle.Message {
	return MessagingStyle.Message(text, timestamp, sender?.toAndroidPersonCompat(context)).also { message ->
		if (attachment != null) {
			message.setData(attachment.mimeType, attachment.uri)
		}
		if (extras != null) {
			message.extras.putAll(extras)
		}
	}
}

private fun MessagingStyle.Message.toTokiMessage(): TokiMessage {
	val mimeType = dataMimeType
	val uri = dataUri
	return TokiMessage(
		text = text ?: "",
		timestamp = timestamp,
		sender = person?.toTokiPerson(),
		attachment = if (mimeType != null && uri != null) {
			TokiMessageAttachment(mimeType = mimeType, uri = uri)
		}
		else {
			null
		},
		extras = extras.takeUnless { it.isEmpty }?.let { Bundle(it) },
	)
}
