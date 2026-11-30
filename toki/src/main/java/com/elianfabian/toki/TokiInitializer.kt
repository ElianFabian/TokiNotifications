package com.elianfabian.toki

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleInitializer
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.startup.Initializer

internal class TokiInitializer : Initializer<Unit> {
    public override fun create(context: Context) {
        applicationContext = context.applicationContext
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                AndroidToki.invalidateActiveNotifications()
            }
        })
    }

    public override fun dependencies(): List<Class<out Initializer<*>>> =
        listOf(ProcessLifecycleInitializer::class.java)

    internal companion object {
        @Volatile
        private var applicationContext: Context? = null

        internal val appContext: Context
            get() = checkNotNull(applicationContext) {
                "AndroidX App Startup must initialize Toki in this process before its first use."
            }
    }
}
