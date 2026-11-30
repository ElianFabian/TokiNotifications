package com.elianfabian.toki.listener

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleInitializer
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.startup.Initializer

internal class TokiListenerInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        val app = context.applicationContext
        notificationListenerStore.refreshAccess(granted = hasNotificationListenerAccess(app))
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                notificationListenerStore.refreshAccess(granted = hasNotificationListenerAccess(app))
            }
        })
    }

    override fun dependencies(): List<Class<out Initializer<*>>> =
        listOf(ProcessLifecycleInitializer::class.java)
}

internal fun hasNotificationListenerAccess(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= 27) {
        val component = ComponentName(context, TokiListenerService::class.java)
        return context.getSystemService(NotificationManager::class.java)
            ?.isNotificationListenerAccessGranted(component) == true
    }
    return context.packageName in NotificationManagerCompat.getEnabledListenerPackages(context)
}
