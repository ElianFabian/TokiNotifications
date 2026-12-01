package com.elianfabian.toki.sample

import android.Manifest
import android.app.NotificationManager
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.elianfabian.toki.Toki
import com.elianfabian.toki.toAndroidNotification
import com.elianfabian.toki.Toki.ActiveNotifications
import com.elianfabian.toki.TokiBigTextStyle
import com.elianfabian.toki.TokiInputResult
import com.elianfabian.toki.TokiInputSource
import com.elianfabian.toki.addTokiInputResult
import com.elianfabian.toki.getTokiActions
import com.elianfabian.toki.getTokiInvisibleActions
import com.elianfabian.toki.setTokiInputSource
import com.elianfabian.toki.Toki.BlockReason
import com.elianfabian.toki.Toki.ChannelCatalog
import com.elianfabian.toki.TokiPriority
import com.elianfabian.toki.Toki.PostResult
import com.elianfabian.toki.TokiTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
public class NotificationTest {
    private val toki = Toki.getInstance()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = instrumentation.targetContext
    private val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before
    public fun setup() {
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(app.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        toki.registerChannel(remindersChannel)
        toki.registerChannel(chatsChannel)
        clear()
    }

    @After
    public fun clear() {
        toki.cancel("chat/Ada")
        toki.cancel("chat/Sam")
        app.history().edit().remove(EVENTS).commit()
    }

    @Test
    public fun updateAndCancelOnlyOneChat() {
        assumeTrue(Build.VERSION.SDK_INT >= 23)
        post("Ada", 1)
        post("Sam", 1)
        post("Ada", 2)
        eventually {
            val chats = manager.activeNotifications.filter { it.tag in setOf("chat/Ada", "chat/Sam") }
            chats.size == 2 && chats.any {
                it.tag == "chat/Ada" &&
                    it.notification.extras.getCharSequence("android.text").toString().startsWith("Message 2")
            }
        }
        toki.cancel("chat/Ada")
        eventually { manager.activeNotifications.none { it.tag == "chat/Ada" } }
        assertTrue(manager.activeNotifications.any { it.tag == "chat/Sam" })
        assertNull(app.history().getString(EVENTS, null))
        if (Build.VERSION.SDK_INT >= 26) assertNotNull(manager.getNotificationChannel("chats"))
    }

    @Test
    public fun replyAndDismissReachTheirOwnReceiverTargets() {
        val first = app.chatNotice("Ada", 1).toAndroidNotification()
        val second = app.chatNotice("Sam", 1).toAndroidNotification()
        post("Sam", 2)
        val reply = first.getTokiActions().first()
        val input = reply.inputs.single()
        assertEquals(chatReplyInput.choices, input.choices)
        assertEquals("Mark read", first.getTokiInvisibleActions().single().label)
        val delivered = Intent()
        delivered.addTokiInputResult(input = input, result = TokiInputResult(text = "Thanks!"))
        delivered.setTokiInputSource(TokiInputSource.Choice)
        ActivityScenario.launch(MainActivity::class.java).use {
            requireNotNull(reply.pendingIntent).send(app, 0, delivered)
            awaitEvents("Reply to Ada: Thanks! (preset choice)")
            second.deleteIntent.send()
            awaitEvents("Dismissed chat Sam")
        }
    }

    @Test
    public fun invalidReplyDoesNotOverwriteExistingDismissalTarget() {
        val first = app.chatNotice("Ada", 1).toAndroidNotification()
        val ada = app.chatNotice("Ada", 1)
        val dismiss = Intent(app, ChatReceiver::class.java).setAction("dismiss").setData(android.net.Uri.parse("toki://chat/Ada")).putExtra(CHAT, "Sam")
        val action = ada.actions.first().copy(target = requireNotNull(ada.open))
        val failure = runCatching {
            ada.copy(
                open = null,
                onDismiss = TokiTarget.broadcast(dismiss),
                actions = listOf(action),
            ).toAndroidNotification()
        }.exceptionOrNull()
        assertTrue(failure is IllegalArgumentException)
        ActivityScenario.launch(MainActivity::class.java).use {
            first.deleteIntent.send()
            awaitEvents("Dismissed chat Ada")
        }
    }

    @Test
    public fun callerCodeSelectsTheAndroidTokenAndUpdatesOnlyItsExtras() {
        fun notice(code: Int, chat: String) = reminderNotice().copy(
            onDismiss = TokiTarget.broadcast(
                Intent(app, ChatReceiver::class.java).setAction("dismiss").putExtra(CHAT, chat),
                requestCode = code,
            ),
        )

        val first = notice(410, "old").toAndroidNotification().deleteIntent
        val other = notice(411, "Sam").toAndroidNotification().deleteIntent
        val updated = notice(410, "Ada").toAndroidNotification().deleteIntent
        val flags = PendingIntent.FLAG_NO_CREATE or
            (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        val intent = Intent(app, ChatReceiver::class.java).setAction("dismiss")
        assertEquals(PendingIntent.getBroadcast(app, 410, intent, flags), first)
        assertEquals(first, updated)
        assertTrue(first != other)
        ActivityScenario.launch(MainActivity::class.java).use {
            first.send()
            awaitEvents("Dismissed chat Ada")
            other.send()
            awaitEvents("Dismissed chat Ada", "Dismissed chat Sam")
        }
    }

    @Test
    public fun identicalTargetsCanIntentionallyShareAToken() {
        val target = TokiTarget.broadcast(Intent(app, ChatReceiver::class.java))
        val notice = reminderNotice().copy(open = target, onDismiss = target).toAndroidNotification()
        assertEquals(notice.contentIntent, notice.deleteIntent)
    }

    @Test
    public fun notificationUsesAnExternalChannelAndAppliesPriorityOnOlderDevices() {
        val channelId = "quiet-test"
        try {
            val built = reminderNotice().copy(
                channelId = channelId,
                priority = TokiPriority.Low,
                style = TokiBigTextStyle(text = "Long reminder"),
                groupKey = "reminders",
            ).toAndroidNotification()
            assertEquals("Long reminder", built.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
            assertEquals("reminders", NotificationCompat.getGroup(built))
            if (Build.VERSION.SDK_INT >= 26) {
                assertEquals(channelId, built.channelId)
                assertNull(manager.getNotificationChannel(channelId))
                assertEquals(BlockReason.ChannelMissing, toki.getBlockReason(channelId))
                manager.createNotificationChannel(NotificationChannel(channelId, "Quiet", NotificationManager.IMPORTANCE_HIGH))
                assertEquals(PostResult.Submitted, toki.post("external-channel-test", reminderNotice().copy(channelId = channelId)))
                eventually { manager.activeNotifications.any { it.tag == "external-channel-test" } }
                assertEquals(NotificationManager.IMPORTANCE_HIGH, manager.getNotificationChannel(channelId).importance)
            } else {
                assertEquals(NotificationCompat.PRIORITY_LOW, built.priority)
            }
            assertNull(toki.getBlockReason(channelId))
        } finally {
            toki.cancel("external-channel-test")
            if (Build.VERSION.SDK_INT >= 26) manager.deleteNotificationChannel(channelId)
        }
    }

    @Test
    public fun activeNotificationsListsBothIdsForTheSameTag() {
        val key = "chat/Ada"
        if (Build.VERSION.SDK_INT < 23) {
            assertEquals(ActiveNotifications.Unsupported, toki.getActiveNotifications())
            return
        }
        fun ids() = (toki.getActiveNotifications() as ActiveNotifications.Available).entries
            .filter { it.tag == key }.map { it.id }.toSet()

        val native = app.chatNotice("Ada", 1).toAndroidNotification()
        try {
            manager.notify(key, 17, native)
            eventually { ids() == setOf(17) }
            toki.postNative(tag = key, id = 1, notification = native)
            eventually { ids() == setOf(1, 17) }
            toki.cancel(key)
            eventually { ids() == setOf(17) }
        } finally {
            toki.cancel(key)
            manager.cancel(key, 17)
        }
    }

    @Test
    public fun blankPostingKeyFailsBeforeBuildingTheNotification() {
        val failure = runCatching { toki.post(" ", reminderNotice().copy(smallIcon = 0)) }.exceptionOrNull()
        assertTrue(failure is IllegalArgumentException)
        assertEquals("Notification key must not be blank", failure?.message)
    }

    @Test
    public fun nativeOperationsAddressExistingEntriesAndPreserveOtherTags() {
        assumeTrue(Build.VERSION.SDK_INT >= 23)
        fun entries() = (toki.getActiveNotifications() as ActiveNotifications.Available).entries
            .filter { it.id == 42 }

        try {
            manager.notify(42, reminderNotice().toAndroidNotification())
            eventually { entries().any { it.tag == null } }
            val update = reminderNotice().copy(title = "Updated").toAndroidNotification()
            assertEquals(PostResult.Submitted, toki.postNative(null, 42, update))
            assertEquals(PostResult.Submitted, toki.postNative("delivery", 42, update))
            eventually {
                entries().firstOrNull { it.tag == null }
                    ?.notification?.extras?.getCharSequence(NotificationCompat.EXTRA_TITLE) == "Updated"
            }
            toki.cancelNative(null, 42)
            eventually { entries().map { it.tag } == listOf("delivery") }
        } finally {
            manager.cancel(42)
            manager.cancel("delivery", 42)
        }
    }

    @Test
    public fun catalogIncludesChannelsAndGroupsCreatedOutsideToki() {
        if (Build.VERSION.SDK_INT < 26) {
            assertEquals(ChannelCatalog.Unsupported, toki.channelCatalog())
            return
        }
        val group = NotificationChannelGroup("catalog-test-group", "Orders")
        val channel = NotificationChannel("catalog-test-channel", "Delivery", NotificationManager.IMPORTANCE_LOW)
        channel.group = group.id
        try {
            manager.createNotificationChannelGroup(group)
            manager.createNotificationChannel(channel)
            val catalog = toki.channelCatalog() as ChannelCatalog.Available
            assertEquals(group.id, catalog.channels.getValue(channel.id).groupId)
            assertEquals("Orders", catalog.groups.getValue(group.id).name.toString())
            assertEquals(listOf(channel.id), catalog.groups.getValue(group.id).channels.map { it.id })
            assertEquals(listOf(channel.id), toki.findChannelGroup(group.id)?.channels?.map { it.id })
            val snapshot = requireNotNull(toki.findChannel(channel.id))
            if (Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL > Build.VERSION_CODES_FULL.BAKLAVA) {
                assertEquals(NotificationManager.IMPORTANCE_LOW, snapshot.originalImportance)
            } else {
                assertNull(snapshot.originalImportance)
            }
        } finally {
            manager.deleteNotificationChannelGroup(group.id)
        }
    }

    @Test
    public fun diagnosisChecksConversationChannelAndFallsBackToParent() {
        assumeTrue(Build.VERSION.SDK_INT >= 30)
        val parent = NotificationChannel("conversation-audit", "Messages", NotificationManager.IMPORTANCE_DEFAULT)
        val conversation = NotificationChannel("conversation-audit-ada", "Ada", NotificationManager.IMPORTANCE_NONE)
        conversation.setConversationId(parent.id, "audit-ada")
        val builder = NotificationCompat.Builder(app, parent.id).setSmallIcon(android.R.drawable.ic_dialog_info)
        try {
            manager.createNotificationChannels(listOf(parent, conversation))
            assertEquals(conversation.id, manager.getNotificationChannel(parent.id, "audit-ada")?.id)
            assertEquals(parent.id, manager.getNotificationChannel(parent.id, "audit-sam")?.id)
            assertEquals(
                BlockReason.ChannelBlocked,
                toki.getBlockReason(parent.id, conversationId = "audit-ada"),
            )
            assertNull(toki.getBlockReason(parent.id, conversationId = "audit-sam"))
            val adaNotice = builder.setShortcutId("audit-ada").build()
            val samNotice = builder.setShortcutId("audit-sam").build()
            assertEquals(PostResult.Submitted, toki.postNative(tag = "audit-ada", id = 1, notification = adaNotice))
            assertEquals(PostResult.Submitted, toki.postNative(tag = "audit-sam", id = 1, notification = samNotice))
            eventually { manager.activeNotifications.any { it.tag == "audit-sam" } }
            assertTrue(manager.activeNotifications.none { it.tag == "audit-ada" })
        } finally {
            toki.cancel("audit-ada")
            toki.cancel("audit-sam")
            manager.deleteNotificationChannel(conversation.id)
            manager.deleteNotificationChannel(parent.id)
        }
    }

    @Test
    public fun nativeNotificationNeedsAnExistingChannel() {
        assumeTrue(Build.VERSION.SDK_INT >= 26)
        assertEquals(BlockReason.ChannelMissing, toki.getBlockReason("missing-channel"))

        val registered = app.chatNotice("Ada", 1).toAndroidNotification()
        assertEquals(PostResult.Submitted, toki.postNative(tag = "chat/Ada", id = 1, notification = registered))
    }

    private fun events(): String = app.history().getString(EVENTS, "").orEmpty()

    private fun post(chat: String, revision: Int) {
        assertEquals(PostResult.Submitted, toki.post("chat/$chat", app.chatNotice(chat, revision)))
    }

    private fun awaitEvents(vararg expected: String) {
        eventually(timeoutMillis = 15_000, description = { "Expected events ${expected.toList()}, observed: ${events()}" }) {
            val recorded = events().lines()
            expected.all { it in recorded }
        }
    }

    private fun eventually(
        timeoutMillis: Long = 5_000,
        description: () -> String = { "Expected Android to deliver the update within $timeoutMillis ms" },
        condition: () -> Boolean,
    ) {
        val deadline = SystemClock.elapsedRealtime() + timeoutMillis
        while (!condition() && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(50)
        if (!condition()) throw AssertionError(description())
    }
}
