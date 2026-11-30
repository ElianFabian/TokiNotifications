package com.elianfabian.toki

import android.app.Notification
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import kotlinx.coroutines.flow.Flow

/** Publishes and inspects this app's notifications and channels. */
public interface Toki {

    /** Publishes [notification] with [key] as its Android tag. [id] defaults to 1. */
    public fun post(key: String, notification: TokiNotification, id: Int = DEFAULT_NOTIFICATION_ID): PostResult

    /** Submit using the exact Android tag and ID. A null tag addresses an untagged entry. */
    public fun postNative(tag: String?, id: Int, notification: Notification): PostResult

    /** Validates and builds all entries before submitting them in list order. */
    public fun postAll(entries: List<Post>): List<PostResult> {
        entries.forEach {
            requireValidKey(it.key)
            it.notification.validateForBuild()
        }
        val prepared = entries.map {
            NativePost(tag = it.key, id = it.id, notification = it.notification.buildValidatedNotification())
        }
        return postAllNative(prepared)
    }

    /** Submits native entries in list order. If a call throws, preceding entries may already be submitted. */
    public fun postAllNative(entries: List<NativePost>): List<PostResult> = entries.map {
        postNative(tag = it.tag, id = it.id, notification = it.notification)
    }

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

    /** Cancels the entry posted with [key] and the default ID. */
    public fun cancel(key: String)

    /** Cancels this app's entry by its Android tag and ID. Pass null for an untagged entry. */
    public fun cancelNative(tag: String?, id: Int)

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

    /** Reads app-level presentation capabilities. Android also applies per-notification rules. */
    public fun presentationCapabilities(): PresentationCapabilities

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
     * When [includeDelegated] is true, also return entries Android reports as posted by this app
     * on behalf of another package (API 29+). Each entry retains its owning package name.
     * API 23–28 return this app's entries in either mode. API 21–22 return Unsupported.
     */
    public fun getActiveNotifications(includeDelegated: Boolean = false): ActiveNotifications

    /**
     * Reads this app's active notifications on collection, after changes requested through Toki,
     * and when the app enters the foreground. Android can apply a change after the first read.
     * Changes outside Toki become visible on a subsequent read. API 21–22 emit Unsupported.
     */
    public val activeNotifications: Flow<ActiveNotifications>

    /** Returns an intent for the app's notification settings on API 26+ or its system app details on API 21–25. */
    public fun appNotificationSettingsIntent(): Intent

    /** Returns an intent for settings for [channelId] on API 26+ or the app's system details on API 21–25. */
    public fun channelNotificationSettingsIntent(channelId: String): Intent

    /**
     * Reads settings for ordinary notifications on [channelId] without registering a channel.
     * On API 30+, [conversationId] selects the conversation channel with fallback to its parent.
     * Returns null when the settings show no known block.
     */
    public fun getBlockReason(channelId: String, conversationId: String? = null): BlockReason?

    public sealed interface ChannelCatalog {
        public data object Unsupported : ChannelCatalog

        public data class Available(
            public val channels: Map<String, TokiRegisteredChannel>,
            public val groups: Map<String, TokiRegisteredChannelGroup>,
        ) : ChannelCatalog
    }

    public sealed interface ActiveNotifications {
        public data object Unsupported : ActiveNotifications
        public data class Available(public val entries: List<TokiStatusBarNotification>) : ActiveNotifications
    }

    public sealed interface PostResult {
        /** The call to Android returned. Android determines visibility and permission exemptions. */
        public data object Submitted : PostResult
    }

    public enum class BubblePreference { None, All, Selected }

    public data class PresentationCapabilities(
        /** Global bubble availability. Null below API 31. */
        public val bubblesEnabled: Boolean?,
        /** The user's app-specific bubble preference. Null below API 31. */
        public val bubblePreference: BubblePreference?,
        public val canUseFullScreenIntent: Boolean,
        public val canPostPromotedNotifications: Boolean,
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
