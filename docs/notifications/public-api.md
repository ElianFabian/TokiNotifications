# Toki public API prototype

An app supplies notification content and chooses a key only when it wants to address an entry in the shade. The same interface works in a screen, receiver or service. These examples target the implementation in this repository. The [design proposal](api-proposal.md) explores additional operations.

```kotlin
val downloads = TokiChannel(id = "downloads", name = "Downloads", importance = TokiImportance.Low)
val notice = TokiNotification(
    channelId = downloads.id,
    smallIcon = R.drawable.ic_download,
    title = "Offline map",
    text = "Downloading · 60%",
    progress = TokiProgress.Determinate(value = 60),
    onlyAlertOnce = true,
)

val toki = Toki.getInstance()
toki.registerChannel(downloads)
toki.post("map/42", notice)
toki.getBlockReason(downloads.id)?.let(::showPostingProblem)
```

| Operation | Contract |
| --- | --- |
| `post(key, spec, id = 1)` | Validate the key and content, build and submit to Android. Reuse the key and ID to update. `Submitted` means the call to the manager returned. |
| `postAll(entries)` | Validate keys and notification content, build the full list, then submit `Toki.Post` entries in order. Results use the same `Submitted` contract as a single post. |
| `postAllNative(entries)` | Submit `Toki.NativePost` entries in order with their exact Android tag and ID, including null tags. |
| `spec.toAndroidNotification()` | Build a native notification using the supplied channel ID. The result can be passed to a service or an external publisher, even when ordinary notifications are blocked. |
| `cancel(key)` | Remove the entry posted with this key and the default ID (1). App cancellation does not invoke its dismissal target. |
| `registerChannel(channel)` | Register before posting on API 26+. Apps may also use a channel registered outside Toki. The spec carries ID, display name, initial importance and optional description and group ID. Registration uses the same ID on updates so the system retains user preferences. API 21–25 validate the spec and use per-notification priority when building. |
| `registerChannelGroup(TokiChannelGroup(...))` | Register the group before creating its member channels. Android displays channel groups starting on API 26. |
| `registerChannel(NotificationChannelCompat)` | Register a channel configured with AndroidX, including its sound and vibration settings. |
| `registerChannels(channels, groups)` | Register a batch on API 26+, with groups created before channels. Channels may refer to groups supplied in the batch or already registered. Use `registerChannelGroups(groups)` for a group-only batch. |
| `registerChannelsCompat(channels, groups)` | Register AndroidX channel and group models in the same order, preserving advanced configuration. |
| `getActiveNotifications()` | On API 23+, return `Available(entries)` with the app's current `TokiStatusBarNotification` entries, including posts created outside Toki. API 21–22 return `Unsupported`. |
| `getActiveNotifications(includeDelegated = true)` | Return the full framework snapshot. Since API 29 this can also include notifications posted on behalf of another package. Use `systemKey` to distinguish entries across packages and users. |
| `activeNotifications` | Collect this app's active notifications on API 23+. Toki rereads the list after its posting, cancellation and channel deletion calls and when the app returns to the foreground. API 21–22 emit `Unsupported`. |
| `appNotificationSettingsIntent()`, `channelNotificationSettingsIntent(channelId)` | Return an intent for the app or channel notification settings on API 26+. API 21–25 use the system app details screen. Launch the intent from your activity. |
| `channelCatalog()` | On API 26+, return `TokiRegisteredChannel` and `TokiRegisteredChannelGroup` snapshots indexed by ID, including those registered outside Toki. Earlier devices return `Unsupported`. |
| `findChannel(channelId)`, `findChannelGroup(groupId)` | Read one entry by ID. Absent IDs and devices below API 26 return null. On API 26–27, group lookup resolves members from the channel list. From API 28 it uses the direct group query. |
| `findConversationChannel(parentChannelId, conversationId)` | On API 30+, return the conversation channel or its parent if it exists. Earlier devices return null. |
| `deleteChannel(id)`, `deleteChannelGroup(id)` | Remove a channel or a group on API 26+. Group deletion includes its member channels. |
| `presentationCapabilities()` | Report global bubble availability and app preference from API 31, full-screen access through AndroidX and promotion eligibility from API 36. A registered channel exposes `canBubble` from API 29. |
| `postNative(tag, id, native)`, `cancelNative(tag, id)` | Address the exact Android tag and ID. A null tag addresses an entry originally posted with `notify(id, notification)`. |
| `getBlockReason(channelId, conversationId = null)` | Read settings without registering or posting. Precedence is missing runtime permission, disabled app notifications, missing channel, disabled channel, then blocked group. Returns null when no block is detected. Recheck after settings changes. |

On API 30+, the diagnostic can take a conversation shortcut ID. Android resolves the parent channel when no matching conversation channel exists. Without that ID, the diagnostic examines the supplied channel ID.

A `TokiNotification` uses `channelId` on API 26+, where Android takes the importance from the registered channel. Its `priority` defaults to `TokiPriority.Default` and applies on API 21–25.

On API 26+, `toAndroidNotificationChannel()` and `toAndroidNotificationChannelGroup()` convert Toki declarations into framework objects without registering them. On catalog entries the same extensions return the original framework snapshots, including platform-specific settings.

The default Toki implementation validates batch IDs, names and group references before submitting to Android. API 21–25 validate the declarations and skip registration. Android registers groups and channels in separate calls. If Android rejects the later call, groups may already exist. Retrying with the same IDs follows Android's channel update rules. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager), [NotificationManagerCompat](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat).

Registered channels expose sound and audio attributes, vibration pattern and effect, light settings, badges, Do Not Disturb bypass, lock-screen visibility, conversation metadata and user-set flags. Version-dependent properties return null where the framework cannot supply them. `importance` reflects the current setting and `originalImportance` exposes the app-defined setting from API 36.1. A registered group's `channels` contains its member snapshots. [NotificationChannel](https://developer.android.com/reference/android/app/NotificationChannel).

Each active entry exposes its owner and posting package, user, `tag` and `id`, posting time, grouping and dismissal flags. Its `notification` property contains the Android notification. Call `entry.toAndroidStatusBarNotification()` to access the full platform snapshot. To locate an entry, filter the snapshot by tag and ID.

```kotlin
val active = toki.getActiveNotifications()
val entry = (active as? Toki.ActiveNotifications.Available)?.entries
    ?.firstOrNull { it.tag == "map/42" && it.id == 1 }
val notification = entry?.notification
```

An active entry exposes the owning package's `uid` on API 29+. `overrideGroupKey` and `isGroup` are available on API 24+. `isAppGroup` reports app-requested grouping on API 30+. These properties return null below their supported API levels. [StatusBarNotification](https://developer.android.com/reference/android/service/notification/StatusBarNotification).

Collect `toki.activeNotifications` to keep a screen updated without notification listener access. Each emission comes from Android's active notification query. Toki checks again shortly after each refresh because Android can still be applying a change. Dismissals, expirations and direct framework calls appear on the next read. In Compose, use `collectAsStateWithLifecycle` to collect while the screen is visible.

### Live notification listener

Apps that need updates from Android when a notification is posted, updated, or removed can add the optional listener module.

```kotlin
dependencies {
    implementation(project(":toki-listener"))
}
```

```kotlin
import com.elianfabian.toki.Toki
import com.elianfabian.toki.listener.notificationListener

val listener = Toki.getInstance().notificationListener
val status = listener.status
val liveNotifications = listener.activeNotifications
```

The dependency declares the service in the app's manifest. Android binds it after the user grants **notification access** in Settings. `status` is a `StateFlow` with `AccessRequired`, `Disconnected`, and `Connected`. Use it to decide when to show the action to grant access. `activeNotifications` is a separate `StateFlow` that holds the latest list. Its value is `null` while the list is unavailable and empty when Android returns no active entries.

The listener can receive notifications from other apps. Filter the entries' `packageName` if the screen only needs notifications owned by your app. Android may limit which entries the service can see based on device or profile policy. The service supports API 21 and later where Android allows notification listeners. [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService)

When the state is `AccessRequired`, explain why the feature needs access and open Settings in response to a user action. The user must enable access for the app there. This is separate from the permission to post notifications.

```kotlin
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings

fun Activity.openNotificationAccessSettings() {
    if (Build.VERSION.SDK_INT >= 22) {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            return
        } catch (_: ActivityNotFoundException) {
            // Some devices do not expose this Settings screen directly.
        }
    }
    startActivity(Intent(Settings.ACTION_SETTINGS))
}
```

On API 21, or if the direct Settings screen is unavailable, guide the user to **Notification access** from the main Settings screen. Toki checks access when the app returns to the foreground and loads the list when Android connects the service. From API 27 the check identifies the exact listener component. On API 21–26 it checks the package, and the service must still connect and load the list before the status becomes `Connected`. [Notification listener settings](https://developer.android.com/reference/android/provider/Settings#ACTION_NOTIFICATION_LISTENER_SETTINGS) · [NotificationManager.isNotificationListenerAccessGranted](https://developer.android.com/reference/android/app/NotificationManager#isNotificationListenerAccessGranted(android.content.ComponentName))

Android applies posting rules and any exemptions for every submission, including eligible media sessions and self-managed calls. `Submitted` means the platform call returned. Use `getBlockReason` to explain settings for ordinary notifications.

Batch submission calls Android once per entry. If a call throws, the exception stops the batch and earlier entries may already be submitted. Repeated tag and ID pairs update the same notification in list order. Building a notification can create or update its PendingIntent tokens before submission. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager).

## Presentation and bubbles

Set `ongoing`, `category`, `color`, `subtext`, and `largeIcon` alongside any style. `category` accepts Android category strings such as `Notification.CATEGORY_MESSAGE`. `color` is a packed ARGB accent color. `largeIcon` accepts a `TokiIcon` and uses a bitmap on API 21–22. The system controls how these hints appear on each device.

Use `sortKey` to influence ordering within the app, `localOnly = true` to hint that a post should stay on the current device, and `extras` to carry app metadata under app-specific keys. On API 26+, `badgeIconType` selects a launcher badge icon and `settingsText` labels the notification preferences link when the app handles `Notification.INTENT_CATEGORY_NOTIFICATION_PREFERENCES`. [NotificationCompat.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

Set `smallIconLevel` when `smallIcon` points to a level-list drawable. An optional `smallIconOverride` accepts a `TokiIcon` on API 23+. API 21–22 use the resource and its level. `contentInfo` supplies auxiliary text to legacy templates. Use `subtext` for modern templates. [NotificationCompat.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

Set `time = TokiNotificationTime(epochMillis = deadline, display = TokiTimeDisplay.CountDown)` for a countdown. API 21–23 show the deadline as a timestamp. `CountUp` uses the time as its start, `Timestamp` shows the event time and `Hidden` keeps the timestamp without displaying it. Omit `time` to use Android's defaults. `number` supplies the item count used by system surfaces that support it. `colorized = true` requests background colorization on API 26+, subject to the system's notification rules. [NotificationCompat.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

Choose one `style` on a `TokiNotification`. Use `TokiBigTextStyle(text = details, expandedTitle = title, summary = summary)`, `TokiBigPictureStyle(picture = icon)`, `TokiInboxStyle(lines = updates)`, or `TokiMessagingStyle(...)`. `style = null` keeps the standard template. Replace `expandedText = details` with `style = TokiBigTextStyle(text = details)` and pass a former `messagingStyle` value as `style`. Use `style.toAndroidStyleCompat(context)` with an AndroidX builder.

Big Picture accepts a `TokiIcon`. Before API 31, Toki loads it as a bitmap. The collapsed preview and accessibility description apply on API 31+. Set `expandedLargeIcon` to override the large icon in the expanded view or `hideLargeIconWhenExpanded = true` to hide it. [BigPictureStyle](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BigPictureStyle).

Set `expiresAfter = 30.seconds` on `TokiNotification` to let Android remove the posted entry after 30 seconds on API 26+. Import `kotlin.time.Duration.Companion.seconds`. Omit the option to leave expiry unset. API 21–25 post the entry without automatic expiry. Durations must be finite and at least one millisecond.

For a group, use the same `groupKey` on the children and summary, set `groupSummary = true` on the summary, and use `TokiGroupAlertBehavior.Summary` on each entry to route alerts to the summary. Set `autoCancel = true` alongside an open target to clear a reminder when the user taps it. Use `silent` for a quiet entry and `visibility` plus an optional `publicVersion` to provide lock-screen content.

Create participants with `TokiPerson`. The local participant needs a name. A message with a null sender represents a message from that participant. Existing AndroidX `Person` values can be migrated with `toTokiPerson()`. Use `toAndroidPersonCompat(context)` for AndroidX interop or `toAndroidPerson(context)` for the framework type on API 28+. `TokiPerson.toBundle(context)` and `TokiPerson.fromBundle(bundle)` use the AndroidX bundle format.

Bubbles and people share `TokiIcon`. The supported sources are drawable resources, bitmaps, encoded image bytes and content or file URIs. `Bitmap` and `ContentUri` accept `adaptive = true`. Pass `TokiIcon.Tint(color = color)` for a fixed tint or `TokiIcon.Tint(colors = colors, mode = mode)` for a stateful tint and blend mode.

Use `TokiIcon.fromAndroidXIcon(icon = existingIcon)` to keep an existing `IconCompat`, or `TokiIcon.fromAndroidIcon(icon = frameworkIcon, context = context)` to import a framework icon using AndroidX's conversion rules. `fromAndroidIcon` and `toAndroidIcon(context)` are available on API 23+. `toAndroidIconCompat(context)` works with AndroidX shortcuts. A shortcut's resource icon must belong to the app publishing the shortcut. For adaptive URI icons, callers must give the rendering context access to the image. Toki resolves these URIs when building native messaging or bubbles on API 28–29, where the platform needs an adaptive bitmap. Icon bundles use AndroidX's format and can be read with `TokiIcon.fromBundle(bundle)`.

```kotlin
val localPerson = TokiPerson(name = "You")
val icon = TokiIcon.Resource(id = R.drawable.ic_chat)
val ada = TokiPerson(name = "Ada", key = "ada", icon = icon)
val notice = TokiNotification(
    channelId = messages.id,
    smallIcon = R.drawable.ic_message,
    title = "Ada",
    text = message,
    style = TokiMessagingStyle(
        user = localPerson,
        messages = listOf(TokiMessage(text = message, timestamp = timestamp, sender = ada)),
    ),
    bubble = TokiBubble(
        shortcutId = shortcutId,
        activityIntent = chatActivityIntent,
        icon = icon,
        desiredHeightDp = 420,
    ),
)
toki.post("chat/ada", notice)
```

Publish the long-lived conversation shortcut from the app and configure the target Activity for embedding and resizing. Pass an explicit Activity intent. Toki creates a mutable PendingIntent with a distinct identity for each shortcut and attaches bubble metadata from API 29. Older devices render the notification with its normal content. `allowBubblesOnAndroid10` sets the initial channel preference on Android 10. Android applies the user's bubble settings before displaying the floating bubble. Keep `autoExpand` and `suppressNotification` for experiences that explicitly need them. [Android bubbles](https://developer.android.com/develop/ui/compose/notifications/bubbles), [sample shortcut and notification](../../sample/src/main/java/com/elianfabian/toki/sample/SampleNotifications.kt).

Set `TokiMessage.attachment` to a `TokiMessageAttachment(mimeType = "image/png", uri = imageUri)` and supply fallback text. The system needs read access to the URI. Use `historicMessages` for earlier context and `TokiMessage.extras` for app metadata such as a message ID. The native messaging template supports attachments from API 24 and history from API 26. The exact presentation depends on the device and MIME type. [Message attachments](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle.Message#setData(java.lang.String,android.net.Uri)).

Call `getMessagingStyle()` on a `TokiNotification` to access its configured messaging style, or on an Android `Notification` to extract the messages, history, attachments and extras from the snapshot. An absent style returns null. A native message with a missing text value is read as empty text. Use `toAndroidMessagingStyleCompat(context)` to pass a Toki style to an AndroidX builder. [Sample message and attachment](../../sample/src/main/java/com/elianfabian/toki/sample/SampleNotifications.kt).

An existing deep link or explicit intent can be used directly with `TokiTarget.activity(intent)` or `TokiTarget.broadcast(intent)`. The URI can distinguish conversations, and the intent action can distinguish commands. The posting key and button label do not participate in Android's token matching. For an existing token, use `TokiTarget.pendingIntent(token)`.

`TokiAction` accepts a `TokiIcon`, a `TokiSemanticAction`, generated-reply and UI hints, and metadata in `extras`. Set `isContextual = true` with an icon to supply a contextual action. `authenticationRequired = true` requires unlocking from API 31. Android decides which hints and action visuals to display. [NotificationCompat.Action.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.Builder).

Use `TokiTextInput` for free-form text, preset choices or MIME-typed data. Keep the existing `input` field for a single reply, or use `inputs` for additional fields with distinct result keys. Phone inline text reply starts at API 24, native data-only fields at API 26, and editing preset choices at API 29. Set `remoteInputHistory` to show recent replies while the conversation updates. [RemoteInput.Builder](https://developer.android.com/reference/androidx/core/app/RemoteInput.Builder).

In the receiver, call `intent.getTokiInputResult(resultKey)` for the text and MIME-to-URI map. `intent.getTokiInputSource()` reports whether the user picked a preset choice. For tests or integrations, `addTokiInputResult(input, result)` and `setTokiInputSource(source)` write the same transport format. [RemoteInput](https://developer.android.com/reference/androidx/core/app/RemoteInput).

Use `invisibleActions` for actions published to surfaces such as Android Auto. AndroidX's invisible-action format uses resource icons and text inputs, and carries its own subset of action metadata. The snapshot extensions `getTokiActions()` and `getTokiInvisibleActions()` read the visible and invisible actions from an Android notification. Set `allowSystemGeneratedContextualActions = false` to disable system-generated actions from API 29.

## Platform and AndroidX coverage

The framework coverage tracker uses SDK 37.2 metadata. AndroidX features below refer to the project's pinned Core 1.17.0. Device version, target SDK and AndroidX artifact version are separate constraints. Building Toki requires SDK 36.1, and its AAR supports consumers compiling against SDK 36. For later native builders, compile against the SDK that declares them and guard calls on the device. [Framework coverage tracker](coverage/platform.md), [version-by-version research](research.md), [AndroidX Core releases](https://developer.android.com/jetpack/androidx/releases/core).

| Device API | Public route and boundary |
| --- | --- |
| 21–22 | Post and cancel by exact tag and ID. Use the compat builder for grouping, summaries, big text, pictures, inbox, progress, categories, visibility and actions. `getActiveNotifications()` returns `Unsupported`. |
| 23–25 | Inspect active entries from 23. Phone inline reply and native messaging presentation arrive in 24. Set content and an ordinary open target for older devices. Use compat grouping and legacy priority below 26. |
| 26–28 | Register channels individually or in batches, inspect and delete channels and groups from 26, and diagnose a blocked group from 28. Native posting accepts channels the app registered itself. |
| 29–32 | The compat builder accepts bubbles, shortcuts, people, messaging and call styles. The app owns shortcuts and conversation metadata. Notification delegation uses the manager's package-specific operations. Managed reply targets use explicit receivers and select mutability for the device. |
| 33–35 | Diagnose ordinary notification permission on 33+. The UI owns permission requests. Full-screen access on 34+, policies for foreground services, media exemptions and user-controlled interruption settings have separate system rules. Configure presentation through the builder or submit a native notification. |
| 36 and 36.1 | Core 1.17.0 exposes `NotificationCompat.ProgressStyle`, a promotion request on the builder and a promotion capability check on `NotificationManagerCompat`. Include a readable progress fallback. Native 36.1 additions require a minor-SDK guard. Submission and promotion are distinct outcomes. |
| 37 and 37.1 | A consumer can construct native `Notification.MetricStyle`, action presentation hints or bridged metadata and pass the resulting notification to `post`. Core 1.17.0 has no MetricStyle wrapper. The published 37.1 diff introduces no new notification-manager or notification-style API. [Android metric style](https://developer.android.com/develop/ui/views/notifications/metric-style), [37.1 API diff](https://developer.android.com/sdk/api_diff/37.1/changes/changes-summary). |

Supply presentation options to the `TokiNotification(...)` constructor. To update progress, post a copy of the notification with the same key and ID. Use `TokiProgress.Indeterminate` for an unknown total and `progress = null` to remove the indicator. For additional AndroidX features, configure your own `NotificationCompat.Builder` and pass the result of `build()` to `postNative`. Use `cancelNative(tag = key, id = id)` to cancel a post with a custom ID.

App-wide cancellation, notification delegation, listener access, Do Not Disturb and automatic Zen rules remain available through the platform. They have different authority or scope from publishing one Toki entry. The app can also interact directly with channel groups or settings without giving Toki ownership of the app's global notification state. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager), [NotificationManagerCompat](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat).
