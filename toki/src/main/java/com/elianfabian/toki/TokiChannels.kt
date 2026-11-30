package com.elianfabian.toki

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import androidx.annotation.ColorInt
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat

/** Initial settings for a notification channel group. */
public data class TokiChannelGroup(
    public val id: String,
    public val name: CharSequence,
    public val description: String? = null,
) {
    init {
        require(id.isNotBlank()) { "Channel group ID must not be blank" }
        require(name.isNotBlank()) { "Channel group name must not be blank" }
    }
}

/** Channel settings read from Android, including changes made in system settings. */
public class TokiRegisteredChannel {
    internal val native: NotificationChannel
    public val id: String
    public val name: CharSequence
    public val description: String?
    public val groupId: String?
    public val importance: Int
    /** App-defined importance before user changes. Null below API 36.1. */
    public val originalImportance: Int?
    public val sound: Uri?
    public val audioAttributes: AudioAttributes?
    public val vibrationEnabled: Boolean
    private val storedVibrationPattern: LongArray?
    /** Returns a copy of the pattern in milliseconds. */
    public val vibrationPattern: LongArray? get() = storedVibrationPattern?.copyOf()
    /** The vibration effect reported by Android on API 35+. */
    public val vibrationEffect: VibrationEffect?
    public val lightsEnabled: Boolean
    @get:ColorInt public val lightColor: Int
    public val canShowBadge: Boolean
    public val canBypassDnd: Boolean
    /** The framework visibility value, including the unspecified setting. */
    public val lockscreenVisibility: Int
    /** Android's channel bubble setting. Null below API 29. */
    public val canBubble: Boolean?
    /** Whether the user set an importance, available on API 29+. */
    public val hasUserSetImportance: Boolean?
    /** Whether the user set a sound, available on API 30+. */
    public val hasUserSetSound: Boolean?
    public val conversationId: String?
    public val parentChannelId: String?
    /** The priority conversation setting on API 30+. */
    public val isImportantConversation: Boolean?
    /** Whether Android considers this a conversation channel, available on API 31+. */
    public val isConversation: Boolean?
    /** Whether the conversation was demoted, available on API 31+. */
    public val isDemoted: Boolean?
    /** The framework blockable flag on API 33+. */
    public val isBlockable: Boolean?

    @RequiresApi(26)
    internal constructor(native: NotificationChannel) {
        this.native = native
        id = native.id
        name = native.name
        description = native.description
        groupId = native.group
        importance = native.importance
        originalImportance = if (Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) {
            native.originalImportance
        } else null
        sound = native.sound
        audioAttributes = native.audioAttributes
        vibrationEnabled = native.shouldVibrate()
        storedVibrationPattern = native.vibrationPattern?.copyOf()
        vibrationEffect = if (Build.VERSION.SDK_INT >= 35) native.vibrationEffect else null
        lightsEnabled = native.shouldShowLights()
        lightColor = native.lightColor
        canShowBadge = native.canShowBadge()
        canBypassDnd = native.canBypassDnd()
        lockscreenVisibility = native.lockscreenVisibility
        canBubble = if (Build.VERSION.SDK_INT >= 29) native.canBubble() else null
        hasUserSetImportance = if (Build.VERSION.SDK_INT >= 29) native.hasUserSetImportance() else null
        hasUserSetSound = if (Build.VERSION.SDK_INT >= 30) native.hasUserSetSound() else null
        conversationId = if (Build.VERSION.SDK_INT >= 30) native.conversationId else null
        parentChannelId = if (Build.VERSION.SDK_INT >= 30) native.parentChannelId else null
        isImportantConversation = if (Build.VERSION.SDK_INT >= 30) native.isImportantConversation else null
        isConversation = if (Build.VERSION.SDK_INT >= 31) native.isConversation else null
        isDemoted = if (Build.VERSION.SDK_INT >= 31) native.isDemoted else null
        isBlockable = if (Build.VERSION.SDK_INT >= 33) native.isBlockable else null
    }
}

/** Group settings read from Android. Block status is available starting on API 28. */
public class TokiRegisteredChannelGroup {
    internal val native: NotificationChannelGroup
    public val id: String
    public val name: CharSequence
    public val description: String?
    public val isBlocked: Boolean?
    public val channels: List<TokiRegisteredChannel>

    @RequiresApi(26)
    internal constructor(native: NotificationChannelGroup, channels: List<TokiRegisteredChannel>) {
        this.native = native
        id = native.id
        name = native.name
        description = if (Build.VERSION.SDK_INT >= 28) native.description else null
        isBlocked = if (Build.VERSION.SDK_INT >= 28) native.isBlocked else null
        this.channels = channels
    }
}

@RequiresApi(26)
@Suppress("DEPRECATION")
public fun TokiChannel.toAndroidNotificationChannel(): NotificationChannel {
    validateChannel(this)
    val nativeImportance = when (importance) {
        TokiImportance.Min -> NotificationManager.IMPORTANCE_MIN
        TokiImportance.Low -> NotificationManager.IMPORTANCE_LOW
        TokiImportance.Default -> NotificationManager.IMPORTANCE_DEFAULT
        TokiImportance.High -> NotificationManager.IMPORTANCE_HIGH
    }
    return NotificationChannel(id, name, nativeImportance).also {
        it.description = description
        it.group = groupId
        if (Build.VERSION.SDK_INT == 29) allowBubblesOnAndroid10?.let(it::setAllowBubbles)
    }
}

@RequiresApi(26)
public fun TokiChannelGroup.toAndroidNotificationChannelGroup(): NotificationChannelGroup =
    NotificationChannelGroup(id, name).also {
        if (Build.VERSION.SDK_INT >= 28) it.description = description
    }

/** Returns the framework snapshot, preserving all platform-specific settings. */
@RequiresApi(26)
public fun TokiRegisteredChannel.toAndroidNotificationChannel(): NotificationChannel = native

@RequiresApi(26)
public fun TokiRegisteredChannelGroup.toAndroidNotificationChannelGroup(): NotificationChannelGroup = native

internal fun validateChannel(channel: NotificationChannelCompat) {
    require(channel.id.isNotBlank()) { "Channel ID must not be blank" }
    require(!channel.name.isNullOrBlank()) { "Channel name must not be blank" }
}

internal fun validateChannelGroup(group: NotificationChannelGroupCompat) {
    require(group.id.isNotBlank()) { "Channel group ID must not be blank" }
    require(!group.name.isNullOrBlank()) { "Channel group name must not be blank" }
}
