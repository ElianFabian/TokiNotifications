package com.elianfabian.toki.sample

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val lightColors = lightColorScheme(
	primary = Color(0xFF305E51),
	secondaryContainer = Color(0xFFD3E9DC),
	onSecondaryContainer = Color(0xFF102B20),
)

private val darkColors = darkColorScheme(
	primary = Color(0xFF9CD4BF),
	secondaryContainer = Color(0xFF304D41),
	onSecondaryContainer = Color(0xFFD3E9DC),
)

@Composable
internal fun SampleTheme(content: @Composable () -> Unit) {
	MaterialTheme(
		colorScheme = if (isSystemInDarkTheme()) {
			darkColors
		}
		else {
			lightColors
		},
		content = content,
	)
}

@Composable
internal fun Screen(title: String, content: @Composable ColumnScope.() -> Unit) {
	Scaffold { insets ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(insets)
				.verticalScroll(rememberScrollState())
				.padding(20.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			Text(title, style = MaterialTheme.typography.headlineLarge)
			content()
		}
	}
}

@Composable
internal fun PlaygroundScreen(
	selectedChat: String,
	events: String,
	needsPermission: Boolean,
	onRequestPermission: () -> Unit,
	onSelectChat: (String) -> Unit,
	onPostChat: () -> Unit,
	onCancelChat: () -> Unit,
	onPostReminder: () -> Unit,
	onClear: () -> Unit,
	onInspect: () -> Unit,
	onCompose: () -> Unit,
	onPostBubble: () -> Unit = {},
	onPostGroup: () -> Unit = {},
	onCancelGroup: () -> Unit = {},
	onCompareMessageAnimations: (() -> Unit)? = null,
) {
	Screen("Notification playground") {
		if (needsPermission) {
			Button(onClick = onRequestPermission) { Text("Enable notifications") }
		}
		Button(onClick = onCompose) { Text("Build a notification") }
		if (onCompareMessageAnimations != null) {
			OutlinedButton(onClick = onCompareMessageAnimations) { Text("Compare message animations") }
		}
		Card(modifier = Modifier.fillMaxWidth()) {
			Column(
				modifier = Modifier.padding(16.dp),
				verticalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Text("Chats", style = MaterialTheme.typography.titleLarge)
				Text("Post a chat, then open the notification shade to reply, mark it read, or swipe it away.")
				Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					sampleChats.forEach { chat ->
						FilterChip(
							selected = selectedChat == chat,
							onClick = { onSelectChat(chat) },
							label = { Text(chat) },
						)
					}
				}
				Button(onClick = onPostChat) { Text("Post / update $selectedChat") }
				OutlinedButton(onClick = onPostBubble) { Text("Post bubble for $selectedChat") }
				TextButton(onClick = onCancelChat) { Text("Cancel $selectedChat from app") }
			}
		}
		OutlinedButton(onClick = onPostReminder) { Text("Post simple reminder") }
		OutlinedButton(onClick = onPostGroup) { Text("Post a group with summary") }
		TextButton(onClick = onCancelGroup) { Text("Cancel demo group") }
		OutlinedButton(onClick = onInspect) { Text("Channels and active notifications") }
		Text("Event history", style = MaterialTheme.typography.titleLarge)
		Text(events.ifEmpty { "No events yet" }, style = MaterialTheme.typography.bodyLarge)
		if (events.isNotEmpty()) {
			TextButton(onClick = onClear) { Text("Clear event history") }
		}
	}
}

@Composable
internal fun MessageAnimationScreen(
	running: Boolean,
	status: String?,
	onRun: (MessageAnimationMode) -> Unit,
	onClear: () -> Unit,
	onBack: () -> Unit,
) {
	Screen("Message animation") {
		Text("Choose a test, then open the notification shade and expand Message animation. Message C arrives six seconds after A and B.")
		MessageAnimationMode.entries.forEach { mode ->
			OutlinedButton(enabled = !running, onClick = { onRun(mode) }) { Text(mode.label) }
		}
		if (status != null) {
			Text(status)
		}
		TextButton(onClick = onClear) { Text("Clear test notification") }
		TextButton(onClick = onBack) { Text("Back to playground") }
	}
}

@Composable
internal fun DetailScreen(chat: String, onBack: () -> Unit) {
	Screen("Chat with $chat") {
		Text("Opened from $chat’s notification.")
		Button(onClick = onBack) { Text("Close chat") }
	}
}
