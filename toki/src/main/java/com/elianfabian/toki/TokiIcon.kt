package com.elianfabian.toki

import android.content.Context
import android.content.ContextWrapper
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import android.graphics.Bitmap as AndroidBitmap

/** An icon used on a notification surface such as a conversation or bubble. */
public sealed interface TokiIcon {
	/** A fixed or stateful tint and its blending mode. Null colors leave the icon untinted. */
	public data class Tint(
		public val colors: ColorStateList? = null,
		public val mode: PorterDuff.Mode = PorterDuff.Mode.SRC_IN,
	) {
		public constructor(
			@ColorInt
			color: Int,
			mode: PorterDuff.Mode = PorterDuff.Mode.SRC_IN,
		) : this(colors = ColorStateList.valueOf(color), mode = mode)
	}

	/** A drawable resource resolved against the context used to build the notification. */
	public data class Resource(
		@get:DrawableRes
		public val id: Int,
		public val tint: Tint? = null,
	) : TokiIcon {
		init {
			require(id != 0) { "Icon resource ID must not be zero" }
		}
	}

	public data class Bitmap(
		public val bitmap: AndroidBitmap,
		public val adaptive: Boolean = false,
		public val tint: Tint? = null,
	) : TokiIcon

	/** An image accessible through a content or file URI. */
	public data class ContentUri(
		public val uri: Uri,
		public val adaptive: Boolean = false,
		public val tint: Tint? = null,
	) : TokiIcon

	/** Encoded bitmap data in the specified range. The constructor snapshots the byte array. */
	public class Data(
		data: ByteArray,
		public val offset: Int = 0,
		public val length: Int = data.size - offset,
		public val tint: Tint? = null,
	) : TokiIcon {
		init {
			require(offset in 0..data.size && length in 0..(data.size - offset)) {
				"Icon data range must be within the byte array"
			}
		}

		private val bytes = data.copyOf()

		public val data: ByteArray get() = bytes.copyOf()
	}

	public companion object {
		/** Wraps an existing icon, preserving its type and tint. */
		public fun fromAndroidXIcon(icon: IconCompat): TokiIcon = AndroidXIcon(icon = icon)

		/** Imports a framework icon using AndroidX's conversion rules. */
		@RequiresApi(23)
		public fun fromAndroidIcon(icon: Icon, context: Context): TokiIcon =
			fromAndroidXIcon(icon = IconCompat.createFromIcon(context, icon))

		/** Reads the AndroidX icon bundle format. Returns null for an unrecognized icon type. */
		public fun fromBundle(bundle: Bundle): TokiIcon? {
			return IconCompat.createFromBundle(bundle)?.let {
				fromAndroidXIcon(icon = it)
			}
		}
	}
}

private data class AndroidXIcon(val icon: IconCompat) : TokiIcon

/** Resolves this icon for AndroidX APIs. */
public fun TokiIcon.toAndroidIconCompat(context: Context): IconCompat {
	return when (this) {
		is TokiIcon.Resource -> {
			val resourcePackage = context.resources.getResourcePackageName(id)
			val resourceContext = if (resourcePackage == context.packageName) {
				context
			}
			else {
				// IconCompat uses the context package even for a framework drawable ID.
				object : ContextWrapper(context) {
					override fun getPackageName(): String = resourcePackage
				}
			}
			IconCompat.createWithResource(resourceContext, id).applyTint(tint)
		}
		is TokiIcon.Bitmap -> {
			val icon = if (adaptive) {
				IconCompat.createWithAdaptiveBitmap(bitmap)
			}
			else {
				IconCompat.createWithBitmap(bitmap)
			}
			icon.applyTint(tint)
		}
		is TokiIcon.ContentUri -> {
			val icon = if (adaptive) {
				IconCompat.createWithAdaptiveBitmapContentUri(uri)
			}
			else {
				IconCompat.createWithContentUri(uri)
			}
			icon.applyTint(tint)
		}
		is TokiIcon.Data -> IconCompat.createWithData(data, offset, length).applyTint(tint)
		is AndroidXIcon -> icon
	}
}

@RequiresApi(23)
public fun TokiIcon.toAndroidIcon(context: Context): Icon = toAndroidIconCompat(context).toIcon(context)

public fun TokiIcon.toBundle(context: Context): Bundle = toAndroidIconCompat(context).toBundle()

public fun TokiIcon.loadDrawable(context: Context): Drawable? = toAndroidIconCompat(context).loadDrawable(context)

/** Renders a large notification icon as a bitmap with AndroidX's size policy. */
public fun TokiIcon.toAndroidLargeIconBitmap(context: Context): AndroidBitmap? =
	NotificationCompat.reduceLargeIconSize(context, loadBitmap(context))

internal fun TokiIcon.loadBitmap(context: Context): AndroidBitmap? {
	return loadDrawable(context)?.let { drawable ->
		val width = drawable.intrinsicWidth.coerceAtLeast(1)
		val height = drawable.intrinsicHeight.coerceAtLeast(1)
		val bitmap = AndroidBitmap.createBitmap(width, height, AndroidBitmap.Config.ARGB_8888)
		drawable.setBounds(0, 0, width, height)
		drawable.draw(Canvas(bitmap))
		bitmap
	}
}

internal fun TokiIcon.toAndroidNotificationIconCompat(context: Context): IconCompat {
	val icon = toAndroidIconCompat(context)
	return if (Build.VERSION.SDK_INT >= 28) {
		icon.resolveAdaptiveUri(context)
	}
	else {
		icon
	}
}

internal fun IconCompat.resolveAdaptiveUri(context: Context): IconCompat {
	// AndroidX action, messaging and bubble builders convert their icons without a context.
	if (Build.VERSION.SDK_INT in 23..<30 && type == IconCompat.TYPE_URI_ADAPTIVE_BITMAP) {
		return IconCompat.createFromIcon(context, toIcon(context))
	}
	return this
}

private fun IconCompat.applyTint(tint: TokiIcon.Tint?): IconCompat {
	return apply {
		if (tint != null) {
			setTintList(tint.colors)
			setTintMode(tint.mode)
		}
	}
}
