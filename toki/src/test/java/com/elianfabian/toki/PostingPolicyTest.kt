package com.elianfabian.toki

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowNotificationManager
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter
import com.elianfabian.toki.Toki.ActiveNotifications
import com.elianfabian.toki.Toki.BlockReason
import com.elianfabian.toki.Toki.ChannelCatalog
import com.elianfabian.toki.Toki.PostResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
public class PostingPolicyTest {
    private val toki = Toki.getInstance()
    private val app: Application = RuntimeEnvironment.getApplication()
    private val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before
    public fun grantPermission() {
        TokiInitializer().create(app)
        shadowOf(manager).setNotificationsEnabled(true)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @Test
    @Config(sdk = [21, 23, 35])
    public fun activeNotificationsFlowReadsInitialStateAndRefreshesAfterPostingAndCancellation() {
        runBlocking {
            if (Build.VERSION.SDK_INT < 23) {
                assertEquals(ActiveNotifications.Unsupported, toki.activeNotifications.first())
                return@runBlocking
            }

            val channelId = "active-notifications"
            val key = "observed"
            toki.registerChannel(TokiChannel(id = channelId, name = "Active notifications"))
            val snapshots = Channel<ActiveNotifications>(capacity = Channel.UNLIMITED)
            val collector = launch { toki.activeNotifications.collect { snapshots.send(it) } }
            val results = snapshots.receiveAsFlow()
            try {
                withTimeout(5_000) {
                    val initial = results.first() as ActiveNotifications.Available
                    assertEquals(emptyList<TokiStatusBarNotification>(), initial.entries)
                    toki.post(
                        key = key,
                        notification = TokiNotification(
                            channelId = channelId,
                            smallIcon = android.R.drawable.ic_dialog_info,
                            title = "Observed notification",
                        ),
                    )
                    results.first { it is ActiveNotifications.Available && it.entries.any { entry -> entry.tag == key } }
                    toki.cancel(key)
                    results.first { it is ActiveNotifications.Available && it.entries.isEmpty() }
                }
            } finally {
                collector.cancel()
            }
        }
    }

    @Test
    @Config(sdk = [21, 26, 35])
    public fun notificationSettingsIntentsAddressTheAppAndChannel() {
        val appIntent = toki.appNotificationSettingsIntent()
        val channelIntent = toki.channelNotificationSettingsIntent("chat")

        if (Build.VERSION.SDK_INT >= 26) {
            assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, appIntent.action)
            assertEquals(app.packageName, appIntent.getStringExtra(Settings.EXTRA_APP_PACKAGE))
            assertEquals(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS, channelIntent.action)
            assertEquals(app.packageName, channelIntent.getStringExtra(Settings.EXTRA_APP_PACKAGE))
            assertEquals("chat", channelIntent.getStringExtra(Settings.EXTRA_CHANNEL_ID))
        } else {
            assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appIntent.action)
            assertEquals(Uri.parse("package:${app.packageName}"), appIntent.data)
            assertEquals(true, appIntent.filterEquals(channelIntent))
        }
        assertThrows(IllegalArgumentException::class.java) { toki.channelNotificationSettingsIntent(" ") }
    }

    @Test
    @Config(sdk = [21, 25, 26, 35])
    public fun notificationMetadataSurvivesConversionAtItsSupportedApiLevels() {
        val metadata = Bundle().apply { putString("example.recordId", "42") }
        val notice = TokiNotification(
            channelId = "chat",
            smallIcon = android.R.drawable.ic_dialog_info,
            title = "Message",
            sortKey = "003",
            localOnly = true,
            badgeIconType = TokiBadgeIconType.Small,
            settingsText = "Chat preferences",
            extras = metadata,
        )

        val built = notice.toAndroidNotification()
        metadata.putString("example.recordId", "43")
        assertEquals("42", built.extras.getString("example.recordId"))
        assertEquals("Message", built.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
        assertEquals("003", NotificationCompat.getSortKey(built))
        assertEquals(true, NotificationCompat.getLocalOnly(built))
        if (Build.VERSION.SDK_INT >= 26) {
            assertEquals(NotificationCompat.BADGE_ICON_SMALL, built.badgeIconType)
            assertEquals("Chat preferences", built.settingsText)
        } else {
            assertEquals(NotificationCompat.BADGE_ICON_NONE, NotificationCompat.getBadgeIconType(built))
            assertNull(NotificationCompat.getSettingsText(built))
        }
    }

    @Test
    @Config(sdk = [21, 23, 24, 35])
    @Suppress("DEPRECATION")
    public fun smallIconUsesTheResourceLevelAndFallsBackBeforeApi23() {
        val draft = TokiNotification(
            channelId = "chat",
            smallIcon = android.R.drawable.ic_dialog_info,
            title = "Message",
            smallIconLevel = 4,
            contentInfo = "Legacy text",
        )

        val leveled = draft.toAndroidNotification()
        assertEquals(android.R.drawable.ic_dialog_info, leveled.icon)
        assertEquals(4, leveled.iconLevel)
        assertEquals("Legacy text", leveled.extras.getCharSequence(NotificationCompat.EXTRA_INFO_TEXT))

        val withOverride = draft.copy(smallIconOverride = TokiIcon.Bitmap(
            bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888),
        )).toAndroidNotification()
        if (Build.VERSION.SDK_INT >= 23) {
            val icon = requireNotNull(withOverride.getSmallIcon())
            assertEquals(IconCompat.TYPE_BITMAP, IconCompat.createFromIcon(app, icon).type)
        } else {
            assertEquals(android.R.drawable.ic_dialog_info, withOverride.icon)
            assertEquals(4, withOverride.iconLevel)
        }
        assertEquals(0, draft.copy(smallIconLevel = null).toAndroidNotification().iconLevel)
    }

    @Test
    @Config(sdk = [21, 24, 26, 35])
    public fun timeCountAndColorizationRespectPlatformBoundaries() {
        val epochMillis = 1_700_000_000_000L
        val draft = TokiNotification(
            channelId = "chat",
            smallIcon = android.R.drawable.ic_dialog_info,
            title = "Message",
            time = TokiNotificationTime(epochMillis = epochMillis, display = TokiTimeDisplay.CountDown),
            number = 3,
            colorized = true,
        )
        val countdown = draft.toAndroidNotification()
        assertEquals(epochMillis, countdown.`when`)
        assertEquals(3, countdown.number)
        assertEquals(true, countdown.extras.getBoolean(NotificationCompat.EXTRA_SHOW_WHEN))
        assertEquals(Build.VERSION.SDK_INT >= 24, countdown.extras.getBoolean(NotificationCompat.EXTRA_SHOW_CHRONOMETER))
        assertEquals(Build.VERSION.SDK_INT >= 24, countdown.extras.getBoolean(NotificationCompat.EXTRA_CHRONOMETER_COUNT_DOWN))
        assertEquals(Build.VERSION.SDK_INT >= 26, countdown.extras.getBoolean(NotificationCompat.EXTRA_COLORIZED))

        val elapsed = draft.copy(time = TokiNotificationTime(epochMillis = epochMillis, display = TokiTimeDisplay.CountUp))
            .toAndroidNotification().extras
        assertEquals(true, elapsed.getBoolean(NotificationCompat.EXTRA_SHOW_CHRONOMETER))
        assertEquals(false, elapsed.getBoolean(NotificationCompat.EXTRA_CHRONOMETER_COUNT_DOWN))
        val hidden = draft.copy(time = TokiNotificationTime(epochMillis = epochMillis, display = TokiTimeDisplay.Hidden))
            .toAndroidNotification()
        assertEquals(epochMillis, hidden.`when`)
        assertEquals(false, hidden.extras.getBoolean(NotificationCompat.EXTRA_SHOW_WHEN))
        val timestamp = draft.copy(time = TokiNotificationTime(epochMillis = epochMillis)).toAndroidNotification().extras
        assertEquals(true, timestamp.getBoolean(NotificationCompat.EXTRA_SHOW_WHEN))
        assertEquals(false, timestamp.getBoolean(NotificationCompat.EXTRA_SHOW_CHRONOMETER))
    }

    @Test
    @Config(sdk = [21, 23, 35])
    @Suppress("DEPRECATION")
    public fun draftAppliesBasicPresentationOptions() {
        val notice = TokiNotification(
            channelId = "chat",
            smallIcon = android.R.drawable.ic_dialog_info,
            title = "Message",
            ongoing = true,
            category = Notification.CATEGORY_MESSAGE,
            color = Color.BLUE,
            subtext = "Account A",
            largeIcon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_email),
            style = TokiBigTextStyle(text = "Expanded body"),
        ).toAndroidNotification()

        assertEquals(Notification.FLAG_ONGOING_EVENT, notice.flags and Notification.FLAG_ONGOING_EVENT)
        assertEquals(Notification.CATEGORY_MESSAGE, notice.category)
        assertEquals(Color.BLUE, notice.color)
        assertEquals("Account A", notice.extras.getCharSequence(NotificationCompat.EXTRA_SUB_TEXT))
        assertEquals("Expanded body", notice.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
        if (Build.VERSION.SDK_INT >= 23) assertNotNull(notice.getLargeIcon())
        else assertNotNull(notice.largeIcon)
    }

    @Test
    @Config(sdk = [21, 24, 26, 29, 31, 35])
    public fun typedReplyResultsPreserveKeysMimeDataAndSource() {
        val text = TokiTextInput(resultKey = "text", prompt = "Reply", choices = listOf("Yes", "No"))
        val image = TokiTextInput(
            resultKey = "image", prompt = "Attach image", allowFreeFormInput = false, allowedDataTypes = setOf("image/png"),
        )
        val uri = Uri.parse("content://example.test/image")
        val delivery = Intent()
        assertNull(delivery.getTokiInputResult("missing"))
        assertEquals(TokiInputSource.FreeForm, delivery.getTokiInputSource())
        delivery.addTokiInputResult(input = image, result = TokiInputResult(data = mapOf("image/png" to uri)))
        delivery.setTokiInputSource(TokiInputSource.Choice)
        delivery.addTokiInputResult(input = text, result = TokiInputResult(text = "Yes"))

        assertEquals(TokiInputResult(text = "Yes"), delivery.getTokiInputResult("text"))
        assertEquals(TokiInputResult(data = mapOf("image/png" to uri)), delivery.getTokiInputResult("image"))
        assertEquals(TokiInputSource.Choice, delivery.getTokiInputSource())
        assertEquals(text, text.toAndroidRemoteInputCompat().toTokiTextInput())
        assertEquals(image, image.toAndroidRemoteInputCompat().toTokiTextInput())
        assertThrows(IllegalArgumentException::class.java) {
            image.copy(editChoicesBeforeSending = TokiEditChoices.Enabled).toAndroidRemoteInputCompat()
        }
    }

    @Test
    @Config(sdk = [21, 24, 26, 29, 31, 35])
    public fun builtActionsReadBackTextDataOnlyInputsAndInvisibleActions() {
        val text = TokiTextInput(
            resultKey = "text", prompt = "Reply", choices = listOf("Yes"),
            editChoicesBeforeSending = TokiEditChoices.Enabled,
            extras = Bundle().apply { putString("field", "reply") },
        )
        val image = TokiTextInput(
            resultKey = "image", prompt = "Attach image", allowFreeFormInput = false, allowedDataTypes = setOf("image/png"),
        )
        val action = TokiAction(
            id = "reply", label = "Reply", input = text, inputs = listOf(image),
            icon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_email),
            target = TokiTarget.broadcast(Intent().setClassName(app, "example.ChatReceiver")),
            semanticAction = TokiSemanticAction.Reply, authenticationRequired = true,
        )
        val draft = TokiNotification(
            channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message",
            actions = listOf(action),
            invisibleActions = listOf(action.copy(id = "car", label = "Car reply", inputs = emptyList())),
            remoteInputHistory = listOf("Earlier"),
            allowSystemGeneratedContextualActions = false,
        )

        val notification = draft.toAndroidNotification()
        val visible = notification.getTokiActions().single()
        val invisible = notification.getTokiInvisibleActions().single()
        assertEquals(TokiSemanticAction.Reply, visible.semanticAction)
        assertEquals("Car reply", invisible.label)
        assertEquals("text", invisible.inputs.single().resultKey)
        val visibleText = visible.inputs.first { it.resultKey == "text" }
        assertEquals(listOf("Yes"), visibleText.choices)
        assertEquals("reply", visibleText.extras?.getString("field"))
        assertEquals(if (Build.VERSION.SDK_INT >= 29) TokiEditChoices.Enabled else TokiEditChoices.Automatic, visibleText.editChoicesBeforeSending)
        assertEquals(image.takeIf { Build.VERSION.SDK_INT >= 26 }, visible.inputs.singleOrNull { it.resultKey == "image" })
        if (Build.VERSION.SDK_INT >= 31) {
            assertEquals(true, notification.actions.single().isAuthenticationRequired)
            assertEquals(true, visible.authenticationRequired)
        }
        if (Build.VERSION.SDK_INT >= 29) assertEquals(false, notification.allowSystemGeneratedContextualActions)
        if (Build.VERSION.SDK_INT >= 24) {
            assertEquals(listOf("Earlier"), notification.extras.getCharSequenceArray(NotificationCompat.EXTRA_REMOTE_INPUT_HISTORY)?.toList())
        }
        assertThrows(IllegalArgumentException::class.java) {
            draft.copy(actions = listOf(action.copy(inputs = listOf(text)))).toAndroidNotification()
        }
    }

    @Test
    @Config(sdk = [23, 35])
    public fun batchPreflightAndSubmissionOrderMatchSinglePosts() {
        toki.registerChannel(TokiChannel(id = "chat", name = "Chat"))
        val first = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "First")
        val last = first.copy(title = "Updated")
        val entries = listOf(Toki.Post(key = "batch", notification = first), Toki.Post(key = "batch", notification = last))
        fun activeEntries() = (toki.getActiveNotifications() as ActiveNotifications.Available).entries
        for (invalid in listOf(
            Toki.Post(key = " ", notification = first),
            Toki.Post(key = "bad", notification = first.copy(smallIcon = 0)),
        )) {
            assertThrows(IllegalArgumentException::class.java) { toki.postAll(entries + invalid) }
            assertEquals(emptyList<Int>(), activeEntries().filter { it.tag == "batch" }.map { it.id })
        }

        assertEquals(listOf(PostResult.Submitted, PostResult.Submitted), toki.postAll(entries))
        val updated = activeEntries().single { it.tag == "batch" && it.id == 1 }
        assertEquals("Updated", updated.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
        assertEquals(listOf(PostResult.Submitted), toki.postAllNative(
            listOf(Toki.NativePost(tag = null, id = 30, notification = first.toAndroidNotification())),
        ))
        val untagged = activeEntries().single { it.tag == null && it.id == 30 }
        assertEquals("First", untagged.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
        assertEquals(emptyList<PostResult>(), toki.postAll(emptyList()))
    }

    @Test
    @Config(sdk = [21, 23, 29, 31, 35])
    public fun actionOptionsReachAndroidAndPreserveReplyInput() {
        val broadcast = Intent().setClassName(app, "example.ChatReceiver")
        val action = TokiAction(
            id = "reply",
            label = "Reply",
            target = TokiTarget.broadcast(broadcast),
            input = TokiTextInput(resultKey = "reply", prompt = "Reply"),
            icon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_email),
            semanticAction = TokiSemanticAction.Reply,
            allowGeneratedReplies = false,
            isContextual = true,
            authenticationRequired = true,
            showsUserInterface = false,
            extras = Bundle().apply { putString("source", "chat") },
        )
        val draft = TokiNotification(
            channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message", actions = listOf(action),
        )
        val notification = draft.toAndroidNotification()
        val built = requireNotNull(NotificationCompat.getAction(notification, 0))
        assertEquals(android.R.drawable.ic_dialog_email, built.iconCompat?.resId)
        assertEquals(NotificationCompat.Action.SEMANTIC_ACTION_REPLY, built.semanticAction)
        assertEquals(false, built.allowGeneratedReplies)
        assertEquals(false, built.showsUserInterface)
        assertEquals("chat", built.extras.getString("source"))
        assertEquals("reply", built.remoteInputs?.single()?.resultKey)
        if (Build.VERSION.SDK_INT >= 29) assertEquals(true, notification.actions.single().isContextual)
        if (Build.VERSION.SDK_INT >= 31) assertEquals(true, notification.actions.single().isAuthenticationRequired)
        assertThrows(IllegalArgumentException::class.java) {
            draft.copy(actions = listOf(action.copy(icon = null))).toAndroidNotification()
        }
    }

    @Test
    @Config(sdk = [21, 26, 35])
    public fun channelBatchValidatesBeforeRegisteringGroupsAndChannels() {
        val group = TokiChannelGroup(id = "social", name = "Social")
        val chat = TokiChannel(id = "chat", name = "Chat", groupId = group.id)
        val other = TokiChannel(id = "other", name = "Other")
        assertThrows(IllegalArgumentException::class.java) {
            toki.registerChannels(channels = listOf(chat, other.copy(name = " ")), groups = listOf(group))
        }
        assertNull(toki.findChannel("chat"))
        assertNull(toki.findChannelGroup(group.id))

        if (Build.VERSION.SDK_INT >= 26) {
            assertThrows(IllegalArgumentException::class.java) {
                toki.registerChannels(channels = listOf(chat, other.copy(groupId = "missing")), groups = listOf(group))
            }
            assertNull(toki.findChannelGroup(group.id))
            assertNull(toki.findChannel("chat"))
        }

        toki.registerChannels(channels = listOf(chat, other), groups = listOf(group))
        toki.registerChannels(channels = listOf(chat.copy(name = "Renamed")))
        toki.registerChannelGroups(groups = listOf(TokiChannelGroup(id = "work", name = "Work")))
        if (Build.VERSION.SDK_INT >= 26) {
            assertEquals(group.id, toki.findChannel("chat")?.groupId)
            assertEquals("Renamed", toki.findChannel("chat")?.name)
            assertEquals("Other", toki.findChannel("other")?.name)
            assertEquals("Work", toki.findChannelGroup("work")?.name)
        } else {
            assertNull(toki.findChannel("chat"))
            assertNull(toki.findChannelGroup(group.id))
        }
    }

    @Test
    @Config(sdk = [21, 26, 35])
    public fun compatBatchPreservesAdvancedChannelOptions() {
        val group = NotificationChannelGroupCompat.Builder("calls").setName("Calls").build()
        val channel = NotificationChannelCompat.Builder("voice", NotificationManager.IMPORTANCE_HIGH)
            .setName("Voice")
            .setGroup(group.id)
            .setShowBadge(false)
            .setVibrationPattern(longArrayOf(0, 100))
            .build()
        val invalid = NotificationChannelCompat.Builder("invalid", NotificationManager.IMPORTANCE_DEFAULT).build()
        assertThrows(IllegalArgumentException::class.java) {
            toki.registerChannelsCompat(channels = listOf(channel, invalid), groups = listOf(group))
        }
        assertNull(toki.findChannelGroup(group.id))
        toki.registerChannelsCompat(channels = listOf(channel), groups = listOf(group))

        if (Build.VERSION.SDK_INT >= 26) {
            val snapshot = requireNotNull(toki.findChannel(channel.id))
            assertEquals(group.id, snapshot.groupId)
            assertEquals(false, snapshot.canShowBadge)
            assertArrayEquals(longArrayOf(0, 100), snapshot.vibrationPattern)
        } else {
            assertNull(toki.findChannel(channel.id))
        }
    }

    @Test
    @Config(sdk = [26, 29, 30, 31, 33, 35])
    public fun channelSnapshotKeepsSettingsAndApiAvailability() {
        val sound = Uri.parse("content://example.test/tone")
        val audio = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
        val native = NotificationChannel("chat", "Chat", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(sound, audio)
            vibrationPattern = longArrayOf(0, 100, 50, 100)
            enableLights(true)
            lightColor = Color.BLUE
            setShowBadge(false)
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            if (Build.VERSION.SDK_INT >= 30) setConversationId("parent", "ada")
            if (Build.VERSION.SDK_INT >= 33) setBlockable(true)
        }
        val snapshot = TokiRegisteredChannel(native = native)

        assertEquals(sound, snapshot.sound)
        assertEquals(audio, snapshot.audioAttributes)
        assertEquals(true, snapshot.vibrationEnabled)
        snapshot.vibrationPattern?.set(1, 999)
        assertArrayEquals(longArrayOf(0, 100, 50, 100), snapshot.vibrationPattern)
        if (Build.VERSION.SDK_INT >= 35) assertNotNull(snapshot.vibrationEffect) else assertNull(snapshot.vibrationEffect)
        assertEquals(true, snapshot.lightsEnabled)
        assertEquals(Color.BLUE, snapshot.lightColor)
        assertEquals(false, snapshot.canShowBadge)
        assertEquals(true, snapshot.canBypassDnd)
        assertEquals(Notification.VISIBILITY_PRIVATE, snapshot.lockscreenVisibility)
        assertEquals(false.takeIf { Build.VERSION.SDK_INT >= 29 }, snapshot.hasUserSetImportance)
        assertEquals(false.takeIf { Build.VERSION.SDK_INT >= 30 }, snapshot.hasUserSetSound)
        assertEquals("ada".takeIf { Build.VERSION.SDK_INT >= 30 }, snapshot.conversationId)
        assertEquals("parent".takeIf { Build.VERSION.SDK_INT >= 30 }, snapshot.parentChannelId)
        assertEquals(false.takeIf { Build.VERSION.SDK_INT >= 30 }, snapshot.isImportantConversation)
        assertEquals(true.takeIf { Build.VERSION.SDK_INT >= 31 }, snapshot.isConversation)
        assertEquals(false.takeIf { Build.VERSION.SDK_INT >= 31 }, snapshot.isDemoted)
        assertEquals(true.takeIf { Build.VERSION.SDK_INT >= 33 }, snapshot.isBlockable)
        assertNull(snapshot.originalImportance)
    }

    @Test
    @Config(sdk = [21, 26, 27, 28, 35])
    public fun directLookupsReadRegisteredChannelsAndGroups() {
        assertThrows(IllegalArgumentException::class.java) { toki.findChannel(" ") }
        assertThrows(IllegalArgumentException::class.java) { toki.findChannelGroup(" ") }
        assertNull(toki.findChannel("unknown"))
        assertNull(toki.findChannelGroup("unknown"))
        if (Build.VERSION.SDK_INT < 26) return

        val group = NotificationChannelGroup("social", "Social")
        manager.createNotificationChannelGroup(group)
        manager.createNotificationChannel(NotificationChannel("chat", "Chat", NotificationManager.IMPORTANCE_HIGH).apply {
            setGroup(group.id)
        })

        assertEquals(group.id, toki.findChannel("chat")?.groupId)
        assertEquals("Social", toki.findChannelGroup(group.id)?.name)
        val catalog = toki.channelCatalog() as ChannelCatalog.Available
        assertEquals(listOf("chat"), catalog.groups.getValue(group.id).channels.map { it.id })
        if (Build.VERSION.SDK_INT < 28) {
            assertEquals(listOf("chat"), toki.findChannelGroup(group.id)?.channels?.map { it.id })
        }
        toki.deleteChannelGroup(group.id)
        assertNull(toki.findChannelGroup(group.id))
        assertNull(toki.findChannel("chat"))
    }

    @Test
    @Config(sdk = [21, 35])
    public fun bigTextAndInboxUseOnlyTheSelectedTemplate() {
        val draft = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Chat")
        val bigText = draft.copy(style = TokiBigTextStyle(
            text = "Expanded body", expandedTitle = "Expanded chat", summary = "One update",
        )).toAndroidNotification().extras
        val inbox = draft.copy(style = TokiInboxStyle(
            lines = listOf("First", "Second"), expandedTitle = "Inbox", summary = "Two updates",
        )).toAndroidNotification().extras

        assertEquals("Expanded body", bigText.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
        assertEquals("Expanded chat", bigText.getCharSequence(NotificationCompat.EXTRA_TITLE_BIG))
        assertEquals("One update", bigText.getCharSequence(NotificationCompat.EXTRA_SUMMARY_TEXT))
        assertNull(bigText.getCharSequenceArray(NotificationCompat.EXTRA_TEXT_LINES))
        assertEquals(listOf("First", "Second"), inbox.getCharSequenceArray(NotificationCompat.EXTRA_TEXT_LINES)?.toList())
        assertEquals("Inbox", inbox.getCharSequence(NotificationCompat.EXTRA_TITLE_BIG))
        assertEquals("Two updates", inbox.getCharSequence(NotificationCompat.EXTRA_SUMMARY_TEXT))
        assertNull(inbox.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
    }

    @Test
    @Config(sdk = [21, 23, 29, 31, 35])
    public fun bigPictureUsesBitmapFallbackAndApi31Options() {
        val picture = TokiIcon.Resource(id = android.R.drawable.ic_dialog_email)
        val style = TokiBigPictureStyle(
            picture = picture,
            expandedTitle = "Expanded picture",
            summary = "One image",
            expandedLargeIcon = picture,
            contentDescription = "An envelope",
            showWhenCollapsed = true,
        )
        val draft = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Chat", style = style)
        val extras = draft.toAndroidNotification().extras

        assertEquals("Expanded picture", extras.getCharSequence(NotificationCompat.EXTRA_TITLE_BIG))
        assertEquals("One image", extras.getCharSequence(NotificationCompat.EXTRA_SUMMARY_TEXT))
        assertNotNull(extras.getParcelable<android.os.Parcelable>(NotificationCompat.EXTRA_LARGE_ICON_BIG))
        if (Build.VERSION.SDK_INT >= 31) {
            assertNotNull(extras.getParcelable<Icon>(NotificationCompat.EXTRA_PICTURE_ICON))
            assertEquals("An envelope", extras.getCharSequence(NotificationCompat.EXTRA_PICTURE_CONTENT_DESCRIPTION))
            assertEquals(true, extras.getBoolean(NotificationCompat.EXTRA_SHOW_BIG_PICTURE_WHEN_COLLAPSED))
        } else {
            assertNotNull(extras.getParcelable<Bitmap>(NotificationCompat.EXTRA_PICTURE))
            assertNull(extras.getCharSequence(NotificationCompat.EXTRA_PICTURE_CONTENT_DESCRIPTION))
            assertEquals(false, extras.getBoolean(NotificationCompat.EXTRA_SHOW_BIG_PICTURE_WHEN_COLLAPSED))
        }
        assertThrows(IllegalArgumentException::class.java) { style.copy(hideLargeIconWhenExpanded = true) }
    }

    @Test
    @Config(sdk = [21, 24, 26, 28, 35])
    public fun messagingReadbackPreservesHistoryAttachmentsAndExtras() {
        val attachment = TokiMessageAttachment(mimeType = "image/png", uri = Uri.parse("content://test/image"))
        val historic = TokiMessage(text = "Earlier", timestamp = 1L, sender = null)
        val style = TokiMessagingStyle(
            user = TokiPerson(name = "You"),
            messages = listOf(TokiMessage(
                text = "Ada shared an image",
                timestamp = 2L,
                sender = TokiPerson(name = "Ada"),
                attachment = attachment,
                extras = Bundle().apply { putString("messageId", "42") },
            )),
            conversationTitle = "Chat",
            isGroupConversation = true,
            historicMessages = listOf(historic),
        )
        val draft = TokiNotification(
            channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Chat", style = style,
        )

        assertSame(style, draft.getMessagingStyle())
        val snapshot = draft.toAndroidNotification()
        val readback = requireNotNull(snapshot.getMessagingStyle())
        assertEquals(style.user, readback.user)
        assertEquals("Chat", readback.conversationTitle)
        assertEquals(true, readback.isGroupConversation)
        assertEquals(listOf(historic), readback.historicMessages)
        val message = readback.messages.single()
        assertEquals(style.messages.single().copy(extras = null), message.copy(extras = null))
        assertEquals("42", message.extras?.getString("messageId"))
        assertNull(draft.copy(style = null).toAndroidNotification().getMessagingStyle())
    }

    @Test
    @Config(sdk = [21, 24, 25, 28, 35])
    public fun messagingPreservesPersonMetadataAndLocalSender() {
        val sender = TokiPerson(
            name = "Ada",
            icon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_info),
            uri = "tel:5550100",
            key = "ada",
            isBot = true,
            isImportant = true,
        )
        val notice = TokiNotification(
            channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message",
            style = TokiMessagingStyle(
                user = TokiPerson(name = "You"),
                messages = listOf(TokiMessage(text = "Hi", timestamp = 1L, sender = sender), TokiMessage(text = "Hello", timestamp = 2L, sender = null)),
            ),
        )

        val notification = notice.toAndroidNotification()
        val style = requireNotNull(NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification))
        assertEquals("You", style.user.name)
        val recovered = requireNotNull(style.messages.first().person).toTokiPerson()
        assertEquals(sender.copy(icon = null), recovered.copy(icon = null))
        assertEquals(android.R.drawable.ic_dialog_info, recovered.icon?.toAndroidIconCompat(app)?.resId)
        assertEquals("android", recovered.icon?.toAndroidIconCompat(app)?.resPackage)
        assertNull(style.messages.last().person)

        val fromBundle = TokiPerson.fromBundle(sender.toBundle(app))
        assertEquals(sender.copy(icon = null), fromBundle.copy(icon = null))
        assertEquals(android.R.drawable.ic_dialog_info, fromBundle.icon?.toAndroidIconCompat(app)?.resId)
    }

    @Test
    @Config(sdk = [21, 35])
    public fun wrappedAndroidXIconRetainsItsConfiguration() {
        val original = IconCompat.createWithContentUri("content://example.test/avatar").setTint(0xFF00FF00.toInt())

        assertSame(original, TokiIcon.fromAndroidXIcon(icon = original).toAndroidIconCompat(app))
    }

    @Test
    @Config(sdk = [21, 35])
    @Suppress("DEPRECATION")
    public fun iconSourcesAndTintRoundTripThroughAndroidX() {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val uri = Uri.parse("content://example.test/avatar")
        val colors = ColorStateList(arrayOf(intArrayOf(android.R.attr.state_pressed), intArrayOf()), intArrayOf(Color.RED, Color.BLUE))
        val tint = TokiIcon.Tint(colors = colors, mode = PorterDuff.Mode.MULTIPLY)
        val data = byteArrayOf(1, 2, 3, 4)
        val encoded = TokiIcon.Data(data = data, offset = 1, length = 2, tint = tint)
        data[1] = 0
        assertArrayEquals(byteArrayOf(1, 2, 3, 4), encoded.data)
        assertThrows(IllegalArgumentException::class.java) {
            TokiIcon.Data(data = data, offset = 3, length = 2)
        }

        val resource = TokiIcon.Resource(id = android.R.drawable.ic_dialog_info, tint = TokiIcon.Tint(color = Color.RED))
        assertNotNull(resource.loadDrawable(app))
        val roundTrip = requireNotNull(TokiIcon.fromBundle(encoded.toBundle(app))).toAndroidIconCompat(app)
        val actual = roundTrip.toBundle()
        val expected = IconCompat.createWithData(byteArrayOf(1, 2, 3, 4), 1, 2)
            .setTintList(colors).setTintMode(PorterDuff.Mode.MULTIPLY).toBundle()
        assertEquals(expected.keySet(), actual.keySet())
        expected.keySet().forEach { key ->
            val value = expected.get(key)
            if (value is ByteArray) assertArrayEquals(value, actual.getByteArray(key))
            else assertEquals(value, actual.get(key))
        }
        assertEquals(IconCompat.TYPE_BITMAP, TokiIcon.Bitmap(bitmap = bitmap).toAndroidIconCompat(app).type)
        assertEquals(IconCompat.TYPE_ADAPTIVE_BITMAP, TokiIcon.Bitmap(bitmap = bitmap, adaptive = true).toAndroidIconCompat(app).type)
        assertEquals(IconCompat.TYPE_URI, TokiIcon.ContentUri(uri = uri).toAndroidIconCompat(app).type)
        assertEquals(uri, TokiIcon.ContentUri(uri = uri, adaptive = true).toAndroidIconCompat(app).uri)
    }

    @Test
    @Config(sdk = [28, 29, 35])
    public fun adaptiveUriWorksInMessagingAndBubbles() {
        val uri = Uri.parse("content://example.test/avatar")
        val output = ByteArrayOutputStream()
        Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, output)
        val bytes = output.toByteArray()
        shadowOf(app.contentResolver).registerInputStreamSupplier(uri) { bytes.inputStream() }
        val icon = TokiIcon.ContentUri(uri = uri, adaptive = true)
        val user = TokiPerson(name = "You", icon = icon)
        val draft = TokiNotification(
            channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message",
            style = TokiMessagingStyle(user = user, messages = emptyList()),
            bubble = TokiBubble(
                shortcutId = "chat", activityIntent = Intent().setClassName(app, "example.ChatActivity"), icon = icon,
            ),
        )

        val notification = draft.toAndroidNotification()
        assertNotNull(NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)?.user?.icon)
        if (Build.VERSION.SDK_INT >= 29) assertNotNull(notification.bubbleMetadata?.icon)
        assertEquals(IconCompat.TYPE_URI_ADAPTIVE_BITMAP, TokiPerson.fromBundle(user.toBundle(app)).icon?.toAndroidIconCompat(app)?.type)
    }

    @Test
    @Config(sdk = [28, 35])
    public fun personConvertsToFrameworkType() {
        val person = TokiPerson(
            name = "Ada",
            icon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_info),
            key = "ada",
            isImportant = true,
        ).toAndroidPerson(app)

        assertEquals("Ada", person.name)
        assertEquals("ada", person.key)
        assertEquals(true, person.isImportant)
        assertEquals(android.R.drawable.ic_dialog_info, person.icon?.resId)
        assertEquals("android", person.icon?.resPackage)
        val imported = TokiIcon.fromAndroidIcon(icon = requireNotNull(person.icon), context = app).toAndroidIcon(app)
        assertEquals(Icon.TYPE_RESOURCE, imported.type)
        assertEquals(android.R.drawable.ic_dialog_info, imported.resId)
    }

    @Test
    @Config(sdk = [26, 35])
    public fun expiryIsCarriedIntoTheAndroidNotification() {
        val notice = TokiNotification(
            channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message", expiresAfter = 30.seconds,
        )

        assertEquals(30_000L, notice.toAndroidNotification().timeoutAfter)
        assertEquals(0L, notice.copy(expiresAfter = null).toAndroidNotification().timeoutAfter)
    }

    @Test
    @Config(sdk = [25])
    public fun notificationWithExpiryCanBeBuiltBeforeApi26() {
        val notice = TokiNotification(
            channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message", expiresAfter = 30.seconds,
        )

        assertEquals("Message", notice.toAndroidNotification().extras.getCharSequence(Notification.EXTRA_TITLE))
    }

    @Test
    public fun expiryRejectsInvalidDurations() {
        val notice = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message")

        for (invalid in listOf(Duration.ZERO, (-1).seconds, Duration.INFINITE)) {
            assertThrows(IllegalArgumentException::class.java) { notice.copy(expiresAfter = invalid) }
        }
    }

    @Test
    public fun permissionIsCheckedBeforeChannelExistence() {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertBlocked(BlockReason.PermissionRequired)
    }

    @Test
    public fun postingStillCallsAndroidWhenTheDiagnosticReportsMissingPermission() {
        toki.registerChannel(TokiChannel(id = "chat", name = "Chat"))
        val notice = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Message")
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        assertEquals(BlockReason.PermissionRequired, toki.getBlockReason(notice.channelId))
        assertEquals(PostResult.Submitted, toki.post("chat", notice))
        // Robolectric records the notify call. Android decides whether to display it.
        assertEquals(1, manager.activeNotifications.count { it.tag == "chat" })
    }

    @Test
    public fun appBlockIsCheckedBeforeChannelExistence() {
        shadowOf(manager).setNotificationsEnabled(false)
        assertBlocked(BlockReason.AppBlocked)
    }

    @Test
    public fun channelWithZeroImportanceIsBlocked() {
        manager.createNotificationChannel(NotificationChannel("chat", "Chat", NotificationManager.IMPORTANCE_NONE))
        assertBlocked(BlockReason.ChannelBlocked)
    }

    @Test
    @Config(sdk = [28, 35])
    public fun blockedGroupPreventsPostingToEnabledChannel() {
        val group = NotificationChannelGroup("messages", "Messages")
        // Android Settings owns this flag. Model the user's choice in the JVM framework.
        ReflectionHelpers.callInstanceMethod<Unit>(
            group,
            "setBlocked",
            ClassParameter.from(Boolean::class.javaPrimitiveType, true),
        )
        manager.createNotificationChannelGroup(group)
        toki.registerChannel(TokiChannel(id = "chat", name = "Chat", groupId = group.id))
        val catalog = toki.channelCatalog() as ChannelCatalog.Available
        assertEquals(true, catalog.groups.getValue(group.id).isBlocked)
        assertBlocked(BlockReason.GroupBlocked)
    }

    @Test
    @Config(sdk = [21])
    public fun olderDevicesAcceptGroupsAndReportInspectionAsUnsupported() {
        toki.registerChannelGroup(TokiChannelGroup(id = "social", name = "Social"))
        toki.registerChannel(TokiChannel(id = "chat", name = "Chat", groupId = "social"))
        assertEquals(ChannelCatalog.Unsupported, toki.channelCatalog())
        assertEquals(ActiveNotifications.Unsupported, toki.getActiveNotifications())
        assertEquals(ActiveNotifications.Unsupported, toki.getActiveNotifications(includeDelegated = true))
        assertNull(toki.findConversationChannel("chat", "ada"))
        val capabilities = toki.presentationCapabilities()
        assertNull(capabilities.bubblesEnabled)
        assertNull(capabilities.bubblePreference)
        assertEquals(false, capabilities.canPostPromotedNotifications)
    }

    @Test
    @Config(sdk = [23, 24, 29, 30])
    public fun statusBarSnapshotDistinguishesAppGroupingFromAndroidGrouping() {
        fun snapshot(appGroup: String?, overrideGroup: String?): TokiStatusBarNotification {
            val notice = NotificationCompat.Builder(app, "chat")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setGroup(appGroup)
                .build()
            @Suppress("DEPRECATION")
            val entry = StatusBarNotification(
                app.packageName, app.packageName, 1, "chat", 12345, 0, 0,
                notice, android.os.Process.myUserHandle(), 0L,
            )
            if (Build.VERSION.SDK_INT >= 24) entry.overrideGroupKey = overrideGroup
            return TokiStatusBarNotification(androidEntry = entry)
        }

        val appGrouped = snapshot(appGroup = "conversation", overrideGroup = null)
        val systemGrouped = snapshot(appGroup = null, overrideGroup = "system-group")
        val ungrouped = snapshot(appGroup = null, overrideGroup = null)
        assertEquals(if (Build.VERSION.SDK_INT >= 29) 12345 else null, systemGrouped.uid)
        assertEquals(if (Build.VERSION.SDK_INT >= 24) "system-group" else null, systemGrouped.overrideGroupKey)
        assertEquals(if (Build.VERSION.SDK_INT >= 24) true else null, systemGrouped.isGroup)
        assertEquals(if (Build.VERSION.SDK_INT >= 24) false else null, ungrouped.isGroup)
        assertEquals(if (Build.VERSION.SDK_INT >= 30) true else null, appGrouped.isAppGroup)
        assertEquals(if (Build.VERSION.SDK_INT >= 30) false else null, systemGrouped.isAppGroup)
    }

    @Test
    @Config(sdk = [23])
    public fun snapshotIncludesNativeEntriesAndCancellationMatchesTheExactKey() {
        fun entries() = (toki.getActiveNotifications() as ActiveNotifications.Available).entries
        fun keys() = entries().map { it.tag to it.id }.toSet()

        assertEquals(emptySet<Pair<String?, Int>>(), keys())
        val notice = NotificationCompat.Builder(app, "chat").setSmallIcon(android.R.drawable.ic_dialog_info).build()
        val legacy = null to 42
        val tagged = "chat" to 42
        notice.extras.putString("sample.metadata", "legacy")
        manager.notify(42, notice)
        manager.notify("chat", 42, notice)
        assertEquals(setOf(legacy, tagged), keys())
        val entry = entries().single { it.tag == null && it.id == 42 }
        assertNull(entry.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
        assertEquals("legacy", entry.notification.extras.getString("sample.metadata"))
        val unfiltered = toki.getActiveNotifications(includeDelegated = true) as ActiveNotifications.Available
        assertEquals(keys(), unfiltered.entries.map { it.tag to it.id }.toSet())
        toki.cancelNative(null, 42)
        assertEquals(setOf(tagged), keys())
    }

    @Test
    public fun explicitIdOneUpdatesDefaultAndOtherIdsRemainIndependent() {
        toki.registerChannel(TokiChannel(id = "chat", name = "Chat"))
        val notice = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "First")
        assertEquals(PostResult.Submitted, toki.post("chat", notice))
        assertEquals(PostResult.Submitted, toki.post("chat", notice.copy(title = "Updated"), id = 1))
        assertEquals(PostResult.Submitted, toki.post("chat", notice.copy(title = "Second"), id = 2))

        fun chatEntries() = (toki.getActiveNotifications() as ActiveNotifications.Available).entries
            .filter { it.tag == "chat" }

        val entries = chatEntries()
        assertEquals(setOf(1, 2), entries.map { it.id }.toSet())
        assertEquals("Updated", entries.single { it.id == 1 }.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
        toki.cancelNative(tag = "chat", id = 2)
        assertEquals(listOf(1), chatEntries().map { it.id })
    }

    @Test
    @Config(sdk = [35], shadows = [DelegatedNotificationManager::class])
    public fun delegatedEntryWithSameIdentityRemainsVisibleOnlyInFullSnapshot() {
        val notice = NotificationCompat.Builder(app, "chat").setSmallIcon(android.R.drawable.ic_dialog_info).build()
        val key = "chat" to 42
        manager.notify(key.first, key.second, notice)
        fun owners(snapshot: ActiveNotifications) =
            (snapshot as ActiveNotifications.Available).entries.map { it.packageName }

        assertEquals(listOf(app.packageName), owners(toki.getActiveNotifications()))
        val full = toki.getActiveNotifications(includeDelegated = true) as ActiveNotifications.Available
        assertEquals(listOf("other.app", app.packageName), owners(full))
        assertEquals(app.packageName, full.entries.first().postingPackageName)
        assertEquals(android.os.Process.myUserHandle(), full.entries.first().user)
        assertEquals(listOf(key, key), full.entries.map { it.tag to it.id })
        assertEquals(2, full.entries.map { it.systemKey }.toSet().size)
        val delegated = full.entries.first().toAndroidStatusBarNotification()
        assertEquals("other.app", delegated.packageName)
        assertEquals(key.first, delegated.tag)
        assertEquals(key.second, delegated.id)
        toki.cancelNative(key.first, key.second)
        assertEquals(emptyList<String>(), owners(toki.getActiveNotifications()))
        assertEquals(listOf("other.app"), owners(toki.getActiveNotifications(includeDelegated = true)))
    }

    @Test
    @Config(sdk = [26])
    public fun catalogReadsGroupedChannelsFromTokiAndroidXAndAndroid() {
        toki.registerChannelGroup(TokiChannelGroup(id = "social", name = "Social"))
        toki.registerChannel(TokiChannel(id = "chat", name = "Chat", groupId = "social"))
        val advanced = NotificationChannelCompat.Builder("calls", NotificationManager.IMPORTANCE_HIGH)
            .setName("Calls").setGroup("social").setVibrationEnabled(true).build()
        toki.registerChannel(advanced)
        manager.createNotificationChannel(NotificationChannel("native", "Native", NotificationManager.IMPORTANCE_LOW))

        val catalog = toki.channelCatalog() as ChannelCatalog.Available
        assertNull(catalog.groups.getValue("social").isBlocked)
        assertEquals("Social", catalog.groups.getValue("social").toAndroidNotificationChannelGroup().name)
        assertEquals("social", catalog.channels.getValue("chat").groupId)
        assertEquals("social", catalog.channels.getValue("calls").groupId)
        assertEquals(true, catalog.channels.getValue("calls").vibrationEnabled)
        assertEquals(true, catalog.channels.getValue("calls").toAndroidNotificationChannel().shouldVibrate())
        assertEquals("Native", catalog.channels.getValue("native").name)
        val builder = NotificationCompat.Builder(app, "chat").setSmallIcon(android.R.drawable.ic_dialog_info)
        assertEquals(PostResult.Submitted, toki.postNative(tag = "compat", id = 1, notification = builder.build()))
        toki.deleteChannel("native")
        toki.deleteChannelGroup("social")
        val remaining = toki.channelCatalog() as ChannelCatalog.Available
        assertEquals(emptySet<String>(), remaining.groups.keys)
        assertEquals(emptySet<String>(), remaining.channels.keys)
    }

    @Test
    public fun constructorOptionsAndProgressUpdatesAreApplied() {
        val spec = TokiNotification(
            channelId = "downloads",
            smallIcon = android.R.drawable.ic_dialog_info,
            title = "Map",
            progress = TokiProgress.Determinate(value = 60),
            style = TokiBigTextStyle(text = "Offline map"),
            groupKey = "downloads",
            onlyAlertOnce = true,
        )
        val first = spec.toAndroidNotification()
        assertEquals(60, first.extras.getInt(NotificationCompat.EXTRA_PROGRESS))
        assertEquals(100, first.extras.getInt(NotificationCompat.EXTRA_PROGRESS_MAX))
        assertEquals("Offline map", first.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
        assertEquals("downloads", first.group)
        assertEquals(true, first.flags and android.app.Notification.FLAG_ONLY_ALERT_ONCE != 0)

        val second = spec.copy(progress = TokiProgress.Indeterminate, groupKey = null).toAndroidNotification()
        assertEquals(true, second.extras.getBoolean(NotificationCompat.EXTRA_PROGRESS_INDETERMINATE))
        assertNull(second.group)
    }

    @Test
    public fun diagnosisChecksTheEffectiveConversationChannel() {
        val parent = NotificationChannel("messages", "Messages", NotificationManager.IMPORTANCE_DEFAULT)
        val conversation = NotificationChannel("ada", "Ada", NotificationManager.IMPORTANCE_NONE).apply {
            setConversationId(parent.id, "chat/ada")
        }
        manager.createNotificationChannels(listOf(parent, conversation))
        assertNull(toki.getBlockReason(parent.id))
        assertEquals(conversation.id, toki.findConversationChannel(parent.id, "chat/ada")?.id)
        assertEquals(BlockReason.ChannelBlocked, toki.getBlockReason(parent.id, conversationId = "chat/ada"))
    }

    @Test
    @Config(sdk = [21, 35])
    public fun presentationOptionsSetTheSummaryAndLockScreenContent() {
        val draft = TokiNotification(channelId = "sample", smallIcon = android.R.drawable.ic_dialog_info, title = "Private")
        val notification = draft.copy(
            autoCancel = true,
            silent = true,
            visibility = TokiVisibility.Secret,
            groupKey = "sample-group",
            groupSummary = true,
            groupAlertBehavior = TokiGroupAlertBehavior.Summary,
            publicVersion = draft.copy(title = "New message"),
        ).toAndroidNotification()

        assertEquals(Notification.VISIBILITY_SECRET, notification.visibility)
        assertEquals("New message", notification.publicVersion.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
        assertEquals("sample-group", notification.group)
        assertEquals(true, notification.flags and Notification.FLAG_GROUP_SUMMARY != 0)
        assertEquals(true, notification.flags and Notification.FLAG_AUTO_CANCEL != 0)
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            assertEquals(Notification.GROUP_ALERT_CHILDREN, notification.groupAlertBehavior)
        }
    }

    private fun assertBlocked(reason: BlockReason) {
        assertEquals(reason, toki.getBlockReason("chat"))
    }
}

/** Model the extra entry returned by Android when this app posts as another package. */
@Implements(NotificationManager::class)
public class DelegatedNotificationManager : ShadowNotificationManager() {
    @Suppress("DEPRECATION")
    @Implementation
    public override fun getActiveNotifications(): Array<StatusBarNotification> {
        val app: Application = RuntimeEnvironment.getApplication()
        val delegated = StatusBarNotification(
            "other.app", app.packageName, 42, "chat", 0, 0, 0,
            android.app.Notification(), android.os.Process.myUserHandle(), 0L,
        )
        return arrayOf(delegated, *super.getActiveNotifications())
    }
}
