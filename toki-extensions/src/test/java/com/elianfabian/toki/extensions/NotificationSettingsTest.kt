package com.elianfabian.toki.extensions

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import com.elianfabian.activity_provider.ActivityProviderInitializer
import com.elianfabian.toki.Toki
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [21, 26, 29, 33, 35])
public class NotificationSettingsTest {
	private val toki = Toki.getInstance()

	@Before
	public fun initializeActivityProvider() {
		// Robolectric creates a separate Application for each test in the same SDK sandbox.
		ActivityProviderInitializer().create(RuntimeEnvironment.getApplication())
	}

	@Test
	public fun sendsOnlySupportedSettingsActionsWithTheirRequiredExtras() {
		Robolectric.buildActivity(ComponentActivity::class.java).setup().use { controller ->
			val activity = controller.get()
			val shadow = shadowOf(activity)

			assertEquals(Build.VERSION.SDK_INT >= 26, toki.openAppNotificationSettings())
			assertSettingsIntent(
				intent = shadow.nextStartedActivity,
				action = Settings.ACTION_APP_NOTIFICATION_SETTINGS,
				minimumSdk = 26,
				packageName = activity.packageName,
			)
			assertFalse(toki.openChannelNotificationSettings(channelId = " "))
			assertNull(shadow.nextStartedActivity)
			assertEquals(Build.VERSION.SDK_INT >= 26, toki.openChannelNotificationSettings(channelId = "messages"))
			assertSettingsIntent(
				intent = shadow.nextStartedActivity,
				action = Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS,
				minimumSdk = 26,
				packageName = activity.packageName,
				channelId = "messages",
			)
			assertEquals(Build.VERSION.SDK_INT >= 29, toki.openAppBubbleSettings())
			assertSettingsIntent(
				intent = shadow.nextStartedActivity,
				action = Settings.ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS,
				minimumSdk = 29,
				packageName = activity.packageName,
			)
			assertEquals(Build.VERSION.SDK_INT >= 33, toki.openAllAppsNotificationSettings())
			assertSettingsIntent(
				intent = shadow.nextStartedActivity,
				action = Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS,
				minimumSdk = 33,
			)
			assertFalse(toki.openAppNotificationPromotionSettings())
			assertNull(shadow.nextStartedActivity)
		}
	}

	@Test
	@Config(sdk = [33])
	public fun requiresAResumedActivityAndReportsRejectedLaunches() {
		assertFalse(toki.openAppNotificationSettings())
		Robolectric.buildActivity(RejectingSettingsActivity::class.java).setup().use { controller ->
			val activity = controller.get()
			activity.launchFailure = ActivityNotFoundException()
			assertFalse(toki.openAppNotificationSettings())
			activity.launchFailure = SecurityException()
			assertFalse(toki.openAppNotificationSettings())
			activity.launchFailure = null
			controller.pause()
			assertFalse(toki.openAppNotificationSettings())
			assertNull(shadowOf(activity).nextStartedActivity)
			controller.resume()
			assertTrue(toki.openAppNotificationSettings())
		}
		assertFalse(toki.openAppNotificationSettings())
	}

	private fun assertSettingsIntent(
		intent: Intent?,
		action: String,
		minimumSdk: Int,
		packageName: String? = null,
		channelId: String? = null,
	) {
		if (Build.VERSION.SDK_INT < minimumSdk) {
			assertNull(intent)
			return
		}
		val launched = checkNotNull(intent)
		assertEquals(action, launched.action)
		assertEquals(packageName, launched.getStringExtra(Settings.EXTRA_APP_PACKAGE))
		assertEquals(channelId, launched.getStringExtra(Settings.EXTRA_CHANNEL_ID))
		assertEquals(0, launched.flags and Intent.FLAG_ACTIVITY_NEW_TASK)
	}
}

public class RejectingSettingsActivity : ComponentActivity() {
	public var launchFailure: RuntimeException? = null

	override fun startActivity(intent: Intent) {
		launchFailure?.let { throw it }
		super.startActivity(intent)
	}
}
