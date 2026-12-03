package com.elianfabian.toki.sample

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

public class ChatReceiver : BroadcastReceiver() {
	override fun onReceive(context: Context, intent: Intent) {
		val chat = intent.getStringExtra(CHAT) ?: return
		if (intent.action == "dismiss") {
			context.sampleApplication.chatService.record("Dismissed chat $chat")
		}
	}
}
