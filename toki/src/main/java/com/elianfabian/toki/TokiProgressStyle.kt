package com.elianfabian.toki

import android.annotation.SuppressLint
import android.app.Notification
import android.content.Context
import android.os.Build
import androidx.annotation.ColorInt
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

/** Semantic color hints Android can apply to promoted progress on API 37+. */
public enum class TokiProgressSemanticStyle(internal val value: Int) {
	Unspecified(value = Notification.SEMANTIC_STYLE_UNSPECIFIED),
	Info(value = Notification.SEMANTIC_STYLE_INFO),
	Safe(value = Notification.SEMANTIC_STYLE_SAFE),
	Caution(value = Notification.SEMANTIC_STYLE_CAUTION),
	Danger(value = Notification.SEMANTIC_STYLE_DANGER),
}

/** Segmented progress on API 36+. A null [value] represents indeterminate progress. */
public data class TokiProgressStyle(
	public val value: Int? = 0,
	public val segments: List<Segment> = emptyList(),
	public val points: List<Point> = emptyList(),
	public val startIcon: TokiIcon? = null,
	public val endIcon: TokiIcon? = null,
	public val trackerIcon: TokiIcon? = null,
	public val styledByProgress: Boolean = true,
) {
	/** The total segment length, or 100 when no segments are specified. */
	public val max: Int
		get() {
			val total = segments.sumOf { it.length.toLong() }
			require(total <= Int.MAX_VALUE) { "Progress segment lengths exceed the Android limit" }
			return if (segments.isEmpty()) {
				100
			}
			else {
				total.toInt()
			}
		}

	init {
		validate()
	}

	internal fun validate() {
		val maximum = max
		require(value == null || value in 0..maximum) { "Progress must be between zero and the total length" }
		require(points.all { it.position <= maximum }) { "Progress points must be within the progress bar" }
	}

	internal val hasSemanticStyles: Boolean
		get() = segments.any { it.semanticStyle != TokiProgressSemanticStyle.Unspecified } ||
			points.any { it.semanticStyle != TokiProgressSemanticStyle.Unspecified }

	public data class Segment(
		public val length: Int,
		@ColorInt public val color: Int = NotificationCompat.COLOR_DEFAULT,
		public val id: Int = 0,
		/** An explicit [color] takes precedence. */
		public val semanticStyle: TokiProgressSemanticStyle = TokiProgressSemanticStyle.Unspecified,
	) {
		init {
			require(length > 0) { "Progress segment length must be positive" }
		}
	}

	public data class Point(
		public val position: Int,
		@ColorInt public val color: Int = NotificationCompat.COLOR_DEFAULT,
		public val id: Int = 0,
		/** An explicit [color] takes precedence. */
		public val semanticStyle: TokiProgressSemanticStyle = TokiProgressSemanticStyle.Unspecified,
	) {
		init {
			require(position > 0) { "Progress point position must be positive" }
		}
	}
}

/** Converts to AndroidX Core 1.17 progress style, which has no semantic styles. */
public fun TokiProgressStyle.toAndroidProgressStyleCompat(context: Context): NotificationCompat.ProgressStyle {
	validate()
	return NotificationCompat.ProgressStyle()
		.setProgress(value ?: 0)
		.setProgressIndeterminate(value == null)
		.setStyledByProgress(styledByProgress)
		.setProgressSegments(segments.map { NotificationCompat.ProgressStyle.Segment(it.length).setColor(it.color).setId(it.id) })
		.setProgressPoints(points.map { NotificationCompat.ProgressStyle.Point(it.position).setColor(it.color).setId(it.id) })
		.setProgressStartIcon(startIcon?.toAndroidNotificationIconCompat(context))
		.setProgressEndIcon(endIcon?.toAndroidNotificationIconCompat(context))
		.setProgressTrackerIcon(trackerIcon?.toAndroidNotificationIconCompat(context))
}

/** Converts to a framework progress style. Semantic styles apply on API 37+. */
@RequiresApi(36)
@SuppressLint("WrongConstant") // Semantic values are defined by Notification's semantic-style constants.
public fun TokiProgressStyle.toAndroidProgressStyle(context: Context): Notification.ProgressStyle {
	validate()
	return Notification.ProgressStyle()
		.setProgress(value ?: 0)
		.setProgressIndeterminate(value == null)
		.setStyledByProgress(styledByProgress)
		.setProgressSegments(segments.map { spec ->
			Notification.ProgressStyle.Segment(spec.length).setColor(spec.color).setId(spec.id).apply {
				if (Build.VERSION.SDK_INT >= 37) {
					setSemanticStyle(spec.semanticStyle.value)
				}
			}
		})
		.setProgressPoints(points.map { spec ->
			Notification.ProgressStyle.Point(spec.position).setColor(spec.color).setId(spec.id).apply {
				if (Build.VERSION.SDK_INT >= 37) {
					setSemanticStyle(spec.semanticStyle.value)
				}
			}
		})
		.setProgressStartIcon(startIcon?.toAndroidIcon(context))
		.setProgressEndIcon(endIcon?.toAndroidIcon(context))
		.setProgressTrackerIcon(trackerIcon?.toAndroidIcon(context))
}

/** Reads AndroidX progress style values into a Toki model. */
public fun NotificationCompat.ProgressStyle.toTokiProgressStyle(): TokiProgressStyle {
	return TokiProgressStyle(
		value = progress.takeUnless { isProgressIndeterminate },
		segments = progressSegments.map { TokiProgressStyle.Segment(length = it.length, color = it.color, id = it.id) },
		points = progressPoints.map { TokiProgressStyle.Point(position = it.position, color = it.color, id = it.id) },
		startIcon = progressStartIcon?.let { TokiIcon.fromAndroidXIcon(icon = it) },
		endIcon = progressEndIcon?.let { TokiIcon.fromAndroidXIcon(icon = it) },
		trackerIcon = progressTrackerIcon?.let { TokiIcon.fromAndroidXIcon(icon = it) },
		styledByProgress = isStyledByProgress,
	)
}

/** Reads a native progress style on API 36+. Other notifications return null. */
public fun Notification.getTokiProgressStyle(context: Context): TokiProgressStyle? {
	if (Build.VERSION.SDK_INT < 36) {
		return null
	}
	return readProgressStyle(context, this)
}

@RequiresApi(36)
private fun readProgressStyle(context: Context, notification: Notification): TokiProgressStyle? {
	val style = notification.getAndroidNotificationStyle(context) as? Notification.ProgressStyle ?: return null
	return TokiProgressStyle(
		value = style.progress.takeUnless { style.isProgressIndeterminate },
		segments = style.progressSegments.map {
			TokiProgressStyle.Segment(
				length = it.length,
				color = it.color,
				id = it.id,
				semanticStyle = when {
					Build.VERSION.SDK_INT >= 37 -> readSemanticStyle(it.semanticStyle)
					else -> TokiProgressSemanticStyle.Unspecified
				},
			)
		},
		points = style.progressPoints.map {
			TokiProgressStyle.Point(
				position = it.position,
				color = it.color,
				id = it.id,
				semanticStyle = when {
					Build.VERSION.SDK_INT >= 37 -> readSemanticStyle(it.semanticStyle)
					else -> TokiProgressSemanticStyle.Unspecified
				},
			)
		},
		startIcon = style.progressStartIcon?.let { TokiIcon.fromAndroidIcon(icon = it, context = context) },
		endIcon = style.progressEndIcon?.let { TokiIcon.fromAndroidIcon(icon = it, context = context) },
		trackerIcon = style.progressTrackerIcon?.let { TokiIcon.fromAndroidIcon(icon = it, context = context) },
		styledByProgress = style.isStyledByProgress,
	)
}

private fun readSemanticStyle(value: Int): TokiProgressSemanticStyle =
	TokiProgressSemanticStyle.entries.firstOrNull { it.value == value } ?: TokiProgressSemanticStyle.Unspecified
