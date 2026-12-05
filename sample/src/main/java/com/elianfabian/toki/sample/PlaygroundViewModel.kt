package com.elianfabian.toki.sample

import android.app.Application
import android.os.Build
import android.content.Intent
import com.elianfabian.toki.TokiChannelGroup
import com.elianfabian.toki.TokiGroupAlertBehavior
import com.elianfabian.toki.TokiNotificationGroup
import com.elianfabian.toki.TokiProgress
import com.elianfabian.toki.TokiTarget
import com.elianfabian.toki.TokiVisibility
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import com.elianfabian.toki.Toki.ActiveNotifications
import com.elianfabian.toki.Toki.ChannelCatalog
import com.elianfabian.toki.TokiChannel
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.elianfabian.toki.Toki
import com.elianfabian.toki.Toki.BlockReason
import com.elianfabian.toki.TokiBigPictureStyle
import com.elianfabian.toki.TokiBigTextStyle
import com.elianfabian.toki.TokiAction
import com.elianfabian.toki.TokiIcon
import com.elianfabian.toki.TokiInboxStyle
import com.elianfabian.toki.TokiMessage
import com.elianfabian.toki.TokiMessagingStyle
import com.elianfabian.toki.TokiPerson
import com.elianfabian.toki.TokiNotificationTime
import com.elianfabian.toki.TokiTimeDisplay
import com.elianfabian.toki.getMessagingStyle
import com.elianfabian.toki.toTokiNotificationSnapshot
import kotlin.time.Duration.Companion.seconds

internal class PlaygroundViewModel(
	private val app: Application,
	private val savedState: SavedStateHandle,
	private val toki: Toki,
) : AndroidViewModel(app) {

	internal val selectedChat = savedState.getStateFlow(CHAT, sampleChats.first())
	private val eventHistory = app.sampleApplication.eventHistory
	internal val events = eventHistory.observeEvents()

	private val messages = TokiChannel(id = "messages", name = "Messages", groupId = "social")
	private val inspectorState = MutableStateFlow<InspectorState?>(null)
	private val inspectorRefresh = MutableStateFlow(0)
	internal val inspector = combine(
		inspectorState,
		channelFlow {
			inspectorRefresh.collectLatest {
				if (Build.VERSION.SDK_INT < 23) {
					send(null)
					return@collectLatest
				}
				while (true) {
					val active = toki.getActiveNotifications()
					if (active != ActiveNotifications.TemporarilyUnavailable) {
						send(active.toRows())
					}
					delay(1.seconds)
				}
			}
		}.flowOn(Dispatchers.IO),
	) { state, active -> state?.copy(active = active) }
	private val channelLookupState = MutableStateFlow<ChannelLookup?>(null)
	internal val channelLookup = channelLookupState.asStateFlow()
	private val composerStatus = MutableStateFlow<String?>(null)
	internal val composerFeedback = composerStatus.asStateFlow()
	private val animationStatusState = MutableStateFlow<String?>(null)
	internal val animationStatus = animationStatusState.asStateFlow()
	private val animationRunningState = MutableStateFlow(false)
	internal val animationRunning = animationRunningState.asStateFlow()
	private var animationJob: Job? = null

	init {
		notificationWorker.execute {
			toki.registerChannels(
				channels = buildList {
					add(messages)
					add(remindersChannel)
					add(chatsChannel)
					if (Build.VERSION.SDK_INT >= 29) {
						add(bubblesChannel)
					}
				},
				groups = listOf(TokiChannelGroup(id = "social", name = "Social")),
			)
		}
	}

	internal fun refreshInspector() {
		notificationWorker.execute { readInspector() }
	}

	internal fun lookupChannelOrGroup(id: String, group: Boolean) {
		notificationWorker.execute {
			channelLookupState.value = if (group) {
				val entry = toki.findChannelGroup(id)
				ChannelLookup(
					label = if (entry == null) {
						"Group $id was not found"
					}
					else {
						"Group ${entry.id} · ${entry.name}"
					},
					details = entry?.let { found ->
						val names = found.channels.joinToString { it.name.toString() }
						names.ifEmpty { "No channels in this group" }
					},
				)
			}
			else {
				val entry = toki.findChannel(id)
				ChannelLookup(
					label = if (entry == null) {
						"Channel $id was not found"
					}
					else {
						"Channel ${entry.id} · ${entry.name}"
					},
					channelId = entry?.id,
					details = entry?.let { found ->
						val sound = if (found.sound == null) {
							"Silent"
						}
						else {
							"Sound on"
						}
						val vibration = if (found.vibrationEnabled) {
							"Vibration on"
						}
						else {
							"Vibration off"
						}
						val badge = if (found.canShowBadge) {
							"Badge allowed"
						}
						else {
							"Badge off"
						}
						"$sound · $vibration · $badge"
					},
				)
			}
		}
	}

	internal fun postCustomNotification(draft: ComposerDraft) {
		notificationWorker.execute {
			val reminder = reminderNotice()
			val channelId = when (draft.channel) {
				ComposerChannel.Messages -> messages.id
				ComposerChannel.Reminders -> remindersChannel.id
				ComposerChannel.External -> EXTERNAL_CHANNEL_ID
				ComposerChannel.Unregistered -> UNREGISTERED_CHANNEL_ID
			}
			val open = TokiTarget.activity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP))
			val notice = reminder.copy(
				channelId = channelId,
				title = draft.title.trim(),
				text = draft.body.takeIf { it.isNotBlank() },
				style = when (draft.presentation) {
					Presentation.Determinate -> TokiProgress.Determinate(value = draft.percent)
					Presentation.Indeterminate -> TokiProgress.Indeterminate
					Presentation.BigText -> TokiBigTextStyle(text = draft.body, expandedTitle = draft.title.trim())
					Presentation.BigPicture -> TokiBigPictureStyle(
						picture = TokiIcon.Resource(id = R.drawable.ic_chat),
						expandedTitle = draft.title.trim(),
						contentDescription = "Envelope illustration",
						showWhenCollapsed = true,
					)
					Presentation.Inbox -> TokiInboxStyle(
						lines = draft.body.lineSequence().filter { it.isNotBlank() }.toList(),
						expandedTitle = draft.title.trim(),
					)
					Presentation.Messaging -> TokiMessagingStyle(
						user = TokiPerson(name = "You"),
						messages = listOf(
							TokiMessage(
								text = draft.body,
								timestamp = System.currentTimeMillis(),
								sender = TokiPerson(name = "Ada", key = "ada"),
							)
						),
						conversationTitle = draft.title.trim(),
						isGroupConversation = true,
					)
					else -> null
				},
				group = if (draft.grouped) TokiNotificationGroup(key = "composer") else null,
				onlyAlertOnce = draft.onlyAlertOnce,
				open = open,
				actions = if (draft.showAction) {
					listOf(
						TokiAction(
							id = "open", label = "Open", target = open,
							icon = TokiIcon.Resource(id = R.drawable.ic_chat),
							authenticationRequired = true,
						)
					)
				}
				else {
					emptyList()
				},
				autoCancel = draft.autoCancel,
				silent = draft.silent,
				expiresAfter = if (draft.expires) {
					30.seconds
				}
				else {
					null
				},
				ongoing = draft.ongoing,
				category = draft.category,
				color = draft.color,
				subtext = draft.subtext,
				largeIcon = TokiIcon.Resource(id = R.drawable.ic_chat).takeIf { draft.largeIcon },
				time = draft.timeDisplay?.let { display ->
					val offset = when (display) {
						TokiTimeDisplay.CountUp -> -60_000L
						TokiTimeDisplay.CountDown -> 300_000L
						else -> 0L
					}
					TokiNotificationTime(epochMillis = System.currentTimeMillis() + offset, display = display)
				},
				number = draft.number,
				colorized = draft.colorized,
				smallIcon = if (draft.smallIcon == ComposerSmallIcon.Leveled) {
					R.drawable.ic_status_levels
				}
				else {
					reminder.smallIcon
				},
				smallIconLevel = 1.takeIf { draft.smallIcon == ComposerSmallIcon.Leveled },
				smallIconOverride = if (draft.smallIcon == ComposerSmallIcon.Image) {
					TokiIcon.Resource(id = R.drawable.ic_chat)
				}
				else {
					null
				},
				contentInfo = draft.contentInfo,
				visibility = draft.visibility,
				publicVersion = if (draft.visibility == TokiVisibility.Private) {
					reminder.copy(channelId = channelId, title = "New notification", text = null)
				}
				else {
					null
				},

				)
			toki.post("composer", notice, id = draft.id)
			val message = submissionMessage(channelId, "Submitted notification ${draft.id}")
			composerStatus.value = message
			eventHistory.record("Composer · $message")
		}
	}

	internal fun cancelCustomNotification(id: Int) {
		notificationWorker.execute {
			toki.cancel(key = "composer", id = id)
			composerStatus.value = "Cancellation requested for notification $id"
			eventHistory.record("Composer · Cancelled notification $id")
		}
	}

	internal fun postTestMessage() {
		notificationWorker.execute {
			toki.post(
				"test-message", reminderNotice().copy(
					channelId = messages.id, title = "Test message", text = "Checking the Messages channel",
					style = app.testConversation(),
				)
			)
			readInspector(submissionMessage(messages.id, "Test message submitted"))
		}
	}

	internal fun cancelEntry(tag: String?, id: Int) {
		notificationWorker.execute {
			toki.cancelNative(tag, id)
			readInspector("Cancellation requested")
		}
	}

	private fun readInspector(feedback: String? = null) {
		val catalog = toki.channelCatalog()
		val channels = if (catalog is ChannelCatalog.Available) {
			catalog.channels.values.sortedBy { it.name.toString() }.map { channel ->
				ChannelRow(
					id = channel.id,
					name = channel.name.toString(),
					group = catalog.groups[channel.groupId]?.name?.toString(),
					importance = channel.importance,
					blockReason = toki.getBlockReason(channel.id)?.message(),
				)
			}
		}
		else {
			null
		}
		inspectorState.value = InspectorState(
			channels = channels,
			active = null,
			feedback = feedback,
			appSettings = AppNotificationSettings(
				enabled = toki.areNotificationsEnabled(),
				importance = toki.getAppNotificationImportance(),
				paused = toki.areNotificationsPaused(),
			),
			capabilities = PresentationSettings(
				bubbles = toki.getBubbleSettings(),
				canUseFullScreenIntent = toki.canUseFullScreen(),
				canPostPromotedNotifications = toki.canPostPromotedNotifications(),
			),
		)
		inspectorRefresh.update { it + 1 }
	}

	private fun ActiveNotifications.toRows(): List<ActiveRow>? {
		return when (this) {
			ActiveNotifications.Unsupported, ActiveNotifications.TemporarilyUnavailable -> null
			is ActiveNotifications.Available -> entries.sortedByDescending { it.postTime }.map {
				ActiveRow(
					tag = it.tag,
					id = it.id,
					title = it.notification.toTokiNotificationSnapshot(context = app).title?.toString() ?: "Notification",
					postingPackage = it.postingPackageName,
					user = it.user?.toString(),
					messaging = it.notification.getMessagingStyle(),
				)
			}
		}
	}

	internal fun selectChat(chat: String) {
		savedState[CHAT] = chat
	}

	internal fun runMessageAnimation(mode: MessageAnimationMode) {
		if (animationJob?.isActive == true) {
			return
		}
		animationRunningState.value = true
		animationJob = viewModelScope.launch {
			try {
				animationStatusState.value = "Preparing A and B…"
				val trial = MessageAnimationTrial(timestamp = System.currentTimeMillis())
				val blockReason = withContext(Dispatchers.IO) {
					toki.getBlockReason(trial.initial.channelId)
				}
				if (blockReason != null) {
					animationStatusState.value = blockReason.message()
					return@launch
				}
				withContext(Dispatchers.IO) { toki.cancel(key = MESSAGE_ANIMATION_KEY) }
				delay(400L)
				withContext(Dispatchers.IO) { toki.post(key = MESSAGE_ANIMATION_KEY, notification = trial.initial) }
				animationStatusState.value = "Open and expand Message animation now."
				delay(MESSAGE_ANIMATION_DELAY_MS)
				withContext(Dispatchers.IO) {
					trial.postUpdate(toki = toki, mode = mode)
				}
				animationStatusState.value = "Message C submitted · ${mode.label}"
			}
			finally {
				animationRunningState.value = false
			}
		}
	}

	internal fun cancelMessageAnimation() {
		val previous = animationJob
		animationRunningState.value = true
		animationStatusState.value = null
		animationJob = viewModelScope.launch {
			try {
				previous?.cancelAndJoin()
				withContext(Dispatchers.IO) { toki.cancel(key = MESSAGE_ANIMATION_KEY) }
			}
			finally {
				animationRunningState.value = false
			}
		}
	}

	internal fun postReminder() {
		notificationWorker.execute {
			val notice = reminderNotice()
			toki.post("reminder", notice)
			val status = submissionMessage(notice.channelId, "Submitted")
			eventHistory.record("Reminder · $status")
		}
	}

	internal fun postChat() {
		val chat = selectedChat.value
		notificationWorker.execute {
			val preferences = app.history()
			val revisionKey = "revision/$chat"
			val next = preferences.getInt(revisionKey, 0) + 1
			val notice = app.chatNotice(chat, next)
			toki.post("chat/$chat", notice)
			preferences.edit { putInt(revisionKey, next) }
			eventHistory.record(submissionMessage(notice.channelId, "Submitted $chat · message $next"))
		}
	}

	internal fun postChatBubble() {
		val chat = selectedChat.value
		notificationWorker.execute {
			val notice = app.bubbleNotice(chat)
			toki.post("bubble/$chat", notice)
			val message = if (notice.bubble != null) {
				"Submitted bubble notification for $chat"
			}
			else {
				"Submitted a regular notification for $chat"
			}
			eventHistory.record(submissionMessage(notice.channelId, message, notice.bubble?.shortcutId))
		}
	}

	internal fun postGroupDemo() {
		notificationWorker.execute {
			val group = TokiNotificationGroup(key = "demo-group", alertBehavior = TokiGroupAlertBehavior.Summary)
			val grouped = reminderNotice().copy(channelId = messages.id, group = group)
			toki.postAll(
				entries = sampleChats.map { chat ->
					Toki.Post(key = "group/$chat", notification = grouped.copy(title = "New message from $chat"))
				} + Toki.Post(
					key = "group/summary",
					notification = grouped.copy(title = "New messages", group = group.copy(isSummary = true)),
				),
			)
			eventHistory.record(submissionMessage(messages.id, "Submitted messages with a group summary"))
		}
	}

	internal fun cancelGroupDemo() {
		notificationWorker.execute {
			sampleChats.forEach { chat -> toki.cancel("group/$chat") }
			toki.cancel("group/summary")
		}
	}

	internal fun cancelChat() {
		val chat = selectedChat.value
		notificationWorker.execute {
			toki.cancel("chat/$chat")
			eventHistory.record("App cancelled $chat")
		}
	}

	internal fun clearHistory() {
		notificationWorker.execute {
			eventHistory.clear()
		}
	}

	internal fun permissionResult(granted: Boolean) {
		eventHistory.record(
			if (granted) {
				"Notification permission granted"
			}
			else {
				"Notification permission denied"
			}
		)
	}

	private fun submissionMessage(channelId: String, submitted: String, conversationId: String? = null): String =
		toki.getBlockReason(channelId, conversationId)?.message() ?: submitted
}

private fun BlockReason.message(): String {
	return when (this) {
		BlockReason.PermissionRequired -> "Allow notification permission to post"
		BlockReason.AppBlocked -> "Enable notifications for this app in Settings"
		BlockReason.ChannelMissing -> "Register the notification channel before posting"
		BlockReason.ChannelBlocked -> "Enable this notification channel in Settings"
		BlockReason.GroupBlocked -> "Enable this notification channel group in Settings"
	}
}
