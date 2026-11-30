package com.elianfabian.toki

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat

/** The template used to show a notification's expanded content. */
public sealed interface TokiNotificationStyle

public data class TokiBigTextStyle(
    public val text: CharSequence,
    public val expandedTitle: CharSequence? = null,
    public val summary: CharSequence? = null,
) : TokiNotificationStyle

public data class TokiBigPictureStyle(
    public val picture: TokiIcon,
    public val expandedTitle: CharSequence? = null,
    public val summary: CharSequence? = null,
    public val expandedLargeIcon: TokiIcon? = null,
    /** Accessibility description for the picture on API 31+. */
    public val contentDescription: CharSequence? = null,
    /** Shows the picture in place of the large icon while collapsed on API 31+. */
    public val showWhenCollapsed: Boolean = false,
    public val hideLargeIconWhenExpanded: Boolean = false,
) : TokiNotificationStyle {
    init {
        require(!hideLargeIconWhenExpanded || expandedLargeIcon == null) {
            "An expanded large icon cannot be both supplied and hidden"
        }
    }
}

public data class TokiInboxStyle(
    public val lines: List<CharSequence>,
    public val expandedTitle: CharSequence? = null,
    public val summary: CharSequence? = null,
) : TokiNotificationStyle

/** Converts the selected template for use with an AndroidX notification builder. */
public fun TokiNotificationStyle.toAndroidStyleCompat(context: Context): NotificationCompat.Style = when (this) {
    is TokiBigTextStyle -> NotificationCompat.BigTextStyle().bigText(text).also { style ->
        expandedTitle?.let(style::setBigContentTitle)
        summary?.let(style::setSummaryText)
    }
    is TokiBigPictureStyle -> NotificationCompat.BigPictureStyle().also { style ->
        if (Build.VERSION.SDK_INT >= 31) {
            style.bigPicture(picture.toAndroidIcon(context))
            style.setContentDescription(contentDescription)
            style.showBigPictureWhenCollapsed(showWhenCollapsed)
        } else {
            picture.loadBitmap(context)?.let(style::bigPicture)
        }
        expandedTitle?.let(style::setBigContentTitle)
        summary?.let(style::setSummaryText)
        if (hideLargeIconWhenExpanded) {
            style.bigLargeIcon(null as Bitmap?)
        } else {
            expandedLargeIcon?.let { icon ->
                if (Build.VERSION.SDK_INT >= 23) style.bigLargeIcon(icon.toAndroidIcon(context))
                else icon.loadBitmap(context)?.let(style::bigLargeIcon)
            }
        }
    }
    is TokiInboxStyle -> NotificationCompat.InboxStyle().also { style ->
        lines.forEach(style::addLine)
        expandedTitle?.let(style::setBigContentTitle)
        summary?.let(style::setSummaryText)
    }
    is TokiMessagingStyle -> toAndroidMessagingStyleCompat(context)
}

