package com.elianfabian.toki.listener

import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Looper
import android.os.Process
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.elianfabian.toki.Toki
import com.elianfabian.toki.listener.TokiNotificationListener.Status
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowNotificationListenerService

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [21, 24, 35], shadows = [ListenerSnapshotShadow::class])
public class TokiListenerTest {
    @Test
    public fun connectionLoadsAndUpdatesTheListUntilAccessIsRevoked() {
        val app = RuntimeEnvironment.getApplication()
        val listener = Toki.getInstance().notificationListener
        val controller = Robolectric.buildService(TokiListenerService::class.java).create()
        val service = controller.get()
        val platform = Shadow.extract<ListenerSnapshotShadow>(service)

        setAccess(app, granted = false)
        TokiListenerInitializer().create(app)
        assertEquals(Status.AccessRequired, listener.status.value)
        assertNull(listener.activeNotifications.value)
        assertEquals(0, platform.reads)

        setAccess(app, granted = true)
        notificationListenerStore.refreshAccess(granted = hasNotificationListenerAccess(app))
        assertEquals(Status.Disconnected, listener.status.value)

        val own = entry(packageName = app.packageName, id = 1, title = "Own")
        val other = entry(packageName = "example.other", id = 1, title = "Other")
        platform.entries = arrayOf(own)
        service.onListenerConnected()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(Status.Connected, listener.status.value)
        assertEquals(listOf(own.key), currentKeys(listener))

        val updated = entry(packageName = app.packageName, id = 1, title = "Updated")
        platform.entries = arrayOf(updated, other)
        service.onNotificationPosted(updated)
        service.onNotificationPosted(other)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(own.key, other.key), currentKeys(listener))
        val entries = checkNotNull(listener.activeNotifications.value)
        assertEquals("Updated", entries.first().notification.extras.getCharSequence(Notification.EXTRA_TITLE))
        assertEquals(2, platform.reads)

        platform.entries = emptyArray()
        service.onNotificationRemoved(updated)
        service.onNotificationRemoved(other)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(emptyList<String>(), currentKeys(listener))
        assertEquals(emptyList<String>(), runBlocking { listener.activeNotifications.first()?.map { it.systemKey } })

        platform.entries = null
        service.onNotificationPosted(other)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(Status.Disconnected, listener.status.value)
        assertNull(listener.activeNotifications.value)

        if (Build.VERSION.SDK_INT >= 24) {
            platform.entries = arrayOf(other)
            service.onNotificationPosted(other)
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals(listOf(other.key), currentKeys(listener))
            service.onListenerDisconnected()
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals(Status.Disconnected, listener.status.value)
            assertNull(listener.activeNotifications.value)
            platform.entries = arrayOf(other)
            service.onListenerConnected()
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals(listOf(other.key), currentKeys(listener))
        }

        setAccess(app, granted = false)
        controller.destroy()
        service.onNotificationPosted(other)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(Status.AccessRequired, listener.status.value)
        assertNull(listener.activeNotifications.value)
        assertNull(runBlocking { listener.activeNotifications.first() })
    }

    private fun currentKeys(listener: TokiNotificationListener): List<String> =
        checkNotNull(listener.activeNotifications.value).map { it.systemKey }

    private fun setAccess(context: Context, granted: Boolean) {
        val component = ComponentName(context, TokiListenerService::class.java)
        if (Build.VERSION.SDK_INT >= 27) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            shadowOf(manager).setNotificationListenerAccessGranted(component, granted)
        } else {
            Settings.Secure.putString(
                context.contentResolver,
                "enabled_notification_listeners",
                if (granted) component.flattenToString() else "",
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun entry(packageName: String, id: Int, title: String): StatusBarNotification {
        val notification = Notification().apply { extras.putCharSequence(Notification.EXTRA_TITLE, title) }
        return StatusBarNotification(
            packageName, packageName, id, null, 0, 0, 0, notification, Process.myUserHandle(), 0L,
        )
    }
}

@Implements(NotificationListenerService::class)
public class ListenerSnapshotShadow : ShadowNotificationListenerService() {
    public var entries: Array<StatusBarNotification>? = null
    public var reads: Int = 0
        private set

    @Implementation
    protected fun getActiveNotifications(): Array<StatusBarNotification>? {
        reads++
        return entries
    }
}
