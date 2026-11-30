package com.elianfabian.toki.sample

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.KeyEvent
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.elianfabian.toki.Toki
import com.elianfabian.toki.getMessagingStyle
import com.elianfabian.toki.toAndroidNotification
import com.elianfabian.toki.TokiTarget
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
public class PlaygroundTest {
    private val toki = Toki.getInstance()
    @get:Rule
    public val compose = createAndroidComposeRule<MainActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = instrumentation.targetContext
    private val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before
    public fun setup() {
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(
                app.packageName, Manifest.permission.POST_NOTIFICATIONS,
            )
        }
        clear()
    }

    @After
    public fun clear() {
        toki.cancel("reminder")
        toki.cancel("composer")
        toki.cancelNative(tag = "composer", id = 2)
        toki.cancel("test-message")
        toki.cancel("chat/Ada")
        toki.cancel("bubble/Ada")
        sampleChats.forEach { toki.cancel("group/$it") }
        toki.cancel("group/summary")
        app.history().edit().remove(EVENTS).commit()
    }

    @Test
    public fun playgroundPostsGroupBatchAndComposerIncludesAction() {
        assumeTrue(Build.VERSION.SDK_INT >= 23)
        compose.onNodeWithText("Post a group with summary").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            val group = manager.activeNotifications.filter { it.tag?.startsWith("group/") == true }
            val summary = group.singleOrNull { it.tag == "group/summary" } ?: return@waitUntil false
            val isSummary = summary.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0
            // Android 6 can remove the children when it posts their summary.
            isSummary && (Build.VERSION.SDK_INT < 24 || sampleChats.all { chat ->
                group.any {
                    it.tag == "group/$chat" && it.notification.group == summary.notification.group
                }
            })
        }
        compose.onNodeWithText("Build a notification").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Include open action").performScrollTo().performClick()
        compose.onNodeWithText("Post or update").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            val notification = manager.activeNotifications.firstOrNull { it.tag == "composer" }?.notification
                ?: return@waitUntil false
            val action = notification.actions?.singleOrNull() ?: return@waitUntil false
            action.title == "Open" && action.getIcon() != null &&
                (Build.VERSION.SDK_INT < 31 || action.isAuthenticationRequired)
        }
    }

    @Test
    public fun inspectorShowsGroupedChannelAndCanPostAndCancel() {
        compose.onNodeWithText("Channels and active notifications").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Post test message").fetchSemanticsNodes().isNotEmpty()
        }
        if (Build.VERSION.SDK_INT >= 26) {
            compose.onNodeWithText("Social").assertExists()
            compose.onNodeWithText("Messages").assertExists()
            compose.onNodeWithText("Registered by Android").assertExists()
        } else {
            compose.onNodeWithText("Notification channels require Android 8 or later.").assertExists()
        }
        compose.onNodeWithText("Post test message").performScrollTo().performClick()
        if (Build.VERSION.SDK_INT >= 23) {
            compose.waitUntil(5_000) { manager.activeNotifications.any { it.tag == "test-message" } }
            compose.waitUntil(5_000) {
                compose.onAllNodesWithText("Messages: 1 · History: 1 · Attachments: 1", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNode(
                hasText("Cancel") and hasAnyAncestor(hasTestTag("notification:test-message:1")),
            ).performScrollTo().performClick()
            compose.waitUntil(5_000) { manager.activeNotifications.none { it.tag == "test-message" } }
            compose.waitUntil(5_000) {
                compose.onAllNodes(hasTestTag("notification:test-message:1")).fetchSemanticsNodes().isEmpty()
            }
        } else {
            compose.onNodeWithText("Listing active notifications requires Android 6 or later.").assertExists()
        }
    }

    @Test
    public fun playgroundPostsAConversationWithBubbleMetadata() {
        org.junit.Assume.assumeTrue(Build.VERSION.SDK_INT >= 29)
        compose.onNodeWithText("Post bubble for Ada").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            manager.activeNotifications.any { entry ->
                val bubble = entry.notification.bubbleMetadata
                entry.tag == "bubble/Ada" &&
                    entry.notification.shortcutId == "bubble/Ada" &&
                    bubble?.desiredHeight == 420 &&
                    bubble.icon?.resId == R.drawable.ic_chat &&
                    bubble.icon?.resPackage == app.packageName
            }
        }
    }

    @Test
    public fun composerPostsProgressAndCancelsOnlyTheSelectedId() {
        org.junit.Assume.assumeTrue(Build.VERSION.SDK_INT >= 23)
        compose.onNodeWithText("Build a notification").performClick()
        compose.onNodeWithText("Progress", substring = false).performScrollTo().performClick()
        compose.onNodeWithText("Post or update").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            manager.activeNotifications.any {
                it.tag == "composer" && it.id == 1 &&
                    it.notification.extras.getInt(NotificationCompat.EXTRA_PROGRESS) == 60
            }
        }
        compose.onNodeWithText("ID 2").performScrollTo().performClick()
        compose.onNodeWithText("Post or update").performScrollTo().performClick()
        compose.waitUntil(5_000) { manager.activeNotifications.any { it.tag == "composer" && it.id == 2 } }
        compose.onNodeWithText("Cancel selected ID").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            val ids = manager.activeNotifications.filter { it.tag == "composer" }.map { it.id }
            ids == listOf(1)
        }
    }

    @Test
    public fun inspectorFindsChannelAndGroupById() {
        assumeTrue(Build.VERSION.SDK_INT >= 26)
        compose.onNodeWithText("Channels and active notifications").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Channel or group ID").fetchSemanticsNodes().isNotEmpty()
        }
        val input = compose.onNodeWithText("Channel or group ID")
        input.performScrollTo().performTextReplacement("messages")
        compose.onNodeWithText("Find channel").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Channel messages · Messages").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Vibration off", substring = true).assertExists()
        compose.onNodeWithText("Open channel settings").assertExists()
        input.performScrollTo().performTextReplacement("social")
        compose.onNodeWithText("Find group").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Group social · Social").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    public fun composerPostsLevelListAndAlternateSmallIcons() {
        assumeTrue(Build.VERSION.SDK_INT >= 23)
        compose.onNodeWithText("Build a notification").performScrollTo().performClick()
        val post = compose.onNodeWithText("Post or update")
        compose.onNodeWithText("Level-list icon").performScrollTo().performClick()
        post.performScrollTo().performClick()
        compose.waitUntil(5_000) {
            manager.activeNotifications.any {
                it.tag == "composer" && it.notification.getSmallIcon()?.let { icon ->
                    IconCompat.createFromIcon(app, icon).resId == R.drawable.ic_status_levels
                } == true && it.notification.iconLevel == 1
            }
        }

        compose.onNodeWithText("Alternate small icon").performScrollTo().performClick()
        post.performScrollTo().performClick()
        compose.waitUntil(5_000) {
            manager.activeNotifications.any {
                it.tag == "composer" && it.notification.getSmallIcon()?.let { icon ->
                    IconCompat.createFromIcon(app, icon).resId == R.drawable.ic_chat
                } == true
            }
        }
    }

    @Test
    public fun composerPostsCountdownAndCount() {
        assumeTrue(Build.VERSION.SDK_INT >= 24)
        compose.onNodeWithText("Build a notification").performScrollTo().performClick()
        compose.onNodeWithText("Count down").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Set notification count to 3").performScrollTo().performClick()
        compose.onNodeWithText("Post or update").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            manager.activeNotifications.any { entry ->
                entry.tag == "composer" && entry.notification.number == 3 &&
                    entry.notification.`when` > System.currentTimeMillis() &&
                    entry.notification.extras.getBoolean(NotificationCompat.EXTRA_SHOW_CHRONOMETER) &&
                    entry.notification.extras.getBoolean(NotificationCompat.EXTRA_CHRONOMETER_COUNT_DOWN)
            }
        }
    }

    @Test
    public fun composerPostsEachRichStyle() {
        assumeTrue(Build.VERSION.SDK_INT >= 23)
        compose.onNodeWithText("Build a notification").performScrollTo().performClick()
        compose.onNodeWithText("Subtext").performScrollTo().performTextReplacement("Account A")
        compose.onNodeWithText("Message category").performScrollTo().performClick()
        for (option in listOf("Ongoing", "Use accent color", "Show large icon")) {
            compose.onNodeWithContentDescription(option).performScrollTo().performClick()
        }
        val post = compose.onNodeWithText("Post or update")
        for (label in listOf("Big text", "Big picture", "Inbox", "Messaging")) {
            compose.onNodeWithText(label).performScrollTo().performClick()
            post.performScrollTo().performClick()
            compose.waitUntil(5_000) {
                val notification = manager.activeNotifications.firstOrNull { it.tag == "composer" }?.notification
                    ?: return@waitUntil false
                val extras = notification.extras
                val hasOptions = notification.flags and Notification.FLAG_ONGOING_EVENT != 0 &&
                    notification.category == Notification.CATEGORY_MESSAGE &&
                    notification.color != Notification.COLOR_DEFAULT && notification.getLargeIcon() != null &&
                    extras.getCharSequence(NotificationCompat.EXTRA_SUB_TEXT) == "Account A"
                if (!hasOptions) return@waitUntil false
                when (label) {
                    "Big text" -> extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT) != null
                    "Big picture" -> extras.containsKey(NotificationCompat.EXTRA_PICTURE) ||
                        extras.containsKey(NotificationCompat.EXTRA_PICTURE_ICON)
                    "Inbox" -> extras.getCharSequenceArray(NotificationCompat.EXTRA_TEXT_LINES)?.isNotEmpty() == true
                    else -> notification.getMessagingStyle()?.messages?.size == 1
                }
            }
        }
    }

    @Test
    public fun composerExpiresOnlyTheTimedNotification() {
        assumeTrue(Build.VERSION.SDK_INT >= 26)
        compose.onNodeWithText("Build a notification").performScrollTo().performClick()
        val post = compose.onNodeWithText("Post or update")
        post.performScrollTo().performClick()
        compose.waitUntil(5_000) {
            manager.activeNotifications.any { it.tag == "composer" && it.id == 1 }
        }

        compose.onNodeWithText("ID 2").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Expire after 30 seconds").performScrollTo().performClick()
        post.performScrollTo().performClick()
        compose.waitUntil(5_000) {
            manager.activeNotifications.any {
                it.tag == "composer" && it.id == 2 && it.notification.timeoutAfter == 30_000L
            }
        }
        compose.waitUntil(45_000) {
            val ids = manager.activeNotifications.filter { it.tag == "composer" }.map { it.id }
            ids == listOf(1)
        }
    }

    @Test
    public fun playgroundButtonPostsReminder() {
        compose.onNodeWithText("Post simple reminder").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Reminder · Submitted", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        if (Build.VERSION.SDK_INT >= 23) {
            compose.waitUntil(5_000) { manager.activeNotifications.any { it.tag == "reminder" } }
        }
    }

    @Test
    public fun markReadServiceRemovesThePostedChat() {
        val key = "chat/Ada"
        val notification = app.chatNotice("Ada", 1).toAndroidNotification()
        toki.postNative(tag = key, id = 1, notification = notification)
        if (Build.VERSION.SDK_INT >= 23) {
            compose.waitUntil(5_000) { manager.activeNotifications.any { it.tag == "$key" } }
        }
        requireNotNull(NotificationCompat.getAction(notification, 1)?.actionIntent).send()
        compose.waitUntil(5_000) {
            app.history().getString(EVENTS, "").orEmpty().contains("Service marked Ada as read")
        }
        if (Build.VERSION.SDK_INT >= 23) {
            compose.waitUntil(5_000) { manager.activeNotifications.none { it.tag == "$key" } }
        }
    }

    @Test
    public fun openingAnActivityStackReturnsToItsParentOnBack() {
        val parent = Intent(app, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            .putExtra("test-parent", true)
        val detail = Intent(app, DetailActivity::class.java).putExtra(CHAT, "Sam")
        val notice = reminderNotice().copy(open = TokiTarget.activities(listOf(parent, detail)))
        val monitor = instrumentation.addMonitor(DetailActivity::class.java.name, null, false)
        try {
            notice.toAndroidNotification().contentIntent.send()
            val opened = checkNotNull(instrumentation.waitForMonitorWithTimeout(monitor, 5_000))
            check(opened.intent.getStringExtra(CHAT) == "Sam")
            instrumentation.waitForIdleSync()
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            compose.waitUntil(5_000) {
                var parentResumed = false
                instrumentation.runOnMainSync {
                    val activities = ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(Stage.RESUMED)
                    parentResumed = activities.any { it.intent.getBooleanExtra("test-parent", false) }
                }
                parentResumed
            }
        } finally {
            instrumentation.removeMonitor(monitor)
            instrumentation.runOnMainSync {
                val monitorRegistry = ActivityLifecycleMonitorRegistry.getInstance()
                for (stage in listOf(Stage.RESUMED, Stage.PAUSED, Stage.STOPPED)) {
                    monitorRegistry.getActivitiesInStage(stage).toList().forEach {
                        if (it is DetailActivity || it.intent.getBooleanExtra("test-parent", false)) it.finish()
                    }
                }
            }
        }
    }

    @Test
    public fun selectedChatSurvivesActivityRecreation() {
        compose.onNodeWithText("Sam").performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Sam").assertIsSelected()
        compose.onNodeWithText("Post / update Sam").assertExists()
    }
}
