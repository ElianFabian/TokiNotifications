package com.elianfabian.toki

import android.app.Notification
import android.app.Service
import androidx.annotation.RestrictTo
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import kotlinx.coroutines.flow.Flow

/** Publishes and inspects this app's notifications and channels. */
public interface Toki {
	/**
	 * Promotes an already started [service] with the notification identified by [key].
	 * Register the channel and declare the appropriate service type and permissions before calling.
	 * Call again with the same key to update the same notification while the service is in foreground.
	 *
	 * A key is shared across this app's services. Its assigned Android notification ID stays
	 * reserved across service stops and process recreation, with no automatic expiration.
	 * Use a reusable key per visible notification. Toki reserves untagged Android IDs in
	 * `0x60000000..0x6FFFFFFF` for foreground notifications.
	 */
	public fun startForeground(service: Service, key: String, notification: TokiNotification, foregroundServiceType: Int)

	@get:RestrictTo(RestrictTo.Scope.LIBRARY_GROUP_PREFIX)
	public val foregroundWorkNotifications: TokiForegroundWorkNotifications


	/**
	 * Receives Android's app, channel and group block-state broadcasts while collected on API 28+.
	 * There is no initial emission. Below API 28 the flow completes without emitting.
	 * Read [channelCatalog] or [getBlockReason] for current settings.
	 */
	public val blockStateChanges: Flow<TokiBlockStateChange>


	/** Publishes [notification] with [key] as its Android tag. A successful call replaces any pending publication for that tag and [id]. */
	public fun post(key: String, notification: TokiNotification, id: Int = DEFAULT_NOTIFICATION_ID): PostResult

	/**
	 * Reads this app's active notifications, then calls [createNotification] once with the entry for
	 * [key] and [id]. The callback receives null when the entry is absent or the snapshot is
	 * unavailable, including on API 21–22. The result is submitted with the same tag and ID.
	 * Separate calls can observe the same entry while Android is processing an earlier post.
	 */
	public fun post(
		key: String,
		id: Int = DEFAULT_NOTIFICATION_ID,
		createNotification: (TokiStatusBarNotification?) -> TokiNotification,
	): PostResult {
		requireValidKey(key)
		val snapshot = getActiveNotifications() as? ActiveNotifications.Available
		val current = snapshot?.entries?.firstOrNull { it.tag == key && it.id == id }
		return post(key = key, notification = createNotification(current), id = id)
	}

	/**
	 * Queues a publication with [key] and the default ID. The latest pending request for a key
	 * replaces the previous one. A dedicated thread submits queued requests at least 350 ms apart.
	 * Returning means the request was queued.
	 */
	public fun enqueue(key: String, notification: TokiNotification)

	/**
	 * Validates every entry, then queues the batch as one operation. Pending requests with the
	 * same key and ID retain their position and use the latest notification. The queue submits
	 * individual entries at least 350 ms apart.
	 */
	public fun enqueueAll(entries: List<Post>)

	/** Submits using the exact Android tag and ID and replaces a matching pending publication. A null tag addresses an untagged entry. */
	public fun postNative(tag: String?, id: Int, notification: Notification): PostResult

	/** Validates and builds all entries before submitting them in list order. */
	public fun postAll(entries: List<Post>): List<PostResult> {
		entries.forEach {
			requireValidKey(it.key)
			validateNotification(it.notification)
		}
		val prepared = entries.map {
			val bound = NotificationActionIdentity(key = it.key, id = it.id).bind(it.notification)
			NativePost(tag = it.key, id = it.id, notification = bound.buildValidatedNotification())
		}
		return postAllNative(prepared)
	}

	/** Submits native entries in list order. If a call throws, preceding entries may already be submitted. */
	public fun postAllNative(entries: List<NativePost>): List<PostResult> {
		return entries.map {
			postNative(tag = it.tag, id = it.id, notification = it.notification)
		}
	}

	/** Removes the pending publication for [key] with the default ID and cancels that entry. */
	public fun cancel(key: String)

	/** Removes the matching pending publication and cancels this app's entry. Pass null for an untagged entry. */
	public fun cancelNative(tag: String?, id: Int)

	/** Clears pending publications and cancels this app's notifications. Android applies its usual cancellation rules. */
	public fun cancelAll()

	/** Reads the app's current channels and groups, including those registered outside Toki. */
	public fun channelCatalog(): ChannelCatalog

	/** Reads one channel. Returns null if the ID is absent or the device is below API 26. */
	public fun findChannel(channelId: String): TokiRegisteredChannel? {
		require(channelId.isNotBlank()) { "Channel ID must not be blank" }
		return (channelCatalog() as? ChannelCatalog.Available)?.channels?.get(channelId)
	}

	/** Reads one channel group. Returns null if the ID is absent or the device is below API 26. */
	public fun findChannelGroup(groupId: String): TokiRegisteredChannelGroup? {
		require(groupId.isNotBlank()) { "Channel group ID must not be blank" }
		return (channelCatalog() as? ChannelCatalog.Available)?.groups?.get(groupId)
	}

	/** Returns the conversation channel or its parent on API 30+. Returns null if unavailable. */
	public fun findConversationChannel(parentChannelId: String, conversationId: String): TokiRegisteredChannel?

	/** Removes the channel on API 26+. Android can reject deletion of certain channels in use. */
	public fun deleteChannel(channelId: String)

	/** Removes the group and its channels on API 26+. */
	public fun deleteChannelGroup(groupId: String)

	/**
	 * Deletes this app's channels outside [retainedChannelIds] on API 26+.
	 * Conversation children of retained channels are also kept. An empty set retains no channels.
	 * Include channels registered outside Toki that the app still uses.
	 */
	public fun deleteUnlistedChannels(retainedChannelIds: Set<String>)

	/** Reads the device and app bubble settings. Returns null below API 31. */
	public fun getBubbleSettings(): BubbleSettings?

	public fun canUseFullScreen(): Boolean

	public fun canPostPromotedNotifications(): Boolean

	/** Returns whether Android enables notifications for this app. */
	public fun areNotificationsEnabled(): Boolean

	/** Returns the app-wide notification importance. API 21–23 return [AppNotificationImportance.Unspecified]. */
	public fun getAppNotificationImportance(): AppNotificationImportance

	/** Returns whether Android temporarily hides this app's notifications, or null below API 29. */
	public fun areNotificationsPaused(): Boolean?

	/** Register the channel on API 26+. May also be called before the first post. */
	public fun registerChannel(channel: TokiChannel)

	/** Register an AndroidX channel with advanced settings such as sound or vibration. */
	public fun registerChannel(channel: NotificationChannelCompat)

	/** Register a channel group before its member channels. API 21–25 validate the arguments only. */
	public fun registerChannelGroup(group: TokiChannelGroup)

	public fun registerChannelGroup(id: String, name: CharSequence): Unit = registerChannelGroup(TokiChannelGroup(id = id, name = name))

	/** Validates the batch, then registers groups before their channels on API 26+. */
	public fun registerChannels(channels: List<TokiChannel>, groups: List<TokiChannelGroup> = emptyList()) {
		channels.forEach(::validateChannel)
		groups.forEach(::registerChannelGroup)
		channels.forEach(::registerChannel)
	}

	public fun registerChannelGroups(groups: List<TokiChannelGroup>): Unit =
		registerChannels(channels = emptyList(), groups = groups)

	/** Registers an AndroidX batch with advanced channel options. Groups are registered first. */
	public fun registerChannelsCompat(
		channels: List<NotificationChannelCompat>,
		groups: List<NotificationChannelGroupCompat> = emptyList(),
	) {
		channels.forEach(::validateChannel)
		val groupDrafts = groups.map { TokiChannelGroup(id = it.id, name = it.name ?: "", description = it.description) }
		groupDrafts.forEach(::registerChannelGroup)
		channels.forEach(::registerChannel)
	}

	/**
	 * Reads the current active notifications. Android's notification listener delivers live updates
	 * when the user has granted notification access.
	 *
	 * When [includeDelegated] is true, also return entries Android reports as posted by this app
	 * on behalf of another package (API 29+). Each entry retains its owning package name.
	 * API 23–28 return this app's entries in either mode. API 21–22 return Unsupported.
	 * On Android 6.0, returns [ActiveNotifications.TemporarilyUnavailable] if the transient
	 * framework error persists after one retry.
	 */
	public fun getActiveNotifications(includeDelegated: Boolean = false): ActiveNotifications

	/**
	 * Reads settings for ordinary notifications on [channelId] without registering a channel.
	 * On API 30+, [conversationId] selects the conversation channel with fallback to its parent.
	 * Returns null when the settings show no known block.
	 */
	public fun getBlockReason(channelId: String, conversationId: String? = null): BlockReason?


	public data class Post(
		public val key: String,
		public val notification: TokiNotification,
		public val id: Int = DEFAULT_NOTIFICATION_ID,
	)

	public data class NativePost(
		public val tag: String?,
		public val id: Int,
		public val notification: Notification,
	)

	public sealed interface ChannelCatalog {
		public data object Unsupported : ChannelCatalog

		public data class Available(
			public val channels: Map<String, TokiRegisteredChannel>,
			public val groups: Map<String, TokiRegisteredChannelGroup>,
		) : ChannelCatalog
	}

	public sealed interface ActiveNotifications {
		public data object Unsupported : ActiveNotifications

		/** A transient Android 6.0 failure prevented a snapshot even after retrying. */
		public data object TemporarilyUnavailable : ActiveNotifications
		public data class Available(public val entries: List<TokiStatusBarNotification>) : ActiveNotifications
	}

	public sealed interface PostResult {
		/** The call to Android returned. Android determines visibility and permission exemptions. */
		public data object Submitted : PostResult
	}

	public enum class BubblePreference { None, All, Selected }

	public enum class AppNotificationImportance {
		None,
		Min,
		Low,
		Default,
		High,
		Max,
		Unspecified,

		/** Android returned a value that Toki does not recognize. */
		Unknown,
	}

	public data class BubbleSettings(
		/** Whether bubbles are enabled on the device. */
		public val enabled: Boolean,
		/** The user's app-specific preference. Null for an unrecognized platform value. */
		public val preference: BubblePreference?,
	)

	public enum class BlockReason {
		PermissionRequired,
		AppBlocked,
		ChannelMissing,
		ChannelBlocked,
		GroupBlocked,
	}


	public companion object {
		/** Returns the default Android publisher for this process. */
		public fun getInstance(): Toki = AndroidToki
	}
}

internal const val DEFAULT_NOTIFICATION_ID: Int = 1

internal fun requireValidKey(key: String) {
	require(key.isNotBlank()) { "Notification key must not be blank" }
}
