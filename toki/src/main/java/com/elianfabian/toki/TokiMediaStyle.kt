package com.elianfabian.toki

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.media.session.MediaSession
import android.os.Build
import android.support.v4.media.session.MediaSessionCompat
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.media.app.NotificationCompat as MediaNotificationCompat

/** Playback controls for an app-owned media session. */
public data class TokiMediaStyle(
	public val sessionToken: MediaSession.Token? = null,
	/** Up to three zero-based positions in the notification's visible action list. */
	public val compactActionIndices: List<Int> = emptyList(),
	/** Uses custom content views with Android's media controls and header. */
	public val decoratedCustomView: Boolean = false,
) : TokiNotificationStyle

/** Overrides the media output chip for playback originating on a remote device. */
public data class TokiRemotePlaybackInfo(
	public val deviceName: CharSequence,
	@param:DrawableRes @get:DrawableRes public val iconResource: Int,
	/** An activity token. Null disables the chip action. */
	public val chipIntent: PendingIntent? = null,
)

/** Converts to the native media style. Decorated custom views are supported on API 24+. */
public fun TokiMediaStyle.toAndroidMediaStyle(): Notification.MediaStyle {
	val style = if (Build.VERSION.SDK_INT >= 24 && decoratedCustomView) {
		Notification.DecoratedMediaCustomViewStyle()
	}
	else {
		Notification.MediaStyle()
	}
	if (sessionToken != null) {
		style.setMediaSession(sessionToken)
	}
	if (compactActionIndices.isNotEmpty()) {
		style.setShowActionsInCompactView(*compactActionIndices.toIntArray())
	}
	return style
}

/**
 * Converts to the native media style with a custom output chip.
 * The chip override requires Android's privileged media permission.
 */
@RequiresApi(34)
@RequiresPermission(Manifest.permission.MEDIA_CONTENT_CONTROL)
public fun TokiMediaStyle.toAndroidMediaStyle(remotePlayback: TokiRemotePlaybackInfo): Notification.MediaStyle =
	toAndroidMediaStyle().setRemotePlaybackInfo(remotePlayback.deviceName, remotePlayback.iconResource, remotePlayback.chipIntent)

internal fun TokiMediaStyle.toAndroidMediaStyleCompat(): MediaNotificationCompat.MediaStyle {
	val style = if (decoratedCustomView) {
		MediaNotificationCompat.DecoratedMediaCustomViewStyle()
	}
	else {
		MediaNotificationCompat.MediaStyle()
	}
	if (sessionToken != null) {
		style.setMediaSession(MediaSessionCompat.Token.fromToken(sessionToken))
	}
	if (compactActionIndices.isNotEmpty()) {
		style.setShowActionsInCompactView(*compactActionIndices.toIntArray())
	}
	return style
}
