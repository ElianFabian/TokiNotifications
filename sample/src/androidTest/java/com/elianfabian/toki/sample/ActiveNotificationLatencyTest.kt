package com.elianfabian.toki.sample

import android.Manifest
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiImportance
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.toAndroidNotification
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import kotlin.time.Duration.Companion.nanoseconds

/** Opt-in measurements of when Android's active list reflects calls made through Toki. */
@RunWith(AndroidJUnit4::class)
public class ActiveNotificationLatencyTest {

	@Test
	public fun measureActiveNotificationLatency() {
		val arguments = InstrumentationRegistry.getArguments()
		assumeTrue(arguments.getString("tokiLatency") == "true" && Build.VERSION.SDK_INT >= 23)
		val device = InstrumentationRegistry.getInstrumentation()
		val app = device.targetContext
		val toki = Toki.getInstance()
		val iterations = arguments.getString("tokiIterations")?.toInt() ?: 10
		val intervalMs = arguments.getString("tokiPollMs")?.toLong() ?: 25L
		val setupMs = arguments.getString("tokiSetupMs")?.toLong() ?: 250L
		val spacingMs = arguments.getString("tokiSpacingMs")?.toLong() ?: 0L
		val scenarios = arguments.getString("tokiScenarios")?.split(',')?.map { Scenario.valueOf(it) } ?: Scenario.entries
		require(iterations in 1..100 && intervalMs in 10..500 && setupMs in 0..5_000)
		require(spacingMs in 0..5_000)
		if (Build.VERSION.SDK_INT >= 33) {
			device.uiAutomation.grantRuntimePermission(app.packageName, Manifest.permission.POST_NOTIFICATIONS)
		}
		val prefix = "toki-latency-${UUID.randomUUID()}"
		val channelId = "toki-latency"
		toki.registerChannel(TokiChannel(id = channelId, name = "Toki latency benchmark", importance = TokiImportance.Low))
		val base = TokiNotification(
			channelId = channelId,
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "first",
			silent = true,
		)
		val updated = base.copy(title = "second")
		app.openFileOutput("toki-active-latency.csv", android.content.Context.MODE_PRIVATE).bufferedWriter().use { output ->
			output.appendLine("scenario,size,iteration,poll_ms,command_us,observed_us,queries,query_us,outcome,query_errors,setup_ms,spacing_ms")
			for (iteration in 0..iterations) {
				for (scenario in scenarios) {
					val keys = List(scenario.size) { "$prefix/${scenario.name}/$iteration/$it" }
					val key = keys.first()
					fun postAll(notification: TokiNotification) {
						toki.postAll(keys.map { Toki.Post(key = it, notification = notification) })
							.forEach { check(it == Toki.PostResult.Submitted) }
					}
					try {
						if (scenario.prepare) {
							postAll(base)
							val observed = observe(toki = toki, keys = keys, title = "first", intervalMs = intervalMs)
							if (observed.elapsedMicros == null) {
								if (iteration > 0) {
									output.appendLine("${scenario.name},${keys.size},$iteration,$intervalMs,,,${observed.queries},${observed.queryMicros},setup_timeout,${observed.queryErrors},$setupMs,$spacingMs")
									output.flush()
								}
								continue
							}
							SystemClock.sleep(setupMs)
						}
						val native = if (scenario == Scenario.NativePost) base.toAndroidNotification() else null
						val started = SystemClock.elapsedRealtimeNanos()
						when (scenario) {
							Scenario.Post -> check(toki.post(key = key, notification = base) == Toki.PostResult.Submitted)
							Scenario.NativePost -> check(toki.postNative(tag = key, id = 1, notification = checkNotNull(native)) == Toki.PostResult.Submitted)
							Scenario.Update -> check(toki.post(key = key, notification = updated) == Toki.PostResult.Submitted)
							Scenario.Cancel -> toki.cancel(key = key)
							Scenario.PostBatch4, Scenario.PostBatch12 -> postAll(base)
							Scenario.UpdateBatch4 -> {
								if (spacingMs == 0L) {
									postAll(updated)
								}
								else {
									keys.forEachIndexed { index, tag ->
										if (index > 0) {
											SystemClock.sleep(spacingMs)
										}
										check(toki.post(key = tag, notification = updated) == Toki.PostResult.Submitted)
									}
								}
							}
							Scenario.CancelBatch12 -> keys.forEach { toki.cancel(key = it) }
							Scenario.UpdateBurst -> repeat(4) { revision ->
								if (revision > 0 && spacingMs > 0) {
									SystemClock.sleep(spacingMs)
								}
								check(toki.post(key = key, notification = base.copy(title = "revision-$revision")) == Toki.PostResult.Submitted)
							}
							Scenario.UpdateThenCancel -> {
								check(toki.post(key = key, notification = updated) == Toki.PostResult.Submitted)
								toki.cancel(key = key)
							}
							Scenario.PostThenCancel -> {
								check(toki.post(key = key, notification = base) == Toki.PostResult.Submitted)
								toki.cancel(key = key)
							}
						}
						val returned = SystemClock.elapsedRealtimeNanos()
						val observed = observe(
							toki = toki, keys = keys, title = scenario.title, intervalMs = intervalMs, started = returned,
							confirmMs = if (scenario.title == null) 500 else 0,
						)
						if (iteration > 0) {
							val command = (returned - started).nanoseconds.inWholeMicroseconds
							val outcome = if (observed.elapsedMicros != null) "observed" else "timeout"
							output.appendLine("${scenario.name},${keys.size},$iteration,$intervalMs,$command,${observed.elapsedMicros ?: ""},${observed.queries},${observed.queryMicros},$outcome,${observed.queryErrors},$setupMs,$spacingMs")
							output.flush()
						}
					}
					finally {
						keys.forEach { toki.cancel(key = it) }
						SystemClock.sleep(250)
					}
				}
			}
		}
	}

	private fun observe(
		toki: Toki,
		keys: List<String>,
		title: String?,
		intervalMs: Long,
		started: Long = SystemClock.elapsedRealtimeNanos(),
		confirmMs: Long = 0,
	): Observation {
		var firstMatch: Long? = null
		var queryMicros = 0L
		var queries = 0
		var queryErrors = 0
		val tags = keys.toSet()
		while (true) {
			val beforeRead = SystemClock.elapsedRealtimeNanos()
			val active = when (val result = toki.getActiveNotifications()) {
				is Toki.ActiveNotifications.Available -> result.entries
				Toki.ActiveNotifications.TemporarilyUnavailable -> {
					queryErrors++
					null
				}
				Toki.ActiveNotifications.Unsupported -> error("The latency benchmark requires API 23 or later")
			}
			val afterRead = SystemClock.elapsedRealtimeNanos()
			queries++
			queryMicros += (afterRead - beforeRead).nanoseconds.inWholeMicroseconds
			val matching = active?.filter { it.tag in tags && it.id == 1 }
			val reached = if (matching == null) {
				false
			}
			else if (title == null) {
				matching.isEmpty()
			}
			else {
				matching.size == keys.size && matching.all {
					it.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE)?.toString() == title
				}
			}
			if (reached) {
				val first = firstMatch ?: afterRead
				firstMatch = first
				if ((afterRead - first).nanoseconds.inWholeMilliseconds >= confirmMs) {
					return Observation(elapsedMicros = (first - started).nanoseconds.inWholeMicroseconds, queries = queries, queryMicros = queryMicros, queryErrors = queryErrors)
				}
			}
			else {
				firstMatch = null
			}
			if ((afterRead - started).nanoseconds.inWholeMilliseconds >= 5_000) {
				return Observation(elapsedMicros = null, queries = queries, queryMicros = queryMicros, queryErrors = queryErrors)
			}
			SystemClock.sleep(intervalMs)
		}
	}

	private data class Observation(val elapsedMicros: Long?, val queries: Int, val queryMicros: Long, val queryErrors: Int)

	private enum class Scenario(val size: Int, val title: String?, val prepare: Boolean = false) {
		Post(size = 1, title = "first"),
		NativePost(size = 1, title = "first"),
		Update(size = 1, title = "second", prepare = true),
		Cancel(size = 1, title = null, prepare = true),
		PostBatch4(size = 4, title = "first"),
		PostBatch12(size = 12, title = "first"),
		UpdateBatch4(size = 4, title = "second", prepare = true),
		CancelBatch12(size = 12, title = null, prepare = true),
		UpdateBurst(size = 1, title = "revision-3", prepare = true),
		UpdateThenCancel(size = 1, title = null, prepare = true),
		PostThenCancel(size = 1, title = null),
	}
}
