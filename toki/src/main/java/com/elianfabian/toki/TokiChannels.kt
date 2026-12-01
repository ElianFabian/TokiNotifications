package com.elianfabian.toki

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import androidx.annotation.ColorInt
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import androidx.core.app.NotificationManagerCompat

/** Channel sound and audio attributes. A null URI sets the channel to silent. */
public data class TokiChannelSound(
	public val uri: Uri?,
	public val audioAttributes: AudioAttributes? = null,
)

/** Initial vibration behavior for a notification channel. */
public sealed interface TokiChannelVibration {
	public data object Disabled : TokiChannelVibration
	public data object Default : TokiChannelVibration

	/** The interval lengths alternate between silence and vibration, starting with silence. */
	public data class Pattern(public val timingsMillis: List<Long>) : TokiChannelVibration {
		init {
			require(timingsMillis.isNotEmpty() && timingsMillis.all { it >= 0 }) {
				"Channel vibration timings must be nonempty and nonnegative"
			}
		}
	}

	/** Android uses this effect from API 35. Earlier versions use the fallback or default vibration. */
	public data class Effect(
		public val effect: VibrationEffect,
		public val fallback: Pattern? = null,
	) : TokiChannelVibration
}

public data class TokiChannelConversation(
	public val parentChannelId: String,
	public val shortcutId: String,
) {
	init {
		require(parentChannelId.isNotBlank()) { "Parent channel ID must not be blank" }
		require(shortcutId.isNotBlank()) { "Conversation shortcut ID must not be blank" }
	}
}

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

	@get:ColorInt
	public val lightColor: Int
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
		}
		else {
			null
		}
		sound = native.sound
		audioAttributes = native.audioAttributes
		vibrationEnabled = native.shouldVibrate()
		storedVibrationPattern = native.vibrationPattern?.copyOf()
		vibrationEffect = if (Build.VERSION.SDK_INT >= 35) {
			native.vibrationEffect
		}
		else {
			null
		}
		lightsEnabled = native.shouldShowLights()
		lightColor = native.lightColor
		canShowBadge = native.canShowBadge()
		canBypassDnd = native.canBypassDnd()
		lockscreenVisibility = native.lockscreenVisibility
		canBubble = if (Build.VERSION.SDK_INT >= 29) {
			native.canBubble()
		}
		else {
			null
		}
		hasUserSetImportance = if (Build.VERSION.SDK_INT >= 29) {
			native.hasUserSetImportance()
		}
		else {
			null
		}
		hasUserSetSound = if (Build.VERSION.SDK_INT >= 30) {
			native.hasUserSetSound()
		}
		else {
			null
		}
		conversationId = if (Build.VERSION.SDK_INT >= 30) {
			native.conversationId
		}
		else {
			null
		}
		parentChannelId = if (Build.VERSION.SDK_INT >= 30) {
			native.parentChannelId
		}
		else {
			null
		}
		isImportantConversation = if (Build.VERSION.SDK_INT >= 30) {
			native.isImportantConversation
		}
		else {
			null
		}
		isConversation = if (Build.VERSION.SDK_INT >= 31) {
			native.isConversation
		}
		else {
			null
		}
		isDemoted = if (Build.VERSION.SDK_INT >= 31) {
			native.isDemoted
		}
		else {
			null
		}
		isBlockable = if (Build.VERSION.SDK_INT >= 33) {
			native.isBlockable
		}
		else {
			null
		}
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
		description = if (Build.VERSION.SDK_INT >= 28) {
			native.description
		}
		else {
			null
		}
		isBlocked = if (Build.VERSION.SDK_INT >= 28) {
			native.isBlocked
		}
		else {
			null
		}
		this.channels = channels
	}
}

@RequiresApi(26)
@Suppress("DEPRECATION")
public fun TokiChannel.toAndroidNotificationChannel(): NotificationChannel {
	validateChannel(this)
	return NotificationChannel(id, name, importance.toAndroidImportance()).also { channel ->
		channel.description = description
		channel.group = groupId
		if (sound != null) {
			channel.setSound(sound.uri, sound.audioAttributes)
		}
		when (val setting = vibration) {
			null -> Unit
			TokiChannelVibration.Disabled -> channel.enableVibration(false)
			TokiChannelVibration.Default -> channel.enableVibration(true)
			is TokiChannelVibration.Pattern -> channel.vibrationPattern = setting.timingsMillis.toLongArray()
			is TokiChannelVibration.Effect -> if (Build.VERSION.SDK_INT >= 35) {
				channel.setVibrationEffect(setting.effect)
			}
			else if (setting.fallback != null) {
				channel.vibrationPattern = setting.fallback.timingsMillis.toLongArray()
			}
			else {
				channel.enableVibration(true)
			}
		}
		if (lightsEnabled != null) {
			channel.enableLights(lightsEnabled)
		}
		if (lightColor != null) {
			channel.setLightColor(lightColor)
		}
		if (showBadge != null) {
			channel.setShowBadge(showBadge)
		}
		if (bypassDnd != null) {
			channel.setBypassDnd(bypassDnd)
		}
		if (lockscreenVisibility != null) {
			channel.lockscreenVisibility = when (lockscreenVisibility) {
				TokiVisibility.Public -> Notification.VISIBILITY_PUBLIC
				TokiVisibility.Private -> Notification.VISIBILITY_PRIVATE
				TokiVisibility.Secret -> Notification.VISIBILITY_SECRET
			}
		}
		if (Build.VERSION.SDK_INT == 29) {
			if (allowBubblesOnAndroid10 != null) {
				channel.setAllowBubbles(allowBubblesOnAndroid10)
			}
		}
		if (Build.VERSION.SDK_INT >= 30) {
			if (conversation != null) {
				channel.setConversationId(conversation.parentChannelId, conversation.shortcutId)
			}
		}
		if (Build.VERSION.SDK_INT >= 33) {
			if (blockable != null) {
				channel.setBlockable(blockable)
			}
		}
	}
}

private fun TokiImportance.toAndroidImportance(): Int {
	return when (this) {
		TokiImportance.Min -> NotificationManagerCompat.IMPORTANCE_MIN
		TokiImportance.Low -> NotificationManagerCompat.IMPORTANCE_LOW
		TokiImportance.Default -> NotificationManagerCompat.IMPORTANCE_DEFAULT
		TokiImportance.High -> NotificationManagerCompat.IMPORTANCE_HIGH
	}
}

/**
 * Converts the editable AndroidX channel settings. A vibration effect uses its fallback pattern or default vibration.
 * Use [toAndroidNotificationChannel] for native-only settings such as the effect itself or lockscreen visibility.
 */
public fun TokiChannel.toAndroidNotificationChannelCompat(): NotificationChannelCompat {
	validateChannel(this)
	val builder = NotificationChannelCompat.Builder(id, importance.toAndroidImportance())
		.setName(name)
		.setDescription(description)
		.setGroup(groupId)

	if (sound != null) {
		builder.setSound(sound.uri, sound.audioAttributes)
	}

	val vibrationSetting = vibration
	val pattern = when (vibrationSetting) {
		is TokiChannelVibration.Pattern -> vibrationSetting
		is TokiChannelVibration.Effect -> vibrationSetting.fallback
		else -> null
	}
	if (pattern != null) {
		builder.setVibrationPattern(pattern.timingsMillis.toLongArray())
	}
	if (vibrationSetting != null) {
		builder.setVibrationEnabled(vibrationSetting !== TokiChannelVibration.Disabled)
	}
	if (lightsEnabled != null) {
		builder.setLightsEnabled(lightsEnabled)
	}
	if (lightColor != null) {
		builder.setLightColor(lightColor)
	}
	if (showBadge != null) {
		builder.setShowBadge(showBadge)
	}
	if (conversation != null) {
		builder.setConversationId(conversation.parentChannelId, conversation.shortcutId)
	}
	return builder.build()
}

/** Converts the initial group settings for AndroidX registration. */
public fun TokiChannelGroup.toAndroidNotificationChannelGroupCompat(): NotificationChannelGroupCompat =
	NotificationChannelGroupCompat.Builder(id).setName(name).setDescription(description).build()

/** Reads the framework channel, including user-controlled settings. */
@RequiresApi(26)
public fun NotificationChannel.toTokiRegisteredChannel(): TokiRegisteredChannel =
	TokiRegisteredChannel(native = this)

/** Reads the framework group and the members Android included with it. */
@RequiresApi(26)
public fun NotificationChannelGroup.toTokiRegisteredChannelGroup(): TokiRegisteredChannelGroup =
	TokiRegisteredChannelGroup(native = this, channels = channels.map(NotificationChannel::toTokiRegisteredChannel))

/** Copies editable channel fields into an AndroidX builder without re-registering the channel. */
public fun TokiRegisteredChannel.toAndroidNotificationChannelCompatBuilder(): NotificationChannelCompat.Builder {
	return NotificationChannelCompat.Builder(id, importance)
		.setName(name)
		.setDescription(description)
		.setGroup(groupId)
		.setShowBadge(canShowBadge)
		.setSound(sound, audioAttributes)
		.setLightsEnabled(lightsEnabled)
		.setLightColor(lightColor)
		.setVibrationPattern(vibrationPattern)
		.setVibrationEnabled(vibrationEnabled)
		.also { builder ->
			val parent = parentChannelId
			val conversation = conversationId
			if (parent != null && conversation != null) {
				builder.setConversationId(parent, conversation)
			}
		}
}

/** Copies editable group fields into an AndroidX builder without re-registering the group. */
public fun TokiRegisteredChannelGroup.toAndroidNotificationChannelGroupCompatBuilder(): NotificationChannelGroupCompat.Builder =
	NotificationChannelGroupCompat.Builder(id).setName(name).setDescription(description)

@RequiresApi(26)
public fun TokiChannelGroup.toAndroidNotificationChannelGroup(): NotificationChannelGroup {
	return NotificationChannelGroup(id, name).also {
		if (Build.VERSION.SDK_INT >= 28) {
			it.description = description
		}
	}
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
