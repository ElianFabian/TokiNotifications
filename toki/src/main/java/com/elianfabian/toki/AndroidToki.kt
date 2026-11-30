package com.elianfabian.toki

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.elianfabian.toki.Toki.ActiveNotifications
import com.elianfabian.toki.Toki.BlockReason
import com.elianfabian.toki.Toki.BubblePreference
import com.elianfabian.toki.Toki.ChannelCatalog
import com.elianfabian.toki.Toki.PostResult
import com.elianfabian.toki.Toki.PresentationCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update

internal object AndroidToki : Toki {
	private val app: Context
		get() = TokiInitializer.appContext

	private val manager: NotificationManager
		get() = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

	private val activeNotificationsRevision = MutableStateFlow(0L)

	@OptIn(ExperimentalCoroutinesApi::class)
	override val activeNotifications: Flow<ActiveNotifications>
		get() = if (Build.VERSION.SDK_INT < 23) {
			flowOf(ActiveNotifications.Unsupported)
		} else {
			activeNotificationsRevision.transformLatest {
				emit(getActiveNotifications())
				// Android can still be processing a post or cancellation.
				delay(250)
				emit(getActiveNotifications())
			}.flowOn(Dispatchers.IO)
		}

	internal fun invalidateActiveNotifications() {
		activeNotificationsRevision.update { it + 1 }
	}

	override fun post(key: String, notification: TokiNotification, id: Int): PostResult {
		requireValidKey(key)
		return postNative(tag = key, id = id, notification = notification.toAndroidNotification())
	}

	@SuppressLint("MissingPermission") // Android evaluates posting eligibility, including platform exemptions.
	override fun postNative(tag: String?, id: Int, notification: Notification): PostResult {
		manager.notify(tag, id, notification)
		invalidateActiveNotifications()
		return PostResult.Submitted
	}

	override fun getBlockReason(channelId: String, conversationId: String?): BlockReason? {
		require(channelId.isNotBlank()) { "Channel ID must not be blank" }
		require(conversationId == null || conversationId.isNotBlank()) { "Conversation ID must not be blank" }
		if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
		) {
			return BlockReason.PermissionRequired
		}
		if (!NotificationManagerCompat.from(app).areNotificationsEnabled()) {
			return BlockReason.AppBlocked
		}
		if (Build.VERSION.SDK_INT >= 26) {
			val channel = if (Build.VERSION.SDK_INT >= 30 && conversationId != null) {
				manager.getNotificationChannel(channelId, conversationId)
			} else {
				manager.getNotificationChannel(channelId)
			} ?: return BlockReason.ChannelMissing
			if (channel.importance == NotificationManager.IMPORTANCE_NONE) {
				return BlockReason.ChannelBlocked
			}
			if (Build.VERSION.SDK_INT >= 28 && channel.group?.let(manager::getNotificationChannelGroup)?.isBlocked == true
			) {
				return BlockReason.GroupBlocked
			}
		}
		return null
	}

	override fun getActiveNotifications(includeDelegated: Boolean): ActiveNotifications {
		if (Build.VERSION.SDK_INT < 23) {
			return ActiveNotifications.Unsupported
		}
		return ActiveNotifications.Available(
			entries = manager.activeNotifications.mapNotNull { entry ->
				if (includeDelegated || entry.packageName == app.packageName) entry.toTokiStatusBarNotification() else null
			},
		)
	}

	override fun appNotificationSettingsIntent(): Intent = if (Build.VERSION.SDK_INT >= 26) {
		Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, app.packageName)
	} else {
		Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.packageName, null))
	}

	override fun channelNotificationSettingsIntent(channelId: String): Intent {
		require(channelId.isNotBlank()) { "Channel ID must not be blank" }
		if (Build.VERSION.SDK_INT < 26) return appNotificationSettingsIntent()
		return Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
			.putExtra(Settings.EXTRA_APP_PACKAGE, app.packageName)
			.putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
	}

	override fun cancel(key: String) {
		requireValidKey(key)
		cancelNative(tag = key, id = DEFAULT_NOTIFICATION_ID)
	}

	override fun cancelNative(tag: String?, id: Int) {
		manager.cancel(tag, id)
		invalidateActiveNotifications()
	}

	override fun registerChannel(channel: TokiChannel) {
		validateChannel(channel)
		if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(channel.toAndroidNotificationChannel())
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
			channels.forEach(::validateChannel)
			return
		}
		val nativeChannels = channels.map { it.toAndroidNotificationChannel() }
		val nativeGroups = groups.map { it.toAndroidNotificationChannelGroup() }
		validateBatchGroupReferences(channels.mapNotNull { it.groupId }, groups.map { it.id })
		if (nativeGroups.isNotEmpty()) manager.createNotificationChannelGroups(nativeGroups)
		if (nativeChannels.isNotEmpty()) manager.createNotificationChannels(nativeChannels)
	}

	override fun registerChannelsCompat(channels: List<NotificationChannelCompat>, groups: List<NotificationChannelGroupCompat>) {
		channels.forEach(::validateChannel)
		groups.forEach(::validateChannelGroup)
		if (Build.VERSION.SDK_INT < 26) return
		validateBatchGroupReferences(channels.mapNotNull { it.group }, groups.map { it.id })
		val compat = NotificationManagerCompat.from(app)
		if (groups.isNotEmpty()) compat.createNotificationChannelGroupsCompat(groups)
		if (channels.isNotEmpty()) compat.createNotificationChannelsCompat(channels)
	}

	@RequiresApi(26)
	private fun validateBatchGroupReferences(referenced: List<String>, provided: List<String>) {
		val existingRequired = referenced.toSet() - provided.toSet()
		if (existingRequired.isEmpty()) return
		val missing = existingRequired - manager.notificationChannelGroups.map { it.id }.toSet()
		require(missing.isEmpty()) { "Channel groups are missing: ${missing.joinToString()}" }
	}

	override fun channelCatalog(): ChannelCatalog {
		if (Build.VERSION.SDK_INT < 26) return ChannelCatalog.Unsupported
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
		if (Build.VERSION.SDK_INT < 30) return null
		return manager.getNotificationChannel(parentChannelId, conversationId)?.let(::TokiRegisteredChannel)
	}

	override fun findChannel(channelId: String): TokiRegisteredChannel? {
		require(channelId.isNotBlank()) { "Channel ID must not be blank" }
		if (Build.VERSION.SDK_INT < 26) return null
		return manager.getNotificationChannel(channelId)?.let { TokiRegisteredChannel(native = it) }
	}

	override fun findChannelGroup(groupId: String): TokiRegisteredChannelGroup? {
		require(groupId.isNotBlank()) { "Channel group ID must not be blank" }
		if (Build.VERSION.SDK_INT < 26) return null
		val group = if (Build.VERSION.SDK_INT >= 28) manager.getNotificationChannelGroup(groupId)
			else manager.notificationChannelGroups.firstOrNull { it.id == groupId }
		if (group == null) return null
		val channels = if (Build.VERSION.SDK_INT >= 28) group.channels
			else manager.notificationChannels.filter { it.group == groupId }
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

	override fun presentationCapabilities(): PresentationCapabilities {
		val compat = NotificationManagerCompat.from(app)
		return PresentationCapabilities(
			bubblesEnabled = if (Build.VERSION.SDK_INT >= 31) manager.areBubblesEnabled() else null,
			bubblePreference = if (Build.VERSION.SDK_INT >= 31) {
				when (manager.bubblePreference) {
					NotificationManager.BUBBLE_PREFERENCE_NONE -> BubblePreference.None
					NotificationManager.BUBBLE_PREFERENCE_ALL -> BubblePreference.All
					NotificationManager.BUBBLE_PREFERENCE_SELECTED -> BubblePreference.Selected
					else -> null
				}
			} else null,
			canUseFullScreenIntent = compat.canUseFullScreenIntent(),
			canPostPromotedNotifications = compat.canPostPromotedNotifications(),
		)
	}
}
