package com.elianfabian.toki

import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat

/** Selects the presentation of a notification, including its fallback on older Android versions. */
public sealed interface TokiNotificationLayout

/** An expanded template that also displays an ordinary progress bar. */
public data class TokiStyleWithProgress(public val template: TokiNotificationStyle, public val progress: TokiProgress) : TokiNotificationLayout

internal val TokiNotificationLayout?.template: TokiNotificationStyle?
	get() = if (this is TokiStyleWithProgress) template else this as? TokiNotificationStyle

internal fun TokiNotificationLayout?.mapTemplate(transform: (TokiNotificationStyle) -> TokiNotificationStyle): TokiNotificationLayout? =
	when (this) {
		is TokiStyleWithProgress -> copy(template = transform(template))
		is TokiNotificationStyle -> transform(this)
		else -> this
	}

/** The template used to show a notification's expanded content. */
public sealed interface TokiNotificationStyle : TokiNotificationLayout

/** Uses Android's standard header and actions around the supplied custom views. */
public data object TokiDecoratedCustomViewStyle : TokiNotificationStyle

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
public fun TokiNotificationStyle.toAndroidStyleCompat(context: Context): NotificationCompat.Style {
	return when (this) {
		TokiDecoratedCustomViewStyle -> NotificationCompat.DecoratedCustomViewStyle()
		is TokiBigTextStyle -> toAndroidBigTextStyleCompat()
		is TokiBigPictureStyle -> toAndroidBigPictureStyleCompat(context)
		is TokiInboxStyle -> toAndroidInboxStyleCompat()
		is TokiMessagingStyle -> toAndroidMessagingStyleCompat(context)
		is TokiCallStyle -> toAndroidCallStyleCompat(context)
		is TokiMediaStyle -> toAndroidMediaStyleCompat()
	}
}

/** Converts to the framework template if this Android version supports it. */
public fun TokiNotificationStyle.toAndroidStyle(context: Context): Notification.Style? {
	return when (this) {
		TokiDecoratedCustomViewStyle -> if (Build.VERSION.SDK_INT >= 24) {
			Notification.DecoratedCustomViewStyle()
		}
		else {
			null
		}
		is TokiBigTextStyle -> toAndroidBigTextStyle()
		is TokiBigPictureStyle -> toAndroidBigPictureStyle(context)
		is TokiInboxStyle -> toAndroidInboxStyle()
		is TokiMessagingStyle -> if (Build.VERSION.SDK_INT >= 24) {
			toAndroidMessagingStyle(context)
		}
		else {
			null
		}
		is TokiCallStyle -> if (Build.VERSION.SDK_INT >= 31) {
			toAndroidCallStyle(context)
		}
		else {
			null
		}
		is TokiMediaStyle -> toAndroidMediaStyle()
	}
}

/** Applies this style to a framework builder when the template is supported. */
public fun TokiNotificationStyle.applyToAndroidNotificationBuilder(
	context: Context,
	builder: Notification.Builder,
): Notification.Builder {
	val style = toAndroidStyle(context)
	if (style != null) {
		return builder.setStyle(style)
	}
	return builder
}

/** Applies this style to an AndroidX builder, including templates with a compatibility fallback. */
public fun TokiNotificationStyle.applyToAndroidNotificationCompatBuilder(
	context: Context,
	builder: NotificationCompat.Builder,
): NotificationCompat.Builder = builder.setStyle(toAndroidStyleCompat(context))

/** Converts to an AndroidX big-text style, optionally attaching it to a builder. */
public fun TokiBigTextStyle.toAndroidBigTextStyleCompat(builder: NotificationCompat.Builder? = null): NotificationCompat.BigTextStyle {
	return NotificationCompat.BigTextStyle().bigText(text).also { style ->
		if (expandedTitle != null) {
			style.setBigContentTitle(expandedTitle)
		}
		if (summary != null) {
			style.setSummaryText(summary)
		}
		if (builder != null) {
			builder.setStyle(style)
		}
	}
}

/** Converts to a framework big-text style. */
public fun TokiBigTextStyle.toAndroidBigTextStyle(): Notification.BigTextStyle {
	return Notification.BigTextStyle().bigText(text).also { style ->
		if (expandedTitle != null) {
			style.setBigContentTitle(expandedTitle)
		}
		if (summary != null) {
			style.setSummaryText(summary)
		}
	}
}

/** Converts to an AndroidX big-picture style, optionally attaching it to a builder. */
public fun TokiBigPictureStyle.toAndroidBigPictureStyleCompat(
	context: Context,
	builder: NotificationCompat.Builder? = null,
): NotificationCompat.BigPictureStyle {
	return NotificationCompat.BigPictureStyle().also { style ->
		if (Build.VERSION.SDK_INT >= 31) {
			style.bigPicture(picture.toAndroidIcon(context))
			style.setContentDescription(contentDescription)
			style.showBigPictureWhenCollapsed(showWhenCollapsed)
		}
		else {
			val bitmap = picture.loadBitmap(context)
			if (bitmap != null) {
				style.bigPicture(bitmap)
			}
		}
		if (expandedTitle != null) {
			style.setBigContentTitle(expandedTitle)
		}
		if (summary != null) {
			style.setSummaryText(summary)
		}
		if (hideLargeIconWhenExpanded) {
			style.bigLargeIcon(null as Bitmap?)
		}
		else if (expandedLargeIcon != null) {
			if (Build.VERSION.SDK_INT >= 23) {
				style.bigLargeIcon(expandedLargeIcon.toAndroidIcon(context))
			}
			else {
				val bitmap = expandedLargeIcon.loadBitmap(context)
				if (bitmap != null) {
					style.bigLargeIcon(bitmap)
				}
			}
		}
		if (builder != null) {
			builder.setStyle(style)
		}
	}
}

/** Converts to a framework big-picture style. Before API 31 the picture uses a bitmap. */
public fun TokiBigPictureStyle.toAndroidBigPictureStyle(context: Context): Notification.BigPictureStyle {
	return Notification.BigPictureStyle().also { style ->
		if (Build.VERSION.SDK_INT >= 31) {
			style.bigPicture(picture.toAndroidIcon(context))
			style.setContentDescription(contentDescription)
			style.showBigPictureWhenCollapsed(showWhenCollapsed)
		}
		else {
			val bitmap = picture.loadBitmap(context)
			if (bitmap != null) {
				style.bigPicture(bitmap)
			}
		}
		if (expandedTitle != null) {
			style.setBigContentTitle(expandedTitle)
		}
		if (summary != null) {
			style.setSummaryText(summary)
		}
		if (hideLargeIconWhenExpanded) {
			style.bigLargeIcon(null as Bitmap?)
		}
		else if (expandedLargeIcon != null) {
			if (Build.VERSION.SDK_INT >= 23) {
				style.bigLargeIcon(expandedLargeIcon.toAndroidIcon(context))
			}
			else {
				val bitmap = expandedLargeIcon.loadBitmap(context)
				if (bitmap != null) {
					style.bigLargeIcon(bitmap)
				}
			}
		}
	}
}

/** Converts to an AndroidX inbox style, optionally attaching it to a builder. */
public fun TokiInboxStyle.toAndroidInboxStyleCompat(builder: NotificationCompat.Builder? = null): NotificationCompat.InboxStyle {
	return NotificationCompat.InboxStyle().also { style ->
		lines.forEach(style::addLine)
		if (expandedTitle != null) {
			style.setBigContentTitle(expandedTitle)
		}
		if (summary != null) {
			style.setSummaryText(summary)
		}
		if (builder != null) {
			builder.setStyle(style)
		}
	}
}

/** Converts to a framework inbox style. */
public fun TokiInboxStyle.toAndroidInboxStyle(): Notification.InboxStyle {
	return Notification.InboxStyle().also { style ->
		lines.forEach(style::addLine)
		if (expandedTitle != null) {
			style.setBigContentTitle(expandedTitle)
		}
		if (summary != null) {
			style.setSummaryText(summary)
		}
	}
}

