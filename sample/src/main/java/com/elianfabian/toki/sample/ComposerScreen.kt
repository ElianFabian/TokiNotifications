package com.elianfabian.toki.sample

import android.app.Notification
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.elianfabian.toki.TokiVisibility
import com.elianfabian.toki.TokiTimeDisplay
import kotlin.math.roundToInt

internal enum class Presentation(val label: String) {
    Standard(label = "Standard"),
    BigText(label = "Big text"),
    BigPicture(label = "Big picture"),
    Inbox(label = "Inbox"),
    Messaging(label = "Messaging"),
    Determinate(label = "Progress"),
    Indeterminate(label = "Spinning progress"),
}

internal enum class ComposerChannel(val label: String) {
    Messages(label = "Messages"),
    Reminders(label = "Reminders"),
    External(label = "Registered by Android"),
    Unregistered(label = "Unregistered"),
}

private enum class ComposerCategory(val label: String, val value: String?) {
    Default(label = "Default category", value = null),
    Message(label = "Message category", value = Notification.CATEGORY_MESSAGE),
    Reminder(label = "Reminder category", value = Notification.CATEGORY_REMINDER),
}

internal enum class ComposerSmallIcon(val label: String) {
    Default(label = "Default small icon"),
    Leveled(label = "Level-list icon"),
    Image(label = "Alternate small icon"),
}

internal data class ComposerDraft(
    val title: String,
    val body: String,
    val channel: ComposerChannel,
    val presentation: Presentation,
    val percent: Int,
    val grouped: Boolean,
    val onlyAlertOnce: Boolean,
    val autoCancel: Boolean,
    val silent: Boolean,
    val visibility: TokiVisibility,
    val id: Int,
    val expires: Boolean,
    val ongoing: Boolean,
    val category: String?,
    val color: Int?,
    val subtext: String?,
    val largeIcon: Boolean,
    val timeDisplay: TokiTimeDisplay?,
    val number: Int?,
    val colorized: Boolean?,
    val smallIcon: ComposerSmallIcon,
    val contentInfo: String?,
    val showAction: Boolean,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ComposerScreen(
    feedback: String?,
    onPost: (ComposerDraft) -> Unit,
    onCancel: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("Sample notification") }
    var body by rememberSaveable { mutableStateOf("Try a different presentation or update the same entry.") }
    var channel by rememberSaveable { mutableStateOf(ComposerChannel.Messages) }
    var presentation by rememberSaveable { mutableStateOf(Presentation.Standard) }
    var percent by rememberSaveable { mutableStateOf(60) }
    var grouped by rememberSaveable { mutableStateOf(false) }
    var onlyAlertOnce by rememberSaveable { mutableStateOf(false) }
    var autoCancel by rememberSaveable { mutableStateOf(false) }
    var silent by rememberSaveable { mutableStateOf(false) }
    var visibility by rememberSaveable { mutableStateOf(TokiVisibility.Private) }
    var id by rememberSaveable { mutableStateOf(1) }
    var expires by rememberSaveable { mutableStateOf(false) }
    var ongoing by rememberSaveable { mutableStateOf(false) }
    var category by rememberSaveable { mutableStateOf(ComposerCategory.Default) }
    var accent by rememberSaveable { mutableStateOf(false) }
    var subtext by rememberSaveable { mutableStateOf("") }
    var largeIcon by rememberSaveable { mutableStateOf(false) }
    var timeDisplay by rememberSaveable { mutableStateOf<TokiTimeDisplay?>(null) }
    var showCount by rememberSaveable { mutableStateOf(false) }
    var colorized by rememberSaveable { mutableStateOf(false) }
    var smallIcon by rememberSaveable { mutableStateOf(ComposerSmallIcon.Default) }
    var contentInfo by rememberSaveable { mutableStateOf("") }
    var showAction by rememberSaveable { mutableStateOf(false) }
    val accentColor = MaterialTheme.colorScheme.primary.toArgb()

    Screen("Build a notification") {
        TextButton(onClick = onBack) { Text("Back to playground") }
        OutlinedTextField(
            value = title, onValueChange = { title = it }, label = { Text("Title") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
        OutlinedTextField(
            value = body, onValueChange = { body = it }, label = { Text("Message") },
            modifier = Modifier.fillMaxWidth(), minLines = 2,
        )
        Text("Channel", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val channels = if (Build.VERSION.SDK_INT >= 26) ComposerChannel.entries
                else listOf(ComposerChannel.Messages, ComposerChannel.Reminders)
            channels.forEach { option ->
                FilterChip(channel == option, { channel = option }, { Text(option.label) })
            }
        }
        Text("Presentation", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Presentation.entries.forEach { option ->
                FilterChip(presentation == option, { presentation = option }, { Text(option.label) })
            }
        }
        if (presentation == Presentation.Determinate) {
            Text("Progress: $percent%")
            Slider(percent.toFloat(), { percent = it.roundToInt() }, valueRange = 0f..100f)
        }
        OutlinedTextField(
            value = subtext, onValueChange = { subtext = it }, label = { Text("Subtext") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
        if (Build.VERSION.SDK_INT < 24) {
            OutlinedTextField(
                value = contentInfo, onValueChange = { contentInfo = it }, label = { Text("Legacy content info") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ComposerSmallIcon.entries.forEach { option ->
                if (option != ComposerSmallIcon.Image || Build.VERSION.SDK_INT >= 23) {
                    FilterChip(selected = smallIcon == option, onClick = { smallIcon = option }, label = { Text(option.label) })
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ComposerCategory.entries.forEach { option ->
                FilterChip(selected = category == option, onClick = { category = option }, label = { Text(option.label) })
            }
        }
        ComposerSwitch("Ongoing", ongoing) { ongoing = it }
        ComposerSwitch("Use accent color", accent) { accent = it }
        if (accent && Build.VERSION.SDK_INT >= 26) {
            ComposerSwitch("Request colorized background", colorized) { colorized = it }
        }
        ComposerSwitch("Show large icon", largeIcon) { largeIcon = it }
        ComposerSwitch("Include open action", showAction) { showAction = it }
        ComposerSwitch("Set notification count to 3", showCount) { showCount = it }
        Text("Notification time", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf(null) + TokiTimeDisplay.entries).forEach { option ->
                val label = when (option) {
                    null -> "System default"
                    TokiTimeDisplay.Hidden -> "Hide time"
                    TokiTimeDisplay.Timestamp -> "Timestamp"
                    TokiTimeDisplay.CountUp -> "Count up"
                    TokiTimeDisplay.CountDown -> "Count down"
                }
                FilterChip(selected = timeDisplay == option, onClick = { timeDisplay = option }, label = { Text(label) })
            }
        }
        ComposerSwitch("Group in the shade", grouped) { grouped = it }
        ComposerSwitch("Alert only once", onlyAlertOnce) { onlyAlertOnce = it }
        ComposerSwitch("Clear on tap", autoCancel) { autoCancel = it }
        ComposerSwitch("Silent", silent) { silent = it }
        if (Build.VERSION.SDK_INT >= 26) {
            ComposerSwitch("Expire after 30 seconds", expires) { expires = it }
        }
        Text("Lock screen", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TokiVisibility.entries.forEach { option ->
                FilterChip(visibility == option, { visibility = option }, { Text(option.name) })
            }
        }
        Text("Notification ID", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 2).forEach { option ->
                FilterChip(id == option, { id = option }, { Text("ID $option") })
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    onPost(
                        ComposerDraft(
                            title = title,
                            body = body,
                            channel = channel,
                            presentation = presentation,
                            percent = percent,
                            grouped = grouped,
                            onlyAlertOnce = onlyAlertOnce,
                            autoCancel = autoCancel,
                            silent = silent,
                            visibility = visibility,
                            id = id,
                            expires = expires,
                            ongoing = ongoing,
                            category = category.value,
                            color = accentColor.takeIf { accent },
                            subtext = subtext.takeIf { it.isNotBlank() },
                            largeIcon = largeIcon,
                            timeDisplay = timeDisplay,
                            number = 3.takeIf { showCount },
                            colorized = colorized.takeIf { accent && Build.VERSION.SDK_INT >= 26 },
                            smallIcon = smallIcon,
                            contentInfo = contentInfo.takeIf { it.isNotBlank() },
                            showAction = showAction,
                        ),
                    )
                },
                enabled = title.isNotBlank(),
            ) { Text("Post or update") }
            OutlinedButton(onClick = { onCancel(id) }) { Text("Cancel selected ID") }
        }
        feedback?.let { Text(it) }
    }
}

@Composable
private fun ComposerSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label)
        Switch(checked, onChange, modifier = Modifier.semantics { contentDescription = label })
    }
}

@Preview(showBackground = true)
@Composable
private fun ComposerPreview() {
    SampleTheme { ComposerScreen(null, {}, {}, {}) }
}
