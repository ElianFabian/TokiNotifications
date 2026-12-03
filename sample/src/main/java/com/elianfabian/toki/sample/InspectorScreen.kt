package com.elianfabian.toki.sample

import android.app.NotificationManager
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.elianfabian.toki.Toki
import com.elianfabian.toki.Toki.AppNotificationImportance
import com.elianfabian.toki.TokiMessagingStyle

internal data class ChannelRow(
	val id: String,
	val name: String,
	val group: String?,
	val importance: Int,
	val blockReason: String?,
)

internal data class ActiveRow(
	val tag: String?,
	val id: Int,
	val title: String,
	val postingPackage: String? = null,
	val user: String? = null,
	val messaging: TokiMessagingStyle? = null,
)

internal data class InspectorState(
	val channels: List<ChannelRow>?,
	val active: List<ActiveRow>?,
	val feedback: String?,
	val capabilities: PresentationSettings? = null,
	val appSettings: AppNotificationSettings? = null,
)

internal data class AppNotificationSettings(
	val enabled: Boolean,
	val importance: AppNotificationImportance,
	val paused: Boolean?,
)

internal data class PresentationSettings(
	val bubbles: Toki.BubbleSettings?,
	val canUseFullScreenIntent: Boolean,
	val canPostPromotedNotifications: Boolean,
)

internal data class ChannelLookup(val label: String, val channelId: String? = null, val details: String? = null)

private fun importanceLabel(value: Int): String {
	return when (value) {
		NotificationManager.IMPORTANCE_NONE -> "Blocked"
		NotificationManager.IMPORTANCE_MIN -> "Minimum"
		NotificationManager.IMPORTANCE_LOW -> "Low"
		NotificationManager.IMPORTANCE_DEFAULT -> "Default"
		NotificationManager.IMPORTANCE_HIGH -> "High"
		NotificationManager.IMPORTANCE_MAX -> "Maximum"
		else -> "Unspecified"
	}
}

private fun importanceLabel(value: AppNotificationImportance): String {
	return when (value) {
		AppNotificationImportance.None -> "Blocked"
		AppNotificationImportance.Min -> "Minimum"
		AppNotificationImportance.Low -> "Low"
		AppNotificationImportance.Default -> "Default"
		AppNotificationImportance.High -> "High"
		AppNotificationImportance.Max -> "Maximum"
		AppNotificationImportance.Unspecified -> "Unspecified"
		AppNotificationImportance.Unknown -> "Unknown"
	}
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InspectorScreen(
	state: InspectorState?,
	lookup: ChannelLookup?,
	onRefresh: () -> Unit,
	onPost: () -> Unit,
	onCancel: (String?, Int) -> Unit,
	onSettings: (String) -> Unit,
	onAppSettings: () -> Unit,
	onBubbleSettings: (() -> Unit)?,
	onAllAppsSettings: (() -> Unit)?,
	onPromotionSettings: (() -> Unit)?,
	onLookup: (id: String, group: Boolean) -> Unit,
	onBack: () -> Unit,
) {
	var lookupId by rememberSaveable { mutableStateOf("") }
	Screen("Channels and active notifications") {
		TextButton(onClick = onBack) { Text("Back to playground") }
		FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			TextButton(onClick = onAppSettings) { Text("App notification settings") }
			if (onBubbleSettings != null) {
				TextButton(onClick = onBubbleSettings) { Text("Bubble settings") }
			}
			if (onAllAppsSettings != null) {
				TextButton(onClick = onAllAppsSettings) { Text("All apps’ notification settings") }
			}
			if (onPromotionSettings != null) {
				TextButton(onClick = onPromotionSettings) { Text("Promoted notification settings") }
			}
		}
		if (state == null) {
			Text("Loading notification settings…")
			return@Screen
		}
		state.appSettings?.let { settings ->
			Text("App notifications", style = MaterialTheme.typography.titleLarge)
			Text(
				if (settings.enabled) {
					"Enabled"
				}
				else {
					"Blocked"
				}
			)
			Text("App importance: ${importanceLabel(settings.importance)}")
			if (settings.paused == true) {
				Text("Notifications temporarily hidden by Android")
			}
		}
		Text("Channels", style = MaterialTheme.typography.titleLarge)
		if (state.channels != null) {
			OutlinedTextField(
				value = lookupId, onValueChange = { lookupId = it }, label = { Text("Channel or group ID") },
				modifier = Modifier.fillMaxWidth(), singleLine = true,
			)
			FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				OutlinedButton(onClick = { onLookup(lookupId, false) }, enabled = lookupId.isNotBlank()) {
					Text("Find channel")
				}
				OutlinedButton(onClick = { onLookup(lookupId, true) }, enabled = lookupId.isNotBlank()) {
					Text("Find group")
				}
			}
			lookup?.let { result ->
				Text(result.label)
				result.details?.let { Text(it) }
				result.channelId?.let { id ->
					TextButton(onClick = { onSettings(id) }) { Text("Open channel settings") }
				}
			}
		}
		when {
			state.channels == null -> Text("Notification channels require Android 8 or later.")
			state.channels.isEmpty() -> Text("No registered channels")
			else -> state.channels.groupBy { it.group }.forEach { (group, channels) ->
				Text(group ?: "Ungrouped", style = MaterialTheme.typography.titleMedium)
				channels.forEach { channel ->
					ListItem(
						headlineContent = { Text(channel.name) },
						supportingContent = {
							Text(channel.blockReason ?: "Importance: ${importanceLabel(channel.importance)}")
						},
						trailingContent = { TextButton(onClick = { onSettings(channel.id) }) { Text("Settings") } },
					)
				}
			}
		}
		Button(onClick = onPost) { Text("Post test message") }
		state.feedback?.let { Text(it) }
		state.capabilities?.let { capabilities ->
			Text("Presentation settings", style = MaterialTheme.typography.titleLarge)
			capabilities.bubbles?.let { bubbles ->
				val description = if (!bubbles.enabled) {
					"Off"
				}
				else {
					when (bubbles.preference) {
						Toki.BubblePreference.None -> "None for this app"
						Toki.BubblePreference.All -> "All conversations"
						Toki.BubblePreference.Selected -> "Selected conversations"
						null -> "On"
					}
				}
				Text("Bubbles: $description")
			}
			val fullScreenStatus = if (capabilities.canUseFullScreenIntent) {
				"Allowed"
			}
			else {
				"Unavailable"
			}
			val promotionStatus = if (capabilities.canPostPromotedNotifications) {
				"Allowed"
			}
			else {
				"Unavailable"
			}
			Text("Full-screen intents: $fullScreenStatus")
			Text("Promoted notifications: $promotionStatus")
		}
		Text("Active notifications", style = MaterialTheme.typography.titleLarge)
		when {
			state.active == null -> Text("Listing active notifications requires Android 6 or later.")
			state.active.isEmpty() -> Text("No active notifications")
			else -> state.active.forEach { entry ->
				ListItem(
					modifier = Modifier.testTag("notification:${entry.tag}:${entry.id}"),
					headlineContent = { Text(entry.title) },
					supportingContent = {
						Text(
							listOfNotNull(
								"Tag: ${entry.tag ?: "(none)"} · ID: ${entry.id}",
								entry.postingPackage,
								entry.user,
								entry.messaging?.let { chat ->
									val attachments = (chat.messages + chat.historicMessages).count { it.attachment != null }
									"Messages: ${chat.messages.size} · History: ${chat.historicMessages.size} · Attachments: $attachments"
								},
							).joinToString("\n")
						)
					},
					trailingContent = { TextButton(onClick = { onCancel(entry.tag, entry.id) }) { Text("Cancel") } },
				)
			}
		}
		TextButton(onClick = onRefresh) { Text("Refresh") }
	}
}

@Preview(showBackground = true)
@Composable
private fun PlaygroundPreview() {
	SampleTheme {
		PlaygroundScreen("Ada", "Posted chat Ada", false, {}, {}, {}, {}, {}, {}, {}, {})
	}
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun InspectorPreview() {
	val state = InspectorState(
		channels = listOf(ChannelRow(id = "messages", name = "Messages", group = "Social", importance = NotificationManager.IMPORTANCE_HIGH, blockReason = null)),
		active = listOf(ActiveRow(tag = "test-message", id = 1, title = "Test message")),
		feedback = null,
	)
	SampleTheme {
		InspectorScreen(
			state = state,
			lookup = null,
			onRefresh = {},
			onPost = {},
			onCancel = { _, _ -> },
			onSettings = {},
			onAppSettings = {},
			onBubbleSettings = {},
			onAllAppsSettings = {},
			onPromotionSettings = {},
			onLookup = { _, _ -> },
			onBack = {},
		)
	}
}

@Preview(showBackground = true)
@Composable
private fun DetailPreview() {
	SampleTheme { DetailScreen("Sam", {}) }
}
