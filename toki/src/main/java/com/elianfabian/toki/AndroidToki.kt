package com.elianfabian.toki

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.service.notification.StatusBarNotification
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.elianfabian.toki.Toki.ActiveNotifications
import com.elianfabian.toki.Toki.AppNotificationImportance
import com.elianfabian.toki.Toki.BlockReason
import com.elianfabian.toki.Toki.BubblePreference
import com.elianfabian.toki.Toki.BubbleSettings
import com.elianfabian.toki.Toki.ChannelCatalog
import com.elianfabian.toki.Toki.PostResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

internal object AndroidToki : Toki {
	private val firstActiveNotificationRecheckDelay = 250.milliseconds
	private val laterActiveNotificationRecheckDelays = listOf(750.milliseconds, 2_000.milliseconds)
	private val marshmallowRecoveryDelay = 50.milliseconds

	private val app: Context
		get() = TokiInitializer.appContext

	private val manager: NotificationManager
		get() = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

	private val activeNotificationsRevision = MutableStateFlow(0L)

	private val notificationQueue = NotificationQueue(
		publish = { key, id, notification ->
			val bound = NotificationActionIdentity(key = key, id = id).bind(notification)
			submitNative(tag = key, id = id, notification = bound.buildValidatedNotification())
		},
	)

	override val activeNotifications: Flow<ActiveNotifications>
		get() {
			if (Build.VERSION.SDK_INT < 23) {
				return flowOf(ActiveNotifications.Unsupported)
			}
			return channelFlow {
				activeNotificationsRevision.collectLatest {
					val initial = getActiveNotifications()
					val firstRecheckDelay = if (initial == ActiveNotifications.TemporarilyUnavailable) {
						// Only the known Android 6.0 failure produces TemporarilyUnavailable.
						val recoveryStarted = TimeSource.Monotonic.markNow()
						delay(marshmallowRecoveryDelay)
						send(readActiveNotifications(includeDelegated = false, attempts = 1))
						(firstActiveNotificationRecheckDelay - recoveryStarted.elapsedNow()).coerceAtLeast(Duration.ZERO)
					}
					else {
						send(initial)
						firstActiveNotificationRecheckDelay
					}
					delay(firstRecheckDelay)
					send(getActiveNotifications())
					// A queued post or cancellation can still be pending after the first recheck.
					for (recheckDelay in laterActiveNotificationRecheckDelays) {
						delay(recheckDelay)
						send(getActiveNotifications())
					}
				}
			}.filter { it != ActiveNotifications.TemporarilyUnavailable }.flowOn(Dispatchers.IO)
		}

	internal fun invalidateActiveNotifications() {
		activeNotificationsRevision.update { it + 1 }
	}

	override val blockStateChanges: Flow<TokiBlockStateChange>
		get() = if (Build.VERSION.SDK_INT >= 28) {
			notificationBlockStateChanges(app)
		}
		else {
			emptyFlow()
		}

	override fun post(key: String, notification: TokiNotification, id: Int): PostResult {
		requireValidKey(key)
		return notificationQueue.publishImmediately(key = key, id = id) {
			submitNative(tag = key, id = id, notification = notification.toAndroidNotification(key = key, id = id))
		}
	}

	override fun enqueue(key: String, notification: TokiNotification) {
		requireValidKey(key)
		validateNotification(notification)
		notificationQueue.enqueue(key = key, notification = notification)
	}

	override fun enqueueAll(entries: List<Toki.Post>) {
		val batch = entries.toList()
		batch.forEach {
			requireValidKey(it.key)
			validateNotification(it.notification)
		}
		notificationQueue.enqueueAll(entries = batch)
	}

	override fun postNative(tag: String?, id: Int, notification: Notification): PostResult {
		if (tag == null) {
			return submitNative(tag = null, id = id, notification = notification)
		}
		return notificationQueue.publishImmediately(key = tag, id = id) {
			submitNative(tag = tag, id = id, notification = notification)
		}
	}

	@SuppressLint("MissingPermission") // Android evaluates posting eligibility, including platform exemptions.
	private fun submitNative(tag: String?, id: Int, notification: Notification): PostResult {
		manager.notify(tag, id, notification)
		invalidateActiveNotifications()
		return PostResult.Submitted
	}

	override fun getBlockReason(channelId: String, conversationId: String?): BlockReason? {
		require(channelId.isNotBlank()) {
			"Channel ID must not be blank"
		}
		require(conversationId == null || conversationId.isNotBlank()) {
			"Conversation ID must not be blank"
		}
		if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
			return BlockReason.PermissionRequired
		}
		if (!areNotificationsEnabled()) {
			return BlockReason.AppBlocked
		}
		if (Build.VERSION.SDK_INT >= 26) {
			val channel = if (Build.VERSION.SDK_INT >= 30 && conversationId != null) {
				manager.getNotificationChannel(channelId, conversationId)
			}
			else {
				manager.getNotificationChannel(channelId)
			}
			if (channel == null) {
				return BlockReason.ChannelMissing
			}
			if (channel.importance == NotificationManager.IMPORTANCE_NONE) {
				return BlockReason.ChannelBlocked
			}
			if (Build.VERSION.SDK_INT >= 28 &&
				channel.group?.let { groupId -> manager.getNotificationChannelGroup(groupId) }?.isBlocked == true
			) {
				return BlockReason.GroupBlocked
			}
		}
		return null
	}

	override fun getActiveNotifications(includeDelegated: Boolean): ActiveNotifications {
		return readActiveNotifications(includeDelegated, attempts = 2)
	}

	private fun readActiveNotifications(includeDelegated: Boolean, attempts: Int): ActiveNotifications {
		if (Build.VERSION.SDK_INT < 23) {
			return ActiveNotifications.Unsupported
		}
		val active = readAndroidActiveNotifications(attempts) ?: return ActiveNotifications.TemporarilyUnavailable
		return ActiveNotifications.Available(
			entries = active.mapNotNull { entry ->
				if (includeDelegated || entry.packageName == app.packageName) {
					entry.toTokiStatusBarNotification()
				}
				else {
					null
				}
			},
		)
	}

	@RequiresApi(23)
	private fun readAndroidActiveNotifications(attempts: Int): Array<StatusBarNotification>? {
		// API 23 can receive a null ParceledListSlice while the active list changes.
		repeat(attempts) {
			try {
				return manager.activeNotifications
			}
			catch (failure: NullPointerException) {
				if (!isMarshmallowActiveNotificationsFailure(failure)) {
					throw failure
				}
			}
		}
		return null
	}

	private fun isMarshmallowActiveNotificationsFailure(failure: NullPointerException): Boolean {
		val origin = failure.stackTrace.firstOrNull()
		return Build.VERSION.SDK_INT == 23 &&
			origin?.className == "android.app.NotificationManager" &&
			origin.methodName == "getActiveNotifications" &&
			failure.message?.contains("ParceledListSlice") == true
	}

	override fun cancel(key: String) {
		requireValidKey(key)
		cancelNative(tag = key, id = DEFAULT_NOTIFICATION_ID)
	}

	override fun cancelNative(tag: String?, id: Int) {
		if (tag != null) {
			notificationQueue.cancel(key = tag, id = id) { manager.cancel(tag, id) }
		}
		else {
			manager.cancel(tag, id)
		}
		invalidateActiveNotifications()
	}

	override fun cancelAll() {
		notificationQueue.cancelAll { manager.cancelAll() }
		invalidateActiveNotifications()
	}

	override fun deleteUnlistedChannels(retainedChannelIds: Set<String>) {
		val retained = retainedChannelIds.toSet()
		require(retained.none { it.isBlank() }) {
			"Retained channel IDs must not be blank"
		}
		if (Build.VERSION.SDK_INT < 26) {
			return
		}
		try {
			NotificationManagerCompat.from(app).deleteUnlistedNotificationChannels(retained)
		}
		finally {
			invalidateActiveNotifications()
		}
	}

	override fun registerChannel(channel: TokiChannel) {
		validateChannel(channel)
		if (Build.VERSION.SDK_INT >= 26) {
			manager.createNotificationChannel(channel.toAndroidNotificationChannel())
		}
	}

	override fun registerChannelGroup(group: TokiChannelGroup) {
		if (Build.VERSION.SDK_INT >= 26) {
			manager.createNotificationChannelGroup(group.toAndroidNotificationChannelGroup())
		}
	}

	override fun registerChannel(channel: NotificationChannelCompat) {
		validateChannel(channel)
		NotificationManagerCompat.from(app).createNotificationChannel(channel)
	}

	override fun registerChannels(channels: List<TokiChannel>, groups: List<TokiChannelGroup>) {
		if (Build.VERSION.SDK_INT < 26) {
			channels.forEach { channel ->
				validateChannel(channel)
			}
			return
		}
		val nativeChannels = channels.map { it.toAndroidNotificationChannel() }
		val nativeGroups = groups.map { it.toAndroidNotificationChannelGroup() }
		validateBatchGroupReferences(channels.mapNotNull { it.groupId }, groups.map { it.id })
		if (nativeGroups.isNotEmpty()) {
			manager.createNotificationChannelGroups(nativeGroups)
		}
		if (nativeChannels.isNotEmpty()) {
			manager.createNotificationChannels(nativeChannels)
		}
	}

	override fun registerChannelsCompat(channels: List<NotificationChannelCompat>, groups: List<NotificationChannelGroupCompat>) {
		channels.forEach { channel ->
			validateChannel(channel)
		}
		groups.forEach { channelGroup ->
			validateChannelGroup(channelGroup)
		}
		if (Build.VERSION.SDK_INT < 26) {
			return
		}
		validateBatchGroupReferences(channels.mapNotNull { it.group }, groups.map { it.id })
		val compat = NotificationManagerCompat.from(app)
		if (groups.isNotEmpty()) {
			compat.createNotificationChannelGroupsCompat(groups)
		}
		if (channels.isNotEmpty()) {
			compat.createNotificationChannelsCompat(channels)
		}
	}

	@RequiresApi(26)
	private fun validateBatchGroupReferences(referenced: List<String>, provided: List<String>) {
		val existingRequired = referenced.toSet() - provided.toSet()
		if (existingRequired.isEmpty()) {
			return
		}
		val missing = existingRequired - manager.notificationChannelGroups.map { it.id }.toSet()
		require(missing.isEmpty()) { "Channel groups are missing: ${missing.joinToString()}" }
	}

	override fun channelCatalog(): ChannelCatalog {
		if (Build.VERSION.SDK_INT < 26) {
			return ChannelCatalog.Unsupported
		}
		val channels = manager.notificationChannels.map { TokiRegisteredChannel(native = it) }
		val channelsByGroup = channels.groupBy { it.groupId }
		return ChannelCatalog.Available(
			channels = channels.associateBy { it.id },
			groups = manager.notificationChannelGroups.associate { group ->
				group.id to TokiRegisteredChannelGroup(native = group, channels = channelsByGroup[group.id].orEmpty())
			},
		)
	}

	override fun findConversationChannel(parentChannelId: String, conversationId: String): TokiRegisteredChannel? {
		require(parentChannelId.isNotBlank()) { "Parent channel ID must not be blank" }
		require(conversationId.isNotBlank()) { "Conversation ID must not be blank" }
		if (Build.VERSION.SDK_INT < 30) {
			return null
		}
		return manager.getNotificationChannel(parentChannelId, conversationId)?.let { TokiRegisteredChannel(native = it) }
	}

	override fun findChannel(channelId: String): TokiRegisteredChannel? {
		require(channelId.isNotBlank()) { "Channel ID must not be blank" }
		if (Build.VERSION.SDK_INT < 26) {
			return null
		}
		return manager.getNotificationChannel(channelId)?.let { TokiRegisteredChannel(native = it) }
	}

	override fun findChannelGroup(groupId: String): TokiRegisteredChannelGroup? {
		require(groupId.isNotBlank()) { "Channel group ID must not be blank" }
		if (Build.VERSION.SDK_INT < 26) {
			return null
		}
		val group = if (Build.VERSION.SDK_INT >= 28) {
			manager.getNotificationChannelGroup(groupId)
		}
		else {
			manager.notificationChannelGroups.firstOrNull { it.id == groupId }
		}
		if (group == null) {
			return null
		}
		val channels = if (Build.VERSION.SDK_INT >= 28) {
			group.channels
		}
		else {
			manager.notificationChannels.filter { it.group == groupId }
		}
		return TokiRegisteredChannelGroup(native = group, channels = channels.map { TokiRegisteredChannel(native = it) })
	}

	override fun deleteChannel(channelId: String) {
		require(channelId.isNotBlank()) { "Channel ID must not be blank" }
		if (Build.VERSION.SDK_INT >= 26) {
			manager.deleteNotificationChannel(channelId)
			invalidateActiveNotifications()
		}
	}

	override fun deleteChannelGroup(groupId: String) {
		require(groupId.isNotBlank()) { "Channel group ID must not be blank" }
		if (Build.VERSION.SDK_INT >= 26) {
			manager.deleteNotificationChannelGroup(groupId)
			invalidateActiveNotifications()
		}
	}

	override fun getBubbleSettings(): BubbleSettings? {
		if (Build.VERSION.SDK_INT < 31) {
			return null
		}
		return BubbleSettings(
			enabled = manager.areBubblesEnabled(),
			preference = when (manager.bubblePreference) {
				NotificationManager.BUBBLE_PREFERENCE_NONE -> BubblePreference.None
				NotificationManager.BUBBLE_PREFERENCE_ALL -> BubblePreference.All
				NotificationManager.BUBBLE_PREFERENCE_SELECTED -> BubblePreference.Selected
				else -> null
			},
		)
	}

	override fun canUseFullScreen(): Boolean = NotificationManagerCompat.from(app).canUseFullScreenIntent()

	override fun canPostPromotedNotifications(): Boolean = NotificationManagerCompat.from(app).canPostPromotedNotifications()

	override fun areNotificationsEnabled(): Boolean = NotificationManagerCompat.from(app).areNotificationsEnabled()

	override fun getAppNotificationImportance(): AppNotificationImportance {
		return when (NotificationManagerCompat.from(app).importance) {
			NotificationManager.IMPORTANCE_NONE -> AppNotificationImportance.None
			NotificationManager.IMPORTANCE_MIN -> AppNotificationImportance.Min
			NotificationManager.IMPORTANCE_LOW -> AppNotificationImportance.Low
			NotificationManager.IMPORTANCE_DEFAULT -> AppNotificationImportance.Default
			NotificationManager.IMPORTANCE_HIGH -> AppNotificationImportance.High
			NotificationManager.IMPORTANCE_MAX -> AppNotificationImportance.Max
			NotificationManager.IMPORTANCE_UNSPECIFIED -> AppNotificationImportance.Unspecified
			else -> AppNotificationImportance.Unknown
		}
	}

	override fun areNotificationsPaused(): Boolean? {
		return if (Build.VERSION.SDK_INT >= 29) {
			manager.areNotificationsPaused()
		}
		else null
	}
}
