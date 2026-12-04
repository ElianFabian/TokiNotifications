package com.elianfabian.toki

import android.annotation.SuppressLint
import android.app.Notification
import android.content.Context
import android.os.Build
import android.text.Annotation
import androidx.annotation.RequiresApi
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import kotlin.time.Duration
import kotlin.time.toJavaDuration
import kotlin.time.toKotlinDuration

/** Semantic styling that Android may apply to promoted notification content. */
public typealias TokiSemanticStyle = TokiProgressSemanticStyle

/** Creates a semantic span that can be applied to text on API 37+. */
@RequiresApi(37)
@SuppressLint("WrongConstant") // Values come from Android's semantic-style constants.
public fun TokiSemanticStyle.toAndroidSemanticStyleAnnotation(): Annotation =
	Notification.createSemanticStyleAnnotation(value)

/** Metrics displayed by Android on API 37+. The first metric is critical by default. */
public data class TokiMetricStyle(
	public val metrics: List<TokiMetric> = emptyList(),
	/** Zero-based index of the most important metric. Null leaves every metric unselected. */
	public val criticalMetricIndex: Int? = metrics.indices.firstOrNull(),
) : TokiNotificationLayout {
	public val criticalMetric: TokiMetric? get() = criticalMetricIndex?.let { metrics.getOrNull(it) }

	init {
		validate()
	}

	internal fun validate() {
		require(criticalMetricIndex == null || criticalMetricIndex in metrics.indices) { "Critical metric index is out of range" }
	}
}

public data class TokiMetric(
	public val value: TokiMetricValue,
	public val label: CharSequence,
	public val semanticStyle: TokiSemanticStyle = TokiSemanticStyle.Unspecified,
) {
	init {
		require(label.isNotBlank()) { "Metric label must not be blank" }
	}
}

public sealed interface TokiMetricValue {
	public data class FixedInt(public val value: Int, public val unit: CharSequence? = null) : TokiMetricValue

	public data class FixedFloat(
		public val value: Float,
		public val unit: CharSequence? = null,
		public val minFractionDigits: Int = 0,
		public val maxFractionDigits: Int = 2,
	) : TokiMetricValue {
		init {
			require(minFractionDigits in 0..6 && maxFractionDigits in minFractionDigits..6) {
				"Fraction digit limits must be ordered and between zero and six"
			}
		}
	}

	public data class FixedText(public val value: CharSequence, public val unit: CharSequence? = null) : TokiMetricValue

	@RequiresApi(26)
	public data class FixedDate(
		public val value: LocalDate,
		public val format: TokiMetricDateFormat = TokiMetricDateFormat.Automatic,
	) : TokiMetricValue

	@RequiresApi(26)
	public data class FixedTime(public val value: LocalTime) : TokiMetricValue

	/** A timer counts down. A stopwatch counts up. */
	public data class TimeDifference(
		public val clock: TokiMetricClock,
		public val direction: TokiMetricDirection,
		public val format: TokiMetricTimeFormat = TokiMetricTimeFormat.Adaptive,
	) : TokiMetricValue
}

public sealed interface TokiMetricClock {
	/** The wall-clock instant at which the timer reaches zero or the stopwatch starts. */
	@RequiresApi(26)
	public data class WallClock(public val zeroTime: Instant) : TokiMetricClock

	/** The zero timestamp in the Android SystemClock.elapsedRealtime time base. */
	public data class ElapsedRealtime(public val zeroTimeMillis: Long) : TokiMetricClock {
		init {
			require(zeroTimeMillis >= 0) { "Elapsed realtime must be nonnegative" }
		}
	}

	/** The remaining time on a timer or the elapsed time on a stopwatch. */
	public data class Paused(public val duration: Duration) : TokiMetricClock {
		init {
			require(duration.isFinite()) { "Paused metric duration must be finite" }
		}
	}
}

public enum class TokiMetricDirection { Timer, Stopwatch }

public enum class TokiMetricTimeFormat(internal val value: Int) {
	Adaptive(value = Notification.Metric.TimeDifference.FORMAT_ADAPTIVE),
	Chronometer(value = Notification.Metric.TimeDifference.FORMAT_CHRONOMETER),
}

public enum class TokiMetricDateFormat(internal val value: Int) {
	Automatic(value = Notification.Metric.FixedDate.FORMAT_AUTOMATIC),
	Short(value = Notification.Metric.FixedDate.FORMAT_SHORT_DATE),
	Long(value = Notification.Metric.FixedDate.FORMAT_LONG_DATE),
}

/** Converts to the native metric style on API 37+. */
@RequiresApi(37)
public fun TokiMetricStyle.toAndroidMetricStyle(): Notification.MetricStyle {
	validate()
	return Notification.MetricStyle()
		.setMetrics(metrics.map(TokiMetric::toAndroidMetric))
		.setCriticalMetric(criticalMetricIndex ?: Notification.MetricStyle.METRIC_INDEX_NONE)
}

/** Copies the framework metrics and critical selection on API 37+. */
@RequiresApi(37)
public fun Notification.MetricStyle.toTokiMetricStyle(): TokiMetricStyle {
	val criticalIndex = criticalMetric?.let { critical -> metrics.indexOfFirst { it === critical } }?.takeIf { it >= 0 }
	return TokiMetricStyle(metrics = metrics.map(Notification.Metric::toTokiMetric), criticalMetricIndex = criticalIndex)
}

/** Reads the native metric style. Returns null for other styles and below API 37. */
public fun Notification.getTokiMetricStyle(context: Context): TokiMetricStyle? {
	if (Build.VERSION.SDK_INT < 37) {
		return null
	}
	val style = getAndroidNotificationStyle(context) as? Notification.MetricStyle
	return style?.toTokiMetricStyle()
}

@RequiresApi(37)
@SuppressLint("WrongConstant") // Values come from Android's metric-format and semantic-style constants.
public fun TokiMetric.toAndroidMetric(): Notification.Metric =
	Notification.Metric(value.toAndroidMetricValue(), label, semanticStyle.value)

@RequiresApi(37)
public fun Notification.Metric.toTokiMetric(): TokiMetric {
	return TokiMetric(
		value = value.toTokiMetricValue(),
		label = label,
		semanticStyle = TokiSemanticStyle.entries.firstOrNull { it.value == semanticStyle } ?: TokiSemanticStyle.Unspecified,
	)
}

@RequiresApi(37)
@SuppressLint("WrongConstant") // Values come from Android's metric-format constants.
public fun TokiMetricValue.toAndroidMetricValue(): Notification.Metric.MetricValue {
	return when (this) {
		is TokiMetricValue.FixedInt -> Notification.Metric.FixedInt(value, unit)
		is TokiMetricValue.FixedFloat -> Notification.Metric.FixedFloat(value, unit, minFractionDigits, maxFractionDigits)
		is TokiMetricValue.FixedText -> Notification.Metric.FixedText(value, unit)
		is TokiMetricValue.FixedDate -> Notification.Metric.FixedDate(value, format.value)
		is TokiMetricValue.FixedTime -> Notification.Metric.FixedTime(value)
		is TokiMetricValue.TimeDifference -> toAndroidTimeDifference()
	}
}

@RequiresApi(37)
public fun Notification.Metric.MetricValue.toTokiMetricValue(): TokiMetricValue {
	return when (this) {
		is Notification.Metric.FixedInt -> TokiMetricValue.FixedInt(value = value, unit = unit)
		is Notification.Metric.FixedFloat -> TokiMetricValue.FixedFloat(
			value = value, unit = unit, minFractionDigits = minFractionDigits, maxFractionDigits = maxFractionDigits,
		)
		is Notification.Metric.FixedText -> TokiMetricValue.FixedText(value = value, unit = unit)
		is Notification.Metric.FixedDate -> TokiMetricValue.FixedDate(
			value = value,
			format = TokiMetricDateFormat.entries.firstOrNull { it.value == format } ?: TokiMetricDateFormat.Automatic,
		)
		is Notification.Metric.FixedTime -> TokiMetricValue.FixedTime(value = value)
		is Notification.Metric.TimeDifference -> toTokiTimeDifference()
		else -> error("Unsupported framework metric value: ${javaClass.name}")
	}
}

@RequiresApi(37)
@SuppressLint("WrongConstant") // Values come from Android's time-difference format constants.
private fun TokiMetricValue.TimeDifference.toAndroidTimeDifference(): Notification.Metric.TimeDifference {
	val timer = direction == TokiMetricDirection.Timer
	return when (val source = clock) {
		is TokiMetricClock.WallClock -> if (timer) {
			Notification.Metric.TimeDifference.forTimer(source.zeroTime, format.value)
		}
		else {
			Notification.Metric.TimeDifference.forStopwatch(source.zeroTime, format.value)
		}
		is TokiMetricClock.ElapsedRealtime -> if (timer) {
			Notification.Metric.TimeDifference.forTimer(source.zeroTimeMillis, format.value)
		}
		else {
			Notification.Metric.TimeDifference.forStopwatch(source.zeroTimeMillis, format.value)
		}
		is TokiMetricClock.Paused -> if (timer) {
			Notification.Metric.TimeDifference.forPausedTimer(source.duration.toJavaDuration(), format.value)
		}
		else {
			Notification.Metric.TimeDifference.forPausedStopwatch(source.duration.toJavaDuration(), format.value)
		}
	}
}

@RequiresApi(37)
private fun Notification.Metric.TimeDifference.toTokiTimeDifference(): TokiMetricValue.TimeDifference {
	val clock = zeroTime?.let { TokiMetricClock.WallClock(zeroTime = it) }
		?: zeroElapsedRealtime?.let { TokiMetricClock.ElapsedRealtime(zeroTimeMillis = it) }
		?: TokiMetricClock.Paused(duration = checkNotNull(pausedDuration).toKotlinDuration())
	return TokiMetricValue.TimeDifference(
		clock = clock,
		direction = if (isTimer) {
			TokiMetricDirection.Timer
		}
		else {
			TokiMetricDirection.Stopwatch
		},
		format = TokiMetricTimeFormat.entries.firstOrNull { it.value == format } ?: TokiMetricTimeFormat.Adaptive,
	)
}
