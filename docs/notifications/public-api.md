# Toki public API

An app supplies notification content and chooses a key only when it wants to address an entry in the shade. The same interface works in a screen, receiver or service. These examples target the implementation in this repository. The [design proposal](api-proposal.md) explores additional operations.

```kotlin
val downloads = TokiChannel(id = "downloads", name = "Downloads", importance = TokiImportance.Low)
val notice = TokiNotification(
    channelId = downloads.id,
    smallIcon = R.drawable.ic_download,
    title = "Offline map",
    text = "Downloading · 60%",
    style = TokiProgress.Determinate(value = 60),
    onlyAlertOnce = true,
)

val toki = Toki.getInstance()
toki.registerChannel(downloads)
toki.post("map/42", notice)
toki.getBlockReason(downloads.id)?.let(::showPostingProblem)
```

| Operation | Contract |
| --- | --- |
| `post(key, spec, id = 1)` | Validate the key and content, build and submit to Android. Reuse the key and ID to update. Returning means the call to the manager returned. |
| `post(key, id = 1) { active -> … }` | Read the entry for the exact tag and ID, then submit the notification returned by the callback. The callback runs once and receives null when the entry or snapshot is unavailable. |
| `enqueue(key, notification)` | Schedule a publication using the default ID (1). Pending requests with the same key are replaced by the latest request. |
| `enqueueAll(entries)` | Validate the keys and notification content of a list of `Toki.Post` entries, then add the full batch to the publication queue. The queue submits entries individually. |
| `postAll(entries)` | Validate keys and notification content, build the full list, then submit `Toki.Post` entries in order. Returning has the same meaning as for a single post. |
| `postAllNative(entries)` | Submit `Toki.NativePost` entries in order with their exact Android tag and ID, including null tags. |
| `spec.toAndroidNotification()` | Build a native notification using the supplied channel ID. The result can be passed to a service or an external publisher, even when ordinary notifications are blocked. |
| `cancel(key, id = 1)` | Discard the pending publication and remove the entry with this key and ID. App cancellation does not invoke its dismissal target. |
| `cancelAll()` | Clear the publication queue and ask Android to cancel this app's notifications, including entries posted outside Toki. Android applies its usual cancellation rules. |
| `registerChannel(channel)` | Register before posting on API 26+. Apps may also use a channel registered outside Toki. The spec carries the channel identity and initial settings, including optional sound, vibration, lights and badges. Registration uses the same ID on updates so the system retains user preferences. API 21–25 validate the spec and use per-notification priority when building. |
| `registerChannelGroup(TokiChannelGroup(...))` | Register the group before creating its member channels. Android displays channel groups starting on API 26. |
| `registerChannel(NotificationChannelCompat)` | Register a channel configured with AndroidX, including its sound and vibration settings. |
| `registerChannels(channels, groups)` | Register a batch on API 26+, with groups created before channels. Channels may refer to groups supplied in the batch or already registered. Use `registerChannelGroups(groups)` for a group-only batch. |
| `registerChannelsCompat(channels, groups)` | Register AndroidX channel and group models in the same order, preserving advanced configuration. |
| `getActiveNotifications()` | On API 23+, return `Available(entries)` with the app's current `TokiStatusBarNotification` entries, including posts created outside Toki. After two failed reads for the known Android 6.0 framework error, return `TemporarilyUnavailable`. API 21–22 return `Unsupported`. |
| `getActiveNotifications(includeDelegated = true)` | Return the full framework snapshot. Since API 29 this can also include notifications posted on behalf of another package. Use `systemKey` to distinguish entries across packages and users. |
| `blockStateChanges` | Collect Android's app, channel and group block or unblock events on API 28+. The flow registers a receiver during collection and completes without events on earlier devices. Use the channel and block-reason queries for the initial state. |
| `notification.toTokiNotificationSnapshot(context)` | Read the content and presentation of an Android notification, including a notification received through a listener. The snapshot reports Android's actual grouping, visibility and timeout values. |
| `channelCatalog()` | On API 26+, return `TokiRegisteredChannel` and `TokiRegisteredChannelGroup` snapshots indexed by ID, including those registered outside Toki. Earlier devices return `Unsupported`. |
| `findChannel(channelId)`, `findChannelGroup(groupId)` | Read one entry by ID. Absent IDs and devices below API 26 return null. On API 26–27, group lookup resolves members from the channel list. From API 28 it uses the direct group query. |
| `findConversationChannel(parentChannelId, conversationId)` | On API 30+, return the conversation channel or its parent if it exists. Earlier devices return null. |
| `deleteChannel(id)`, `deleteChannelGroup(id)` | Remove a channel or a group on API 26+. Group deletion includes its member channels. |
| `deleteUnlistedChannels(retainedChannelIds)` | On API 26+, remove channels outside the supplied set, keeping conversation children of retained channels. Include any channels registered elsewhere that the app still uses. An empty set retains no channels. |
| `getBubbleSettings()` | Report device bubble enablement and the app preference from API 31. Earlier devices return null. A registered channel exposes `canBubble` from API 29. |
| `canUseFullScreenIntent()` | Report app-level full-screen intent access through AndroidX. |
| `canPostPromotedNotifications()` | Report app-level promotion eligibility from API 36. Earlier devices return false. |
| `areNotificationsEnabled()` | Check whether notifications are enabled for the app through AndroidX. |
| `getAppNotificationImportance()` | Read the app-wide importance as `Toki.AppNotificationImportance`. API 21–23 return `Unspecified`. Unrecognized Android values return `Unknown`. |
| `areNotificationsPaused()` | Check whether Android is temporarily hiding the app's notifications on API 29+. Earlier devices return null. |
| `postNative(tag, id, native)`, `cancelNative(tag, id)` | Address the exact Android tag and ID. A null tag addresses an entry originally posted with `notify(id, notification)`. |
| `getBlockReason(channelId, conversationId = null)` | Read settings without registering or posting. Precedence is missing runtime permission, disabled app notifications, missing channel, disabled channel, then blocked group. Returns null when no block is detected. Recheck after settings changes. |

For ordinary posts, Toki uses the nonblank key as the Android tag. The default numeric ID is `1`. When you supply a different ID, use the same key and ID to update or cancel the entry. Android sends the dismissal target when the user clears the notification. Android settings and platform policies determine whether a submitted notification appears.

On API 30+, the diagnostic can take a conversation shortcut ID. Android resolves the parent channel when no matching conversation channel exists. Without that ID, the diagnostic examines the supplied channel ID.

### Frequent updates

```kotlin
toki.post(key = "map/42", notification = started)
toki.enqueue(key = "map/42", notification = progress50)
toki.enqueue(key = "map/42", notification = progress80)
```

Both queue entry points snapshot notification, button, reply-field and message extras, including nested bundles, before returning. Treat other caller-owned objects such as bitmaps, custom views and command payloads as read-only while queued. Action tokens are resolved when the worker publishes.

The process-local queue starts its dedicated publication thread on the first enqueue and waits at least 350 ms between queued publications. Pending requests are matched by key and ID. Each replacement preserves the request's position. `enqueue()` and `enqueueAll()` return once the requests are queued. Android may still drop updates, and Toki logs publication exceptions. [Chromium's notification scheduler](https://chromium.googlesource.com/chromium/src/+/cf573f2ef2ac45673c7033d559c8953282e94781/components/browser_ui/notifications/android/java/src/org/chromium/components/browser_ui/notifications/ThrottlingNotificationScheduler.java), [Android's notification update guidance](https://developer.android.com/develop/ui/compose/notifications/create-notification#update-notification).

Use the same `Toki.Post` list with `enqueueAll()` to pace updates to several notifications:

```kotlin
toki.enqueueAll(
    entries = listOf(
        Toki.Post(key = "offline-map/42", notification = mapProgress),
        Toki.Post(key = "album/17", notification = albumProgress),
    ),
)
```

Use the queue for updates whose intermediate states can be skipped. A direct post bypasses pacing, waits for an in-flight queued submission to finish and supersedes pending requests for its exact tag and ID when the Android call returns successfully. Requests for other identities keep their positions. `cancel(key)` removes the pending request for the default ID. `cancelNative(tag, id)` removes the request for the exact tag and ID. `cancelAll()` clears the entire queue. Pending requests are lost on process death.

### Notification content

A `TokiNotification` uses `channelId` on API 26+, where Android takes the importance from the registered channel. Its `priority` defaults to `TokiPriority.Default` and applies on API 21–25.

Use `TokiLegacyAlerts` for sound, vibration, lights and default alert behavior on API 21–25. The registered channel controls those settings from API 26. Use `TokiCustomViews` to supply collapsed, expanded or heads-up content and `TokiDecoratedCustomViewStyle` to retain the system header and actions. Android controls the available layout on each surface. [Custom notification layouts](https://developer.android.com/develop/ui/views/notifications/custom-notification).

`TokiFullScreenIntent(target = TokiTarget.activity(intent))` attaches a full-screen activity request to an urgent notification, such as a ringing alarm or incoming call. Use `canUseFullScreenIntent()` to check availability. The app supplies any required manifest permission and Android decides whether to open the activity or display the notification. [Full-screen notifications](https://developer.android.com/develop/ui/compose/notifications/create-notification#urgent-message).

Set `tv = TokiTvOptions()` to attach the TV extension on API 26+. Supply a channel, open target, dismissal target or overlay preference when TV needs a different setup. Null targets use the main notification's targets. `Notification.getTokiTvOptions()` reads the explicit overrides. [AndroidX TV extender](https://developer.android.com/reference/androidx/core/app/NotificationCompat.TvExtender).

Use `TokiWearableOptions` to customize Wear OS presentation. An empty watch action list uses the ordinary notification actions. Set `primaryActionId` to one of the visible actions in the selected list. Individual actions can supply `TokiWearableActionOptions` for offline availability, inline display and activity transitions. `Notification.getTokiWearableOptions()` reads the stored options and any watch-specific actions. MIME-only reply fields require API 26. [Wearable notification options](https://developer.android.com/reference/android/app/Notification.WearableExtender).

On API 23+, `TokiCarOptions` sets the Android Auto color, large icon or unread conversation. A conversation can specify distinct targets for marking messages read and replying. Supply messages from oldest to newest. `Notification.getTokiCarOptions()` reads the stored options, and the same notification can carry invisible actions. [Android Auto conversation builder](https://developer.android.com/reference/android/app/Notification.CarExtender.Builder).

`TokiCallStyle` uses `TokiCallActions.Incoming`, `Ongoing` or `Screening` to define the buttons for the current call state. The app supplies the caller and target intents. AndroidX creates a compatible call notification below API 31. Telecom registration, foreground execution and posting permissions remain the responsibility of the app and Android. [CallStyle notifications](https://developer.android.com/develop/ui/compose/notifications/call-style).

On API 26+, `toAndroidNotificationChannel()` and `toAndroidNotificationChannelGroup()` convert Toki declarations into framework objects without registering them. On catalog entries the same extensions return the original framework snapshots, including platform-specific settings.

Registered channel and group properties read from that framework object. Editing the object returned by a conversion is therefore visible through the corresponding Toki getters. Fetch the catalog again to read changes made in system settings. Vibration arrays are copied on read. A registered group's member list is captured when the group is read.

Use the `Compat` variants to convert channel and group declarations to AndroidX types. A native vibration effect uses its fallback pattern or default vibration in the AndroidX conversion. To inspect an Android channel or group directly, use `toTokiRegisteredChannel()` or `toTokiRegisteredChannelGroup()`. These snapshots can create AndroidX builders with the editable fields. A converted builder can be edited before registration, and the device retains control of user settings. [AndroidX channel builder](https://developer.android.com/reference/androidx/core/app/NotificationChannelCompat.Builder)

The default Toki implementation validates batch IDs, names and group references before submitting to Android. API 21–25 validate the declarations and skip registration. Android registers groups and channels in separate calls. If Android rejects the later call, groups may already exist. Retrying with the same IDs follows Android's channel update rules. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager), [NotificationManagerCompat](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat).

Registered channels expose sound and audio attributes, vibration pattern and effect, light settings, badges, Do Not Disturb bypass, lock-screen visibility, conversation metadata and user-set flags. Version-dependent properties return null where the framework cannot supply them. `importance` reflects the current setting and `originalImportance` exposes the app-defined setting from API 36.1. A registered group's `channels` contains its member snapshots. [NotificationChannel](https://developer.android.com/reference/android/app/NotificationChannel).

Use `TokiChannelSound(uri = null)` to create a silent channel. A `TokiChannelVibration.Effect` uses its optional fallback pattern or default vibration on API 26–34. Android controls whether a channel can bypass Do Not Disturb or change its lock-screen visibility. To create a conversation-specific channel, register its parent first and set `conversation = TokiChannelConversation(parentChannelId = messages.id, shortcutId = shortcutId)`. Android links the shortcut on API 30+.

### Active notifications

Each active entry exposes its owner and posting package, user, `tag` and `id`, posting time, grouping and dismissal flags. Its `notification` property contains the Android notification. Call `entry.toAndroidStatusBarNotification()` to access the full platform snapshot. To locate an entry, filter the snapshot by tag and ID.

```kotlin
val active = toki.getActiveNotifications()
val entry = (active as? Toki.ActiveNotifications.Available)?.entries
    ?.firstOrNull { it.tag == "map/42" && it.id == 1 }
val notification = entry?.notification
```

An active entry exposes the owning package's `uid` on API 29+. `overrideGroupKey` and `isGroup` are available on API 24+. `isAppGroup` reports app-requested grouping on API 30+. These properties return null below their supported API levels. [StatusBarNotification](https://developer.android.com/reference/android/service/notification/StatusBarNotification).

The former core `toki.activeNotifications` flow refreshed in response to known signals. Android provides no general notification-removal callback for the owning app without notification listener access, so user dismissals, expirations, snoozes, and direct framework calls could leave the flow stale. The sample inspector calls `getActiveNotifications()` on demand and once per second while its screen is collecting state. Use the optional listener for callbacks from Android.

### Foreground notifications

Inside an app-owned `Service`, call `startForeground()` with the key that identifies the visible notification. Register the channel and declare the appropriate foreground service type and permissions in the app manifest. Start the service through Android before promoting it with Toki. Call `startForeground()` with the same key to replace the notification. Android removes it when the foreground service stops, or the service can use `ServiceCompat.stopForeground()` to leave the foreground.

```kotlin
val toki = Toki.getInstance()
toki.startForeground(
    service = this,
    key = "exports",
    notification = notification,
    foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
)
```

Each distinct service key retains its assigned ID across service stops and process recreation, with no automatic expiration. Prefer stable keys such as `"exports"` for a queue and use distinct keys for notifications that can coexist. Toki reserves untagged Android IDs in `0x60000000..0x6FFFFFFF` for foreground notifications from both integrations. If the app also posts untagged notifications directly, it must reserve that range for Toki.

For `CoroutineWorker`, use the main `toki` dependency and import `com.elianfabian.toki.workmanager.setForeground`. Call it from `doWork()` for the initial notification and progress updates. The app owns the worker and must declare its foreground service type on WorkManager's `SystemForegroundService` through manifest merging.

```kotlin
toki.setForeground(
    worker = this,
    notification = notification,
    foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
)
```

Each WorkRequest has its own ID across retries and process recreation. Toki removes the mapping when the request reaches a terminal state, or on a later use of the integration if the process exited before cleanup. Released IDs are never reassigned. WorkManager owns the visible notifications. [Long-running workers](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/long-running)

If several workers use `toki.setForeground()` in the same process and the current foreground owner stops, WorkManager promotes the remaining worker that most recently entered foreground mode. On Android 14 with WorkManager 2.10.5, the promoted notification can briefly disappear during this handoff. On Android 6.0 (API 23) and later, Toki checks for that removal and asks WorkManager to restore the latest notification with its original ID and service type. The worker can stay idle throughout the handoff. On Android 5.x, the system exposes no active-notification query, and the next call to `toki.setForeground()` republishes the notification.

For `dataSync`, declare `android.permission.FOREGROUND_SERVICE` and `android.permission.FOREGROUND_SERVICE_DATA_SYNC`. Add the following inside the application's manifest `<application>` element with the `tools` namespace declared on `<manifest>`.

```xml
<service
    android:name="androidx.work.impl.foreground.SystemForegroundService"
    android:foregroundServiceType="dataSync"
    tools:node="merge" />
```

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
val rankedNotifications = listener.rankedNotifications
```

The dependency declares the service in the app's manifest. Android binds it after the user grants **notification access** in Settings. `status` is a `StateFlow` with `AccessRequired`, `Disconnected`, and `Connected`. Use it to decide when to show the action to grant access. `activeNotifications` is a separate `StateFlow` that holds the latest list. Its value is `null` while the list is unavailable and empty when Android returns no active entries.

The listener can receive notifications from other apps. Filter the entries' `packageName` if the screen only needs notifications owned by your app. Android may limit which entries the service can see based on device or profile policy. The service supports API 21 and later where Android allows notification listeners. [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService)

`rankedNotifications` emits the active entries paired with Android's ranking in rank order. It updates when Android changes the ranking of existing notifications. An entry without ranking remains in the list after the ranked entries. The rank and interruption-filter match are available from API 21, and importance becomes available from API 24. A null list means the listener has no current snapshot. [Notification ranking](https://developer.android.com/reference/android/service/notification/NotificationListenerService.Ranking)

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

Android applies posting rules and any exemptions for every submission, including eligible media sessions and self-managed calls. Returning from `post` means the platform call returned. Use `getBlockReason` to explain settings for ordinary notifications.

Batch submission calls Android once per entry. If a call throws, the exception stops the batch and earlier entries may already be submitted. Repeated tag and ID pairs update the same notification in list order. Building a notification can create or update its PendingIntent tokens before submission. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager).

## Optional Settings extensions

Add `implementation(project(":toki-extensions"))` to use the Settings extensions from this checkout. The module uses ActivityProvider through JitPack and AndroidX App Startup. Import the extensions from `com.elianfabian.toki.extensions`.

```kotlin
val toki = Toki.getInstance()
toki.openAppNotificationSettings() // API 26+
toki.openChannelNotificationSettings(channelId = "messages") // API 26+
toki.openAppBubbleSettings() // API 29+
toki.openAllAppsNotificationSettings() // API 33+
toki.openAppNotificationPromotionSettings() // API 36+
```

Invoke them from a user action on the main thread. They use the resumed `ComponentActivity` supplied by ActivityProvider. A return value of `true` means Android accepted the launch. The extension returns `false` when the destination is unavailable, the activity cannot launch it, or a channel ID is blank. Refresh the settings on resume when the UI needs the updated values. [Android Settings reference](https://developer.android.com/reference/android/provider/Settings)

## Presentation and bubbles

Set `style = TokiMediaStyle(sessionToken = session.sessionToken, compactActionIndices = listOf(0, 1))` to attach playback controls to an app-owned media session. The compact view accepts up to three indices into the notification's visible actions. Set `decoratedCustomView = true` to wrap custom content views with media controls. For a framework builder, use `toAndroidMediaStyle()`. The overload taking `TokiRemotePlaybackInfo` requires API 34 and the privileged `MEDIA_CONTENT_CONTROL` permission. [Android media style](https://developer.android.com/reference/android/app/Notification.MediaStyle)

Set `foregroundServiceBehavior = TokiForegroundServiceBehavior.Immediate` or `Deferred` when building a notification to pass to your foreground service. Android applies this request on API 31+ and decides when deferral is possible. [Android foreground-service notification behavior](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder#setForegroundServiceBehavior(int))

`Notification.createTokiContentView(context, view)` inspects the collapsed, expanded or heads-up layout. It uses Android to generate the view on API 24+ and can return an existing layout on earlier devices. `getTokiContentViewTexts(context)` extracts text from supported decorated custom views. `toAndroidNotificationBuilder(context)` edits a copy of the notification on API 24+. [Android builder reference](https://developer.android.com/reference/android/app/Notification.Builder)

`createTokiStandardContentView(context, view)` renders the system-selected template on API 24+ while omitting custom view overrides.

`TokiCustomViews.applyDecoratedStyleToAndroidNotificationCompatBuilder(builder)` installs a decorated style and its views on an existing AndroidX builder. For framework styles, `buildTokiNotification(builder)` attaches and builds a style. Omit the builder to reuse its existing attachment. Android reports an error if the style has no builder. [Android style reference](https://developer.android.com/reference/android/app/Notification.Style)

Use `toAndroidNotificationCompatBuilder(context)` on a Toki draft or an existing Android notification to edit it with AndroidX. When importing an existing notification, AndroidX reconstructs the styles and metadata it recognizes. Use the framework builder to edit native styles and fields such as metric style and newer action hints. `withAdditionalExtras(bundle)` copies a draft and merges app metadata. Big text, big picture and inbox styles convert to typed framework and AndroidX styles.

The explicit notification and action conversion overloads accept app-supplied Android or AndroidX extenders. Toki applies the extender after its own options. Framework notification extenders require API 24 to recover the builder. AndroidX conversion uses the features supported by AndroidX. [Framework notification extenders](https://developer.android.com/reference/android/app/Notification.Extender)

`TokiNotificationStyle.toAndroidStyle(context)` returns the framework template when supported. Use `applyToAndroidNotificationCompatBuilder(context, builder)` for AndroidX fallbacks. For legacy collapsed layouts use `TokiCustomViews.legacyCollapsed`. Use `withAndroidFlags(mask, enabled)` to change flag bits on a copy of an Android notification. Android still determines which flags apply when posting.

On API 28+, `withTokiExpandedText(context, title, summary)` edits the expanded headings of a recovered big-text, big-picture or inbox notification. `getTokiCallStyle(context)` reconstructs call styles from complete Android or AndroidX metadata, including the original control tokens. The notification snapshot's `legacyMetadata` reads archived AndroidX grouping and per-action extras.

`copy(people = emptyList())` clears people associated with the whole draft. `limitToAndroidXNotificationLength()` applies AndroidX's text limit before rendering a preview. The framework can shorten the text further. To obtain a large-icon bitmap with AndroidX sizing, use `toAndroidLargeIconBitmap(context)`. [AndroidX large-icon sizing](https://developer.android.com/reference/androidx/core/app/NotificationCompat#reduceLargeIconSize(android.content.Context,android.graphics.Bitmap))

Use `toAndroidActionBuilder()` or `toAndroidActionCompatBuilder()` to edit existing actions while retaining data-only inputs. Use `writeTokiNotificationToParcel`, `readTokiNotification`, `writeTokiPendingIntentToParcel` and `readTokiPendingIntent` when working with Android's parcel formats. `readTokiMessages(bundles, context)` decodes framework messaging extras on API 30+.

`TokiMessagingStyle.toAndroidMessagingExtras(context)` and `Bundle.toTokiMessagingStyle()` convert conversation metadata through AndroidX's extras format.

`sendTokiPendingIntentOrThrow()` propagates Android's cancellation exception for callers that prefer exceptions to a typed send result.

`createTokiPendingIntentCancellation(message, cause)` gives adapters the same cancellation exception type as Android. Both arguments are optional.

`createTokiAndroidNotification(extras)` creates an empty framework object for inspecting metadata. It copies the supplied bundle. Use a complete `TokiNotification` draft when publishing.

Use `withOverrideGroupKey(groupKey)` on a `TokiStatusBarNotification` to regroup a local copy of the entry on API 24+. `writeToAndroidParcel(parcel)` and `readTokiStatusBarNotification()` use the framework parcel format.

Set `people`, `shortcutId` and `locusId` on `TokiNotification` to associate metadata with the whole notification. Before API 28 Android retains only person URIs. The shortcut ID is available from API 26 and the locus ID from API 29. A bubble uses the same shortcut ID as the notification. Set it on the bubble and optionally repeat the same ID on the notification.

If you already have a `ShortcutInfoCompat`, pass it as `shortcut` to reuse its ID and default locus. Toki keeps the notification's title and any explicit `locusId`. Publish the shortcut separately when the conversation needs system surfaces such as bubbles.

Use `TokiBubble.desiredHeightResId` for a dimension resource and `TokiBubble.onDismiss` for bubble dismissal. Read the actual bubble metadata on a built or posted notification with `getTokiBubbleMetadata(context)`.

`TokiBubbleSnapshot` converts to and from framework and AndroidX metadata. Shortcut-only targets require API 30. AndroidX metadata carries the common appearance options. The framework conversion can also restore the suppression preference on API 31+.

On API 31+, set `suppressible = true` on either bubble model to let Android hide the floating bubble while the app shows the same content. Use a notification `locusId` that matches the activity's `setLocusContext(...)`. The notification can still appear in the shade. [Android bubble suppression](https://developer.android.com/reference/android/app/Notification.BubbleMetadata.Builder#setSuppressableBubble(boolean))

On API 37+, set `projected = TokiProjectedOptions(open = projectedTarget)` to specify what happens when the user taps the notification on a projected device. Use the notification's ordinary `open` target for the phone. The snapshot exposes the projected target as `projectedOpen`. [Android projection options](https://developer.android.com/reference/android/app/Notification.ProjectedExtender)

On API 37+, `bridgedMetadata` in a notification snapshot identifies the source device, originating package, channel and app icon when Android provides them. The metadata model converts to and from the framework type for authorized integrations. Publishing bridged notifications requires system authorization. [Android bridge metadata](https://developer.android.com/reference/android/app/Notification.BridgedNotificationMetadata)

To show segmented progress, set `style = TokiProgressStyle(value = 60, segments = listOf(TokiProgressStyle.Segment(length = 40), TokiProgressStyle.Segment(length = 60)))`. Add points for milestones and optional start, end and tracker icons. Null `value` selects indeterminate progress. The style uses the segment total as the maximum, or 100 when segments are omitted. Android 16 uses the native presentation. Earlier versions get a standard progress bar. Use `TokiStyleWithProgress(template = ..., progress = ...)` to combine an expanded template with an ordinary progress bar.

For an ongoing notification, `requestPromotedOngoing = true` asks Android for promoted presentation. Set `ongoing = true` separately and use `shortCriticalText` for concise status text. App access from `canPostPromotedNotifications()`, the notification's characteristics and the final presentation are separate decisions. [ProgressStyle](https://developer.android.com/reference/androidx/core/app/NotificationCompat.ProgressStyle) · [Live updates](https://developer.android.com/develop/ui/views/notifications/live-update)

Use `hasSummarizedContent` when the notification contains summarized content. Android carries the marker on API 36.1+. The snapshot reports null on earlier devices. [Android notification builder](https://developer.android.com/reference/android/app/Notification.Builder#setHasSummarizedContent(boolean))

From API 37, set `semanticStyle` on progress points and segments to supply a semantic color for promoted progress. An explicit color takes precedence. Toki applies the semantic style when it builds the notification or when you call `toAndroidProgressStyle(context)`. The AndroidX Core 1.17 conversion carries the ordinary progress fields. [Android progress point options](https://developer.android.com/reference/android/app/Notification.ProgressStyle.Point#setSemanticStyle(int))

Set `style = TokiMetricStyle(metrics = ...)` to show values such as a distance, a time or a countdown on API 37+. The first metric is critical by default. Set `criticalMetricIndex = null` to omit the critical selection. Android may use the critical metric on compact surfaces. Timers and stopwatches can use a wall-clock instant, an elapsed realtime timestamp or a paused duration. Keep the notification title and text meaningful for earlier Android versions. [Android MetricStyle](https://developer.android.com/reference/android/app/Notification.MetricStyle)

Set `ongoing`, `category`, `color`, `subtext`, and `largeIcon` alongside any style. `category` accepts Android category strings such as `Notification.CATEGORY_MESSAGE`. `color` is a packed ARGB accent color. `largeIcon` accepts a `TokiIcon` and uses a bitmap on API 21–22. The system controls how these hints appear on each device.

Use `sortKey` to influence ordering within the app, `localOnly = true` to hint that a post should stay on the current device, and `extras` to carry app metadata under app-specific keys. On API 26+, `badgeIconType` selects a launcher badge icon and `settingsText` labels the notification preferences link when the app handles `Notification.INTENT_CATEGORY_NOTIFICATION_PREFERENCES`. [NotificationCompat.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

Set `smallIconLevel` when `smallIcon` points to a level-list drawable. An optional `smallIconOverride` accepts a `TokiIcon` on API 23+. API 21–22 use the resource and its level. `contentInfo` supplies auxiliary text to legacy templates. Use `subtext` for modern templates. [NotificationCompat.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

Set `time = TokiNotificationTime(epochMillis = deadline, display = TokiTimeDisplay.CountDown)` for a countdown. API 21–23 show the deadline as a timestamp. `CountUp` uses the time as its start, `Timestamp` shows the event time and `Hidden` keeps the timestamp without displaying it. Omit `time` to use Android's defaults. `number` supplies the item count used by system surfaces that support it. `colorized = true` requests background colorization on API 26+, subject to the system's notification rules. [NotificationCompat.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

Choose one `style` on a `TokiNotification`. Use `TokiBigTextStyle(text = details, expandedTitle = title, summary = summary)`, `TokiBigPictureStyle(picture = icon)`, `TokiInboxStyle(lines = updates)`, or `TokiMessagingStyle(...)`. `style = null` keeps the standard template. Replace `expandedText = details` with `style = TokiBigTextStyle(text = details)` and pass a former `messagingStyle` value as `style`. Use `style.toAndroidStyleCompat(context)` with an AndroidX builder.

Big Picture accepts a `TokiIcon`. Before API 31, Toki loads it as a bitmap. The collapsed preview and accessibility description apply on API 31+. Set `expandedLargeIcon` to override the large icon in the expanded view or `hideLargeIconWhenExpanded = true` to hide it. [BigPictureStyle](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BigPictureStyle).

Set `expiresAfter = 30.seconds` on `TokiNotification` to let Android remove the posted entry after 30 seconds on API 26+. Import `kotlin.time.Duration.Companion.seconds`. Omit the option to leave expiry unset. API 21–25 post the entry without automatic expiry. Durations must be finite and at least one millisecond.

Use `TokiNotification.group` to group entries in the notification shade. Give the children and summary the same group key, and publish each with its own notification key or ID. Apply `TokiGroupAlertBehavior.Summary` to children when only the summary should alert.

```kotlin
val group = TokiNotificationGroup(key = "downloads", alertBehavior = TokiGroupAlertBehavior.Summary)
val child = TokiNotification(
    channelId = "downloads",
    smallIcon = R.drawable.ic_download,
    title = "report.pdf",
    group = group,
)
val summary = child.copy(title = "Downloads", group = group.copy(isSummary = true))

toki.post("downloads/report.pdf", child)
toki.post("downloads/summary", summary)
```

When migrating existing `TokiNotification` constructor or `copy()` calls, move `groupKey`, `groupSummary`, and `groupAlertBehavior` into `TokiNotificationGroup(key = ..., isSummary = ..., alertBehavior = ...)`. Use `group = null` for an ungrouped notification. `sortKey` remains a separate option so it can also be used on ungrouped notifications.

Set `autoCancel = true` alongside an open target to clear a reminder when the user taps it. Use `silent` for a quiet entry and `visibility` plus an optional `publicVersion` to provide lock-screen content.

Create participants with `TokiPerson`. The local participant needs a name. A message with a null sender represents a message from that participant. Existing AndroidX `Person` values can be migrated with `toTokiPerson()`. Use `toAndroidPersonCompat(context)` for AndroidX interop or `toAndroidPerson(context)` for the framework type on API 28+. Use `toAndroidPersonCompatBuilder(context)` or `toAndroidPersonBuilder(context)` to edit the converted values. `TokiPerson.toBundle(context)` and `TokiPerson.fromBundle(bundle)` use the AndroidX bundle format.

Bubbles and people share `TokiIcon`. The supported sources are drawable resources, bitmaps, encoded image bytes and content or file URIs. `Bitmap` and `ContentUri` accept `adaptive = true`. Pass `TokiIcon.Tint(color = color)` for a fixed tint or `TokiIcon.Tint(colors = colors, mode = mode)` for a stateful tint and blend mode.

Use `TokiIcon.fromAndroidIcon(icon = existingIcon)` to import an existing `IconCompat`. Convert framework icons first with `IconCompat.createFromIcon(context, frameworkIcon)`. `toAndroidIcon(context)` produces a framework icon on API 23+. `toAndroidIconCompat(context)` works with AndroidX shortcuts. A shortcut's resource icon must belong to the app publishing the shortcut. For adaptive URI icons, callers must give the rendering context access to the image. Toki resolves these URIs when building native messaging or bubbles on API 28–29, where the platform needs an adaptive bitmap. Icon bundles use AndroidX's format and can be read with `TokiIcon.fromBundle(bundle)`.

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

On API 30+, use `bubble = TokiShortcutBubble(shortcutId = shortcutId)` to use the activity and icon from the published shortcut. On API 26–29, the notification still carries the shortcut ID.

Set `TokiMessage.attachment` to a `TokiMessageAttachment(mimeType = "image/png", uri = imageUri)` and supply fallback text. The system needs read access to the URI. Use `historicMessages` for earlier context and `TokiMessage.extras` for app metadata such as a message ID. The native messaging template supports attachments from API 24 and history from API 26. The exact presentation depends on the device and MIME type. [Message attachments](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle.Message#setData(java.lang.String,android.net.Uri)).

### Updating chat messages

**Concurrent updates.** Two callbacks can see the same earlier notification, even when called in succession. For a chat that receives a burst of messages, read its complete ordered history from the app and post that snapshot. The callback below suits a single update to the currently displayed conversation.

Use the `post` overload with a callback when the next notification can reuse content that is already active. The callback receives the current entry for the same tag and ID, or null when the entry or snapshot is unavailable. In this example `notice` supplies the notification settings and `initialStyle` supplies the conversation when there is no readable messaging style.

```kotlin
import com.elianfabian.toki.getMessagingStyle

val incoming = TokiMessage(text = newText, timestamp = receivedAtMillis, sender = ada)

toki.post(key = "chat/ada") { active ->
    val style = active?.notification?.getMessagingStyle() ?: initialStyle
    notice.copy(text = incoming.text, style = style.copy(messages = style.messages + incoming))
}
```

Keep the text, senders and timestamps of earlier messages stable so Android can reuse their rows and animate the incoming message. The visible transition depends on System UI. This overload reuses the active snapshot, which can still show an earlier version while Android processes a post. For messages arriving in bursts, build the complete ordered list from the app's chat history. [Recorded comparison and sample](research.md#recorded-app-comparison).

Call `getMessagingStyle()` on a `TokiNotification` to access its configured messaging style, or on an Android `Notification` to extract the messages, history, attachments and extras from the snapshot. An absent style returns null. A native message with a missing text value is read as empty text. Use `toAndroidMessagingStyleCompat(context)` to pass a Toki style to an AndroidX builder. [Sample message and attachment](../../sample/src/main/java/com/elianfabian/toki/sample/SampleNotifications.kt).

Use `toAndroidMessagingStyle(context)` and `toTokiMessagingStyle(context)` with a framework builder on API 24+. API 24–25 carry the current messages. Historical messages and message extras are available from API 26. Full Android person metadata and explicit grouping are available from API 28. [Framework messaging style](https://developer.android.com/reference/android/app/Notification.MessagingStyle).

An existing deep link or explicit intent can be used directly with `TokiTarget.activity(intent)` or `TokiTarget.broadcast(intent)`. The URI can distinguish conversations, and the intent action can distinguish commands. The posting key and button label do not participate in Android's token matching. Android ignores extras when matching tokens. Give independent buttons distinct intent identities or stable request codes. For an existing token, use `TokiTarget.pendingIntent(token)`. A reply token supplied by the app must allow Android to insert the reply.

Managed targets accept `TokiPendingIntentOptions` to keep, update or replace a matching token and to request one-shot delivery. Replacement cancels the previous token, including references already attached to notifications. The default updates its payload. Use `toAndroidPendingIntent(context)` to resolve a target outside a notification, and `findAndroidPendingIntent(context)` or `cancelPendingIntent(context)` to act on an existing token. Use `forReply = true` to select the same mutable identity as a direct-reply action. `PendingIntent.toTokiPendingIntentSnapshot()` reads the Android creator and sender, plus the operation kind and mutability on API 31+.

`PendingIntent.sendTokiPendingIntent()` returns `Submitted` when Android accepts the request and `Canceled` when the token is invalid or consumed. Supply `onFinished` to receive Android's delivery result. The overload accepting a context and fill-in intent supports the broadcast receiver permission and, from API 23, send options. [AndroidX PendingIntentCompat](https://developer.android.com/reference/androidx/core/app/PendingIntentCompat)

`TokiAction` accepts a `TokiIcon`, a `TokiSemanticAction`, generated-reply and UI hints, and metadata in `extras`. Set `isContextual = true` with an icon to supply a contextual action. `authenticationRequired = true` requires unlocking from API 31. Android decides which hints and action visuals to display. [NotificationCompat.Action.Builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.Builder).

For a typed button in an existing builder, use `button.toAndroidAction(context, key = key, id = id, occurrence = 0)` or its AndroidX equivalent `toAndroidActionCompat`. Use the same key and numeric ID as the notification. Increment the zero-based occurrence for repeated action IDs, just as Toki does when building the whole notification. Low-level targets also support the overloads that take only a context. Both action types can be read via `toTokiActionSnapshot()`. A notification also exposes `getTokiContextualActions()` and `findTokiReplyAction()` to find its contextual controls and direct-reply target.

On API 37+, visible and wearable actions can specify `emphasisHint`, `styleHint` and the `Play`, `Pause` or `Stop` semantics. These options require the framework action conversion. Indices of custom actions can change when Android inserts call controls. Toki keeps the custom action's inputs and hints together. [Android action builder](https://developer.android.com/reference/android/app/Notification.Action.Builder)

Use `TokiTextInput` for free-form text, preset choices or MIME-typed data. Keep the existing `input` field for a single reply, or use `inputs` for additional fields with distinct result keys. Phone inline text reply starts at API 24, native data-only fields at API 26, and editing preset choices at API 29. Set `remoteInputHistory` to show recent replies while the conversation updates. [RemoteInput.Builder](https://developer.android.com/reference/androidx/core/app/RemoteInput.Builder).

Use `getTokiTextResults()` to read every text reply in an intent, or `getTokiInputResults(resultKeys)` to read text and MIME-typed data for specific fields. `addTokiInputResults(inputs, results)` writes multiple fields and preserves replies already stored under other keys.

In the receiver, call `intent.getTokiInputResult(resultKey)` for the text and MIME-to-URI map. `intent.getTokiInputSource()` reports whether the user picked a preset choice. For tests or integrations, `addTokiInputResult(input, result)` and `setTokiInputSource(source)` write the same transport format. [RemoteInput](https://developer.android.com/reference/androidx/core/app/RemoteInput).

Use `invisibleActions` for actions published to surfaces such as Android Auto. AndroidX's invisible-action format uses resource icons and text inputs, and carries its own subset of action metadata. The snapshot extensions `getTokiActions()` and `getTokiInvisibleActions()` read the visible and invisible actions from an Android notification. Set `allowSystemGeneratedContextualActions = false` to disable system-generated actions from API 29.

## Migration notes

### Migrating from the prototype

Recompile callers against the new notification constructor. Pass ordinary progress, segmented progress and metrics through `style`. Use `TokiStyleWithProgress` when an expanded template also needs a progress bar. Pass both activity and shortcut bubbles through `bubble`. Replace `withoutPeople()` with `copy(people = emptyList())`. Remove the old WorkManager module dependency and keep the existing `com.elianfabian.toki.workmanager.setForeground` import.

### Migrating existing targets

Earlier versions posted under the tag `toki/<key>`. Use `cancelNative("toki/$key", id)` to remove an older entry before reposting under the current tag. Use ID 1 for entries posted with the default ID.

Import `com.elianfabian.toki.toAndroidNotification` and call `spec.toAndroidNotification()` to obtain an Android notification. Use the same key with `post` and `cancel`. Read `getActiveNotifications()` to inspect current entries on API 23+. To explain notification settings, call `getBlockReason(channelId)` once the channel is registered.

When upgrading from the prototype that assigned codes automatically, give each independent target a distinct intent identity or a stable request code. The prototype used negative codes, so choosing nonnegative codes for new targets avoids collisions with its outstanding tokens. Reposting under the original string key replaces the visible entry with the new targets. Toki no longer reads or writes the old routing database.

## Platform and AndroidX coverage

The framework coverage tracker uses SDK 37.2 metadata. AndroidX features below refer to the project's pinned Core 1.17.0. Device version, target SDK and AndroidX artifact version are separate constraints. Building Toki requires SDK 37.0, and its AAR supports consumers compiling against SDK 36. For later native builders, compile against the SDK that declares them and guard calls on the device. [Framework coverage tracker](coverage/platform.md), [version-by-version research](research.md), [AndroidX Core releases](https://developer.android.com/jetpack/androidx/releases/core).

| Device API | Public route and boundary |
| --- | --- |
| 21–22 | Post and cancel by exact tag and ID. Use the compat builder for grouping, summaries, big text, pictures, inbox, progress, categories, visibility and actions. `getActiveNotifications()` returns `Unsupported`. |
| 23–25 | Inspect active entries from 23. Phone inline reply and native messaging presentation arrive in 24. Set content and an ordinary open target for older devices. Use compat grouping and legacy priority below 26. |
| 26–28 | Register channels individually or in batches, inspect and delete channels and groups from 26, and diagnose a blocked group from 28. Native posting accepts channels the app registered itself. |
| 29–32 | The compat builder accepts bubbles, shortcuts, people, messaging and call styles. The app owns shortcuts and conversation metadata. Notification delegation uses the manager's package-specific operations. Managed reply targets use explicit receivers and select mutability for the device. |
| 33–35 | Diagnose ordinary notification permission on 33+. The UI owns permission requests. Full-screen access on 34+, policies for foreground services, media exemptions and user-controlled interruption settings have separate system rules. Configure presentation through the builder or submit a native notification. |
| 36 and 36.1 | Core 1.17.0 exposes `NotificationCompat.ProgressStyle`, a promotion request on the builder and a promotion capability check on `NotificationManagerCompat`. Include a readable progress fallback. Native 36.1 additions require a minor-SDK guard. Submission and promotion are distinct outcomes. |
| 37+ | Framework actions carry emphasis and visual hints and support media playback semantics. Progress points and segments accept semantic styles. Android decides how to present these hints. |
| 37 and 37.1 | A consumer can construct native `Notification.MetricStyle`, action presentation hints or bridged metadata and pass the resulting notification to `post`. Core 1.17.0 has no MetricStyle wrapper. The published 37.1 diff introduces no new notification-manager or notification-style API. [Android metric style](https://developer.android.com/develop/ui/views/notifications/metric-style), [37.1 API diff](https://developer.android.com/sdk/api_diff/37.1/changes/changes-summary). |

Supply presentation options to the `TokiNotification(...)` constructor. To update progress, post a copy of the notification with the same key and ID. Use `TokiProgress.Indeterminate` for an unknown total and `style = null` to remove the indicator. For additional AndroidX features, configure your own `NotificationCompat.Builder` and pass the result of `build()` to `postNative`. Use `cancel(key, id = id)` to cancel a post with a custom ID.

Notification delegation, listener access, Do Not Disturb and automatic Zen rules remain available through the platform. The app can also interact directly with channel groups or settings. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager), [NotificationManagerCompat](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat).
