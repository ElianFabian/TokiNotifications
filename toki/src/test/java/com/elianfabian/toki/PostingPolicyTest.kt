package com.elianfabian.toki

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.media.session.MediaSession
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.Parcel
import android.os.VibrationEffect
import android.service.notification.StatusBarNotification
import android.util.SparseArray
import android.widget.RemoteViews
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompatExtras
import androidx.core.content.LocusIdCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.os.BundleCompat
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
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowNotificationManager
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter
import com.elianfabian.toki.Toki.ActiveNotifications
import com.elianfabian.toki.Toki.BlockReason
import com.elianfabian.toki.Toki.ChannelCatalog
import com.elianfabian.toki.Toki.PostResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import java.io.ByteArrayOutputStream
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
public class PostingPolicyTest {
	private val toki = Toki.getInstance()
	private val app: Application = RuntimeEnvironment.getApplication()
	private val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

	@Test
	@Config(sdk = [21, 24, 35])
	@Suppress("DEPRECATION")
	public fun frameworkAndCompatStylesBuildThroughTheirAttachedBuilders() {
		val style = TokiBigTextStyle(text = "Expanded").toAndroidBigTextStyle()
		assertThrows(IllegalArgumentException::class.java) { style.buildTokiNotification() }
		val nativeBuilder = if (Build.VERSION.SDK_INT >= 26) {
			Notification.Builder(app, "style")
		}
		else {
			Notification.Builder(app)
		}
		nativeBuilder.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Framework")
		val native = style.buildTokiNotification(builder = nativeBuilder)
		assertEquals("Framework", native.extras.getCharSequence(Notification.EXTRA_TITLE))
		assertEquals("Expanded", style.buildTokiNotification().extras.getCharSequence(Notification.EXTRA_BIG_TEXT))

		val view = RemoteViews(app.packageName, android.R.layout.simple_list_item_1)
		val compatBuilder = NotificationCompat.Builder(app, "style")
			.setSmallIcon(android.R.drawable.ic_dialog_info)
			.setContentTitle("AndroidX")
		val decorated = TokiCustomViews(collapsed = view).applyDecoratedStyleToAndroidNotificationCompatBuilder(compatBuilder)
		val compat = requireNotNull(decorated.build())
		assertEquals("AndroidX", compat.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
		assertNotNull(compat.contentView)
	}

	@Test
	@Config(sdk = [28, 35])
	public fun editsExpandedHeadingsWithoutChangingThePublishedNotification() {
		val source = TokiNotification(
			channelId = "general",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Collapsed",
			style = TokiBigTextStyle(text = "Body", expandedTitle = "Before", summary = "Previous summary"),
		).toAndroidNotification()
		val edited = requireNotNull(source.withTokiExpandedText(context = app, title = "After", summary = "New summary"))
		assertEquals("Before", source.extras.getCharSequence(Notification.EXTRA_TITLE_BIG))
		assertEquals("After", edited.extras.getCharSequence(Notification.EXTRA_TITLE_BIG))
		assertEquals("New summary", edited.extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT))
		assertEquals("Body", edited.extras.getCharSequence(Notification.EXTRA_BIG_TEXT))
		assertEquals("Collapsed", edited.extras.getCharSequence(Notification.EXTRA_TITLE))
		val cleared = requireNotNull(edited.withTokiExpandedText(context = app, title = null, summary = null))
		assertNull(cleared.extras.getCharSequence(Notification.EXTRA_TITLE_BIG))
		assertNull(cleared.extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT))
		assertNull(Notification().withTokiExpandedText(context = app, title = "Unsupported", summary = null))
	}

	@Test
	@Config(sdk = [21, 35])
	public fun readsLegacyNotificationExtrasWithoutChangingModernMetadata() {
		val action = Bundle().apply { putString("example.value", "archived") }
		val archived = Bundle().apply {
			putBoolean(NotificationCompatExtras.EXTRA_LOCAL_ONLY, false)
			putString(NotificationCompatExtras.EXTRA_GROUP_KEY, "legacy")
			putBoolean(NotificationCompatExtras.EXTRA_GROUP_SUMMARY, true)
			putString(NotificationCompatExtras.EXTRA_SORT_KEY, "archive-1")
			putSparseParcelableArray(NotificationCompatExtras.EXTRA_ACTION_EXTRAS, SparseArray<Bundle>().apply { put(2, action) })
		}
		val snapshot = TokiNotification(
			channelId = "general",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Imported",
			groupKey = "current",
			extras = archived,
		).toAndroidNotification().toTokiNotificationSnapshot(app)
		val legacy = requireNotNull(snapshot.legacyMetadata)
		assertEquals("current", snapshot.groupKey)
		assertEquals(false, legacy.localOnly)
		assertEquals("legacy", legacy.groupKey)
		assertEquals(true, legacy.groupSummary)
		assertEquals("archive-1", legacy.sortKey)
		assertEquals(setOf(2), legacy.actionExtras.keys)
		assertEquals("archived", legacy.actionExtras.getValue(2).getString("example.value"))
		assertNull(Bundle().getTokiLegacyNotificationMetadata())
	}

	@Test
	@Config(sdk = [21, 24, 35])
	public fun notificationAndActionExtendersApplyAfterTheTokiOptions() {
		val action = TokiAction(
			id = "open",
			label = "Open",
			target = TokiTarget.broadcast(Intent(app, android.content.BroadcastReceiver::class.java)),
		)
		val spec = TokiNotification(
			channelId = "general",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Before",
			people = listOf(TokiPerson(name = "Ada", uri = "tel:12345")),
			actions = listOf(action),
		)
		val compat = spec.withoutPeople().toAndroidNotificationCompat(
			app,
			NotificationCompat.Extender { builder -> builder.setContentTitle("AndroidX") },
		)
		assertEquals("AndroidX", compat.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
		assertEquals(emptyList<TokiPerson>(), compat.getTokiPeople())
		val compatAction = action.toAndroidActionCompat(
			app,
			NotificationCompat.Action.Extender { builder -> builder.setShowsUserInterface(false) },
		)
		assertEquals(false, compatAction.showsUserInterface)
		val nativeAction = action.toAndroidAction(
			app,
			Notification.Action.Extender { builder ->
				builder.extras.putString("example.extended", "value")
				builder
			},
		)
		assertEquals("value", nativeAction.extras.getString("example.extended"))
		if (Build.VERSION.SDK_INT >= 24) {
			val native = spec.toAndroidNotification(app, Notification.Extender { builder -> builder.setContentTitle("Android") })
			assertEquals("Android", native.extras.getCharSequence(Notification.EXTRA_TITLE))
			assertEquals("Open", native.actions.single().title)
		}
	}

	@Test
	@Config(sdk = [21, 35])
	@Suppress("DEPRECATION")
	public fun legacyContentFlagsAndTextMatchAndroidOptions() {
		val legacyView = RemoteViews("android", android.R.layout.simple_list_item_1)
		val title = "x".repeat(5_121)
		val notification = TokiNotification(
			channelId = "general",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = title,
			autoCancel = true,
			customViews = TokiCustomViews(legacyCollapsed = legacyView),
		).toAndroidNotification()
		val modified = notification.withAndroidFlags(Notification.FLAG_AUTO_CANCEL, enabled = false)
			.withAndroidFlags(Notification.FLAG_ONGOING_EVENT or Notification.FLAG_ONLY_ALERT_ONCE, enabled = true)
		assertEquals(true, notification.flags and Notification.FLAG_AUTO_CANCEL != 0)
		assertEquals(false, modified.flags and Notification.FLAG_AUTO_CANCEL != 0)
		assertEquals(true, modified.flags and Notification.FLAG_ONGOING_EVENT != 0)
		assertEquals(true, modified.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
		val limited = title.limitToAndroidXNotificationLength()
		val frameworkTitle = NotificationCompat.Builder(app, "general").setContentTitle(limited).build()
			.extras.getCharSequence(Notification.EXTRA_TITLE)
		assertEquals(5_120, limited.length)
		assertEquals(frameworkTitle, notification.extras.getCharSequence(Notification.EXTRA_TITLE))
		assertEquals(legacyView.layoutId, notification.contentView?.layoutId)
	}

	@Test
	@Config(sdk = [21, 35])
	public fun largeIconBitmapUsesAndroidXSizePolicy() {
		val bitmap = Bitmap.createBitmap(320, 160, Bitmap.Config.ARGB_8888)
		val scaled = requireNotNull(TokiIcon.Bitmap(bitmap = bitmap).toAndroidLargeIconBitmap(app))
		val expected = requireNotNull(NotificationCompat.reduceLargeIconSize(app, bitmap))
		assertEquals(expected.width, scaled.width)
		assertEquals(expected.height, scaled.height)
	}

	@Test
	@Config(sdk = [21, 24, 35])
	public fun editableNotificationBuildersPreserveMetadataAndLeaveTheSourceUntouched() {
		val source = Bundle().apply {
			putString("example.keep", "preserved")
			putString("example.replace", "before")
		}
		val update = Bundle().apply { putString("example.replace", "after") }
		val spec = TokiNotification(
			channelId = "general",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Before",
			extras = source,
		).withAdditionalExtras(update)
		val builder = spec.toAndroidNotificationCompatBuilder(app)
		TokiBigTextStyle(text = "Expanded").toAndroidBigTextStyleCompat(builder = builder)
		val original = builder.build()
		val edited = original.toAndroidNotificationCompatBuilder(app).setContentTitle("After").build()
		assertEquals("Before", original.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
		assertEquals("After", edited.extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
		assertEquals("Expanded", edited.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
		assertEquals("preserved", edited.extras.getString("example.keep"))
		assertEquals("after", edited.extras.getString("example.replace"))
		assertEquals("before", source.getString("example.replace"))
		if (Build.VERSION.SDK_INT >= 24) {
			val native = spec.toAndroidNotificationBuilder(app)
				.setStyle(TokiInboxStyle(lines = listOf("First", "Second")).toAndroidInboxStyle())
				.build()
			assertEquals(listOf("First", "Second"), native.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.toList())
		}
	}

	@Test
	@Config(sdk = [26, 35])
	public fun editableActionBuildersRetainTextAndDataInputs() {
		val spec = TokiAction(
			id = "share",
			label = "Share",
			target = TokiTarget.broadcast(Intent(app, android.content.BroadcastReceiver::class.java)),
			inputs = listOf(
				TokiTextInput(resultKey = "reply", prompt = "Reply"),
				TokiTextInput(resultKey = "image", prompt = "Attach image", allowFreeFormInput = false, allowedDataTypes = setOf("image/png")),
			),
		)
		val compat = spec.toAndroidActionCompat(app).toAndroidActionCompatBuilder().build().toTokiActionSnapshot()
		val native = spec.toAndroidAction(app).toAndroidActionBuilder().build().toTokiActionSnapshot()
		assertEquals(listOf("reply", "image"), compat.inputs.map { it.resultKey })
		assertEquals(compat.inputs, native.inputs)
	}

	@Test
	@Config(sdk = [29, 30, 31, 35])
	public fun bubbleConversionsRespectTheTargetAndSuppressionSupportedByAndroid() {
		val snapshot = TokiBubbleSnapshot(
			shortcutId = "chat",
			activity = null,
			icon = null,
			desiredHeightDp = 240,
			desiredHeightResId = 0,
			autoExpand = false,
			suppressNotification = true,
			onDismiss = null,
			isBubbleSuppressible = true,
			isBubbleSuppressed = false,
		)
		val native = snapshot.toAndroidBubbleMetadata(app)
		if (Build.VERSION.SDK_INT == 29) {
			assertNull(native)
		}
		else {
			val read = requireNotNull(native).toTokiBubbleSnapshot(app)
			assertEquals("chat", read.shortcutId)
			assertEquals(240, read.desiredHeightDp)
			assertEquals(true, read.suppressNotification)
			assertEquals(true.takeIf { Build.VERSION.SDK_INT >= 31 }, read.isBubbleSuppressible)
		}
		val compat = snapshot.toAndroidBubbleMetadataCompat(app)?.toTokiBubbleSnapshot()
		assertEquals("chat".takeIf { Build.VERSION.SDK_INT >= 30 }, compat?.shortcutId)
		assertNull(compat?.isBubbleSuppressible)
	}

	@Test
	public fun androidParcelRoundTripKeepsTheNotificationAndNullableToken() {
		val messagingStyle = TokiMessagingStyle(
			user = TokiPerson(name = "You"),
			messages = listOf(TokiMessage(text = "Hello", timestamp = 42L, sender = null)),
		)
		val extras = messagingStyle.toAndroidMessagingExtras(app)
		assertEquals(messagingStyle, extras.toTokiMessagingStyle())
		val imported = createTokiAndroidNotification(extras = extras)
		imported.extras.clear()
		assertEquals(messagingStyle, extras.toTokiMessagingStyle())
		assertNull(createTokiAndroidNotification().getMessagingStyle())
		val notification = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Hello",
			style = messagingStyle,
		).toAndroidNotification()
		val target = TokiTarget.broadcast(Intent(app, android.content.BroadcastReceiver::class.java)).toAndroidPendingIntent(app)
		val parcel = Parcel.obtain()
		try {
			notification.writeTokiNotificationToParcel(parcel)
			target.writeTokiPendingIntentToParcel(parcel)
			(null as PendingIntent?).writeTokiPendingIntentToParcel(parcel)
			parcel.setDataPosition(0)
			val restored = parcel.readTokiNotification()
			val bundles = restored.extras.getParcelableArray(Notification.EXTRA_MESSAGES)
			assertEquals("Hello", readTokiMessages(bundles, app).single().text)
			assertEquals(target, parcel.readTokiPendingIntent())
			assertNull(parcel.readTokiPendingIntent())
		}
		finally {
			parcel.recycle()
		}
	}

	@Test
	@Config(sdk = [21, 31, 35])
	public fun pendingIntentLookupAndReplacementUseTheManagedNotificationIdentity() {
		val intent = Intent("example.TARGET").setClassName(app.packageName, "example.Receiver")
		val target = TokiTarget.broadcast(intent)
		assertNull(target.findAndroidPendingIntent(app))
		assertEquals(false, target.cancelPendingIntent(app))

		val first = target.toAndroidPendingIntent(app)
		assertEquals(first, target.findAndroidPendingIntent(app))
		val keep = TokiTarget.broadcast(intent, tokenOptions = TokiPendingIntentOptions(existingToken = TokiExistingToken.Keep))
		assertEquals(first, keep.toAndroidPendingIntent(app))
		val replace = TokiTarget.broadcast(intent, tokenOptions = TokiPendingIntentOptions(existingToken = TokiExistingToken.Replace))
		assertEquals(first, replace.findAndroidPendingIntent(app))
		val second = replace.toAndroidPendingIntent(app)
		assertThrows(PendingIntent.CanceledException::class.java) { first.sendTokiPendingIntentOrThrow() }

		val snapshot = second.toTokiPendingIntentSnapshot()
		assertEquals(app.packageName, snapshot.creatorPackage)
		assertEquals(TokiPendingIntentKind.Broadcast.takeIf { Build.VERSION.SDK_INT >= 31 }, snapshot.kind)
		assertEquals(true.takeIf { Build.VERSION.SDK_INT >= 31 }, snapshot.isImmutable)
		assertEquals(true, target.cancelPendingIntent(app))
		assertNull(target.findAndroidPendingIntent(app))
	}

	@Test
	public fun pendingIntentCancellationPreservesTheMessageAndCause() {
		val cause = IllegalStateException("Token is no longer available")
		val plain = createTokiPendingIntentCancellation()
		assertNull(plain.message)
		assertNull(plain.cause)
		val messageOnly = createTokiPendingIntentCancellation(message = "Canceled")
		assertEquals("Canceled", messageOnly.message)
		assertNull(messageOnly.cause)
		val wrapped = createTokiPendingIntentCancellation(cause = cause)
		assertEquals(cause.toString(), wrapped.message)
		assertSame(cause, wrapped.cause)
		val annotated = createTokiPendingIntentCancellation(message = "Could not send", cause = cause)
		assertEquals("Could not send", annotated.message)
		assertSame(cause, annotated.cause)
	}

	@Test
	@Config(sdk = [21, 31, 35])
	public fun oneShotPendingIntentSendsTheFillInOnce() {
		val target = TokiTarget.broadcast(
			intent = Intent("example.ONE_SHOT").setClassName(app.packageName, "example.Receiver"),
			tokenOptions = TokiPendingIntentOptions(oneShot = true),
		)
		val token = target.toAndroidPendingIntent(app, forReply = true)
		val submitted = token.sendTokiPendingIntent(
			context = app,
			fillIn = Intent().putExtra("message", "Hello"),
		)
		assertEquals(TokiPendingIntentSendResult.Submitted, submitted)
		val delivery = shadowOf(app).broadcastIntents.single { it.action == "example.ONE_SHOT" }
		assertEquals("Hello", delivery.getStringExtra("message"))

		assertEquals(TokiPendingIntentSendResult.Canceled, token.sendTokiPendingIntent())
		assertNull(target.findAndroidPendingIntent(app, forReply = true))
	}

	@Test
	@Config(sdk = [21, 35])
	public fun metricsKeepStandardTextOnEarlierAndroidVersions() {
		val metric = TokiMetric(value = TokiMetricValue.FixedFloat(value = 5.2f, unit = "km"), label = "Distance")
		val spec = TokiNotification(
			channelId = "travel",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Trip",
			text = "5.2 km remaining",
			metricStyle = TokiMetricStyle(metrics = listOf(metric)),
		)
		val native = spec.toAndroidNotification()
		assertEquals(spec.text, NotificationCompat.getContentText(native))
		assertNull(native.getTokiMetricStyle(app))
		assertThrows(IllegalArgumentException::class.java) {
			spec.copy(style = TokiBigTextStyle(text = "Conflicting style")).toAndroidNotification()
		}
	}

	@Test
	@Config(sdk = [21, 26, 30, 35])
	public fun channelConversionsPreserveEditableFieldsAndKeepRegistrationSeparate() {
		val group = TokiChannelGroup(id = "social", name = "Social", description = "Social updates")
		val channel = TokiChannel(
			id = "ada",
			name = "Ada",
			importance = TokiImportance.Low,
			groupId = group.id,
			sound = TokiChannelSound(uri = null),
			vibration = TokiChannelVibration.Pattern(timingsMillis = listOf(0L, 200L)),
			showBadge = false,
			conversation = TokiChannelConversation(parentChannelId = "messages", shortcutId = "chat-ada"),
		)
		val compat = channel.toAndroidNotificationChannelCompat()
		assertEquals(NotificationManager.IMPORTANCE_LOW, compat.importance)
		assertEquals(group.id, compat.group)
		assertNull(compat.sound)
		assertArrayEquals(longArrayOf(0, 200), compat.vibrationPattern)
		assertEquals(false, compat.canShowBadge())
		assertEquals("chat-ada".takeIf { Build.VERSION.SDK_INT >= 30 }, compat.conversationId)
		assertEquals(group.description, group.toAndroidNotificationChannelGroupCompat().description)
		if (Build.VERSION.SDK_INT < 26) {
			return
		}

		assertNull(toki.findChannel(channel.id))
		val registered = channel.toAndroidNotificationChannel().toTokiRegisteredChannel()
		val edited = registered.toAndroidNotificationChannelCompatBuilder().setName("Ada renamed").build()
		assertEquals("Ada", registered.name)
		assertEquals("Ada renamed", edited.name)
		assertEquals(compat.importance, edited.importance)
		assertArrayEquals(compat.vibrationPattern, edited.vibrationPattern)
		assertEquals(compat.conversationId, edited.conversationId)
		val registeredGroup = group.toAndroidNotificationChannelGroup().toTokiRegisteredChannelGroup()
		assertEquals(group.id, registeredGroup.toAndroidNotificationChannelGroupCompatBuilder().build().id)
		assertNull(toki.findChannel(channel.id))
	}

	@Test
	@Config(sdk = [21, 24, 28, 35])
	@Suppress("DEPRECATION")
	public fun contentViewAndBuilderInspectionKeepTheOriginalNotification() {
		val custom = RemoteViews(app.packageName, android.R.layout.simple_list_item_1).apply {
			setTextViewText(android.R.id.text1, "Custom message")
		}
		val notification = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Original",
			extras = Bundle().apply { putString("example.id", "1") },
			customViews = TokiCustomViews(collapsed = custom),
		).toAndroidNotification()
		val snapshot = notification.toTokiNotificationSnapshot(app)
		snapshot.extras.putString("example.id", "2")
		assertEquals("1", snapshot.extras.getString("example.id"))
		assertNotNull(notification.createTokiContentView(app))
		if (Build.VERSION.SDK_INT >= 24) {
			val standard = requireNotNull(notification.createTokiStandardContentView(app))
			assertEquals(false, standard.layoutId == custom.layoutId)
			assertEquals(custom.layoutId, notification.contentView?.layoutId)
			val edited = notification.toAndroidNotificationBuilder(app).setContentTitle("Changed").build()
			assertEquals("Changed", NotificationCompat.getContentTitle(edited))
			assertEquals("Original", NotificationCompat.getContentTitle(notification))
		}
	}

	@Test
	@Config(sdk = [24, 35])
	public fun statusBarGroupingCopyAndParcelPreserveTheOriginalEntry() {
		val source = StatusBarNotification(
			app.packageName, app.packageName, 42, "trip", 10000, 0, 0,
			Notification(), android.os.Process.myUserHandle(), 1234L,
		).toTokiStatusBarNotification()
		val changed = source.withOverrideGroupKey("travel")
		assertNull(source.overrideGroupKey)
		assertEquals("travel", changed.overrideGroupKey)
		assertEquals(source.tag, changed.tag)
		assertEquals(source.id, changed.id)
		assertEquals(source.postTime, changed.postTime)
		val parcel = Parcel.obtain()
		try {
			changed.writeToAndroidParcel(parcel)
			parcel.setDataPosition(0)
			val restored = parcel.readTokiStatusBarNotification()
			assertEquals(changed.systemKey, restored.systemKey)
			assertEquals(changed.groupKey, restored.groupKey)
			assertEquals(changed.overrideGroupKey, restored.overrideGroupKey)
		}
		finally {
			parcel.recycle()
		}
	}

	@Before
	public fun grantPermission() {
		TokiInitializer().create(app)
		shadowOf(manager).setNotificationsEnabled(true)
		shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
	}

	@Test
	@Config(sdk = [21, 26, 28, 29, 35])
	public fun notificationPeopleAndConversationIdsFollowPlatformSupport() {
		val person = TokiPerson(name = "Ada", uri = "tel:12345", key = "ada")
		val notification = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Message",
			shortcutId = "chat-ada",
			locusId = "inbox-ada",
			people = listOf(person),
		).toAndroidNotification()

		assertEquals(
			if (Build.VERSION.SDK_INT >= 26) {
				"chat-ada"
			}
			else {
				null
			}, notification.getTokiShortcutId()
		)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 29) {
				"inbox-ada"
			}
			else {
				null
			}, notification.getTokiLocusId()
		)
		val people = if (Build.VERSION.SDK_INT >= 28) {
			listOf(person)
		}
		else {
			listOf(TokiPerson(uri = person.uri))
		}
		assertEquals(people, notification.getTokiPeople())
	}

	@Test
	@Config(sdk = [26, 28, 35])
	public fun blockStateChangesReceiveAppChannelAndGroupUpdatesAndUnregister() {
		runBlocking {
			if (Build.VERSION.SDK_INT < 28) {
				assertEquals(emptyList<TokiBlockStateChange>(), toki.blockStateChanges.toList())
				return@runBlocking
			}

			val action = NotificationManager.ACTION_APP_BLOCK_STATE_CHANGED
			val shadow = shadowOf(app)
			if (Build.VERSION.SDK_INT < 33) {
				// Robolectric does not grant AndroidX's merged signature permission.
				shadow.grantPermissions("${app.packageName}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION")
			}
			val changes = mutableListOf<TokiBlockStateChange>()
			withTimeout(5_000) {
				val collector = launch { toki.blockStateChanges.take(3).toList(changes) }
				while (shadow.registeredReceivers.none { it.intentFilter.hasAction(action) }) yield()
				app.sendBroadcast(Intent(action).putExtra(NotificationManager.EXTRA_BLOCKED_STATE, true))
				app.sendBroadcast(
					Intent(NotificationManager.ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED)
						.putExtra(NotificationManager.EXTRA_NOTIFICATION_CHANNEL_ID, "messages")
						.putExtra(NotificationManager.EXTRA_BLOCKED_STATE, false),
				)
				app.sendBroadcast(
					Intent(NotificationManager.ACTION_NOTIFICATION_CHANNEL_GROUP_BLOCK_STATE_CHANGED)
						.putExtra(NotificationManager.EXTRA_NOTIFICATION_CHANNEL_GROUP_ID, "social")
						.putExtra(NotificationManager.EXTRA_BLOCKED_STATE, true),
				)
				shadowOf(Looper.getMainLooper()).idle()
				collector.join()
			}

			assertEquals(
				listOf(
					TokiBlockStateChange.App(blocked = true),
					TokiBlockStateChange.Channel(channelId = "messages", blocked = false),
					TokiBlockStateChange.Group(groupId = "social", blocked = true),
				),
				changes,
			)
			assertEquals(false, shadow.registeredReceivers.any { it.intentFilter.hasAction(action) })
		}
	}

	@Test
	@Config(sdk = [25, 26, 29, 35])
	public fun shortcutProvidesAnIdAndLocusWithoutOverridingExplicitContent() {
		val shortcut = ShortcutInfoCompat.Builder(app, "ada")
			.setShortLabel("Ada")
			.setIntent(Intent(Intent.ACTION_VIEW))
			.setLocusId(LocusIdCompat("chat-locus"))
			.build()
		val spec = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "New message",
			shortcut = shortcut,
		)
		val notification = spec.toAndroidNotification()
		assertEquals("New message", NotificationCompat.getContentTitle(notification))
		assertEquals("ada".takeIf { Build.VERSION.SDK_INT >= 26 }, notification.getTokiShortcutId())
		assertEquals("chat-locus".takeIf { Build.VERSION.SDK_INT >= 29 }, notification.getTokiLocusId())
		assertEquals(
			"explicit-locus".takeIf { Build.VERSION.SDK_INT >= 29 },
			spec.copy(locusId = "explicit-locus").toAndroidNotification().getTokiLocusId(),
		)
		assertThrows(IllegalArgumentException::class.java) {
			spec.copy(shortcutBubble = TokiShortcutBubble(shortcutId = "another-chat")).toAndroidNotification()
		}
	}

	@Test
	@Config(sdk = [23, 26, 35])
	public fun cancelAllRefreshesTheActiveListIncludingNativePosts() {
		runBlocking {
			val channelId = "messages"
			toki.registerChannel(TokiChannel(id = channelId, name = "Messages"))
			val spec = TokiNotification(channelId = channelId, smallIcon = android.R.drawable.ic_dialog_info, title = "Message")
			toki.post(key = "toki-message", notification = spec)
			manager.notify(73, spec.toAndroidNotification())
			withTimeout(5_000) {
				var initialReads = 0
				toki.activeNotifications.first { state ->
					val entries = (state as ActiveNotifications.Available).entries
					if (initialReads == 2) {
						entries.isEmpty()
					}
					else {
						assertEquals(setOf("toki-message", null), entries.map { it.tag }.toSet())
						initialReads++
						if (initialReads == 2) {
							toki.cancelAll()
						}
						false
					}
				}
			}
		}
	}

	@Test
	@Config(sdk = [25, 26, 35])
	public fun deleteUnlistedChannelsRetainsListedChannelsAndTheirConversations() {
		toki.registerChannel(TokiChannel(id = "messages", name = "Messages"))
		toki.registerChannel(TokiChannel(id = "old", name = "Old channel"))
		if (Build.VERSION.SDK_INT >= 30) {
			toki.registerChannel(
				TokiChannel(id = "ada", name = "Ada", conversation = TokiChannelConversation(parentChannelId = "messages", shortcutId = "chat-ada")),
			)
		}
		assertThrows(IllegalArgumentException::class.java) { toki.deleteUnlistedChannels(retainedChannelIds = setOf(" ")) }
		if (Build.VERSION.SDK_INT >= 26) {
			assertNotNull(toki.findChannel("old"))
		}

		toki.deleteUnlistedChannels(retainedChannelIds = setOf("messages"))

		assertEquals("messages".takeIf { Build.VERSION.SDK_INT >= 26 }, toki.findChannel("messages")?.id)
		assertEquals("ada".takeIf { Build.VERSION.SDK_INT >= 30 }, toki.findChannel("ada")?.id)
		assertNull(toki.findChannel("old"))
	}

	@Test
	@Config(sdk = [28, 29, 31, 35])
	public fun bubbleSnapshotPreservesHeightAndDismissalSeparateFromTheNotification() {
		val activity = Intent().setClassName(app.packageName, "example.BubbleActivity")
		val delete = Intent("example.BUBBLE_DISMISSED").setClassName(app.packageName, "example.DismissReceiver")
		val bubble = TokiBubble(
			shortcutId = "chat-ada",
			activityIntent = activity,
			icon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_info),
			desiredHeightResId = android.R.dimen.app_icon_size,
			onDismiss = TokiTarget.broadcast(delete),
		)
		val spec = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Message",
			bubble = bubble,
		)
		val notification = spec.toAndroidNotification()
		val snapshot = notification.getTokiBubbleMetadata(context = app)
		if (Build.VERSION.SDK_INT < 29) {
			assertNull(snapshot)
		}
		else {
			requireNotNull(snapshot)
			assertEquals(bubble.desiredHeightResId, snapshot.desiredHeightResId)
			assertEquals(0, snapshot.desiredHeightDp)
			assertNotNull(snapshot.activity)
			assertNotNull(snapshot.icon)
			assertNotNull(snapshot.onDismiss)
			assertNull(notification.deleteIntent)
			assertEquals(
				if (Build.VERSION.SDK_INT >= 31) {
					false
				}
				else {
					null
				}, snapshot.isBubbleSuppressed
			)
		}
		val suppressible = spec.copy(
			bubble = bubble.copy(suppressible = true),
			locusId = "chat-ada",
			style = TokiBigTextStyle(text = "Expanded message"),
		).toAndroidNotification()
		val suppressibleMetadata = suppressible.getTokiBubbleMetadata(context = app)
		assertEquals(true.takeIf { Build.VERSION.SDK_INT >= 31 }, suppressibleMetadata?.isBubbleSuppressible)
		assertEquals(
			snapshot?.copy(icon = null, isBubbleSuppressible = suppressibleMetadata?.isBubbleSuppressible),
			suppressibleMetadata?.copy(icon = null),
		)
		if (Build.VERSION.SDK_INT >= 29) {
			assertEquals(android.R.drawable.ic_dialog_info, suppressible.bubbleMetadata?.icon?.resId)
		}
		assertEquals("Expanded message", suppressible.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
		assertThrows(IllegalArgumentException::class.java) {
			spec.copy(shortcutId = "different").toAndroidNotification()
		}
	}

	@Test
	@Config(sdk = [21, 29, 35])
	public fun segmentedProgressFallsBackToTheOrdinaryProgressBar() {
		val style = TokiProgressStyle(
			value = 24,
			segments = listOf(TokiProgressStyle.Segment(length = 40, color = Color.BLUE, id = 1)),
			points = listOf(TokiProgressStyle.Point(position = 20, color = Color.GREEN, id = 2)),
			styledByProgress = false,
		)
		val spec = TokiNotification(
			channelId = "delivery",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Delivery",
			progressStyle = style,
			requestPromotedOngoing = true,
			shortCriticalText = "5 min",
		)
		val notification = spec.toAndroidNotification()
		assertEquals(40, notification.extras.getInt(NotificationCompat.EXTRA_PROGRESS_MAX))
		assertEquals(24, notification.extras.getInt(NotificationCompat.EXTRA_PROGRESS))
		assertEquals(false, notification.extras.getBoolean(NotificationCompat.EXTRA_PROGRESS_INDETERMINATE))
		assertEquals(true, notification.isPromotionRequested())
		assertEquals("5 min", notification.getTokiShortCriticalText())
		assertEquals(false, notification.hasPromotionCharacteristics())
		assertEquals(style, style.toAndroidProgressStyleCompat(app).toTokiProgressStyle())
		assertEquals(
			true,
			spec.copy(progressStyle = style.copy(value = null)).toAndroidNotification()
				.extras.getBoolean(NotificationCompat.EXTRA_PROGRESS_INDETERMINATE),
		)
		assertThrows(IllegalArgumentException::class.java) {
			spec.copy(progress = TokiProgress.Indeterminate).toAndroidNotification()
		}
		assertThrows(IllegalArgumentException::class.java) { style.copy(value = 41) }
	}

	@Test
	@Config(sdk = [23, 24, 28, 29, 35])
	public fun appNotificationSettingsFollowPlatformAvailability() {
		assertEquals(true, toki.areNotificationsEnabled())
		if (Build.VERSION.SDK_INT >= 24) {
			shadowOf(manager).setNotificationsEnabled(false)
			shadowOf(manager).setImportance(NotificationManager.IMPORTANCE_LOW)
			assertEquals(false, toki.areNotificationsEnabled())
			assertEquals(Toki.AppNotificationImportance.Low, toki.getAppNotificationImportance())
		}
		else {
			assertEquals(Toki.AppNotificationImportance.Unspecified, toki.getAppNotificationImportance())
		}
		if (Build.VERSION.SDK_INT >= 29) {
			assertEquals(manager.areNotificationsPaused(), toki.areNotificationsPaused())
		}
		else {
			assertNull(toki.areNotificationsPaused())
		}
	}

	@Test
	@Config(sdk = [24, 35])
	public fun appNotificationImportanceMapsAndroidValues() {
		val levels = mapOf(
			NotificationManager.IMPORTANCE_NONE to Toki.AppNotificationImportance.None,
			NotificationManager.IMPORTANCE_MIN to Toki.AppNotificationImportance.Min,
			NotificationManager.IMPORTANCE_LOW to Toki.AppNotificationImportance.Low,
			NotificationManager.IMPORTANCE_DEFAULT to Toki.AppNotificationImportance.Default,
			NotificationManager.IMPORTANCE_HIGH to Toki.AppNotificationImportance.High,
			NotificationManager.IMPORTANCE_MAX to Toki.AppNotificationImportance.Max,
			NotificationManager.IMPORTANCE_UNSPECIFIED to Toki.AppNotificationImportance.Unspecified,
			Int.MAX_VALUE to Toki.AppNotificationImportance.Unknown,
		)
		for ((androidValue, expected) in levels) {
			shadowOf(manager).setImportance(androidValue)
			assertEquals(expected, toki.getAppNotificationImportance())
		}
	}

	@Test
	@Config(sdk = [26, 29, 30, 33, 35])
	public fun channelModelAppliesSupportedInitialSettings() {
		val effect = VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE)
		val channel = TokiChannel(
			id = "ada",
			name = "Ada",
			sound = TokiChannelSound(uri = null),
			vibration = TokiChannelVibration.Effect(
				effect = effect,
				fallback = TokiChannelVibration.Pattern(timingsMillis = listOf(0L, 80L)),
			),
			lightsEnabled = true,
			lightColor = Color.GREEN,
			showBadge = false,
			bypassDnd = true,
			lockscreenVisibility = TokiVisibility.Secret,
			blockable = true,
			conversation = TokiChannelConversation(parentChannelId = "messages", shortcutId = "ada"),
		)
		val android = channel.toAndroidNotificationChannel()
		assertNull(android.sound)
		assertEquals(true, android.shouldVibrate())
		assertEquals(true, android.shouldShowLights())
		assertEquals(Color.GREEN, android.lightColor)
		assertEquals(false, android.canShowBadge())
		assertEquals(true, android.canBypassDnd())
		assertEquals(Notification.VISIBILITY_SECRET, android.lockscreenVisibility)
		if (Build.VERSION.SDK_INT >= 30) {
			assertEquals("messages", android.parentChannelId)
			assertEquals("ada", android.conversationId)
		}
		if (Build.VERSION.SDK_INT >= 33) {
			assertEquals(true, android.isBlockable)
		}
		if (Build.VERSION.SDK_INT >= 35) {
			assertEquals(effect, android.vibrationEffect)
		}
		else {
			assertArrayEquals(longArrayOf(0, 80), android.vibrationPattern)
		}
		assertEquals(false, channel.copy(vibration = TokiChannelVibration.Disabled).toAndroidNotificationChannel().shouldVibrate())
		assertEquals(true, channel.copy(vibration = TokiChannelVibration.Default).toAndroidNotificationChannel().shouldVibrate())
	}

	@Test
	@Config(sdk = [26, 35])
	public fun registeredChannelsAndGroupsReadChangesFromTheirAndroidObjects() {
		val channel = NotificationChannel("chat", "Before", NotificationManager.IMPORTANCE_DEFAULT)
		channel.vibrationPattern = longArrayOf(0, 100)
		val registered = channel.toTokiRegisteredChannel()
		val group = NotificationChannelGroup("social", "Social")
		val registeredGroup = group.toTokiRegisteredChannelGroup()

		assertSame(channel, registered.toAndroidNotificationChannel())
		assertSame(group, registeredGroup.toAndroidNotificationChannelGroup())
		registered.toAndroidNotificationChannel().apply {
			name = "After"
			description = "Updated description"
			vibrationPattern = longArrayOf(0, 200)
		}
		assertEquals("After", registered.name)
		assertEquals("Updated description", registered.description)
		assertEquals("After", registered.toAndroidNotificationChannelCompatBuilder().build().name)
		assertArrayEquals(longArrayOf(0, 200), registered.vibrationPattern)
		checkNotNull(registered.vibrationPattern)[1] = 999
		assertArrayEquals(longArrayOf(0, 200), channel.vibrationPattern)
		if (Build.VERSION.SDK_INT >= 28) {
			registeredGroup.toAndroidNotificationChannelGroup().description = "Updated group"
			assertEquals("Updated group", registeredGroup.description)
		}
		else {
			assertNull(registeredGroup.description)
		}
	}

	@Test
	@Config(sdk = [23], shadows = [MarshmallowActiveNotificationsManager::class])
	public fun activeNotificationsRetryTransientFrameworkFailuresWithoutReportingAnEmptyList() {
		val key = "marshmallow-read"
		assertEquals(
			PostResult.Submitted,
			toki.post(
				key = key,
				notification = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Observed"),
			),
		)
		val shadow = Shadow.extract<MarshmallowActiveNotificationsManager>(manager)
		shadow.failuresRemaining = 1
		assertEquals(key, (toki.getActiveNotifications() as ActiveNotifications.Available).entries.single().tag)

		shadow.failuresRemaining = 2
		val observed = runBlocking { withTimeout(5_000) { toki.activeNotifications.first() } }
		assertEquals(key, (observed as ActiveNotifications.Available).entries.single().tag)

		shadow.failuresRemaining = 2
		assertEquals(ActiveNotifications.TemporarilyUnavailable, toki.getActiveNotifications())

		shadow.failuresRemaining = 2
		assertEquals(PostResult.Submitted, toki.post(key = key) { active ->
			assertNull(active)
			TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Fallback")
		})

		shadow.failUnexpectedly = true
		assertThrows(NullPointerException::class.java) { toki.getActiveNotifications() }
	}

	@Test
	@Config(sdk = [23], shadows = [MarshmallowActiveNotificationsManager::class])
	public fun activeNotificationsRecheckAfterAnEarlyReadStillShowsTheCancelledEntry() {
		val key = "marshmallow-early-read"
		toki.post(
			key = key,
			notification = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Observed"),
		)
		val shadow = Shadow.extract<MarshmallowActiveNotificationsManager>(manager)
		shadow.failuresRemaining = 2
		shadow.afterSuccessfulRead = {
			shadow.afterSuccessfulRead = null
			manager.cancel(key, DEFAULT_NOTIFICATION_ID)
		}

		runBlocking {
			val snapshots = Channel<ActiveNotifications>(capacity = Channel.UNLIMITED)
			val collector = launch { toki.activeNotifications.collect { snapshots.send(it) } }
			try {
				val early = withTimeout(5_000) { snapshots.receive() } as ActiveNotifications.Available
				assertEquals(key, early.entries.single().tag)
				// The early and 250 ms reads are closer together than the normal later checks.
				val rechecked = withTimeout(650) { snapshots.receive() } as ActiveNotifications.Available
				assertEquals(emptyList<TokiStatusBarNotification>(), rechecked.entries)
			}
			finally {
				collector.cancel()
			}
		}
	}

	@Test
	@Config(sdk = [23], shadows = [MarshmallowActiveNotificationsManager::class])
	public fun activeNotificationsResumeWithTheLatestRevisionAfterTwoFrameworkFailures() {
		val key = "marshmallow-latest-revision"
		val initial = TokiNotification(
			channelId = "chat",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Initial",
		)
		toki.post(key = key, notification = initial)
		val shadow = Shadow.extract<MarshmallowActiveNotificationsManager>(manager)

		runBlocking {
			val snapshots = Channel<ActiveNotifications>(capacity = Channel.UNLIMITED)
			val collector = launch { toki.activeNotifications.collect { snapshots.send(it) } }
			try {
				withTimeout(5_000) {
					val first = snapshots.receive() as ActiveNotifications.Available
					assertEquals("Initial", first.entries.single().notification.extras.getCharSequence(Notification.EXTRA_TITLE))

					shadow.failuresRemaining = 2
					shadow.afterLastTransientFailure = {
						toki.post(key = key, notification = initial.copy(title = "Latest"))
					}
					toki.post(key = key, notification = initial.copy(title = "Intermediate"))

					val recoveredTitle = snapshots.receiveAsFlow()
						.map { snapshot -> (snapshot as ActiveNotifications.Available).entries.single().notification.extras.getCharSequence(Notification.EXTRA_TITLE) }
						.first { title -> title != "Initial" }
					assertEquals("Latest", recoveredTitle)
					assertEquals(0, shadow.failuresRemaining)
				}
			}
			finally {
				collector.cancel()
			}
		}
	}

	@Test
	@Config(sdk = [21, 23, 35], shadows = [DelayedActiveNotificationsManager::class])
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
			}
			finally {
				collector.cancel()
			}
		}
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
		}
		else {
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

		val withOverride = draft.copy(
			smallIconOverride = TokiIcon.Bitmap(
				bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888),
			)
		).toAndroidNotification()
		if (Build.VERSION.SDK_INT >= 23) {
			val icon = requireNotNull(withOverride.getSmallIcon())
			assertEquals(IconCompat.TYPE_BITMAP, IconCompat.createFromIcon(app, icon).type)
		}
		else {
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
		if (Build.VERSION.SDK_INT >= 23) {
			assertNotNull(notice.getLargeIcon())
		}
		else {
			assertNotNull(notice.largeIcon)
		}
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
	@Config(sdk = [21, 26, 35])
	public fun batchReplyResultsMergeTextAndMimeValues() {
		val text = TokiTextInput(resultKey = "text", prompt = "Reply")
		val extra = TokiTextInput(resultKey = "extra", prompt = "Additional text")
		val image = TokiTextInput(
			resultKey = "image", prompt = "Attach image", allowFreeFormInput = false, allowedDataTypes = setOf("image/png"),
		)
		val imageResult = TokiInputResult(data = mapOf("image/png" to Uri.parse("content://example.test/image")))
		val delivery = Intent()
		delivery.addTokiInputResult(input = image, result = imageResult)
		delivery.addTokiInputResults(
			inputs = listOf(text, extra),
			results = mapOf("text" to TokiInputResult(text = "Yes"), "extra" to TokiInputResult(text = "")),
		)

		assertEquals(mapOf("text" to "Yes", "extra" to ""), delivery.getTokiTextResults())
		assertEquals(
			mapOf("text" to TokiInputResult(text = "Yes"), "image" to imageResult),
			delivery.getTokiInputResults(resultKeys = setOf("missing", "text", "image")),
		)
	}

	@Test
	@Config(sdk = [21, 26, 29, 35])
	public fun standaloneActionsPreserveSupportedInputsAndSelectVisibleReplies() {
		val first = TokiTextInput(resultKey = "first", prompt = "Reply")
		val choice = TokiTextInput(
			resultKey = "choice", prompt = "Select", choices = listOf("Yes"), allowFreeFormInput = false,
		)
		val image = TokiTextInput(
			resultKey = "image", prompt = "Attach image", allowFreeFormInput = false, allowedDataTypes = setOf("image/png"),
		)
		val action = TokiAction(
			id = "reply",
			label = "Reply",
			target = TokiTarget.broadcast(Intent().setClassName(app.packageName, "example.Receiver")),
			inputs = listOf(first, choice, image),
			icon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_email),
			isContextual = true,
		)
		val context = app
		assertEquals(listOf(first, choice, image), action.toAndroidActionCompat(context).toTokiActionSnapshot().inputs)
		val native = action.toAndroidAction(context)
		val expectedInputs = if (Build.VERSION.SDK_INT >= 26) {
			listOf(first, choice, image)
		}
		else {
			listOf(first, choice)
		}
		assertEquals(expectedInputs, native.toTokiActionSnapshot().inputs)

		val notification = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Message",
			actions = listOf(action),
			hasSummarizedContent = true,
		).toAndroidNotification()
		assertNull(notification.toTokiNotificationSnapshot(context).hasSummarizedContent)
		assertEquals(first, notification.findTokiReplyAction()?.input)
		assertEquals(choice, notification.findTokiReplyAction(requiresFreeForm = false)?.input)
		val expectedContextual = if (Build.VERSION.SDK_INT >= 29) {
			listOf("Reply")
		}
		else {
			emptyList()
		}
		assertEquals(expectedContextual, notification.getTokiContextualActions().map { it.label })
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
		assertEquals(
			if (Build.VERSION.SDK_INT >= 29) {
				TokiEditChoices.Enabled
			}
			else {
				TokiEditChoices.Automatic
			}, visibleText.editChoicesBeforeSending
		)
		assertEquals(image.takeIf { Build.VERSION.SDK_INT >= 26 }, visible.inputs.singleOrNull { it.resultKey == "image" })
		if (Build.VERSION.SDK_INT >= 31) {
			assertEquals(true, notification.actions.single().isAuthenticationRequired)
			assertEquals(true, visible.authenticationRequired)
		}
		if (Build.VERSION.SDK_INT >= 29) {
			assertEquals(false, notification.allowSystemGeneratedContextualActions)
		}
		if (Build.VERSION.SDK_INT >= 24) {
			assertEquals(listOf("Earlier"), notification.extras.getCharSequenceArray(NotificationCompat.EXTRA_REMOTE_INPUT_HISTORY)?.toList())
		}
		assertThrows(IllegalArgumentException::class.java) {
			draft.copy(actions = listOf(action.copy(inputs = listOf(text)))).toAndroidNotification()
		}
	}

	@Test
	@Config(sdk = [21, 23, 35])
	public fun postFactoryUsesTheExactActiveIdentityAndRunsOnce() {
		toki.registerChannel(TokiChannel(id = "chat", name = "Chat"))
		val key = "conversation"
		val spec = TokiNotification(channelId = "chat", smallIcon = android.R.drawable.ic_dialog_info, title = "Original")
		toki.post(key = key, notification = spec.copy(title = "Other ID"))
		toki.post(key = "other", notification = spec.copy(title = "Other tag"), id = 7)

		var calls = 0
		assertThrows(IllegalArgumentException::class.java) {
			toki.post(key = " ") {
				calls++
				spec
			}
		}
		assertEquals(0, calls)

		assertEquals(PostResult.Submitted, toki.post(key = key, id = 7) { active ->
			calls++
			assertNull(active)
			spec
		})
		assertEquals(1, calls)

		assertEquals(PostResult.Submitted, toki.post(key = key, id = 7) { active ->
			calls++
			if (Build.VERSION.SDK_INT >= 23) {
				assertEquals(key, active?.tag)
				assertEquals(7, active?.id)
				assertEquals("Original", active?.notification?.extras?.getCharSequence(NotificationCompat.EXTRA_TITLE))
			}
			else {
				assertNull(active)
			}
			spec.copy(title = "Updated")
		})
		assertEquals(2, calls)
		val notifications = shadowOf(manager)
		assertEquals("Updated", notifications.getNotification(key, 7).extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
		assertEquals("Other ID", notifications.getNotification(key, 1).extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
		assertEquals("Other tag", notifications.getNotification("other", 7).extras.getCharSequence(NotificationCompat.EXTRA_TITLE))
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
		assertEquals(
			listOf(PostResult.Submitted), toki.postAllNative(
				listOf(Toki.NativePost(tag = null, id = 30, notification = first.toAndroidNotification())),
			)
		)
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
		if (Build.VERSION.SDK_INT >= 29) {
			assertEquals(true, notification.actions.single().isContextual)
		}
		if (Build.VERSION.SDK_INT >= 31) {
			assertEquals(true, notification.actions.single().isAuthenticationRequired)
		}
		assertThrows(IllegalArgumentException::class.java) {
			draft.copy(actions = listOf(action.copy(icon = null))).toAndroidNotification()
		}
	}

	@Test
	@Config(sdk = [24, 26, 28, 35])
	public fun frameworkMessagingStyleRoundTripsAvailableFields() {
		val sender = TokiPerson(name = "Ada", key = "ada", isImportant = true)
		val attachment = TokiMessageAttachment(mimeType = "image/png", uri = Uri.parse("content://example/image"))
		val style = TokiMessagingStyle(
			user = TokiPerson(name = "Me", key = "self"),
			messages = listOf(
				TokiMessage(
					text = "Image", timestamp = 200L, sender = sender, attachment = attachment,
					extras = Bundle().apply { putString("message-id", "image-1") },
				),
				TokiMessage(text = "Received", timestamp = 201L, sender = null),
			),
			conversationTitle = "Project",
			isGroupConversation = true,
			historicMessages = listOf(TokiMessage(text = "Earlier", timestamp = 100L, sender = sender)),
		)
		val android = style.toAndroidMessagingStyle(context = app)
		val restored = checkNotNull(android.toTokiMessagingStyle(context = app))
		assertEquals("Project", restored.conversationTitle)
		assertEquals(true, restored.isGroupConversation)
		assertEquals("Me", restored.user.name)
		assertEquals(style.user.key.takeIf { Build.VERSION.SDK_INT >= 28 }, restored.user.key)
		assertEquals(listOf("Image", "Received"), restored.messages.map { it.text })
		assertEquals(listOf(200L, 201L), restored.messages.map { it.timestamp })
		assertEquals(attachment, restored.messages.first().attachment)
		assertEquals("image-1".takeIf { Build.VERSION.SDK_INT >= 26 }, restored.messages.first().extras?.getString("message-id"))
		assertEquals("Ada", restored.messages.first().sender?.name)
		assertEquals(sender.key.takeIf { Build.VERSION.SDK_INT >= 28 }, restored.messages.first().sender?.key)
		assertEquals(Build.VERSION.SDK_INT >= 28, restored.messages.first().sender?.isImportant)
		assertNull(restored.messages.last().sender)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 26) {
				listOf("Earlier")
			}
			else {
				emptyList()
			}, restored.historicMessages.map { it.text })
		val oneToOne = style.copy(isGroupConversation = false).toAndroidMessagingStyle(context = app)
		assertEquals(false, oneToOne.toTokiMessagingStyle(context = app)?.isGroupConversation)
	}

	@Test
	@Config(sdk = [26, 29, 30, 35])
	public fun shortcutBubbleUsesTheRegisteredShortcutInsteadOfItsOwnTarget() {
		val draft = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Message",
			shortcutBubble = TokiShortcutBubble(
				shortcutId = "chat-1",
				desiredHeightDp = 250,
				autoExpand = true,
				suppressNotification = true,
			),
		)
		val notification = draft.toAndroidNotification()
		assertEquals("chat-1", notification.getTokiShortcutId())
		val bubble = notification.getTokiBubbleMetadata(context = app)
		if (Build.VERSION.SDK_INT >= 30) {
			checkNotNull(bubble)
			assertEquals("chat-1", bubble.shortcutId)
			assertNull(bubble.activity)
			assertNull(bubble.icon)
			assertEquals(250, bubble.desiredHeightDp)
			assertEquals(true, bubble.autoExpand)
			assertEquals(true, bubble.suppressNotification)
		}
		else {
			assertNull(bubble)
		}
		assertThrows(IllegalArgumentException::class.java) {
			draft.copy(shortcutId = "another-chat").toAndroidNotification()
		}
	}

	@Test
	@Config(sdk = [21, 23, 24, 35])
	public fun mediaStyleKeepsItsSessionAndCompactActionOrder() {
		val session = MediaSession(app, "toki-test")
		try {
			val target = TokiTarget.broadcast(Intent(app, android.content.BroadcastReceiver::class.java))
			val draft = TokiNotification(
				channelId = "media",
				smallIcon = android.R.drawable.ic_media_play,
				title = "Now playing",
				actions = listOf(
					TokiAction(id = "play", label = "Play", target = target),
					TokiAction(id = "pause", label = "Pause", target = target),
				),
				style = TokiMediaStyle(sessionToken = session.sessionToken, compactActionIndices = listOf(1, 0)),
			)
			val built = draft.toAndroidNotification()
			val token = BundleCompat.getParcelable(built.extras, Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java)
			assertEquals(session.sessionToken, token)
			assertArrayEquals(intArrayOf(1, 0), built.extras.getIntArray(Notification.EXTRA_COMPACT_ACTIONS))
			assertThrows(IllegalArgumentException::class.java) {
				draft.copy(style = TokiMediaStyle(compactActionIndices = listOf(2))).toAndroidNotification()
			}
		}
		finally {
			session.release()
		}
	}

	@Test
	@Config(sdk = [31, 35])
	public fun foregroundServiceBehaviorMatchesAndroid() {
		for (behavior in TokiForegroundServiceBehavior.entries) {
			val spec = TokiNotification(
				channelId = "service",
				smallIcon = android.R.drawable.ic_dialog_info,
				title = "Service",
				foregroundServiceBehavior = behavior,
			)
			val expected = Notification.Builder(app, spec.channelId)
				.setForegroundServiceBehavior(behavior.androidValue)
				.build()
			assertEquals(
				ReflectionHelpers.getField<Int>(expected, "mFgsDeferBehavior"),
				ReflectionHelpers.getField<Int>(spec.toAndroidNotification(), "mFgsDeferBehavior"),
			)
		}
	}

	@Test
	@Config(sdk = [21, 23, 30, 31, 35])
	public fun callStyleAttachesTheControlsForEachCallState() {
		val caller = TokiPerson(name = "Ada")
		val intent = Intent(app, android.content.BroadcastReceiver::class.java)
		val answer = TokiTarget.broadcast(Intent(intent).setAction("answer"))
		val decline = TokiTarget.broadcast(Intent(intent).setAction("decline"))
		val hangUp = TokiTarget.broadcast(Intent(intent).setAction("hang-up"))
		val verificationIcon = TokiIcon.Bitmap(bitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888))
		val callStates = mapOf(
			NotificationCompat.CallStyle.CALL_TYPE_INCOMING to TokiCallActions.Incoming(decline = decline, answer = answer),
			NotificationCompat.CallStyle.CALL_TYPE_ONGOING to TokiCallActions.Ongoing(hangUp = hangUp),
			NotificationCompat.CallStyle.CALL_TYPE_SCREENING to TokiCallActions.Screening(hangUp = hangUp, answer = answer),
		)
		for ((type, controls) in callStates) {
			val notice = TokiNotification(
				channelId = "calls",
				smallIcon = android.R.drawable.ic_dialog_info,
				title = "Call",
				style = TokiCallStyle(
					caller = caller,
					call = controls,
					isVideo = true,
					answerButtonColor = Color.GREEN,
					declineButtonColor = Color.RED,
					verificationIcon = verificationIcon,
					verificationText = "Verified caller",
				),
			).toAndroidNotification()
			val extras = notice.extras
			assertEquals(type, extras.getInt(Notification.EXTRA_CALL_TYPE))
			assertEquals(true, extras.getBoolean(Notification.EXTRA_CALL_IS_VIDEO))
			assertEquals("Verified caller", extras.getCharSequence(Notification.EXTRA_VERIFICATION_TEXT))
			val destinations = listOf(Notification.EXTRA_ANSWER_INTENT, Notification.EXTRA_DECLINE_INTENT, Notification.EXTRA_HANG_UP_INTENT)
				.mapNotNull { BundleCompat.getParcelable(extras, it, PendingIntent::class.java) }
				.map { shadowOf(it).savedIntent.action }
				.toSet()
			val expected = when (controls) {
				is TokiCallActions.Incoming -> setOf("decline", "answer")
				is TokiCallActions.Ongoing -> setOf("hang-up")
				is TokiCallActions.Screening -> setOf("hang-up", "answer")
			}
			assertEquals(expected, destinations)
			val recovered = requireNotNull(notice.getTokiCallStyle(app))
			assertEquals(caller, recovered.caller)
			assertEquals(true, recovered.isVideo)
			assertEquals(Color.GREEN, recovered.answerButtonColor)
			assertEquals(Color.RED, recovered.declineButtonColor)
			assertNotNull(recovered.verificationIcon)
			val recoveredTargets = when (val call = recovered.call) {
				is TokiCallActions.Incoming -> listOf(call.answer, call.decline)
				is TokiCallActions.Ongoing -> listOf(call.hangUp)
				is TokiCallActions.Screening -> listOf(call.answer, call.hangUp)
			}
			assertEquals(expected, recoveredTargets.map { shadowOf(it.toAndroidPendingIntent(app)).savedIntent.action }.toSet())
			val missingControls = notice.clone().apply {
				this.extras.remove(NotificationCompat.EXTRA_ANSWER_INTENT)
				this.extras.remove(NotificationCompat.EXTRA_HANG_UP_INTENT)
			}
			assertNull(missingControls.getTokiCallStyle(app))
		}
		assertThrows(IllegalArgumentException::class.java) {
			TokiCallStyle(caller = TokiPerson(name = ""), call = TokiCallActions.Ongoing(hangUp = hangUp))
		}
	}

	@Test
	@Config(sdk = [21, 23, 24, 26, 29, 35])
	public fun carConversationKeepsItsOwnReplyAndInvisibleActions() {
		val input = TokiTextInput(
			resultKey = "voice-reply",
			prompt = "Reply",
			choices = listOf("On my way"),
			editChoicesBeforeSending = TokiEditChoices.Disabled,
		)
		val notice = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Message",
			invisibleActions = listOf(
				TokiAction(
					id = "mute", label = "Mute", target = TokiTarget.broadcast(Intent("mute").setPackage(app.packageName)),
					icon = TokiIcon.Resource(id = android.R.drawable.ic_dialog_info)
				),
			),
			car = TokiCarOptions(
				color = Color.BLUE,
				largeIcon = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888),
				unreadConversation = TokiCarConversation(
					participant = "Ada",
					messages = listOf("First", "Second"),
					latestTimestampMillis = 123456L,
					onRead = TokiTarget.broadcast(Intent(app, android.content.BroadcastReceiver::class.java).setAction("read")),
					reply = TokiCarReply(
						target = TokiTarget.broadcast(Intent(app, android.content.BroadcastReceiver::class.java).setAction("reply")),
						input = input,
					),
				),
			),
		).toAndroidNotification()
		if (Build.VERSION.SDK_INT < 23) {
			assertNull(notice.getTokiCarOptions())
			return
		}
		assertEquals("Mute", notice.getTokiInvisibleActions().single().label)
		val car = checkNotNull(notice.getTokiCarOptions())
		assertEquals(Color.BLUE, car.color)
		assertEquals(12, car.largeIcon?.width)
		val conversation = checkNotNull(car.unreadConversation)
		assertEquals("Ada", conversation.participant)
		assertEquals(listOf("Ada"), conversation.participants)
		assertEquals(listOf("First", "Second"), conversation.messages)
		assertEquals(123456L, conversation.latestTimestampMillis)
		val read = checkNotNull(conversation.onRead)
		val reply = checkNotNull(conversation.replyTarget)
		assertEquals("read", shadowOf(read).savedIntent.action)
		assertEquals("reply", shadowOf(reply).savedIntent.action)
		if (Build.VERSION.SDK_INT >= 31) {
			assertEquals(true, read.isImmutable)
			assertEquals(false, reply.isImmutable)
		}
		val expected = if (Build.VERSION.SDK_INT >= 29) {
			input
		}
		else {
			input.copy(editChoicesBeforeSending = TokiEditChoices.Automatic)
		}
		assertEquals(expected, conversation.replyInput)
	}

	@Test
	@Config(sdk = [21, 24, 26, 29, 35])
	public fun wearableActionsPreservePresentationAndReplies() {
		val wearableOptions = TokiWearableActionOptions(
			availableOffline = false,
			displayInline = true,
			launchesActivity = true,
		)
		val draft = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Message",
			actions = listOf(
				TokiAction(
					id = "open", label = "Open", target = TokiTarget.activity(Intent(app, android.app.Activity::class.java)),
					wearable = wearableOptions,
				)
			),
		)
		val reply = TokiAction(
			id = "reply",
			label = "Reply",
			target = TokiTarget.broadcast(Intent(app, android.content.BroadcastReceiver::class.java)),
			semanticAction = TokiSemanticAction.Reply,
			wearable = wearableOptions,
			inputs = listOf(
				TokiTextInput(resultKey = "text", prompt = "Message"),
				TokiTextInput(
					resultKey = "attachment",
					prompt = "Attachment",
					allowFreeFormInput = false,
					allowedDataTypes = setOf("image/png"),
				),
			),
		)
		val options = TokiWearableOptions(
			actions = listOf(reply),
			primaryActionId = reply.id,
			contentIntentAvailableOffline = false,
			startScrollAtBottom = true,
			contentIntentLaunchesActivity = true,
			dismissalId = "chat-1",
			bridgeTag = "chat",
		)
		val notice = draft.copy(wearable = options).toAndroidNotification()
		val ordinary = notice.getTokiActions().single()
		assertEquals("Open", ordinary.label)
		assertEquals(wearableOptions, ordinary.wearable)
		val watch = checkNotNull(notice.getTokiWearableOptions())
		assertEquals(0, watch.primaryActionIndex)
		assertEquals(false, watch.contentIntentAvailableOffline)
		assertEquals(true, watch.startScrollAtBottom)
		assertEquals(Build.VERSION.SDK_INT >= 24, watch.contentIntentLaunchesActivity)
		assertEquals(options.dismissalId.takeIf { Build.VERSION.SDK_INT >= 24 }, watch.dismissalId)
		assertEquals(options.bridgeTag.takeIf { Build.VERSION.SDK_INT >= 26 }, watch.bridgeTag)
		val watchReply = watch.actions.single()
		assertEquals("Reply", watchReply.label)
		assertEquals(TokiSemanticAction.Reply, watchReply.semanticAction)
		assertEquals(wearableOptions, watchReply.wearable)
		assertEquals(
			listOf("text", "attachment").take(
				if (Build.VERSION.SDK_INT >= 26) {
					2
				}
				else {
					1
				}
			), watchReply.inputs.map { it.resultKey })
		if (Build.VERSION.SDK_INT >= 26) {
			assertEquals(setOf("image/png"), watchReply.inputs.last().allowedDataTypes)
		}
		assertNull(draft.toAndroidNotification().getTokiWearableOptions())
		val fallback = draft.copy(wearable = TokiWearableOptions(primaryActionId = "open")).toAndroidNotification()
		assertEquals(0, fallback.getTokiWearableOptions()?.primaryActionIndex)
		assertEquals(emptyList<TokiActionSnapshot>(), fallback.getTokiWearableOptions()?.actions)
		assertThrows(IllegalArgumentException::class.java) {
			draft.copy(wearable = options.copy(primaryActionId = "open")).toAndroidNotification()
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
		}
		else {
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
		}
		else {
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
			if (Build.VERSION.SDK_INT >= 30) {
				setConversationId("parent", "ada")
			}
			if (Build.VERSION.SDK_INT >= 33) {
				setBlockable(true)
			}
		}
		val snapshot = TokiRegisteredChannel(native = native)

		assertEquals(sound, snapshot.sound)
		assertEquals(audio, snapshot.audioAttributes)
		assertEquals(true, snapshot.vibrationEnabled)
		snapshot.vibrationPattern?.set(1, 999)
		assertArrayEquals(longArrayOf(0, 100, 50, 100), snapshot.vibrationPattern)
		if (Build.VERSION.SDK_INT >= 35) {
			assertNotNull(snapshot.vibrationEffect)
		}
		else {
			assertNull(snapshot.vibrationEffect)
		}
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
		if (Build.VERSION.SDK_INT < 26) {
			return
		}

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
		val bigText = draft.copy(
			style = TokiBigTextStyle(
				text = "Expanded body", expandedTitle = "Expanded chat", summary = "One update",
			)
		).toAndroidNotification().extras
		val inbox = draft.copy(
			style = TokiInboxStyle(
				lines = listOf("First", "Second"), expandedTitle = "Inbox", summary = "Two updates",
			)
		).toAndroidNotification().extras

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
		}
		else {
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
			messages = listOf(
				TokiMessage(
					text = "Ada shared an image",
					timestamp = 2L,
					sender = TokiPerson(name = "Ada"),
					attachment = attachment,
					extras = Bundle().apply { putString("messageId", "42") },
				)
			),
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
			if (value is ByteArray) {
				assertArrayEquals(value, actual.getByteArray(key))
			}
			else {
				assertEquals(value, actual.get(key))
			}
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
		if (Build.VERSION.SDK_INT >= 29) {
			assertNotNull(notification.bubbleMetadata?.icon)
		}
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
		assertNull(toki.getBubbleSettings())
		assertEquals(false, toki.canPostPromotedNotifications())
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
			if (Build.VERSION.SDK_INT >= 24) {
				entry.overrideGroupKey = overrideGroup
			}
			return TokiStatusBarNotification(androidEntry = entry)
		}

		val appGrouped = snapshot(appGroup = "conversation", overrideGroup = null)
		val systemGrouped = snapshot(appGroup = null, overrideGroup = "system-group")
		val ungrouped = snapshot(appGroup = null, overrideGroup = null)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 29) {
				12345
			}
			else {
				null
			}, systemGrouped.uid
		)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 24) {
				"system-group"
			}
			else {
				null
			}, systemGrouped.overrideGroupKey
		)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 24) {
				true
			}
			else {
				null
			}, systemGrouped.isGroup
		)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 24) {
				false
			}
			else {
				null
			}, ungrouped.isGroup
		)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 30) {
				true
			}
			else {
				null
			}, appGrouped.isAppGroup
		)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 30) {
				false
			}
			else {
				null
			}, systemGrouped.isAppGroup
		)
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
	@Config(sdk = [21, 26, 35])
	public fun tvOverridesKeepTheirOwnTargetsAndChannel() {
		val draft = TokiNotification(channelId = "messages", smallIcon = android.R.drawable.ic_dialog_info, title = "Message")
		val flags = if (Build.VERSION.SDK_INT >= 23) {
			PendingIntent.FLAG_IMMUTABLE
		}
		else {
			0
		}
		val open = PendingIntent.getActivity(app, 0, Intent(app, android.app.Activity::class.java), flags)
		val dismiss = PendingIntent.getBroadcast(app, 0, Intent("toki.test.DISMISS_TV").setPackage(app.packageName), flags)
		val notice = draft.copy(
			tv = TokiTvOptions(
				channelId = "tv-messages",
				open = TokiTarget.pendingIntent(open),
				onDismiss = TokiTarget.pendingIntent(dismiss),
				suppressShowOverApps = true,
			),
		).toAndroidNotification()
		assertNull(notice.contentIntent)
		assertNull(notice.deleteIntent)
		if (Build.VERSION.SDK_INT < 26) {
			assertNull(notice.getTokiTvOptions())
			return
		}
		val tv = checkNotNull(notice.getTokiTvOptions())
		assertEquals("tv-messages", tv.channelId)
		assertEquals(open, tv.open)
		assertEquals(dismiss, tv.onDismiss)
		assertEquals(true, tv.suppressShowOverApps)
		if (Build.VERSION.SDK_INT >= 35) {
			val nativeTv = Notification.TvExtender(notice)
			assertEquals(true, nativeTv.isAvailableOnTv)
			assertEquals(tv.channelId, nativeTv.channelId)
			assertEquals(tv.onDismiss, nativeTv.deleteIntent)
		}
		assertNull(draft.toAndroidNotification().getTokiTvOptions())
		assertNotNull(draft.copy(tv = TokiTvOptions()).toAndroidNotification().getTokiTvOptions())
	}

	@Test
	@Config(sdk = [21, 24, 26, 31, 35])
	public fun fullScreenAndCustomViewsBuildWithAndroidPresentationOptions() {
		val draft = TokiNotification(
			channelId = "alarms",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Alarm",
			tickerText = "Alarm ringing",
			customViews = TokiCustomViews(
				collapsed = RemoteViews(app.packageName, android.R.layout.simple_list_item_1),
				expanded = RemoteViews(app.packageName, android.R.layout.simple_list_item_2),
				headsUp = RemoteViews(app.packageName, android.R.layout.simple_spinner_item),
			),
			fullScreenIntent = TokiFullScreenIntent(
				target = TokiTarget.activity(Intent(app, android.app.Activity::class.java)),
			),
		)

		@Suppress("DEPRECATION")
		val notification = draft.toAndroidNotification().also {
			assertEquals(android.R.layout.simple_list_item_1, it.contentView.layoutId)
			assertEquals(android.R.layout.simple_list_item_2, it.bigContentView.layoutId)
			assertEquals(android.R.layout.simple_spinner_item, it.headsUpContentView.layoutId)
		}
		val snapshot = notification.toTokiNotificationSnapshot(context = app)
		assertEquals("Alarm ringing", snapshot.tickerText)
		assertNotNull(snapshot.fullScreenIntent)
		if (Build.VERSION.SDK_INT >= 31) {
			assertEquals(true, snapshot.fullScreenIntent?.isActivity)
		}
		assertEquals(true, notification.flags and Notification.FLAG_HIGH_PRIORITY != 0)
		val decorated = draft.copy(style = TokiDecoratedCustomViewStyle).toAndroidNotification()
		assertEquals("Alarm", decorated.toTokiNotificationSnapshot(context = app).title)
		assertThrows(IllegalArgumentException::class.java) {
			draft.copy(fullScreenIntent = TokiFullScreenIntent(target = TokiTarget.broadcast(Intent("dismiss"))))
				.toAndroidNotification()
		}
	}

	@Test
	@Config(sdk = [21, 25, 26, 35])
	@Suppress("DEPRECATION")
	public fun legacyAlertsOnlyApplyBeforeChannels() {
		val sound = Uri.parse("content://example/alarm")
		val draft = TokiNotification(
			channelId = "alarms",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Alarm",
			legacyAlerts = TokiLegacyAlerts(
				sound = sound,
				audioStreamType = android.media.AudioManager.STREAM_ALARM,
				vibrationTimingsMillis = listOf(0L, 80L),
				lights = TokiNotificationLights(color = Color.BLUE, onMillis = 100, offMillis = 200),
				defaults = setOf(TokiAlertDefault.Lights),
			),
		)
		val notification = draft.toAndroidNotification()
		if (Build.VERSION.SDK_INT < 26) {
			assertEquals(sound, notification.sound)
			assertEquals(AudioAttributes.USAGE_ALARM, notification.audioAttributes.usage)
			assertArrayEquals(longArrayOf(0, 80), notification.vibrate)
			assertEquals(Color.BLUE, notification.ledARGB)
			assertEquals(100, notification.ledOnMS)
			assertEquals(200, notification.ledOffMS)
			assertEquals(Notification.DEFAULT_LIGHTS, notification.defaults)
		}
		else {
			assertNull(notification.sound)
			assertNull(notification.vibrate)
			assertEquals(0, notification.ledARGB)
			assertEquals(0, notification.defaults)
		}
	}

	@Test
	@Config(sdk = [21, 23, 26, 29, 31, 35])
	public fun notificationSnapshotReadsAndroidContentAndRespectsApiLevels() {
		val notification = TokiNotification(
			channelId = "messages",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Messages",
			text = "One unread",
			subtext = "Ada",
			autoCancel = true,
			onlyAlertOnce = true,
			visibility = TokiVisibility.Secret,
			groupKey = "chats",
			groupSummary = true,
			groupAlertBehavior = TokiGroupAlertBehavior.Children,
			sortKey = "001",
			localOnly = true,
			badgeIconType = TokiBadgeIconType.Small,
			settingsText = "Chat settings",
			expiresAfter = 4.seconds,
			allowSystemGeneratedContextualActions = false,
		).toAndroidNotification()
		val snapshot = notification.toTokiNotificationSnapshot(context = app)
		assertEquals("Messages", snapshot.title)
		assertEquals("One unread", snapshot.text)
		assertEquals("Ada", snapshot.subtext)
		assertEquals(true, snapshot.autoCancel)
		assertEquals(true, snapshot.onlyAlertOnce)
		assertEquals(TokiVisibility.Secret, snapshot.visibility)
		assertEquals("chats", snapshot.groupKey)
		assertEquals(true, snapshot.groupSummary)
		assertEquals("001", snapshot.sortKey)
		assertEquals(true, snapshot.localOnly)
		if (Build.VERSION.SDK_INT >= 23) {
			assertNotNull(snapshot.smallIcon)
		}
		else {
			assertNull(snapshot.smallIcon)
		}
		if (Build.VERSION.SDK_INT >= 26) {
			assertEquals("messages", snapshot.channelId)
			assertEquals(TokiGroupAlertBehavior.Children, snapshot.groupAlertBehavior)
			assertEquals(TokiBadgeIconType.Small, snapshot.badgeIconType)
			assertEquals("Chat settings", snapshot.settingsText)
			assertEquals(4.seconds, snapshot.expiresAfter)
		}
		else {
			assertNull(snapshot.channelId)
			assertNull(snapshot.groupAlertBehavior)
			assertNull(snapshot.badgeIconType)
			assertNull(snapshot.settingsText)
			assertNull(snapshot.expiresAfter)
		}
		assertEquals(
			if (Build.VERSION.SDK_INT >= 29) {
				false
			}
			else {
				null
			}, snapshot.allowSystemGeneratedContextualActions
		)
		assertEquals(
			if (Build.VERSION.SDK_INT >= 31) {
				false
			}
			else {
				null
			}, snapshot.hasImage
		)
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

/** Models a platform post that becomes queryable after the first two reads. */
@Implements(NotificationManager::class)
public class DelayedActiveNotificationsManager : ShadowNotificationManager() {
	private var readsWithActiveNotifications = 0

	@Implementation(minSdk = 23)
	public override fun getActiveNotifications(): Array<StatusBarNotification> {
		val notifications = super.getActiveNotifications()
		if (notifications.isNotEmpty() && ++readsWithActiveNotifications <= 2) {
			return emptyArray()
		}
		return notifications
	}
}

/** Models the Android 6.0 framework exception observed in the instrumentation benchmark. */
@Implements(NotificationManager::class)
public class MarshmallowActiveNotificationsManager : ShadowNotificationManager() {
	public var failuresRemaining: Int = 0
	public var failUnexpectedly: Boolean = false
	public var afterLastTransientFailure: (() -> Unit)? = null
	public var afterSuccessfulRead: (() -> Unit)? = null

	@Implementation(minSdk = 23)
	public override fun getActiveNotifications(): Array<StatusBarNotification> {
		if (failUnexpectedly) {
			throw NullPointerException("Unexpected notification read failure")
		}
		if (failuresRemaining > 0) {
			failuresRemaining--
			if (failuresRemaining == 0) {
				afterLastTransientFailure?.invoke()
			}
			throw NullPointerException("Attempt to invoke ParceledListSlice.getList() on a null object reference").apply {
				stackTrace = arrayOf(StackTraceElement("android.app.NotificationManager", "getActiveNotifications", "NotificationManager.java", 683))
			}
		}
		val snapshot = super.getActiveNotifications()
		afterSuccessfulRead?.invoke()
		return snapshot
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
