package com.elianfabian.toki.sample

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.session.MediaSession
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Parcel
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.os.BundleCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.elianfabian.toki.Toki
import com.elianfabian.toki.toAndroidNotification
import com.elianfabian.toki.toAndroidActionBuilder
import com.elianfabian.toki.Toki.ActiveNotifications
import com.elianfabian.toki.TokiBigTextStyle
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.toTokiNotificationSnapshot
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
import com.elianfabian.toki.TokiProgressStyle
import com.elianfabian.toki.TokiAction
import com.elianfabian.toki.TokiActionEmphasis
import com.elianfabian.toki.TokiActionStyle
import com.elianfabian.toki.TokiIcon
import com.elianfabian.toki.TokiCallActions
import com.elianfabian.toki.TokiCallStyle
import com.elianfabian.toki.getTokiCallStyle
import com.elianfabian.toki.TokiCarConversation
import com.elianfabian.toki.TokiCarOptions
import com.elianfabian.toki.TokiPerson
import com.elianfabian.toki.TokiProgressSemanticStyle
import com.elianfabian.toki.TokiMetric
import com.elianfabian.toki.TokiMediaStyle
import com.elianfabian.toki.TokiMetricClock
import com.elianfabian.toki.TokiMetricDateFormat
import com.elianfabian.toki.TokiMetricDirection
import com.elianfabian.toki.TokiMetricStyle
import com.elianfabian.toki.TokiMetricTimeFormat
import com.elianfabian.toki.TokiMetricValue
import com.elianfabian.toki.TokiPendingIntentDelivery
import com.elianfabian.toki.TokiPendingIntentOptions
import com.elianfabian.toki.TokiPendingIntentSendResult
import com.elianfabian.toki.sendTokiPendingIntent
import com.elianfabian.toki.toAndroidPendingIntent
import com.elianfabian.toki.TokiSemanticStyle
import com.elianfabian.toki.getTokiMetricStyle
import com.elianfabian.toki.TokiProjectedOptions
import com.elianfabian.toki.TokiShortcutBubble
import com.elianfabian.toki.TokiSemanticAction
import com.elianfabian.toki.TokiTextInput
import com.elianfabian.toki.TokiWearableOptions
import com.elianfabian.toki.getTokiCarOptions
import com.elianfabian.toki.getTokiBubbleMetadata
import com.elianfabian.toki.getTokiProgressStyle
import com.elianfabian.toki.getTokiShortCriticalText
import com.elianfabian.toki.getTokiWearableOptions
import com.elianfabian.toki.isPromotionRequested
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
public class NotificationTest {
	private val toki = Toki.getInstance()
	private val instrumentation = InstrumentationRegistry.getInstrumentation()
	private val app = instrumentation.targetContext
	private val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

	@Test
	public fun mediaStylePreservesAndroidPlaybackMetadata() {
		val session = MediaSession(app, "toki-test")
		try {
			val notice = TokiNotification(
				channelId = remindersChannel.id,
				smallIcon = android.R.drawable.ic_media_play,
				title = "Now playing",
				actions = listOf(
					TokiAction(
						id = "pause",
						label = "Pause",
						icon = TokiIcon.Resource(id = android.R.drawable.ic_media_pause),
						target = TokiTarget.broadcast(Intent(app, ChatReceiver::class.java).setAction("pause")),
					),
				),
				style = TokiMediaStyle(sessionToken = session.sessionToken, compactActionIndices = listOf(0)),
			).toAndroidNotification()
			val token = BundleCompat.getParcelable(notice.extras, Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java)
			assertEquals(session.sessionToken, token)
			assertEquals(listOf(0), notice.extras.getIntArray(Notification.EXTRA_COMPACT_ACTIONS)?.toList())
			assertEquals("Pause", notice.actions.single().title)
		}
		finally {
			session.release()
		}
	}

	@Test
	public fun summarizedContentUsesAndroidsMetadataAndMinorVersion() {
		val spec = TokiNotification(
			channelId = "summaries",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "Summary",
			style = TokiBigTextStyle(text = "Expanded summary"),
			hasSummarizedContent = true,
		)
		val native = spec.toAndroidNotification()
		val supported = Build.VERSION.SDK_INT >= 36 &&
			Build.VERSION.SDK_INT_FULL > Build.VERSION_CODES_FULL.BAKLAVA
		assertEquals(true.takeIf { supported }, native.toTokiNotificationSnapshot(app).hasSummarizedContent)
		assertEquals("Expanded summary", native.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT))
		val ordinary = spec.copy(hasSummarizedContent = false).toAndroidNotification()
		assertEquals(false.takeIf { supported }, ordinary.toTokiNotificationSnapshot(app).hasSummarizedContent)
	}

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
	public fun wearableAndCarMetadataSurviveNotificationParceling() {
		assumeTrue(Build.VERSION.SDK_INT >= 26)
		val action = TokiAction(
			id = "share",
			label = "Share image",
			target = TokiTarget.broadcast(Intent(app, ChatReceiver::class.java).setAction("share")),
			input = TokiTextInput(
				resultKey = "image",
				prompt = "Choose an image",
				allowFreeFormInput = false,
				allowedDataTypes = setOf("image/png"),
			),
		)
		val notification = reminderNotice().copy(
			actions = listOf(action),
			wearable = TokiWearableOptions(actions = listOf(action), primaryActionId = action.id),
			car = TokiCarOptions(unreadConversation = TokiCarConversation(participant = "Ada", messages = listOf("Hello"))),
		).toAndroidNotification()
		val parcel = Parcel.obtain()
		val roundTrip = try {
			notification.writeToParcel(parcel, 0)
			parcel.setDataPosition(0)
			Notification.CREATOR.createFromParcel(parcel)
		}
		finally {
			parcel.recycle()
		}
		val watch = checkNotNull(roundTrip.getTokiWearableOptions())
		assertEquals(0, watch.primaryActionIndex)
		assertEquals(setOf("image/png"), watch.actions.single().inputs.single().allowedDataTypes)
		assertEquals(setOf("image/png"), roundTrip.getTokiActions().single().inputs.single().allowedDataTypes)
		val rebuilt = roundTrip.actions.single().toAndroidActionBuilder().build()
		assertEquals(listOf("image"), rebuilt.dataOnlyRemoteInputs.map { it.resultKey })
		assertEquals(listOf("Hello"), roundTrip.getTokiCarOptions()?.unreadConversation?.messages)
	}

	@Test
	public fun nativeProgressStyleRetainsSegmentsAndPoints() {
		assumeTrue(Build.VERSION.SDK_INT >= 36)
		val style = TokiProgressStyle(
			value = 6,
			segments = listOf(TokiProgressStyle.Segment(length = 10, id = 4)),
			points = listOf(TokiProgressStyle.Point(position = 5, id = 9)),
			styledByProgress = false,
		)
		val notification = reminderNotice().copy(
			progressStyle = style,
			requestPromotedOngoing = true,
			shortCriticalText = "5 min",
		).toAndroidNotification()
		assertEquals(style, notification.getTokiProgressStyle(context = app))
		assertTrue(notification.isPromotionRequested())
		assertEquals("5 min", notification.getTokiShortCriticalText())
	}

	@Test
	public fun projectionTargetIsSeparateFromThePhoneTarget() {
		val phone = PendingIntent.getActivity(
			app, 0, Intent(app, DetailActivity::class.java).setAction("phone"), PendingIntent.FLAG_IMMUTABLE,
		)
		val projected = PendingIntent.getActivity(
			app, 0, Intent(app, DetailActivity::class.java).setAction("projected"), PendingIntent.FLAG_IMMUTABLE,
		)
		val native = reminderNotice().copy(
			open = TokiTarget.pendingIntent(phone),
			projected = TokiProjectedOptions(open = TokiTarget.pendingIntent(projected)),
		).toAndroidNotification()

		assertEquals(phone, native.contentIntent)
		val snapshot = native.toTokiNotificationSnapshot(app)
		assertEquals(projected.takeIf { Build.VERSION.SDK_INT >= 37 }, snapshot.projectedOpen)
		assertNull(snapshot.bridgedMetadata)
	}

	@Test
	public fun shortcutBubbleCanBeSuppressedWithoutHidingTheNotification() {
		val notification = reminderNotice().copy(
			shortcutBubble = TokiShortcutBubble(shortcutId = "chat-ada", desiredHeightDp = 250, suppressible = true),
			locusId = "chat-ada",
		).toAndroidNotification()
		val metadata = notification.getTokiBubbleMetadata(app)
		if (Build.VERSION.SDK_INT >= 30) {
			val bubble = checkNotNull(metadata)
			assertEquals("chat-ada", bubble.shortcutId)
			assertEquals(250, bubble.desiredHeightDp)
			assertEquals(true.takeIf { Build.VERSION.SDK_INT >= 31 }, bubble.isBubbleSuppressible)
			assertEquals(false, bubble.suppressNotification)
		}
		else {
			assertNull(metadata)
		}
	}

	@Test
	public fun semanticProgressKeepsTheNotificationMetadata() {
		assumeTrue(Build.VERSION.SDK_INT >= 36)
		val style = TokiProgressStyle(
			value = 5,
			segments = listOf(TokiProgressStyle.Segment(length = 10, id = 1, semanticStyle = TokiProgressSemanticStyle.Safe)),
			points = listOf(TokiProgressStyle.Point(position = 4, id = 2, semanticStyle = TokiProgressSemanticStyle.Caution)),
		)
		val notification = reminderNotice().copy(
			progressStyle = style,
			groupKey = "navigation",
			requestPromotedOngoing = true,
			shortCriticalText = "5 min",
		).toAndroidNotification()
		val expected = if (Build.VERSION.SDK_INT >= 37) {
			style
		}
		else {
			style.copy(
				segments = listOf(TokiProgressStyle.Segment(length = 10, id = 1)),
				points = listOf(TokiProgressStyle.Point(position = 4, id = 2)),
			)
		}

		assertEquals(expected, notification.getTokiProgressStyle(context = app))
		assertEquals("navigation", notification.group)
		assertTrue(notification.isPromotionRequested())
		assertEquals("5 min", notification.getTokiShortCriticalText())
	}

	@Test
	public fun metricStylesRoundTripAllValueTypesAndKeepTheFallbackText() {
		val base = reminderNotice().copy(title = "Trip", text = "Arrival in five minutes")
		if (Build.VERSION.SDK_INT < 37) {
			val style = TokiMetricStyle(metrics = listOf(TokiMetric(value = TokiMetricValue.FixedInt(value = 5), label = "Minutes")))
			val notification = base.copy(metricStyle = style).toAndroidNotification()
			assertNull(notification.getTokiMetricStyle(app))
			assertEquals(base.text, NotificationCompat.getContentText(notification))
			return
		}

		val wallClock = TokiMetricClock.WallClock(zeroTime = Instant.parse("2026-12-01T10:00:00Z"))
		val elapsed = TokiMetricClock.ElapsedRealtime(zeroTimeMillis = 100_000)
		val paused = TokiMetricClock.Paused(duration = 15.seconds)
		val values = listOf(
			TokiMetricValue.FixedInt(value = 5, unit = "km"),
			TokiMetricValue.FixedFloat(value = 15.125f, unit = "km", minFractionDigits = 1, maxFractionDigits = 3),
			TokiMetricValue.FixedText(value = "Ready"),
			TokiMetricValue.FixedDate(value = LocalDate.of(2026, 12, 1), format = TokiMetricDateFormat.Short),
			TokiMetricValue.FixedTime(value = LocalTime.of(10, 30)),
		) + listOf(wallClock, elapsed, paused).flatMap { clock ->
			TokiMetricDirection.entries.map { direction ->
				TokiMetricValue.TimeDifference(clock = clock, direction = direction, format = TokiMetricTimeFormat.Chronometer)
			}
		}
		values.chunked(3).forEach { group ->
			val metrics = group.mapIndexed { index, value ->
				TokiMetric(value = value, label = "Metric ${index + 1}", semanticStyle = TokiSemanticStyle.Info)
			}
			val style = TokiMetricStyle(metrics = metrics, criticalMetricIndex = metrics.lastIndex)
			val native = base.copy(metricStyle = style).toAndroidNotification()
			assertEquals(style, native.getTokiMetricStyle(app))
			assertEquals(base.text, NotificationCompat.getContentText(native))
		}
	}

	@Test
	public fun pendingIntentReportsCompletionOnlyForTheSuccessfulSend() {
		val target = TokiTarget.broadcast(
			intent = Intent(app, ChatReceiver::class.java).setAction("example.ONE_SHOT"),
			tokenOptions = TokiPendingIntentOptions(oneShot = true),
		)
		val token = target.toAndroidPendingIntent(app, forReply = true)
		val handler = Handler(Looper.getMainLooper())
		val deliveries = LinkedBlockingQueue<TokiPendingIntentDelivery>()

		assertEquals(
			TokiPendingIntentSendResult.Submitted,
			token.sendTokiPendingIntent(
				context = app,
				fillIn = Intent().putExtra("message", "Hello"),
				handler = handler,
				onFinished = deliveries::add,
			),
		)
		val delivery = checkNotNull(deliveries.poll(5, TimeUnit.SECONDS))
		assertEquals(token, delivery.token)
		assertEquals("Hello", delivery.intent?.getStringExtra("message"))
		assertEquals(TokiPendingIntentSendResult.Canceled, token.sendTokiPendingIntent(handler = handler, onFinished = deliveries::add))
		instrumentation.waitForIdleSync()
		assertNull(deliveries.poll())
	}

	@Test
	public fun callStyleKeepsCustomActionHintsAndInputsOnTheOriginalAction() {
		assumeTrue(Build.VERSION.SDK_INT >= 31)
		val reply = TokiTextInput(
			resultKey = "image",
			prompt = "Choose an image",
			allowFreeFormInput = false,
			allowedDataTypes = setOf("image/png"),
		)
		val customAction = TokiAction(
			id = "share",
			label = "Share",
			target = TokiTarget.broadcast(Intent(app, ChatReceiver::class.java).setAction("share")),
			input = reply,
			semanticAction = TokiSemanticAction.Play,
			emphasisHint = TokiActionEmphasis.Secondary,
			styleHint = TokiActionStyle.TextOnly,
		)
		val notification = reminderNotice().copy(
			style = TokiCallStyle(
				caller = TokiPerson(name = "Ada"),
				call = TokiCallActions.Ongoing(
					hangUp = TokiTarget.broadcast(Intent(app, ChatReceiver::class.java).setAction("hang-up")),
				),
			),
			actions = listOf(customAction),
		).toAndroidNotification()
		val actions = notification.getTokiActions()
		val share = actions.single { it.label == customAction.label }

		assertEquals(2, actions.size)
		val recoveredCall = requireNotNull(notification.getTokiCallStyle(app))
		val hangUp = (recoveredCall.call as TokiCallActions.Ongoing).hangUp.toAndroidPendingIntent(app)
		assertEquals("Ada", recoveredCall.caller.name)
		assertEquals(actions.single { it !== share }.pendingIntent, hangUp)
		assertEquals(listOf(reply), share.inputs)
		assertTrue(actions.single { it !== share }.inputs.isEmpty())
		assertEquals(
			if (Build.VERSION.SDK_INT >= 37) {
				TokiSemanticAction.Play
			}
			else {
				TokiSemanticAction.None
			}, share.semanticAction
		)
		assertEquals(TokiActionEmphasis.Secondary.takeIf { Build.VERSION.SDK_INT >= 37 }, share.emphasisHint)
		assertEquals(TokiActionStyle.TextOnly.takeIf { Build.VERSION.SDK_INT >= 37 }, share.styleHint)
		assertTrue(share.extras.keySet().none { it.startsWith("com.elianfabian.toki.actionIndex") })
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
		if (Build.VERSION.SDK_INT >= 26) {
			assertNotNull(manager.getNotificationChannel("chats"))
		}
	}

	@Test
	public fun replyAndDismissReachTheirOwnReceiverTargets() {
		val first = app.chatNotice("Ada", 1).toAndroidNotification(key = "chat/Ada")
		val second = app.chatNotice("Sam", 1).toAndroidNotification(key = "chat/Sam")
		post("Sam", 2)
		val reply = first.getTokiActions().first()
		val input = reply.inputs.single()
		assertEquals(chatReplyChoices, input.choices)
		assertTrue(reply.pendingIntent != second.getTokiActions().first().pendingIntent)
		val update = app.chatNotice("Ada", 2)
		val reordered = update.copy(actions = update.actions.reversed()).toAndroidNotification(key = "chat/Ada")
		assertEquals(reply.pendingIntent, reordered.getTokiActions().last().pendingIntent)
		assertEquals("Mark read", first.getTokiInvisibleActions().single().label)
		val delivered = Intent()
		delivered.addTokiInputResult(input = input, result = TokiInputResult(text = "Thanks!"))
		delivered.setTokiInputSource(TokiInputSource.Choice)
		ActivityScenario.launch(MainActivity::class.java).use {
			requireNotNull(reply.pendingIntent).send(app, 0, delivered)
			awaitEvents("Reply to Ada: Thanks!")
			second.deleteIntent.send()
			awaitEvents("Dismissed chat Sam")
		}
	}

	@Test
	public fun typedButtonsCheckHandlerKind() {
		val actions = app.chatNotice("Ada", 1).actions
		val reply = actions.first()
		val command = actions.last()

		assertEquals(reply.id, TokiAction.textInput(label = "Reply", target = reply.target).id)
		assertEquals(command.id, TokiAction.action(label = "Mark read", target = command.target).id)
		assertTrue(runCatching { TokiAction.action(label = "Reply", target = reply.target) }.exceptionOrNull() is IllegalArgumentException)
		assertTrue(runCatching { TokiAction.textInput(label = "Mark read", target = command.target) }.exceptionOrNull() is IllegalArgumentException)
	}

	@Test
	public fun sameTypedActionRoutesEachButtonAndNotificationIdIndependently() {
		fun markRead(chat: String): TokiAction {
			val target = TokiTarget.typedAction(
				handler = ChatActionHandler::class,
				action = ChatCommand.MarkAsRead(chatId = chat),
			)
			return TokiAction.action(label = "Mark $chat read", target = target)
		}

		val first = reminderNotice().copy(actions = listOf(markRead("Ada"), markRead("Sam")))
			.toAndroidNotification(key = "shared", id = 1).getTokiActions()
		val second = reminderNotice().copy(actions = listOf(markRead("Other")))
			.toAndroidNotification(key = "shared", id = 2).getTokiActions().single()

		assertEquals(3, (first + second).map { it.pendingIntent }.toSet().size)
		ActivityScenario.launch(MainActivity::class.java).use {
			requireNotNull(first[0].pendingIntent).send()
			awaitEvents("Marked Ada as read")
			requireNotNull(first[1].pendingIntent).send()
			awaitEvents("Marked Sam as read")
			requireNotNull(second.pendingIntent).send()
			awaitEvents("Marked Other as read")
		}
	}

	@Test
	public fun textInputTargetCannotBeUsedForDismissal() {
		val notification = app.chatNotice("Ada", 1)
		val reply = notification.actions.first()

		val failure = runCatching {
			notification.copy(onDismiss = reply.target).toAndroidNotification(key = "chat/Ada")
		}.exceptionOrNull()

		assertTrue(failure is IllegalArgumentException)
		assertEquals("A typed text input target requires a text input", failure?.message)
	}

	@Test
	public fun invalidReplyDoesNotOverwriteExistingDismissalTarget() {
		val first = app.chatNotice("Ada", 1).toAndroidNotification(key = "chat/Ada")
		val ada = app.chatNotice("Ada", 1)
		val dismiss = TokiTarget.typedAction(
			handler = ChatActionHandler::class,
			action = ChatCommand.Dismissed(chatId = "Sam"),
		)
		val action = ada.actions.first().copy(target = requireNotNull(ada.open))
		val failure = runCatching {
			ada.copy(
				open = null,
				onDismiss = dismiss,
				actions = listOf(action),
			).toAndroidNotification(key = "chat/Ada")
		}.exceptionOrNull()
		assertTrue(failure is IllegalArgumentException)
		ActivityScenario.launch(MainActivity::class.java).use {
			first.deleteIntent.send()
			awaitEvents("Dismissed chat Ada")
		}
	}

	@Test
	public fun callerCodeSelectsTheAndroidTokenAndUpdatesOnlyItsExtras() {
		fun notice(code: Int, chat: String): TokiNotification {
			return reminderNotice().copy(
				onDismiss = TokiTarget.broadcast(
					Intent(app, ChatReceiver::class.java).setAction("dismiss").putExtra(CHAT, chat),
					requestCode = code,
				),
			)
		}

		val first = notice(410, "old").toAndroidNotification().deleteIntent
		val other = notice(411, "Sam").toAndroidNotification().deleteIntent
		val updated = notice(410, "Ada").toAndroidNotification().deleteIntent
		val flags = PendingIntent.FLAG_NO_CREATE or
			(if (Build.VERSION.SDK_INT >= 23) {
				PendingIntent.FLAG_IMMUTABLE
			}
			else {
				0
			})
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
			}
			else {
				assertEquals(NotificationCompat.PRIORITY_LOW, built.priority)
			}
			assertNull(toki.getBlockReason(channelId))
		}
		finally {
			toki.cancel("external-channel-test")
			if (Build.VERSION.SDK_INT >= 26) {
				manager.deleteNotificationChannel(channelId)
			}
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

		val native = app.chatNotice("Ada", 1).toAndroidNotification(key = "chat/Ada")
		try {
			manager.notify(key, 17, native)
			eventually { ids() == setOf(17) }
			toki.postNative(tag = key, id = 1, notification = native)
			eventually { ids() == setOf(1, 17) }
			toki.cancel(key)
			eventually { ids() == setOf(17) }
		}
		finally {
			toki.cancel(key)
			manager.cancel(key, 17)
		}
	}

	@Test
	public fun activeNotificationsFlowTracksPostsUpdatesAndCancellation() {
		runBlocking {
			if (Build.VERSION.SDK_INT < 23) {
				assertEquals(ActiveNotifications.Unsupported, toki.activeNotifications.first())
				return@runBlocking
			}

			val key = "active-flow-test"
			val notice = reminderNotice().copy(title = "Initial title")
			val snapshots = Channel<ActiveNotifications>(capacity = Channel.UNLIMITED)
			val collector = launch { toki.activeNotifications.collect { snapshots.send(it) } }
			val results = snapshots.receiveAsFlow()
			fun title(snapshot: ActiveNotifications.Available): String? {
				return snapshot.entries.firstOrNull { it.tag == key }?.notification?.extras
					?.getCharSequence(NotificationCompat.EXTRA_TITLE)?.toString()
			}

			suspend fun awaitTitle(expected: String?, step: String) {
				val snapshot = withTimeoutOrNull(5_000) {
					results.first { it is ActiveNotifications.Available && title(it) == expected }
				}
				val currentTitle = (toki.getActiveNotifications() as? ActiveNotifications.Available)?.let { title(it) }
				assertNotNull("$step: expected '$expected' in the flow, Android reports '$currentTitle'", snapshot)
			}
			try {
				awaitTitle(expected = null, step = "Initial snapshot")
				assertEquals(PostResult.Submitted, toki.post(key = key, notification = notice))
				awaitTitle(expected = "Initial title", step = "Post")
				val updated = notice.copy(title = "Updated title")
				assertEquals(PostResult.Submitted, toki.post(key = key, notification = updated))
				awaitTitle(expected = "Updated title", step = "Update")
				// Android 11 can return an enqueued update before the notification assistant's posting delay finishes.
				delay(500)
				toki.cancel(key = key)
				awaitTitle(expected = null, step = "Cancellation")
			}
			finally {
				collector.cancel()
				toki.cancel(key = key)
			}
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
		}
		finally {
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
			}
			else {
				assertNull(snapshot.originalImportance)
			}
		}
		finally {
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
		}
		finally {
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

		val registered = app.chatNotice("Ada", 1).toAndroidNotification(key = "chat/Ada")
		assertEquals(PostResult.Submitted, toki.postNative(tag = "chat/Ada", id = 1, notification = registered))
	}

	private fun events(): String = app.history().getString(EVENTS, "").orEmpty()

	private fun post(chat: String, revision: Int) {
		assertEquals(PostResult.Submitted, toki.post("chat/$chat", app.chatNotice(chat, revision)))
	}

	private fun awaitEvents(vararg expected: String) {
		eventually(description = { "Expected events ${expected.toList()}, observed: ${events()}" }) {
			val recorded = events().lines()
			expected.all { it in recorded }
		}
	}

	private fun eventually(
		timeoutMillis: Long = 15_000,
		description: () -> String = {
			val active = if (Build.VERSION.SDK_INT >= 23) {
				manager.activeNotifications.map { entry -> "${entry.tag}/${entry.id}" }.toString()
			}
			else {
				"unavailable on this API"
			}
			"Expected Android to deliver the update within $timeoutMillis ms. Active notifications: $active"
		},
		condition: () -> Boolean,
	) {
		val deadline = SystemClock.elapsedRealtime() + timeoutMillis
		while (!condition() && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(50)
		if (!condition()) {
			throw AssertionError(description())
		}
	}
}
