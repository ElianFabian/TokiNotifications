package com.elianfabian.toki.sample

import android.app.Service
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiAction
import com.elianfabian.toki.TokiBubble
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiIcon
import com.elianfabian.toki.TokiImportance
import com.elianfabian.toki.TokiMessage
import com.elianfabian.toki.TokiMessageAttachment
import com.elianfabian.toki.TokiMessagingStyle
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.TokiPerson
import com.elianfabian.toki.TokiSemanticAction
import com.elianfabian.toki.TokiTarget
import com.elianfabian.toki.TokiTextInput
import com.elianfabian.toki.TokiEditChoices
import com.elianfabian.toki.TokiInputSource
import com.elianfabian.toki.getTokiInputResult
import com.elianfabian.toki.getTokiInputSource
import com.elianfabian.toki.toAndroidIconCompat
import com.elianfabian.toki.toAndroidPersonCompat
import java.io.File
import java.util.concurrent.Executor
import java.util.concurrent.Executors

internal const val CHAT = "chat"
internal const val REPLY = "reply_text"

internal val chatReplyInput = TokiTextInput(
    resultKey = REPLY,
    prompt = "Write a reply",
    choices = listOf("Thanks!", "I’ll reply later"),
    editChoicesBeforeSending = TokiEditChoices.Enabled,
)

internal val remindersChannel = TokiChannel(id = "reminders", name = "Sample reminders")
internal val chatsChannel = TokiChannel(id = "chats", name = "Sample chats")
internal val bubblesChannel = TokiChannel(id = "bubble-chats", name = "Chat bubbles", importance = TokiImportance.High, allowBubblesOnAndroid10 = true)
internal const val EXTERNAL_CHANNEL_ID = "external"
internal const val UNREGISTERED_CHANNEL_ID = "unregistered-demo"

internal val sampleChats = listOf("Ada", "Sam")
internal const val BUBBLE_MESSAGE = "Want to continue this chat while you use another app?"

// Posts, replies and cancellations from every sample entry point run in delivery order.
internal val notificationWorker: Executor = Executors.newSingleThreadExecutor()

/** Sets up an independently registered channel for the composer's interop example. */
internal fun Context.registerExternalSampleChannel() {
    if (Build.VERSION.SDK_INT < 26) return
    val channel = NotificationChannel(EXTERNAL_CHANNEL_ID, "Registered by Android", NotificationManager.IMPORTANCE_DEFAULT)
    getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}

internal fun reminderNotice() = TokiNotification(
    channelId = remindersChannel.id,
    smallIcon = android.R.drawable.ic_dialog_info,
    title = "Sample reminder",
    text = "A plain notification on its own channel",
)

public class SampleAttachmentProvider : FileProvider()

internal fun Context.testConversation(): TokiMessagingStyle {
    val sender = TokiPerson(name = "Ada", key = "ada")
    val now = System.currentTimeMillis()
    val directory = File(cacheDir, "attachments").apply { mkdirs() }
    val file = File(directory, "chat.png")
    val image = checkNotNull(getDrawable(R.drawable.ic_chat)).toBitmap(width = 96, height = 96)
    file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(this, "$packageName.attachments", file)
    return TokiMessagingStyle(
        user = TokiPerson(name = "You"),
        conversationTitle = "Test message",
        isGroupConversation = true,
        historicMessages = listOf(TokiMessage(text = "I have an image to share", timestamp = now - 60_000, sender = null)),
        messages = listOf(
            TokiMessage(
                text = "Ada shared an image",
                timestamp = now,
                sender = sender,
                attachment = TokiMessageAttachment(mimeType = "image/png", uri = uri),
            ),
        ),
    )
}

internal fun Context.bubbleNotice(chat: String): TokiNotification {
    val notice = chatNotice(chat, BUBBLE_MESSAGE).copy(actions = emptyList())
    if (Build.VERSION.SDK_INT < 29) return notice

    val uri = Uri.Builder().scheme("toki").authority("bubble").appendPath(chat).build()
    val intent = Intent(Intent.ACTION_VIEW, uri, this, BubbleChatActivity::class.java).putExtra(CHAT, chat)
    val shortcutId = "bubble/$chat"
    val icon = TokiIcon.Resource(id = R.drawable.ic_chat)
    val sender = TokiPerson(name = chat, key = chat, icon = icon)
    val shortcut = ShortcutInfoCompat.Builder(this, shortcutId)
        .setShortLabel(chat)
        .setLongLived(true)
        .setPerson(sender.toAndroidPersonCompat(this))
        .setIcon(icon.toAndroidIconCompat(this))
        .setIntent(intent)
        .build()
    if (!ShortcutManagerCompat.pushDynamicShortcut(this, shortcut)) return notice

    return notice.copy(
        channelId = bubblesChannel.id,
        style = TokiMessagingStyle(
            user = TokiPerson(name = "You"),
            messages = listOf(TokiMessage(text = BUBBLE_MESSAGE, timestamp = System.currentTimeMillis(), sender = sender)),
        ),
        bubble = TokiBubble(
            shortcutId = shortcutId,
            activityIntent = intent,
            icon = icon,
            desiredHeightDp = 420,
        ),
    )
}

internal fun Context.chatNotice(chat: String, revision: Int): TokiNotification =
    chatNotice(chat, "Message $revision · Tap to open or swipe to dismiss")

private fun Context.chatNotice(chat: String, text: String): TokiNotification {
    val chatUri = Uri.Builder().scheme("toki").authority("chat").appendPath(chat).build()
    fun event(action: String) = Intent(this, ChatReceiver::class.java)
        .setAction(action)
        .setData(chatUri)
        .putExtra(CHAT, chat)

    val open = Intent(this, DetailActivity::class.java).setData(chatUri).putExtra(CHAT, chat)
    val read = Intent(this, MarkReadService::class.java).setData(chatUri).putExtra(CHAT, chat)
    val markRead = TokiAction(
        id = "read", label = "Mark read", target = TokiTarget.service(read),
        icon = TokiIcon.Resource(id = R.drawable.ic_chat),
        semanticAction = TokiSemanticAction.MarkAsRead,
        showsUserInterface = false,
    )
    return TokiNotification(
        channelId = chatsChannel.id,
        smallIcon = android.R.drawable.ic_dialog_email,
        title = "Chat $chat",
        text = text,
        open = TokiTarget.activity(open),
        onDismiss = TokiTarget.broadcast(event("dismiss")),
        actions = listOf(
            TokiAction(
                id = "reply",
                label = "Reply",
                target = TokiTarget.broadcast(event("reply")),
                input = chatReplyInput,
            ),
            markRead,
        ),
        invisibleActions = listOf(markRead),
    )
}

public class ChatReceiver : BroadcastReceiver() {
    public override fun onReceive(context: Context, intent: Intent) {
        val chat = intent.getStringExtra(CHAT) ?: return
        when (intent.action) {
            "dismiss" -> context.record("Dismissed chat $chat")
            "reply" -> {
                val reply = intent.getTokiInputResult(REPLY)?.text ?: return
                val source = intent.getTokiInputSource()
                val result = goAsync()
                notificationWorker.execute {
                    try {
                        val choice = if (source == TokiInputSource.Choice) " (preset choice)" else ""
                        context.record("Reply to $chat: $reply$choice")
                        Toki.getInstance().post("chat/$chat", context.chatNotice(chat, "You replied: $reply"))
                    } finally {
                        result.finish()
                    }
                }
            }
        }
    }
}

public class MarkReadService : Service() {
    public override fun onBind(intent: Intent?): IBinder? = null

    public override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val chat = intent?.getStringExtra(CHAT)
        notificationWorker.execute {
            try {
                if (chat != null) {
                    Toki.getInstance().cancel("chat/$chat")
                    record("Service marked $chat as read")
                }
            } finally {
                stopSelf(startId)
            }
        }
        return START_NOT_STICKY
    }
}
