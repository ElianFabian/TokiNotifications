package com.elianfabian.toki.listener

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.TokiStatusBarNotification
import com.elianfabian.toki.listener.TokiNotificationListener.Status
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 27)
public class NotificationListenerIntegrationTest {
	@Test
	public fun androidBindsListenerAndDeliversPostsAndRemovals() {
		val instrumentation = InstrumentationRegistry.getInstrumentation()
		val app = instrumentation.targetContext
		val manager = app.getSystemService(NotificationManager::class.java)
		val component = ComponentName(app, TokiListenerService::class.java)
		val toki = Toki.getInstance()
		val listener = toki.notificationListener
		val channelId = "listener-integration"
		val key = "listener-integration-post"
		if (Build.VERSION.SDK_INT >= 33) {
			instrumentation.uiAutomation.grantRuntimePermission(app.packageName, Manifest.permission.POST_NOTIFICATIONS)
		}
		toki.registerChannel(TokiChannel(id = channelId, name = "Listener integration"))
		suspend fun awaitStatus(expected: Status) {
			val status = withTimeoutOrNull(20_000) { listener.status.first { it == expected } }
			assertEquals("Listener status was ${listener.status.value}", expected, status)
		}

		suspend fun awaitEntries(step: String, matches: (List<TokiStatusBarNotification>?) -> Boolean) {
			val matched = withTimeoutOrNull(20_000) {
				listener.activeNotifications.first { matches(it) }
				true
			}
			assertEquals("$step while listener status was ${listener.status.value}", true, matched)
		}
		try {
			setListenerAccess(component = component, grant = false)
			runBlocking {
				awaitStatus(expected = Status.AccessRequired)
				awaitEntries(step = "Read before granting access") { it == null }
				setListenerAccess(component = component, grant = true)
				awaitStatus(expected = Status.Connected)
				awaitEntries(step = "Initial read after connecting") { it != null }
				val notification = TokiNotification(
					channelId = channelId,
					smallIcon = android.R.drawable.ic_dialog_info,
					title = "Listener integration notification",
				)
				assertEquals(Toki.PostResult.Submitted, toki.post(key = key, notification = notification))
				awaitEntries(step = "Post delivery") { entries ->
					entries?.any { it.packageName == app.packageName && it.tag == key } == true
				}
				val ranked = withTimeoutOrNull(20_000) {
					listener.rankedNotifications.first { entries ->
						entries?.any { it.notification.packageName == app.packageName && it.notification.tag == key && it.ranking != null } == true
					}
				}
				val published = checkNotNull(ranked?.firstOrNull { it.notification.packageName == app.packageName && it.notification.tag == key })
				assertEquals(TokiNotificationImportance.Default, checkNotNull(published.ranking).importance)
				toki.cancel(key = key)
				awaitEntries(step = "Cancellation delivery") { entries ->
					entries?.none { it.packageName == app.packageName && it.tag == key } == true
				}
				setListenerAccess(component = component, grant = false)
				awaitStatus(expected = Status.AccessRequired)
				awaitEntries(step = "Read after revoking access") { it == null }
				assertEquals(true, withTimeoutOrNull(20_000) {
					listener.rankedNotifications.first { it == null }
					true
				})
			}
		}
		finally {
			setListenerAccess(component = component, grant = false)
			toki.cancel(key = key)
			manager.deleteNotificationChannel(channelId)
		}
	}

	private fun setListenerAccess(component: ComponentName, grant: Boolean) {
		val action = if (grant) {
			"allow_listener"
		}
		else {
			"disallow_listener"
		}
		val command = "cmd notification $action ${component.flattenToString()}"
		val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
		ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
	}
}
