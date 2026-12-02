package com.elianfabian.toki.sample

import android.Manifest
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiImportance
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.TokiProgress
import com.elianfabian.toki.toAndroidNotification
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.nanoseconds

/** Opt-in measurements of when Android's active list reflects calls made through Toki. */
@RunWith(AndroidJUnit4::class)
public class ActiveNotificationLatencyTest {

	@Test
	public fun measureActiveNotificationLatency() {
		val arguments = InstrumentationRegistry.getArguments()
		assumeTrue(arguments.getString("tokiLatency") == "true")
		if (Build.VERSION.SDK_INT < 23) {
			assumeTrue(arguments.getString("tokiLegacyListener") == "true")
			val deadline = SystemClock.elapsedRealtime() + 30_000
			while (LatencyNotificationListener.readActiveNotifications() == null) {
				check(SystemClock.elapsedRealtime() < deadline) { "Android did not connect the latency notification listener" }
				SystemClock.sleep(100)
			}
		}
		val device = InstrumentationRegistry.getInstrumentation()
		val app = device.targetContext
		val toki = Toki.getInstance()
		val iterations = arguments.getString("tokiIterations")?.toInt() ?: 10
		val intervalMs = arguments.getString("tokiPollMs")?.toLong() ?: 25L
		val setupMs = arguments.getString("tokiSetupMs")?.toLong() ?: 250L
		val spacingMs = arguments.getString("tokiSpacingMs")?.toLong() ?: 0L
		val scenarios = arguments.getString("tokiScenarios")?.split(',')?.map { Scenario.valueOf(it) }
			?: Scenario.entries.filter { !it.compareQueue }
		val trialCooldownMs = arguments.getString("tokiTrialCooldownMs")?.toLong() ?: 250L
		val queueFinalProgress = arguments.getString("tokiQueueFinalProgress")?.toInt() ?: 80
		val diagnoseTimeouts = arguments.getString("tokiDiagnoseTimeouts") == "true"
		val mainThreadDelayMs = arguments.getString("tokiMainThreadDelayMs")?.toLong() ?: 0L
		require(iterations in 1..500 && intervalMs in 10..500 && setupMs in 0..5_000)
		require(spacingMs in 0..5_000)
		require(trialCooldownMs in 0..5_000)
		require(queueFinalProgress in 4..100 && queueFinalProgress % 4 == 0)
		require(mainThreadDelayMs in 0..10_000)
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
			output.appendLine(
				"scenario,size,iteration,poll_ms,command_us,observed_us,queries,query_us,outcome,query_errors,setup_ms,spacing_ms," +
					"max_query_us,max_read_gap_us,late_observed_us,snapshot_at_timeout,snapshot_at_end",
			)
			for (iteration in 0..iterations) {
				val orderedScenarios = if (scenarios.any { it.compareQueue } && iteration % 2 == 0) {
					scenarios.asReversed()
				}
				else {
					scenarios
				}
				for (scenario in orderedScenarios) {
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
									output.appendLine(
										"${scenario.name},${keys.size},$iteration,$intervalMs,,,${observed.queries},${observed.queryMicros}," +
											"setup_timeout,${observed.queryErrors},$setupMs,$spacingMs," +
											"${observed.maxQueryMicros},${observed.maxReadGapMicros},,${observed.snapshot},",
									)
									output.flush()
								}
								continue
							}
							SystemClock.sleep(setupMs)
						}
						val native = if (scenario == Scenario.NativePost) base.toAndroidNotification() else null
						val enqueue = scenario == Scenario.EnqueueProgressBurst || scenario == Scenario.EnqueueProgressBatch4
						if (enqueue && mainThreadDelayMs > 0) {
							val blockStarted = CountDownLatch(1)
							val posted = Handler(Looper.getMainLooper()).post {
								blockStarted.countDown()
								SystemClock.sleep(mainThreadDelayMs)
							}
							check(posted && blockStarted.await(5, TimeUnit.SECONDS)) { "Android did not start the main-thread delay" }
						}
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
							Scenario.PostProgressBurst, Scenario.EnqueueProgressBurst, Scenario.PostProgressBatch4, Scenario.EnqueueProgressBatch4 -> {
								for (value in queueFinalProgress / 4..queueFinalProgress step queueFinalProgress / 4) {
									val progress = base.copy(title = "progress-$value", progress = TokiProgress.Determinate(value = value))
									for (tag in keys) {
										if (enqueue) {
											toki.enqueue(key = tag, notification = progress)
										}
										else {
											check(toki.post(key = tag, notification = progress) == Toki.PostResult.Submitted)
										}
									}
								}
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
						val expectedTitle = if (scenario.compareQueue) "progress-$queueFinalProgress" else scenario.title
						val confirmMs = if (expectedTitle == null) 500L else 0L
						val observed = observe(
							toki = toki, keys = keys, title = expectedTitle,
							intervalMs = intervalMs, started = returned, confirmMs = confirmMs,
						)
						if (iteration > 0) {
							val command = (returned - started).nanoseconds.inWholeMicroseconds
							val withinDeadline = observed.elapsedMicros?.takeIf { it <= 5_000_000 }
							val outcome = if (withinDeadline != null) "observed" else "timeout"
							val followUp = if (diagnoseTimeouts && withinDeadline == null && observed.elapsedMicros == null) {
								Log.w("TokiLatency", "Deadline reached for ${keys.first()}. Active titles: ${observed.snapshot}")
								observe(
									toki = toki, keys = keys, title = expectedTitle, intervalMs = intervalMs,
									started = returned, confirmMs = confirmMs, timeoutMs = 15_000,
								)
							}
							else {
								null
							}
							val late = if (withinDeadline == null) observed.elapsedMicros ?: followUp?.elapsedMicros else null
							output.appendLine(
								"${scenario.name},${keys.size},$iteration,$intervalMs,$command,${withinDeadline ?: ""}," +
									"${observed.queries},${observed.queryMicros},$outcome,${observed.queryErrors},$setupMs,$spacingMs," +
									"${observed.maxQueryMicros},${observed.maxReadGapMicros},${late ?: ""},${observed.snapshot},${followUp?.snapshot.orEmpty()}",
							)
							output.flush()
						}
					}
					finally {
						keys.forEach { toki.cancel(key = it) }
						SystemClock.sleep(trialCooldownMs)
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
		timeoutMs: Long = 5_000,
	): Observation {
		var firstMatch: Long? = null
		var queryMicros = 0L
		var queries = 0
		var queryErrors = 0
		var maxQueryMicros = 0L
		var maxReadGapMicros = 0L
		var previousReadEnd = SystemClock.elapsedRealtimeNanos()
		val tags = keys.toSet()
		while (true) {
			val beforeRead = SystemClock.elapsedRealtimeNanos()
			val active = when (val result = toki.getActiveNotifications()) {
				is Toki.ActiveNotifications.Available -> result.entries
				Toki.ActiveNotifications.TemporarilyUnavailable -> {
					queryErrors++
					null
				}
				Toki.ActiveNotifications.Unsupported -> {
					val entries = LatencyNotificationListener.readActiveNotifications()
					if (entries == null) {
						queryErrors++
					}
					entries
				}
			}
			val afterRead = SystemClock.elapsedRealtimeNanos()
			val readMicros = (afterRead - beforeRead).nanoseconds.inWholeMicroseconds
			queries++
			queryMicros += readMicros
			maxQueryMicros = maxOf(maxQueryMicros, readMicros)
			maxReadGapMicros = maxOf(maxReadGapMicros, (beforeRead - previousReadEnd).nanoseconds.inWholeMicroseconds)
			previousReadEnd = afterRead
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
					return Observation(
						elapsedMicros = (first - started).nanoseconds.inWholeMicroseconds,
						queries = queries, queryMicros = queryMicros, queryErrors = queryErrors,
						maxQueryMicros = maxQueryMicros, maxReadGapMicros = maxReadGapMicros,
					)
				}
			}
			else {
				firstMatch = null
			}
			if ((afterRead - started).nanoseconds.inWholeMilliseconds >= timeoutMs) {
				val snapshot = if (matching == null) {
					"unavailable"
				}
				else {
					val titles = matching.associate { it.tag to it.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE) }
					keys.joinToString("|") { titles[it]?.toString() ?: "missing" }
				}
				return Observation(
					elapsedMicros = null, queries = queries, queryMicros = queryMicros, queryErrors = queryErrors,
					maxQueryMicros = maxQueryMicros, maxReadGapMicros = maxReadGapMicros, snapshot = snapshot,
				)
			}
			SystemClock.sleep(intervalMs)
		}
	}

	private data class Observation(
		val elapsedMicros: Long?,
		val queries: Int,
		val queryMicros: Long,
		val queryErrors: Int,
		val maxQueryMicros: Long,
		val maxReadGapMicros: Long,
		val snapshot: String = "",
	)

	private enum class Scenario(val size: Int, val title: String?, val prepare: Boolean = false, val compareQueue: Boolean = false) {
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
		PostProgressBurst(size = 1, title = null, prepare = true, compareQueue = true),
		EnqueueProgressBurst(size = 1, title = null, prepare = true, compareQueue = true),
		PostProgressBatch4(size = 4, title = null, prepare = true, compareQueue = true),
		EnqueueProgressBatch4(size = 4, title = null, prepare = true, compareQueue = true),
	}
}
