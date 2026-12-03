package com.elianfabian.toki

import android.app.Notification
import android.content.Context
import android.os.Build
import android.os.Parcel
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

public enum class TokiNotificationView { Collapsed, Expanded, HeadsUp }

/** Rebuilds a copy of this notification for editing on API 24+. */
@RequiresApi(24)
public fun Notification.toAndroidNotificationBuilder(context: Context): Notification.Builder =
	Notification.Builder.recoverBuilder(context, clone())

/** Builds this specification and loads it into an editable framework builder. */
@RequiresApi(24)
public fun TokiNotification.toAndroidNotificationBuilder(context: Context): Notification.Builder {
	validateNotification(this)
	return buildValidatedNotification(context).toAndroidNotificationBuilder(context)
}

/** Builds an editable framework notification with the identity used to route its typed actions. */
@RequiresApi(24)
public fun TokiNotification.toAndroidNotificationBuilder(
	context: Context,
	key: String,
	id: Int = DEFAULT_NOTIFICATION_ID,
): Notification.Builder {
	validateNotification(this)
	val bound = NotificationActionIdentity(key = key, id = id).bind(this)
	return bound.buildValidatedNotification(context).toAndroidNotificationBuilder(context)
}

/**
 * Loads an existing notification into an AndroidX builder for editing.
 * Use [toAndroidNotificationBuilder] on API 24+ to retain framework-only fields.
 */
public fun Notification.toAndroidNotificationCompatBuilder(context: Context): NotificationCompat.Builder =
	NotificationCompat.Builder(context, clone())

/** Writes this notification in Android's notification parcel format. */
public fun Notification.writeTokiNotificationToParcel(parcel: Parcel) {
	writeToParcel(parcel, 0)
}

/** Restores a notification from Android's notification parcel format. */
public fun Parcel.readTokiNotification(): Notification = Notification.CREATOR.createFromParcel(this)

/** Recovers the framework style on API 28+, when Android exposes the builder's style. */
public fun Notification.getAndroidNotificationStyle(context: Context): Notification.Style? {
	return if (Build.VERSION.SDK_INT >= 28) {
		toAndroidNotificationBuilder(context).style
	}
	else {
		null
	}
}

/**
 * Builds a framework style using [builder] or its existing builder.
 * Android throws [IllegalArgumentException] when the style has no builder.
 */
public fun Notification.Style.buildTokiNotification(builder: Notification.Builder? = null): Notification {
	if (builder != null) {
		builder.setStyle(this)
	}
	return build()
}

/** Attaches a new decorated custom-view style and its views to an existing AndroidX builder. */
public fun TokiCustomViews.applyDecoratedStyleToAndroidNotificationCompatBuilder(
	builder: NotificationCompat.Builder,
): NotificationCompat.DecoratedCustomViewStyle {
	applyToAndroidNotificationCompatBuilder(builder)
	return NotificationCompat.DecoratedCustomViewStyle().also { builder.setStyle(it) }
}

internal fun TokiCustomViews.applyToAndroidNotificationCompatBuilder(builder: NotificationCompat.Builder) {
	if (legacyCollapsed != null) {
		builder.setContent(legacyCollapsed)
	}
	if (collapsed != null) {
		builder.setCustomContentView(collapsed)
	}
	if (expanded != null) {
		builder.setCustomBigContentView(expanded)
	}
	if (headsUp != null) {
		builder.setCustomHeadsUpContentView(headsUp)
	}
}

/**
 * Rebuilds a big-text, big-picture or inbox notification with new expanded headings.
 * Null values clear those headings. Returns null when the framework cannot recover a supported style.
 */
@RequiresApi(28)
public fun Notification.withTokiExpandedText(
	context: Context,
	title: CharSequence?,
	summary: CharSequence?,
): Notification? {
	val builder = toAndroidNotificationBuilder(context)
	val style = when (val recovered = builder.style) {
		is Notification.BigTextStyle -> recovered.setBigContentTitle(title).setSummaryText(summary)
		is Notification.BigPictureStyle -> recovered.setBigContentTitle(title).setSummaryText(summary)
		is Notification.InboxStyle -> recovered.setBigContentTitle(title).setSummaryText(summary)
		else -> return null
	}
	return style.buildTokiNotification().apply {
		if (title == null) {
			extras.remove(Notification.EXTRA_TITLE_BIG)
		}
	}
}

/**
 * Generates one of the framework's notification views on API 24+.
 * Earlier versions can return a view already stored on the notification.
 */
@Suppress("DEPRECATION")
public fun Notification.createTokiContentView(
	context: Context,
	view: TokiNotificationView = TokiNotificationView.Collapsed,
): RemoteViews? {
	return if (Build.VERSION.SDK_INT >= 24) {
		toAndroidNotificationBuilder(context).createView(view)
	}
	else {
		when (view) {
			TokiNotificationView.Collapsed -> contentView
			TokiNotificationView.Expanded -> bigContentView
			TokiNotificationView.HeadsUp -> headsUpContentView
		}?.clone()
	}
}

/** Generates the system template without the notification's custom view overrides on API 24+. */
@RequiresApi(24)
public fun Notification.createTokiStandardContentView(
	context: Context,
	view: TokiNotificationView = TokiNotificationView.Collapsed,
): RemoteViews? {
	return toAndroidNotificationBuilder(context)
		.setCustomContentView(null)
		.setCustomBigContentView(null)
		.setCustomHeadsUpContentView(null)
		.createView(view)
}

@RequiresApi(24)
private fun Notification.Builder.createView(view: TokiNotificationView): RemoteViews? {
	return when (view) {
		TokiNotificationView.Collapsed -> createContentView()
		TokiNotificationView.Expanded -> createBigContentView()
		TokiNotificationView.HeadsUp -> createHeadsUpContentView()
	}
}

/** Reads AndroidX's text extraction for a decorated custom view on API 24+. */
public fun Notification.getTokiContentViewTexts(context: Context): List<CharSequence> {
	return if (Build.VERSION.SDK_INT >= 24 && extras != null) {
		NotificationCompat.DecoratedCustomViewStyle.getTextsFromContentView(context, clone())
	}
	else {
		emptyList()
	}
}
