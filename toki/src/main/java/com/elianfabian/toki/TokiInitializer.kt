package com.elianfabian.toki

import android.content.Context
import androidx.startup.Initializer

internal class TokiInitializer : Initializer<Unit> {
	public override fun create(context: Context) {
		applicationContext = context.applicationContext
	}

	public override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()

	internal companion object {
		@Volatile
		private var applicationContext: Context? = null

		internal val appContext: Context
			get() = checkNotNull(applicationContext) {
				"AndroidX App Startup must initialize Toki in this process before its first use."
			}
	}
}
