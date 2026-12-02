package com.elianfabian.toki.sample

import android.Manifest
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiMessagingStyle
import com.elianfabian.toki.getMessagingStyle
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
public class MessageAnimationTest {
	@Test
	public fun appendsMessageOnTheSameNotification() {
		val arguments = InstrumentationRegistry.getArguments()
		val selectedMode = arguments.getString("tokiMessageAnimation")
		assumeTrue(selectedMode != null && Build.VERSION.SDK_INT >= 24)
		val mode = MessageAnimationMode.valueOf(checkNotNull(selectedMode))
		val waitMs = arguments.getString("tokiAnimationDelayMs")?.toLong() ?: MESSAGE_ANIMATION_DELAY_MS
		require(waitMs in 1_000..30_000)
		val device = InstrumentationRegistry.getInstrumentation()
		val app = device.targetContext
		if (Build.VERSION.SDK_INT >= 33) {
			device.uiAutomation.grantRuntimePermission(app.packageName, Manifest.permission.POST_NOTIFICATIONS)
		}
		val toki = Toki.getInstance()
		toki.registerChannel(chatsChannel)
		toki.cancel(key = MESSAGE_ANIMATION_KEY)
		SystemClock.sleep(400L)
		val trial = MessageAnimationTrial(timestamp = System.currentTimeMillis())
		try {
			assertEquals(Toki.PostResult.Submitted, toki.post(key = MESSAGE_ANIMATION_KEY, notification = trial.initial))
			val baseline = waitForStyle(toki = toki, count = 2)
			Log.i("TokiMessageAnimation", "Baseline ready: $mode")
			SystemClock.sleep(waitMs)

			val next = checkNotNull(trial.update(toki = toki, mode = mode))
			Log.i("TokiMessageAnimation", "Submitting C: $mode")
			assertEquals(Toki.PostResult.Submitted, toki.post(key = MESSAGE_ANIMATION_KEY, notification = next))
			val finalStyle = waitForStyle(toki = toki, count = 3)
			val previous = finalStyle.messages.take(2)
			assertEquals(baseline.messages.map { it.text.toString() }, previous.map { it.text.toString() })
			val timestampOffset = if (mode == MessageAnimationMode.ChangedTimestamps) 1_000L else 0L
			assertEquals(baseline.messages.map { it.timestamp + timestampOffset }, previous.map { it.timestamp })
			assertEquals("C · The new message", finalStyle.messages.last().text.toString())
			Log.i("TokiMessageAnimation", "Final content verified: $mode")
			SystemClock.sleep(1_500L)
		}
		finally {
			toki.cancel(key = MESSAGE_ANIMATION_KEY)
		}
	}

	private fun waitForStyle(toki: Toki, count: Int): TokiMessagingStyle {
		val deadline = SystemClock.elapsedRealtime() + 5_000L
		do {
			val active = toki.getActiveNotifications() as? Toki.ActiveNotifications.Available
			val style = active?.entries?.firstOrNull { it.tag == MESSAGE_ANIMATION_KEY && it.id == 1 }
				?.notification?.getMessagingStyle()
			if (style?.messages?.size == count) {
				return style
			}
			SystemClock.sleep(50L)
		}
		while (SystemClock.elapsedRealtime() < deadline)
		error("Android did not expose $count messages in the test notification")
	}
}
