# TokiNotifications

[![JitPack](https://jitpack.io/v/ElianFabian/TokiNotifications.svg)](https://jitpack.io/#ElianFabian/TokiNotifications)

A Kotlin notification library for Android 5.0 (API 21) and later. Post, update and cancel notifications by string key. The main artifact also provides channel management, typed actions and replies, rich presentation, and foreground service and WorkManager notifications.

## Installation

Use `compileSdk` 36 or newer in the consuming app. The minimum runtime version is API 21.

In `settings.gradle.kts`, add JitPack alongside Google and Maven Central. If your project already has a `dependencyResolutionManagement` block, add the JitPack entry to its `repositories` block.

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

In your app module's `build.gradle.kts`, add `toki` and uncomment any optional module you need.

```kotlin
dependencies {
    implementation("com.github.ElianFabian.TokiNotifications:toki:0.1.2")
    // implementation("com.github.ElianFabian.TokiNotifications:toki-listener:0.1.2")
    // implementation("com.github.ElianFabian.TokiNotifications:toki-extensions:0.1.2")
}
```

The main artifact includes foreground service support and brings in AndroidX WorkManager as a transitive dependency. WorkManager uses its standard AndroidX Startup initializer unless the app configures it separately. Add `toki-listener` to observe live notification changes or `toki-extensions` to open Android notification settings.

## Post a notification

```kotlin
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiNotification

fun showReminder() {
    val toki = Toki.getInstance()
    val reminders = TokiChannel(id = "reminders", name = "Reminders")
    toki.registerChannel(reminders)
    val reminder = TokiNotification(
        channelId = reminders.id,
        smallIcon = R.drawable.ic_reminder,
        title = "Time for your meeting",
    )
    toki.post("meeting/42", reminder)
}
```

Publish again with the same key to update the reminder. To remove it, cancel it with that key.

```kotlin
Toki.getInstance().cancel(key = "meeting/42")
```

Inject `TokiPublisher` into a ViewModel that only posts and cancels. Its two methods accept the same string key and numeric ID. Use `Toki` for channel administration, inspection and foreground operations. Use `Toki.getInstance()` to obtain the default publisher.

AndroidX App Startup supplies the application context in the app's default process. Apps that publish from a secondary process also need an App Startup provider for that process with the `com.elianfabian.toki.TokiInitializer` metadata. [AndroidX App Startup](https://developer.android.com/topic/libraries/app-startup).

See the [public API guide](docs/notifications/public-api.md) for examples, blocked reasons, channel importance, active notification snapshots and Android 5.0–17 QPR1 coverage.

Add the optional `:toki-listener` dependency to [observe live notification changes](docs/notifications/public-api.md#live-notification-listener) after the user grants notification access in system Settings.

Add the optional `:toki-extensions` dependency to [open Android notification settings](docs/notifications/public-api.md#optional-settings-extensions) from `Toki` without passing an activity.

The [notification API tracker](docs/notifications/coverage/README.md) records platform and AndroidX coverage, implementation effort and priorities.

## Update a chat notification

Use the current shade entry to append a message. The callback also runs when the entry is missing or Android cannot supply a snapshot, including on API 21–22.

```kotlin
import com.elianfabian.toki.getMessagingStyle

val incoming = TokiMessage(text = newText, timestamp = receivedAtMillis, sender = ada)

toki.post(key = "chat/ada") { active ->
    val style = active?.notification?.getMessagingStyle() ?: initialStyle
    chatNotification.copy(
        text = incoming.text,
        style = style.copy(messages = style.messages + incoming),
    )
}
```

Here, `chatNotification` is the notification template and `initialStyle` is the conversation to use when the active entry has no readable messaging style. Keeping earlier message timestamps stable lets Android reuse their rows. For bursts of incoming messages, build the full conversation from the app's message history. [Messaging update guide](docs/notifications/public-api.md#updating-chat-messages)

## Queue frequent progress updates

Publish the initial notification immediately and queue the progress changes. If two updates for the same key are still pending, the latest replaces the earlier one. Toki spaces out queued submissions to reduce the chance of hitting Android's rate limit.

```kotlin
val download = TokiNotification(
    channelId = "downloads",
    smallIcon = R.drawable.ic_download,
    title = "Downloading report",
    style = TokiProgress.Determinate(value = 0),
    onlyAlertOnce = true,
)

toki.post(key = "downloads/report", notification = download)
toki.enqueue(
    key = "downloads/report",
    notification = download.copy(style = TokiProgress.Determinate(value = 45)),
)
toki.enqueue(
    key = "downloads/report",
    notification = download.copy(style = TokiProgress.Determinate(value = 80)),
)
```

Register the `downloads` channel before posting on API 26+. Use `enqueueAll()` to queue a batch across several keys. [Queue behavior and batch example](docs/notifications/public-api.md#frequent-updates)

## Route typed actions and replies

Pass parcelable payloads to a handler. Toki supplies the receiver and derives the action identities from the notification and its typed targets. Inline replies in the phone notification shade are available from API 24.

```kotlin
val markRead = TokiTarget.typedAction(
    handler = ChatActionHandler::class,
    action = ChatCommand.MarkAsRead(chatId = chatId),
)
val reply = TokiTarget.typedAction(
    handler = ChatActionHandler::class,
    action = ChatTextAction.Reply(chatId = chatId),
)

toki.post(
    key = "chat/$chatId",
    notification = chatNotification.copy(
        actions = listOf(
            TokiAction.action(label = "Mark read", target = markRead),
            TokiAction.textInput(label = "Reply", target = reply),
        ),
        onDismiss = TokiTarget.typedAction(
            handler = ChatActionHandler::class,
            action = ChatCommand.Dismissed(chatId = chatId),
        ),
    ),
)
```

The sample handler implements `TokiCommandHandler<ChatCommand>` and `TokiTextReplyHandler<ChatTextAction>`. Toki calls `onNotificationAction` with the command or `onNotificationTextInputAction` with the reply payload and submitted text. The handler needs a public no-argument constructor. [Complete handler and payload definitions](sample/src/main/java/com/elianfabian/toki/sample/SampleNotifications.kt#L179)

Buttons with the same payload type are distinguished by their relative order. Keep that order stable when updating a notification. To convert a typed notification directly, pass its key and numeric ID to `toAndroidNotification(key = ..., id = ...)`.

Resolve app dependencies from the application context passed to the handler. Hand longer work to a durable scheduler. Keep parcelable class names and parcel formats stable across releases when outstanding actions must survive an upgrade. [Broadcast receiver lifecycle](https://developer.android.com/develop/background-work/background-tasks/broadcasts)

## Foreground notifications

Inside an app-owned `Service`, use a stable string key. Toki resolves the numeric ID required by Android and retains it across process recreation.

```kotlin
Toki.getInstance().startForeground(
    service = this,
    key = "exports",
    notification = exportNotification,
    foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
)
```

In a `CoroutineWorker`, use the WorkManager extension from the main `toki` artifact. Toki uses the work request's identity to keep its notification ID stable across retries.

```kotlin
import com.elianfabian.toki.workmanager.setForeground

Toki.getInstance().setForeground(
    worker = this,
    notification = exportNotification,
    foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
)
```

Register the notification channel and declare the appropriate foreground service type and permissions for your app. [Manifest setup and ID retention](docs/notifications/public-api.md#foreground-notifications)

## Try the sample

Open the repository in Android Studio with JDK 25 and SDK Platforms 36 and 37. Run **sample** on a phone or emulator. On API 33+, tap **Enable notifications** and grant permission. If Android has stopped showing the prompt, enable notifications in the app's system settings.

Open **Build a notification** to try custom text, channels, expanded text, progress, shade grouping and alert behavior. Posting again with the same ID updates the entry. Select ID 2 to post another entry, and use **Channels and active notifications** to inspect both.

On API 26+, choose **Registered by Android** to post through Toki using a channel created with the framework. Choose **Unregistered** to see the missing-channel diagnostic.

From the playground, **Post bubble for Ada** creates a conversation notification with a shortcut. Look for the bubble button in the notification shade when Android allows bubbles. **Post a group with summary** sends two chat notifications and routes group alerts to their summary.

On API 24+, open **Compare message animations** to try adding a message with the `post` callback. Select a variant and expand the sample notification within six seconds. [Messaging update example](docs/notifications/public-api.md#updating-chat-messages).

1. Select **Ada** and post a chat. Repeat for **Sam**. Select Ada again and post an update. Only Ada's message number changes.
2. Open the shade. Tap a chat to open its detail screen. Use **Reply** on API 24+ or **Mark read** to invoke the chat handler.
3. Swipe Sam away and check **Event history**. Select Ada and tap **Cancel Ada from app** to compare a programmatic cancellation with a user dismissal.

The Material 3 screens render state and send user actions to the playground ViewModel. Its `SavedStateHandle` restores the selected chat when Android recreates the task. Notification handlers can run with the screen closed, and the sample stores its recent events and message counters in app preferences. [Android saved UI state](https://developer.android.com/topic/libraries/architecture/saving-states) · [PendingIntent lifecycle and identity](https://developer.android.com/reference/android/app/PendingIntent)

## Development

See the [development guide](docs/development.md) for contributor checks and publishing.

## License

[MIT](LICENSE)
