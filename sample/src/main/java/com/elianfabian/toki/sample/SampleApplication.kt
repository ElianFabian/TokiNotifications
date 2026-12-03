package com.elianfabian.toki.sample

import android.app.Application
import android.content.Context

public class SampleApplication : Application() {
	internal val eventHistory: SampleHistory by lazy {
		SampleHistory(preferences = history())
	}

	internal val chatService: SampleChatService by lazy {
		SampleChatService(context = this, history = eventHistory)
	}
}

internal val Context.sampleApplication: SampleApplication
	get() = applicationContext as SampleApplication
