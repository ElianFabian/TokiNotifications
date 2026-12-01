package com.elianfabian.toki.sample

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationManager
import android.os.Build
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.toAndroidNotification
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

/** Opt-in measurement of framework read errors during notification cancellation. */
@RunWith(AndroidJUnit4::class)
public class ActiveNotificationRecoveryTest {
	@SuppressLint("MissingPermission")
	@Test
	public fun measureFrameworkReadRecovery() {
		val arguments = InstrumentationRegistry.getArguments()
		assumeTrue(arguments.getString("tokiRecovery") == "true" && Build.VERSION.SDK_INT in 23..24)
		val trials = arguments.getString("tokiRecoveryTrials")?.toInt() ?: 120
		val firstReadDelays = arguments.getString("tokiRecoveryFirstReadMs")?.split(',')?.map { it.toLong() } ?: listOf(0L)
		val batchSize = arguments.getString("tokiRecoveryBatchSize")?.toInt() ?: 12
		val backgroundInterval = arguments.getString("tokiRecoveryBackgroundMs")?.toLong() ?: 0L
		val scenarios = arguments.getString("tokiRecoveryScenarios")?.split(',')?.map { Scenario.valueOf(it) }?.distinct() ?: Scenario.entries
		val thirdReadDelays = arguments.getString("tokiRecoveryThirdReadMs")?.split(',')?.map { it.toLong() }
		val comparePolicies = arguments.getString("tokiRecoveryComparePolicies") == "true"
		require(batchSize in 2..40)
		require(backgroundInterval == 0L || (Build.VERSION.SDK_INT == 23 && backgroundInterval in 5L..250L))
		require(firstReadDelays.all { it >= 0 } && firstReadDelays.distinct().size == firstReadDelays.size)
		require(thirdReadDelays == null || thirdReadDelays.all { it in 0..1_000 } && thirdReadDelays.distinct().size == thirdReadDelays.size)
		require(!comparePolicies || thirdReadDelays?.all { it in 0..250 } == true)
		val timings = firstReadDelays.flatMap { first ->
			if (thirdReadDelays == null) {
				listOf(0L, 5L, 10L, 25L).map { retry -> Timing(firstReadMs = first, retryMs = retry) }
			}
			else {
				thirdReadDelays.map { third -> Timing(firstReadMs = first, retryMs = 0, thirdReadMs = third) }
			}
		}
		require(trials in timings.size..2_000 && trials % timings.size == 0)
		val app = InstrumentationRegistry.getInstrumentation().targetContext
		val manager = app.getSystemService(NotificationManager::class.java)
		val prefix = "toki-recovery-${UUID.randomUUID()}"
		val base = TokiNotification(
			channelId = "toki-recovery",
			smallIcon = android.R.drawable.ic_dialog_info,
			title = "First",
			silent = true,
		)
		val original = base.toAndroidNotification()
		val update = base.copy(title = "Updated").toAndroidNotification()
		val random = Random(arguments.getString("tokiRecoverySeed")?.toInt() ?: 23)

		Log.i("TokiRecovery", "Starting $prefix at elapsed_ns=${SystemClock.elapsedRealtimeNanos()}")
		withBackgroundNotifications(manager, original, "$prefix/background", backgroundInterval) { backgroundCycles ->
			app.openFileOutput("toki-active-recovery.csv", android.content.Context.MODE_PRIVATE).bufferedWriter().use { output ->
				output.appendLine("scenario,trial,size,first_read_ms,retry_ms,operation_start_ns,operation_end_ns,attempt,read_start_ns,read_end_ns,status,remaining,scenario_notify_calls,background_cycles_at_read,third_read_ms")
				val schedule = List(trials / timings.size) { timings.shuffled(random) }.flatten()
				var scenarioNotifyCalls = 0
				for ((trial, timing) in schedule.withIndex()) {
					for (scenario in scenarios.shuffled(random)) {
						val size = when (scenario) {
							Scenario.Idle -> 0
							Scenario.CancelBatch -> batchSize
							Scenario.UpdateThenCancel, Scenario.PostThenCancel -> 1
						}
						val tags = (0 until size).map { "$prefix/${scenario.name}/$trial/$it" }.toSet()
						var cleanUp = true
						try {
							if (scenario == Scenario.CancelBatch || scenario == Scenario.UpdateThenCancel) {
								tags.forEach {
									manager.notify(it, 1, original)
									scenarioNotifyCalls++
								}
								val setupDeadline = SystemClock.elapsedRealtimeNanos() + 500_000_000L
								var seeded = false
								while (SystemClock.elapsedRealtimeNanos() < setupDeadline) {
									if (readFrameworkActiveNotifications(manager)?.count { it.id == 1 && it.tag in tags } == tags.size) {
										seeded = true
										break
									}
									SystemClock.sleep(5)
								}
								if (!seeded) {
									output.appendLine("${scenario.name},$trial,${tags.size},${timing.firstReadMs},${timing.retryMs},,,,,,setup_timeout,,$scenarioNotifyCalls,${backgroundCycles.get()},${timing.thirdReadMs ?: ""}")
									continue
								}
							}
							if (scenario == Scenario.UpdateThenCancel) {
								manager.notify(tags.first(), 1, update)
								scenarioNotifyCalls++
							}
							if (scenario == Scenario.PostThenCancel) {
								manager.notify(tags.first(), 1, original)
								scenarioNotifyCalls++
							}
							val started = SystemClock.elapsedRealtimeNanos()
							tags.forEach { manager.cancel(it, 1) }
							val returned = SystemClock.elapsedRealtimeNanos()
							if (timing.firstReadMs > 0) {
								SystemClock.sleep(timing.firstReadMs)
							}
							val reads = if (comparePolicies) {
								measurePolicy(manager, tags, checkNotNull(timing.thirdReadMs), backgroundCycles)
							}
							else {
								observe(manager, tags, timing, backgroundCycles)
							}
							cleanUp = !comparePolicies || scenario == Scenario.PostThenCancel || reads.last().remaining != 0
							for ((attempt, read) in reads.withIndex()) {
								val status = if (read.remaining == null) "null_slice" else "snapshot"
								output.appendLine("${scenario.name},$trial,${tags.size},${timing.firstReadMs},${timing.retryMs},$started,$returned,$attempt,${read.started},${read.finished},$status,${read.remaining ?: ""},$scenarioNotifyCalls,${read.backgroundCycles},${timing.thirdReadMs ?: ""}")
								if (read.remaining == null) {
									Log.w("TokiRecovery", "${scenario.name} trial=$trial attempt=$attempt read_start_ns=${read.started} read_end_ns=${read.finished}")
								}
							}
						}
						finally {
							if (cleanUp) {
								tags.forEach { manager.cancel(it, 1) }
							}
							SystemClock.sleep(30)
						}
					}
					output.flush()
				}
			}
		}
	}

	@SuppressLint("MissingPermission")
	private fun withBackgroundNotifications(
		manager: NotificationManager,
		notification: Notification,
		tag: String,
		interval: Long,
		measure: (AtomicInteger) -> Unit,
	) {
		val cycles = AtomicInteger()
		if (interval == 0L) {
			measure(cycles)
			return
		}
		val executor = Executors.newSingleThreadScheduledExecutor()
		val background = executor.scheduleWithFixedDelay({
			val next = cycles.get() % 2
			manager.notify("$tag/$next", 2, notification)
			manager.cancel("$tag/${1 - next}", 2)
			cycles.incrementAndGet()
		}, 0, interval, TimeUnit.MILLISECONDS)
		try {
			measure(cycles)
			if (background.isDone) {
				background.get()
			}
			check(cycles.get() > 0) { "Background notifications did not run" }
		}
		finally {
			background.cancel(false)
			executor.shutdown()
			check(executor.awaitTermination(5, TimeUnit.SECONDS)) { "Background notifications did not stop" }
			manager.cancel("$tag/0", 2)
			manager.cancel("$tag/1", 2)
			Log.i("TokiRecovery", "Completed ${cycles.get()} background notification cycles")
		}
	}

	private fun observe(manager: NotificationManager, tags: Set<String>, timing: Timing, backgroundCycles: AtomicInteger): List<Read> {
		val reads = mutableListOf<Read>()
		var deadline = SystemClock.elapsedRealtimeNanos() + 100_000_000L
		do {
			val read = readActiveTargets(manager, tags, backgroundCycles)
			val remaining = read.remaining
			val finished = read.finished
			reads.add(read)
			if (remaining == 0) {
				return reads
			}
			val delay = when {
				reads.size == 1 && remaining == null -> timing.retryMs
				reads.size == 2 && remaining == null && reads.first().remaining == null && timing.thirdReadMs != null -> {
					deadline = finished + (timing.thirdReadMs + 100) * 1_000_000L
					timing.thirdReadMs
				}
				else -> 5L
			}
			if (finished >= deadline) {
				return reads
			}
			if (delay > 0) {
				SystemClock.sleep(delay)
			}
		}
		while (true)
	}

	private fun measurePolicy(manager: NotificationManager, tags: Set<String>, earlyReadMs: Long, backgroundCycles: AtomicInteger): List<Read> {
		val initial = readActiveTargets(manager, tags, backgroundCycles)
		if (initial.remaining != null) {
			return listOf(initial)
		}
		val retry = readActiveTargets(manager, tags, backgroundCycles)
		if (retry.remaining != null) {
			return listOf(initial, retry)
		}
		val reads = mutableListOf(initial, retry)
		if (earlyReadMs < 250) {
			sleepUntil(retry.finished + earlyReadMs * 1_000_000L)
			reads.add(readActiveTargets(manager, tags, backgroundCycles))
		}
		sleepUntil(retry.finished + 250_000_000L)
		reads.add(readActiveTargets(manager, tags, backgroundCycles))
		return reads
	}

	private fun sleepUntil(targetNanos: Long) {
		val remainingNanos = targetNanos - SystemClock.elapsedRealtimeNanos()
		if (remainingNanos > 0) {
			SystemClock.sleep((remainingNanos + 999_999L) / 1_000_000L)
		}
	}

	private fun readActiveTargets(manager: NotificationManager, tags: Set<String>, backgroundCycles: AtomicInteger): Read {
		val completedCycles = backgroundCycles.get()
		val started = SystemClock.elapsedRealtimeNanos()
		val active = readFrameworkActiveNotifications(manager)
		val finished = SystemClock.elapsedRealtimeNanos()
		return Read(
			started = started,
			finished = finished,
			remaining = active?.count { it.id == 1 && it.tag in tags },
			backgroundCycles = completedCycles,
		)
	}

	private fun readFrameworkActiveNotifications(manager: NotificationManager): Array<StatusBarNotification>? {
		return try {
			manager.activeNotifications
		}
		catch (failure: NullPointerException) {
			val origin = failure.stackTrace.firstOrNull()
			if (origin?.className != "android.app.NotificationManager" ||
				origin.methodName != "getActiveNotifications" || failure.message?.contains("ParceledListSlice") != true
			) {
				throw failure
			}
			null
		}
	}

	private data class Read(val started: Long, val finished: Long, val remaining: Int?, val backgroundCycles: Int)

	private data class Timing(val firstReadMs: Long, val retryMs: Long, val thirdReadMs: Long? = null)

	private enum class Scenario {
		Idle,
		CancelBatch,
		UpdateThenCancel,
		PostThenCancel,
	}
}
