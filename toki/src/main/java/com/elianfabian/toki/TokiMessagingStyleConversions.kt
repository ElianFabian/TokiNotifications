package com.elianfabian.toki

import android.app.Notification
import android.content.Context
import android.os.Bundle
import androidx.core.app.NotificationCompat.MessagingStyle

/** Builds an AndroidX messaging style with both current and historic messages. */
public fun TokiMessagingStyle.toAndroidMessagingStyleCompat(context: Context): MessagingStyle =
    MessagingStyle(user.toAndroidPersonCompat(context))
        .setConversationTitle(conversationTitle)
        .setGroupConversation(isGroupConversation)
        .also { style ->
            messages.forEach { style.addMessage(it.toCompatMessage(context)) }
            historicMessages.forEach { style.addHistoricMessage(it.toCompatMessage(context)) }
        }

/** Returns the messaging style configured on this notification. */
public fun TokiNotification.getMessagingStyle(): TokiMessagingStyle? = style as? TokiMessagingStyle

/** Extracts messaging metadata from a platform or AndroidX-built notification. */
public fun Notification.getMessagingStyle(): TokiMessagingStyle? {
    val style = MessagingStyle.extractMessagingStyleFromNotification(this) ?: return null
    val user = style.user.toTokiPerson()
    if (user.name.isNullOrEmpty()) return null
    return TokiMessagingStyle(
        user = user,
        messages = style.messages.map { it.toTokiMessage() },
        conversationTitle = style.conversationTitle,
        isGroupConversation = style.isGroupConversation,
        historicMessages = style.historicMessages.map { it.toTokiMessage() },
    )
}

private fun TokiMessage.toCompatMessage(context: Context): MessagingStyle.Message =
    MessagingStyle.Message(text, timestamp, sender?.toAndroidPersonCompat(context)).also { message ->
        attachment?.let { message.setData(it.mimeType, it.uri) }
        extras?.let(message.extras::putAll)
    }

private fun MessagingStyle.Message.toTokiMessage(): TokiMessage {
    val mimeType = dataMimeType
    val uri = dataUri
    return TokiMessage(
        text = text ?: "",
        timestamp = timestamp,
        sender = person?.toTokiPerson(),
        attachment = if (mimeType != null && uri != null) TokiMessageAttachment(mimeType = mimeType, uri = uri) else null,
        extras = extras.takeUnless { it.isEmpty }?.let(::Bundle),
    )
}
