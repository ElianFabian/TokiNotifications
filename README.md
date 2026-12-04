# TokiNotifications

A Kotlin notification library for Android 5.0 (API 21) and later. The first phase covers posting, updating and cancelling by string key, channel creation, activity and service targets, action buttons, dismissal and inline reply.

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

Depend on the `Toki` interface to inject a publisher into a ViewModel or substitute a test implementation. Use `Toki.getInstance()` to obtain the default publisher.

AndroidX App Startup supplies the application context in the app's default process. Apps that publish from a secondary process also need an App Startup provider for that process with the `com.elianfabian.toki.TokiInitializer` metadata. [AndroidX App Startup](https://developer.android.com/topic/libraries/app-startup).

See the [public API prototype](docs/notifications/public-api.md) for runnable API shapes, blocked reasons, channel importance, active notification snapshots and Android 5.0–17 QPR1 coverage.

Add the optional `:toki-listener` dependency to [observe live notification changes](docs/notifications/public-api.md#live-notification-listener) after the user grants notification access in system Settings.

Add the optional `:toki-extensions` dependency to [open Android notification settings](docs/notifications/public-api.md#optional-settings-extensions) from `Toki` without passing an activity.

The [notification API tracker](docs/notifications/coverage/README.md) records platform and AndroidX coverage, implementation effort and priorities.

## First-phase contract

- **Identity.** Reusing a nonblank key replaces the entry with tag equal to that key and integer ID `1` by default. `cancel(key)` removes the entry with ID 1. If you post with a different ID, use `cancelNative(tag = key, id = id)`. Android sends the dismissal target when the user clears the notification.
- **Posting.** `spec.toAndroidNotification()` returns an Android notification. Register the channel before posting on API 26+. Use `priority` to control per-notification priority on API 21–25. `Toki.getInstance().postNative(tag = key, id = 1, notification = nativeNotification)` uses the channel already prepared by its caller. `getBlockReason(channelId)` reports known ordinary posting blocks, including a missing channel. `Submitted` means the call to Android returned. System settings and platform policies determine visibility.
- **Actions.** Build a typed destination with `TokiTarget.typedAction` and present it with `TokiAction.action` or `TokiAction.textInput`. Phone notification shades support inline text entry from API 24.
- **Intent identity.** For a low-level target such as `TokiTarget.broadcast(replyIntent)`, use distinct intent identities for independent buttons. Android ignores extras when matching tokens. Supply distinct stable request codes if the intents would otherwise match. An app-supplied reply token must let Android insert the response.
- **Presentation.** Toki supports rich styles including messaging, calls, media and progress. See [presentation options](docs/notifications/public-api.md#presentation-and-bubbles) and [pending features](docs/notifications/feature-requests.md) for the current scope.

## Typed actions and replies

Posting supplies the notification key and numeric ID to all typed targets. Buttons of different types keep their identities when reordered. Buttons with the same type are distinguished by their order among buttons of that type. Keep that relative order stable when updating a notification with repeated types. To convert a typed notification directly, pass its key and numeric ID to `toAndroidNotification(key = ..., id = ...)`.

```kotlin
val replyTarget = TokiTarget.typedAction(
    handler = ChatActionHandler::class,
    action = ChatTextAction.Reply(chatId = chatId),
)
val reply = TokiAction.textInput(label = "Reply", target = replyTarget)
```

In the [sample chat](sample/src/main/java/com/elianfabian/toki/sample/SampleNotifications.kt), one class implements `TokiCommandHandler<ChatCommand>` and `TokiTextReplyHandler<ChatTextAction>`. The app uses sealed interfaces with parcelable cases. Toki dispatches commands to `onNotificationAction` and delivers replies, including the submitted text, to `onNotificationTextInputAction`. A typed command target can also be assigned directly to `onDismiss`. Use the `TokiAction` constructor with an explicit ID for a low-level target such as `TokiTarget.broadcast`.

Toki supplies the receiver and instantiates the handler through its public no-argument constructor. Resolve app dependencies from the application context passed to the handler. Keep work within Android's broadcast deadline and hand longer work to a durable scheduler. Repost outstanding notifications when changing the handler class or payload format across app updates. [Broadcast receiver lifecycle](https://developer.android.com/develop/background-work/background-tasks/broadcasts)

## Migrating existing targets

Earlier versions posted under the tag `toki/<key>`. Use `cancelNative("toki/$key", id)` to remove an older entry before reposting under the current tag. Use ID 1 for entries posted with the default ID.

Import `com.elianfabian.toki.toAndroidNotification` and call `spec.toAndroidNotification()` to obtain an Android notification. Use the same key with `post` and `cancel`. Read `getActiveNotifications()` to inspect current entries on API 23+. To explain notification settings, call `getBlockReason(channelId)` once the channel is registered.

When upgrading from the prototype that assigned codes automatically, give each independent target a distinct intent identity or a stable request code. The prototype used negative codes, so choosing nonnegative codes for new targets avoids collisions with its outstanding tokens. Reposting under the original string key replaces the visible entry with the new targets. Toki no longer reads or writes the old routing database.

## Foreground notifications

Use `Toki.startForeground()` inside an app-owned service with a stable string key. The optional `toki-workmanager` module provides `Toki.setForeground()` for a `CoroutineWorker`. See the [foreground notification guide](docs/notifications/public-api.md#foreground-notifications) for manifest requirements and identity retention.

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

## Run the tests

Run `gradlew.bat :sample:connectedDebugAndroidTest` on Windows, or `bash gradlew :sample:connectedDebugAndroidTest` on Linux or macOS, with an emulator running. CI runs instrumentation on APIs 21, 23, 24, 26, 28, 31, 33, 34, 35, 36 and 37.1. Tests exercise the Compose controls, activity recreation, updates, cancellation, native channel handling and delivery to receiver and service targets. The API 35 job also checks that a conversation update retains the existing timestamps. Active-entry inspection requires API 23 and channel tests require API 26. Try real shade gestures in the sample.

Run `gradlew.bat :toki:testDebugUnitTest` with a JDK 21 test toolchain for the isolated permission, app, channel and group policy tests. Gradle itself uses JDK 25.

Run `gradlew.bat :toki-listener:testDebugUnitTest` for the listener's access and notification state tests.

Run `gradlew.bat :toki-extensions:testDebugUnitTest` for the Settings intents and activity lifecycle tests.

Run `gradlew.bat :toki:lintDebug :toki-listener:lintDebug :toki-extensions:lintDebug :sample:lintDebug` for Android Lint.

The API 35 job also taps a notification, runs a command and sends an inline reply with the sample process stopped before each interaction. To run that check locally, install the debug sample on a dedicated API 35 emulator and run `python .github/scripts/check-notification-cold-start.py` with `adb` on `PATH`.
