# TokiNotifications public API proposal

The [compiled public prototype](public-api.md) documents the current API and compatibility boundaries.

**Kotlin design draft · Android API 21–37.1 · November 26, 2026**

Create a `TokiNotification` with its channel and content, then pass it to the publisher alongside a string key. Supply intent targets for notification interactions. A service, Firebase callback or existing notification pipeline can also ask Toki to build an Android `Notification` for it to publish. The interfaces below are proposed contracts. Platform behavior and version boundaries are documented in the [research](research.md) and [SDK index](sdk-index.md).

**Naming.** Prefix public top-level library types with `Toki`, for example `TokiChannelSpec`, `TokiChatMessage` and `Toki.BlockReason`. Members stay short (`toki.post`, `actions`, `onDismiss`). Nested cases inherit the namespace (`TokiImportance.High`). Android and AndroidX types retain their native names, and the app chooses its own domain names such as `ChatNotice`.

## Posting an ordinary notification

```kotlin
val downloads = TokiChannelSpec(
    id = "downloads",
    name = context.getText(R.string.downloads),
    importance = TokiImportance.Low,
)

val ready = TokiNotification(
    channelId = downloads.id,
    smallIcon = R.drawable.ic_download,
    title = "Map available offline",
    open = TokiTarget.activity(openMapIntent, requestCode = map.openRequestCode),
)
val key = "download/84"
toki.post(key, ready)
toki.cancel(key)
```

The current publisher is `com.elianfabian.toki.Toki`. Examples in this design draft use `toki` for the proposed publisher. AndroidX App Startup supplies its application context. A nonblank posting key addresses one notification within the app. Reuse that key to replace download progress with a completion notification. Constructing the content has no posting or channel-registration side effects.

The prototype accepts `TokiNotification(channelId, smallIcon, title, …)` and an existing Android `Notification`. It includes `TokiChannel`, intent targets, action buttons, direct reply and dismissal. Richer channel specs, styles, service ID resolution and post modes below describe the wider proposal. [Current notification types](../../toki/src/main/java/com/elianfabian/toki/TokiNotification.kt), [current publisher](../../toki/src/main/java/com/elianfabian/toki/Toki.kt).

## Channels, channel groups and user settings

A channel spec holds a stable ID, localized labels and the app’s initial alert policy. Use one channel per preference the user should be able to change independently. A chat app might offer an audible **Messages** channel and a quiet **Connection status** channel. A channel group organizes those preferences in Settings. A notification group controls which entries appear together in the shade.

```kotlin
val bluetooth = TokiChannelGroupSpec(id = "bluetooth", name = context.getText(R.string.bluetooth))
val messages = TokiChannelSpec(
    id = "bluetooth.messages",
    name = context.getText(R.string.messages),
    description = context.getString(R.string.messages_description),
    importance = TokiImportance.High,
    group = bluetooth,
    showBadge = true,
)
val connection = TokiChannelSpec(
    id = "bluetooth.connection",
    name = context.getText(R.string.connection_status),
    importance = TokiImportance.Low,
    group = bluetooth,
    sound = TokiChannelSound.Silent,
    vibration = TokiChannelVibration.Off,
    showBadge = false,
)

// Optional eager registration, for example when the user enables Bluetooth chat.
toki.channels.register(messages, connection)
```

The channel declarations have these types and defaults.

```kotlin
data class TokiChannelGroupSpec(
    val id: String,
    val name: CharSequence,
    val description: String? = null,
)

data class TokiChannelSpec(
    val id: String,
    val name: CharSequence,
    val importance: TokiImportance = TokiImportance.Default,
    val description: String? = null,
    val group: TokiChannelGroupSpec? = null,
    val sound: TokiChannelSound = TokiChannelSound.Default,
    val vibration: TokiChannelVibration = TokiChannelVibration.Default,
    val lights: TokiChannelLights = TokiChannelLights.Default,
    val showBadge: Boolean = true,
    val lockscreenVisibility: TokiVisibility? = null,
)
```

A null lock-screen visibility leaves the platform default. `TokiChannelLights` supports default, off or a color. Group and channel IDs must be stable across localization, and changing the group requires an explicit channel migration strategy.

| Channel surface | Proposed contract |
| --- | --- |
| `TokiChannelGroupSpec(id, name, description = null)` | IDs are nonempty, stable strings. Recreate specs with current localized labels when the locale changes. A group description is applied on supported versions. |
| `TokiChannelSpec(id, name, importance, …)` | Optional description, group, sound, vibration, lights, badge and lock-screen visibility. `TokiImportance` has `Min`, `Low`, `Default` and `High`; a blocked channel is an observed state. `TokiChannelSound` supports the channel default, silence or a custom URI with optional audio attributes. `TokiChannelVibration` supports the channel default, off or a pattern. |
| `channels.register(vararg specs)` and `channels.registerGroup(group)` | Validate IDs and conflicting declarations in the batch first. Register referenced groups before channels. Repeating a registration is safe, including retrying after partial failure. Explicit registration lets the app control timing for older target SDKs. |
| `channels.snapshot(): Toki.ChannelCatalog` | `Unsupported` below API 26. Otherwise return the app’s current channels and groups indexed by ID, including channels created outside Toki. Expose current name, importance, sound, vibration, group membership and other available settings. Unknown or unsupported observations are distinguishable from disabled values. Include platform channel/group objects for advanced callers on supported versions. |
| `channels.settingsIntent(channelId: String? = null): Intent?` | Return an intent for the channel settings page on 26+ when that channel exists. Otherwise fall back to app notification settings or the app details page. Return null if no destination resolves. The UI chooses when to launch it. |
| `channels.deleteChannel(id)` and `channels.deleteGroup(id)` | Explicit administrative operations, idempotent for missing IDs and no-ops below 26. Deleting a native group also deletes its member channels. Recreating a deleted channel with the same ID can restore its old settings. Deletion is unsuitable for resetting preferences. |

A settings screen can distinguish “silent” from “blocked”. For example, if the user lowers Messages to low importance, posts may still appear. Read the current channel settings when the screen resumes. Launch the settings intent only in response to the user's tap.

```kotlin
when (val catalog = toki.channels.snapshot()) {
    Toki.ChannelCatalog.Unsupported -> showAppNotificationPreferences()
    is Toki.ChannelCatalog.Available -> {
        val current = catalog.channels[messages.id]
        showChannelPreferences(current, toki.availability(messages))
    }
}

fun onManageMessagesClicked(activity: Activity) {
    toki.channels.settingsIntent(messages.id)?.let(activity::startActivity)
}
```

**Defaults versus effective behavior.** Registration can update the localized name and description. On 26+, Android applies its channel update rules and users can override behavior in Settings. Toki never deletes or changes an ID to force a new importance, sound or group assignment. On 21–25, registration has no native side effect. Posting uses the spec to set per-notification priority (`Min → MIN`, `Low → LOW`, `Default → DEFAULT`, `High → HIGH`) and compatible sound, vibration and lights. With default alert settings, low and minimum channels are quiet. Badges and channel-level controls depend on platform support. [Android channel management](https://developer.android.com/develop/ui/views/notifications/channels), [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager).

**A channel per conversation** is a separate opt-in from showing chat messages. For an app that already publishes long-lived shortcuts, allow `messages.conversationChannel(id, name, shortcutId)` to derive a child spec. On API 30+ ensure the parent exists first and associate the child with the parent channel and shortcut. On earlier versions use the parent for posting and diagnostics. Toki leaves shortcut creation, people and contact lifecycle with the app. A single shared Messages channel is sufficient for the basic chat example. [Conversation notifications](https://developer.android.com/develop/ui/views/notifications/conversations).

## Posting, inspection and identity

### Posting an existing Android notification

Native operations accept Android notification objects and address entries by their exact Android tag and ID.

```kotlin
// Signatures on toki
fun postNative(tag: String?, id: Int, notification: android.app.Notification,
         mode: TokiPostMode = TokiPostMode.Upsert): Toki.PostResult
```

Toki passes keys directly as Android tags and defaults to ID 1 for `post`. For example, `toki.postNative(tag = "chat/42", id = 1, notification = builder.build())` submits the fully configured notification with that tag and ID. Use `toki.postNative(tag = null, id = 2, notification = builder.build())` to replace a legacy entry posted with `notify(2, …)`. The caller prepares the channel named in the object on API 26+. Toki forwards the supplied Android object as built, including its style, actions and intents. It cannot recover the original string resources or reconstruct that object's content after a language change.

### Operations and results

| Operation | Contract |
| --- | --- |
| `post(key: String, notification: TokiNotification, mode = TokiPostMode.Upsert): Toki.PostResult` | Build the notification for the current device using its channel ID and submit under the supplied key. Reusing the key replaces an active entry. After dismissal an upsert may create a new one. |
| `post(key, notification, mode = TokiPostMode.Upsert): Toki.PostResult` | Submit an app-built Android notification. The caller prepares its channel. Use `postNative` for existing entries. |
| `TokiNotification.toAndroidNotification(): android.app.Notification` | Build each managed interaction using its intent and optional request code. A service or external publisher can submit the returned Android notification directly. |
| `getActiveNotifications(): Toki.ActiveNotifications` | Return a snapshot of status bar entries on API 23+, or `Unsupported` on API 21–22. Each entry contains its exact Android tag and ID. |
| `cancel(key)` | Cancel that exact entry. Repeating a cancellation is safe. App cancellation does not invoke the dismissal target. |
| `availability(channel): TokiAvailability` | Read-only snapshot for an ordinary post. Check runtime permission on 33+, global enablement, channel existence/importance on 26+ and group blocking on 28+. Return the first known reason in that order. Distinguish `ChannelMissing` from a block. Recheck after returning from Settings. |
| `resolveNotificationId(key): Int` | Return a stable, positive integer for native untagged operations. The service example below describes declaration and dynamic allocation. |

`TokiPostMode.IfActive` handles passive refresh. Report `Skipped(Absent)` or `Skipped(PresenceUnknown)` when existence cannot be established. Even on 23+ a dismissal can race the check and submit: Android has no atomic update-only operation. The proposed passive mode would distinguish `Submitted` from `Skipped(reason)`. The current settings query `getBlockReason(channelId)` is independent of submission. A posted chat may also return `Cancelled` when its list is empty. Validate input before issuing platform calls. Invalid spec combinations, duplicate action IDs and a missing icon produce descriptive programming errors. Unexpected platform failures retain their cause. A successful submission is not a display receipt.

A string key maps to an exact native pair, for example `"chat/42" → ("chat/42", 1)`. The integer resolver uses a separate persistent mapping because `startForeground` requires an untagged integer. An untagged entry has a null `tag` in the active snapshot. A channel ID, channel group ID, shade group key and notification key can have identical text and still have independent meanings.

For a settings screen, surface `Ready`, `Unknown`, `PermissionRequired`, `AppBlocked`, `ChannelMissing`, `ChannelBlocked` or `GroupBlocked`. An unknown preflight permits an ordinary post attempt. The permission result indicates the observed grant state and cannot infer whether another prompt will be shown. The app can use YuruPermissions or Android’s activity-result contract to request permission in context. An ordinary notification uses the channel ID the app supplies. Foreground services can obtain the platform notification with `toAndroidNotification()`. Android checks eligibility and platform exemptions when the notification is submitted. [Notification permission](https://developer.android.com/develop/ui/views/notifications/notification-permission).

## Content, styles and grouping

### Changes to the app language

Automatic observation and refresh are tracked as a [pending feature request](feature-requests.md#automatic-refresh-when-the-app-language-changes). The design below describes the proposed behavior.

Use the **effective app locale** for app-authored strings. It can differ from the device locale. Resolve titles, button labels, input prompts and formatted quantities when building or rebuilding a notification. A resolved `CharSequence` is a snapshot. Changing the language does not ask Android to call the original builder again. The OS controls the language of its own UI. [Per-app languages](https://developer.android.com/guide/topics/resources/app-languages), [updating a notification](https://developer.android.com/develop/ui/views/notifications/build-notification).

| Content | Proposed default on a locale change |
| --- | --- |
| Channel and channel-group names and descriptions | Recreate the app-owned specs from the newly localized context and register them under their existing IDs. Do this when the app applies a locale change and reconcile on startup for changes made while it was closed. This updates the labels in Settings and preserves user choices. [NotificationChannel](https://developer.android.com/reference/android/app/NotificationChannel) |
| New posts and normal updates | Render using the current locale. For reusable labels and prompts, prefer `labelRes` and `promptRes`; Toki retains those IDs until rendering. Literal labels or strings resolved during startup retain the supplied value. |
| Active live status, progress and chat controls | Refresh app-authored text when the owner can rebuild the current state. Reuse the same native identity, keep timestamps and progress, and request a silent update. For ordinary posts use `TokiPostMode.IfActive` or `TokiConversationUpdate.PassiveRefresh`. Skip if presence is unknown on 21–22. The service owner refreshes its own foreground notification under its untagged service ID. |
| Historical alerts, dismissed entries and user content | Leave historical alerts as delivered by default. Preserve sender names and message bodies verbatim even when rebuilding a chat's controls. A language change alone should never deliberately reopen a dismissed chat. Android's check-and-post race still applies. |

**Standalone locale handling.** Toki uses the host app’s effective resource configuration. The app owns the language preference. At startup and on each post, Toki obtains a fresh language-aware context from the application context. For AndroidX per-app languages, use `ContextCompat.getContextForLanguage` where applicable. Resolve string resources, plurals and action prompts through that context. [AndroidX language-aware context](https://developer.android.com/reference/androidx/core/content/ContextCompat#getContextForLanguage(android.content.Context)).

Register one application-level configuration callback per process. A callback prompts Toki to read the effective resource locales again. Compare their ordered language tags with the previous snapshot: API 24+ supports the whole list, and API 21–23 applies the first locale. A rotation or a system-language change that leaves the app's effective list unchanged produces no language refresh. Coalesce successive changes and serialize refresh work so an older render cannot win. On cold start, reconcile once when the app registers its refresh handler. [Configuration callbacks](https://developer.android.com/reference/android/content/ComponentCallbacks#onConfigurationChanged(android.content.res.Configuration)).

Apps that scope language to a custom context can supply a generic `localizedContext: (Context) -> Context` provider. If their language setter changes only that private state, it calls `toki.invalidateLocales()` after applying the change. This triggers the same comparison using the supplied provider. The standard Android path requires no app-side observer.

```kotlin
// Called during application startup.
toki.onLocaleRefresh { localized ->
    val downloads = downloadChannel(localized)
    toki.channels.register(downloads)
    for (job in downloadsRepository.activeJobs()) {
        val refreshed = TokiNotification(
            channelId = downloads.id,
            smallIcon = R.drawable.ic_download,
            title = localized.getText(R.string.downloading_map),
            text = localized.getString(R.string.download_progress, job.completed, job.total),
            silent = true,
        )
        toki.post("download/${job.id}", refreshed, mode = TokiPostMode.IfActive)
    }
}
```

The refresh callback is application-scoped and receives a freshly resolved context. The app rebuilds its channel labels and any live entries for which it owns current data. Test a cold start with a saved app language, a device-language change while the app language is pinned, a private override with no application configuration callback, rapid language changes, and a fallback-order change on API 23 and 24+. Inspect channel names, action prompts and posted text as well as callback counts.

### Proposed content options

| Content option | Purpose |
| --- | --- |
| `smallIcon`, `title`, `text`, `largeIcon`, `subText`, `category` | Common header and content fields. Support a drawable resource for the small icon and AndroidX-compatible image types for the large icon. |
| `open: TokiTarget?`, `autoCancel`, `ongoing`, `onlyAlertOnce`, `silent` | Navigation and alert behavior. Opening, dismissing and reading remain distinct. The channel and system determine the effective alerts. |
| `fullScreen: TokiFullScreenIntent?` | Optional constructor parameter. `TokiFullScreenIntent(target: TokiTarget, highPriority: Boolean)` forwards both arguments to `setFullScreenIntent`. Supply an activity token. The ordinary tap target is configured independently through `open`. |
| `whenMillis`, `showWhen`, `timeoutAfterMillis`, `visibility`, `publicVersion: Notification?` | Event time, expiry and content visible on the lock screen. Unsupported features follow AndroidX behavior. |
| `bigText(text)`, `bigPicture(bitmap)`, `inbox(lines)`, `style(NotificationCompat.Style)` | Choose one expanded style. Accept one style per notification. A supplied AndroidX style includes advanced styles available in the consumer’s Core version. |
| `TokiProgress.Determinate(value, max)`, `TokiProgress.Indeterminate` | Determinate progress requires a positive maximum and current in range. Posting new complete content without progress clears the old indicator. |
| `group(key, summary = false, alert = TokiGroupAlert.All)` | Assign a shade group and choose whether all entries, only children or only the summary should alert. Each child and the summary need independent posting keys. |
| `actions: List<TokiAction>`, `onDismiss`, presentation configuration | Buttons and dismissal accept intent targets. Android sends the dismissal target on user clearance. The notification constructor accepts presentation options. |

For example, a mail app can post children under `"mail/work/42"` and `"mail/work/43"` with `group("mail/work", alert = TokiGroupAlert.Summary)`, and a summary under `"mail/work/summary"` with `group("mail/work", summary = true, alert = TokiGroupAlert.Summary)`. The app maintains summary content and removes it when the group becomes empty. On phones before API 24, supply enough text for the summary to stand on its own. Android may also regroup entries on newer releases. [Grouping notifications](https://developer.android.com/develop/ui/views/notifications/group).

### Pending intents and their destinations

Android sends a token in response to a particular event. The notification field selects the event (body tap, button, dismissal or full-screen presentation). The factory used to create the token selects the operation. Toki forwards an app-supplied token intact, preserving its request code, flags, destination and any activity options chosen at creation. The string passed to `post` identifies the shade entry. Two different posting keys can still share the same app-supplied token. [PendingIntent reference](https://developer.android.com/reference/android/app/PendingIntent).

Use `TokiTarget.pendingIntent(existing)` to forward a token issued by another component or library, or to preserve custom flags, request codes, mutability and launch options. Recreating a token from an intent cannot reproduce another creator’s identity.

| Toki factory and Android operation | Example use in Toki |
| --- | --- |
| `TokiTarget.activity` → `getActivity`, including the options overload | Pass the token as `open` to show a conversation, or as a button target to open a specific screen. |
| `TokiTarget.activities` → `getActivities`, including the options overload | Pass the complete token as `open` when Back should traverse a prepared activity stack. A token from `TaskStackBuilder` works here too. |
| `TokiTarget.broadcast` → `getBroadcast` | A button can mark a chat read, or a delete intent can record a user dismissal. The app receiver handles delivery. |
| `TokiTarget.service` → `getService` | A button can send a command directly to a service, such as stopping a Bluetooth session. Android service-start restrictions still apply. |
| `TokiTarget.foregroundService` → `getForegroundService` (API 26+) | A button can request a foreground service start. The service owner handles eligibility and promotion. On API 21–25 the app can choose its legacy service-start path. |

For taps or buttons that lead to a screen, use a direct activity or activity-stack token. Android 12 restricts launching an activity through a notification receiver or service for apps targeting 31+. [Notification trampoline restrictions](https://developer.android.com/about/versions/12/behavior-changes-12#notification-trampolines).

For a ringing alarm, `open = alarmDetails` can show the alarm details on tap while `fullScreen = TokiFullScreenIntent(ringingActivity, highPriority = true)` requests the ringing UI. Keep the ordinary notification usable if Android shows a heads-up alert. The boolean is the native full-screen priority argument. Channel importance and full-screen access are separate settings. Apps targeting 29+ need the `USE_FULL_SCREEN_INTENT` manifest permission for a full-screen launch. On API 34+, the app can query `NotificationManager.canUseFullScreenIntent()`. [AndroidX builder](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder#setFullScreenIntent(android.app.PendingIntent,boolean)), [urgent notifications](https://developer.android.com/develop/ui/views/notifications/build-notification#urgent-message), [Android 14 access](https://developer.android.com/about/versions/14/behavior-changes-14#secure-fsi).

## Intent-based actions, replies and dismissal

A button combines a label, a stable button ID, a target and optional input. Android delivers each event to the component named by its target. Executable blocks are a pending plugin feature. [Generated block examples](feature-requests.md#compiler-generated-action-blocks).

```kotlin
fun targetFor(event: String, requestCode: Int) = TokiTarget.broadcast(
    Intent(context, ChatReceiver::class.java)
        .setAction(event)
        .putExtra(EXTRA_CHAT_ID, chat.id),
    requestCode = requestCode,
)

val notification = TokiNotification(
    channelId = "chats",
    smallIcon = R.drawable.ic_chat,
    title = chat.displayName,
    open = TokiTarget.activity(openChatIntent(chat.id), requestCode = chat.openRequestCode),
    onDismiss = targetFor(ACTION_DISMISSED, chat.dismissRequestCode),
    actions = listOf(
        TokiAction(id = "read", label = "Mark as read", target = targetFor(ACTION_READ, chat.readRequestCode)),
        TokiAction(id = "reply", label = "Reply", target = targetFor(ACTION_REPLY, chat.replyRequestCode),
            input = TokiTextInput(resultKey = REPLY_TEXT, prompt = "Write a message")),
    ),
)
toki.post("chat/${chat.id}", notification)
```

Inside the app's manifest-declared receiver, branch on `intent.action`. Read the chat ID from `EXTRA_CHAT_ID`. For `ACTION_REPLY`, read `RemoteInput.getResultsFromIntent(intent)?.getCharSequence(REPLY_TEXT)`. For `ACTION_DISMISSED`, record user clearance. An app-initiated cancellation does not send that event. The sample includes a working receiver and the corresponding targets. Toki permits system fill-in for direct reply. Caller-supplied reply tokens must already support it. An app with an existing `NotificationCompat.Action` can include it in a native notification and pass that object to `toki.post`. [Sample actions and receiver](../../sample/src/main/java/com/elianfabian/toki/sample/SampleNotifications.kt), [AndroidX RemoteInput](https://developer.android.com/reference/androidx/core/app/RemoteInput).

The app controls intent identity through the operation, intent fields and optional request code (default zero). Extras can be refreshed on a matching token. Toki rejects duplicate button IDs within a notification and permits intentional token sharing.

For comparison, the native equivalent of the example's `onDismiss` is below. Both versions deliver the same intent to the same manifest receiver. In this native version, the app supplies a request code reserved for this chat’s dismissal.

```kotlin
val dismissIntent = Intent(context, ChatReceiver::class.java)
    .setAction(ACTION_DISMISSED)
    .putExtra(EXTRA_CHAT_ID, chat.id)
val flags = PendingIntent.FLAG_UPDATE_CURRENT or
    (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
builder.setDeleteIntent(PendingIntent.getBroadcast(context, dismissRequestCode, dismissIntent, flags))

// The Toki constructor accepts the same Android intent.
val notice = notification.copy(onDismiss = TokiTarget.broadcast(dismissIntent, dismissRequestCode))
```

## Conversations from a complete list

**Open design question.** Revisit refreshing the complete list, appending newer entries, prepending older entries and updating an individual entry by stable ID. The example below explores snapshot rendering. Public mutation methods and their semantics are deferred.

```kotlin
// Take an ordered snapshot once. An empty chat has no read-through boundary.
val key = "chat/${thread.id}"
val snapshot = thread.messages.toList()
val latest = snapshot.lastOrNull()
if (latest == null) {
    toki.cancel(key)
} else {
    toki.showMessages(
        key = key,
        self = localPerson,
        messages = snapshot.map { item ->
            TokiChatMessage(id = item.id, text = item.text, sentAtMillis = item.sentAtMillis,
                sender = item.sender)
        },
        groupTitle = thread.displayName,
        shortcutId = thread.publishedShortcutId,
        cause = TokiConversationUpdate.IncomingMessage,
        notification = TokiNotification(
            channelId = messages.id,
            smallIcon = R.drawable.ic_chat,
            title = thread.displayName,
            open = TokiTarget.activity(openChatIntent(thread.id), requestCode = thread.openRequestCode),
            onlyAlertOnce = true,
        ),
    )
}
```

`self` is a named AndroidX `Person`. `TokiChatMessage` requires a stable ID within the conversation, text and the original timestamp. Its optional sender is null for the local user. An optional attachment carries a MIME type and content URI. `groupTitle` identifies a group conversation and is omitted for one-to-one messaging. A supplied `shortcutId` refers to an app-published shortcut. The shortcut, channel and notification have separate lifecycles.

This snapshot example is a prototype. The list is authoritative. Reject duplicate IDs. Preserve ordering, edits and deletions, keep the most recent 25 entries for display, and preserve earlier senders, timestamps and attachments when appending. An empty list cancels the entry. If a compatible active style can be recovered by exact pair, reuse verified unchanged entries. Otherwise reconstruct the window from the supplied list, including on API 21–22 or after process recreation. Identical message snapshots may skip posting only if content, action payload, metadata and active presence also match.

`IncomingMessage` upserts. `PassiveRefresh` uses the same existence guard as `IfActive`; an app can explicitly upsert an authoritative initial snapshot. Serializing submissions per key within the process prevents interleaved construction. The app orders domain revisions and multiprocess updates. Toki promises final content and stable notification identity. System UI controls the animation. Compare full-list rendering with recovered style on devices before adding a public append-only operation. [Message matching research](research.md#messaging-and-append-animations), [AndroidX MessagingStyle](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle).

## Using Toki with Firebase Cloud Messaging

FCM delivers events to the device. Toki can present locally owned data with the same channels, keys, conversation history and reply actions used for a Bluetooth message. The app owns the payload schema, token registration, deduplication and read state. A cookbook example suffices for v1. Keep Firebase optional for apps that only post local notifications.

| FCM configuration | Who posts and where Toki fits |
| --- | --- |
| Standard AndroidConfig, data-only chat message | When FCM delivers the message to `FirebaseMessagingService.onMessageReceived`, the app can update its local history and use Toki to post the conversation. Use an application-level message ID for deduplication and a conversation key for notification identity. |
| Standard AndroidConfig, notification payload, optionally with data | In the background, FCM posts automatically. With a mixed payload the app receives the data in the launch intent on tap. In the foreground the app receives the callback and can choose whether to post. Choose one publisher per delivery to avoid duplicate entries. |
| AndroidConfigV2 preview, mutable remote notification | Firebase documents a separate `onNotificationReceived` callback when the server specifies `mutable_content: true`. Use `spec.toAndroidNotification()` and return the resulting Android notification through `NotificationResponse.create(tag, id, notification)`. FCM performs the post. The tag and ID supplied to FCM must also be used for any later update or cancellation. |

The foreground/background split in the second row applies to the standard AndroidConfig path. Firebase documents different default display behavior and a preview SDK for AndroidConfigV2. [FCM delivery matrix](https://firebase.google.com/docs/cloud-messaging/android/receive-messages), [FCM message types](https://firebase.google.com/docs/cloud-messaging/customize-messages/set-message-type), [AndroidConfigV2 preview](https://firebase.google.com/docs/cloud-messaging/send/v2-api).

```kotlin
// App code, using the standard data-only delivery path.
override fun onMessageReceived(message: RemoteMessage) {
    val incoming = ChatPush.parse(message.data) ?: return
    val thread = chats.applyIncomingOnce(incoming) ?: return
    chatNotifications.showIncoming(thread)
}
```

`ChatPush.parse` validates chat ID, message ID, original timestamp and content. `applyIncomingOnce` applies the event to local history and returns the updated conversation, or null for a duplicate. `showIncoming` uses the `showMessages` example above. This sketch assumes local work fits the callback window. Apps that must recover from a crash between storing an event and posting its notification can persist a pending notification update for later reconciliation. Schedule longer work such as fetching attachments separately. Normal-priority delivery may wait in Doze, and Firebase reserves high priority for time-sensitive, user-visible updates. [Android message handling](https://firebase.google.com/docs/cloud-messaging/android/receive-messages), [FCM priority](https://firebase.google.com/docs/cloud-messaging/android-message-priority).

## A Bluetooth connection that outlives its screen

Register the channel first and use `spec.toAndroidNotification()` to build the icon and actions. The service resolves the string `"bluetooth.connection"` to its native integer ID, calls `ServiceCompat.startForeground` with the built notification, and later calls the untagged `notify` overload with the same ID to update the existing entry. The example assumes a paired device and a connection initiated from a visible screen that should remain active after the user leaves. Session methods and resources belong to the app.

```kotlin
// From the screen, after obtaining the applicable Bluetooth permissions.
ContextCompat.startForegroundService(context, Intent(context, BluetoothService::class.java))
// Bind separately if the UI needs the binder, and unbind with its lifecycle.
```

```kotlin
// Inside BluetoothService
private val foregroundId by lazy { toki.resolveNotificationId("bluetooth.connection") }

private fun connectionNotification(status: CharSequence): Notification =
    TokiNotification(
        channelId = bluetoothChannel.id,
        smallIcon = R.drawable.ic_bluetooth_status,
        title = getText(R.string.bluetooth_chat),
        text = status,
        ongoing = true,
        open = TokiTarget.pendingIntent(openMainActivityIntent()),
        onDismiss = TokiTarget.pendingIntent(dismissNotificationIntent()),
        actions = listOf(TokiAction(
            id = "disconnect",
            label = getText(R.string.disconnect),
            target = TokiTarget.pendingIntent(stopSessionIntent()),
        )),
    ).toAndroidNotification()

override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP_SESSION) {
        session.disconnect()  // Safe to repeat, including while the screen remains bound
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelfResult(startId)
        return START_NOT_STICKY
    }

    val notification = connectionNotification(getText(R.string.connecting))
    val type = if (Build.VERSION.SDK_INT >= 29) {
        ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
    } else {
        0
    }
    ServiceCompat.startForeground(this, foregroundId, notification, type)
    session.connectIfNeeded()
    return START_NOT_STICKY
}

private fun showConnected() {
    val notification = connectionNotification(getText(R.string.connected))
    NotificationManagerCompat.from(this).notify(foregroundId, notification)
}
```

`stopSessionIntent()` sends `ACTION_STOP_SESSION` to the service through an explicit `PendingIntent.getService`, immutable where supported. `dismissNotificationIntent()` delivers a separate event to an explicit receiver when the app needs to record a dismissal. The UI can disconnect through the binder even if the notification is hidden. Each update addresses `(null, foregroundId)`. An ordinary tagged notification can coexist with the same integer.

For a modern target, declare the service and operation-specific permissions. This fragment assumes communication with a paired device. Apps that also scan or advertise must account for those operations’ permissions. [FGS types](https://developer.android.com/develop/background-work/services/fgs/service-types), [Bluetooth permissions](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions).

```xml
<uses-permission android:name="android.permission.BLUETOOTH" android:maxSdkVersion="30" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Inside the application element -->
<service
    android:name=".BluetoothService"
    android:exported="false"
    android:foregroundServiceType="connectedDevice" />
```

The screen checks `BLUETOOTH_CONNECT` where applicable and handles denial or revocation. Request `POST_NOTIFICATIONS` separately. Production code must handle disallowed background starts on 31+ and missing permissions or prerequisites at startup and promotion. If promotion fails, end the attempt and report why before opening the socket. The example uses `START_NOT_STICKY` because automatic reconnection needs an app-specific policy. [Starting and promoting a service](https://developer.android.com/develop/background-work/services/fgs/launch), [troubleshooting](https://developer.android.com/develop/background-work/services/fgs/troubleshooting).

**Scope for v1.** Building, updating and identifying the notification belong in Toki. The app decides when to start, bind, promote and stop the service. A general-purpose ID resolver lets an existing service keep its Android lifecycle code.

**First-phase resolver.** For a fixed set of foreground service notifications, the app declares a mapping such as `"playback" to 1001` and `"upload" to 1002` once. A proposed `resolveNotificationId(key: String): Int` validates that each key is nonblank, each ID is positive and no two keys share an ID. An unknown key fails explicitly. Keep the assignments stable across releases and reserve the chosen IDs among the app's untagged notifications. This mapping can be reconstructed from code whenever Android recreates the process.

Use the resolved ID with `ServiceCompat.startForeground`. To update that entry, call `NotificationManager.notify(resolvedId, notification)`. Both address the untagged entry. Ordinary `post(key)` and `cancel(key)` address the tagged entry. The service owns promotion and removal through Android's foreground service APIs. [Android Service](https://developer.android.com/reference/android/app/Service#startForeground(int,%20android.app.Notification)).

**Process recreation.** The key-to-ID assignment must survive process death. Fixed keys recover their IDs from the app's declarations. For keys discovered at runtime, keep the mapping in app-private persistent storage and commit a new assignment before returning the ID. A SQLite transaction with unique constraints on both the key and ID can make concurrent allocation safe. Allocate within a range reserved by the host app and retain assignments across cancellation. A hash can give different keys the same ID. [SQLite transactions](https://www.sqlite.org/lang_transaction.html).

On restart, the service needs to recover its logical key from its own inputs or persisted session state. For example, an upload service can derive `"upload/$taskId"` from a task row and resolve the original ID before calling `startForeground` again. ID persistence covers identity. The service owns content reconstruction and its Android restart behavior.

**Activity saved state.** An app can write temporary screen state to the Activity's `outState` in `onActivitySaveInstanceState` and recover it from `savedInstanceState` in `onActivityCreated` when Android restores that Activity. Both callbacks are available throughout Toki's supported range. Saving only the last observed Activity ties recovery to that Activity being saved and then restored. A service may start in the recreated process before any Activity exists, and assignments created after the most recent save are absent from its Bundle. A service ID resolver therefore needs a source available independently of Activity restoration. [Activity lifecycle callbacks](https://developer.android.com/reference/android/app/Application.ActivityLifecycleCallbacks), [Service restart behavior](https://developer.android.com/reference/android/app/Service#START_STICKY).

The [comparison of open-source foreground services](research.md#foreground-service-notifications-in-open-source-projects) shows fixed IDs for services and queues, and several restart strategies that depend on how each application recovers its work.

## Platform coverage and prototype decisions

| Capability | Public path |
| --- | --- |
| Standard, expanded text, pictures, inbox, grouping, progress, messaging, direct reply | Proposed constructor-based content and interaction types. AndroidX supplies older-device presentations. |
| Media, calls, bubbles, custom views, Wear, Auto and TV | Use `style`, `compat`, an existing action, or an app-built `Notification`. Preserve the app’s media session, telecom integration, full-screen access checks and shortcut lifecycle. |
| ProgressStyle, promoted Live Updates and metrics | Accept a compatible AndroidX style or a native notification built with the appropriate SDK guard. The app can supply a simple progress or text fallback. Promotion and importance are system/user decisions. |
| Permissions, scheduling, FCM and foreground services | TokiAvailability, settings navigation, construction and identity integrate with these workflows. The host controls permission prompts, delivery, scheduling and service lifetime. |
| Access to other apps’ notifications and Do Not Disturb policies | Documented in the research. Their distinct permission and lifecycle models place them outside the initial publisher API. |

Target minSdk 21. Prototype with AndroidX Core 1.17.0 (AAR minSdk 21, minCompileSdk 36), then verify the consumer Kotlin/Gradle constraints. Use a fake publishing boundary for domain tests that need to record a post or cancellation and use Android instrumentation for platform behavior. Two questions warrant device evidence before freezing the API: whether complete lists with stable values consistently preserve the desired append transition, and whether the diagnostics distinguish blocked, unknown and absent entries across supported releases. [Dependencies and issue research](research.md).

## Test plan for the wider proposal

The [README](../../README.md) describes the implemented first phase and its instrumentation suite. The following scenarios also cover proposed APIs.

| Case | What to verify |
| --- | --- |
| Pending intent destinations and full-screen alarms | Post an activity stack with launch options and check Back navigation. Invoke explicit broadcast, service and API 26+ foreground-service buttons. Build an alarm with different tap and full-screen activity tokens. Inspect both tokens and the high-priority flag with each boolean value. On API 34+, test full-screen access granted and denied, locked and unlocked, and verify the ordinary tap remains usable. |
| Effective app locale and native interop | Keep the device in English and switch the app to Spanish. Re-register a muted channel and verify its name changes while its ID and importance stay stable. Refresh an active download and chat. Check translated action labels and prompt, original message text, unchanged timestamps and no repeat alert. Dismiss an entry before the refresh and test unknown presence on API 21–22. Post an existing Android notification through each overload and verify its original actions work and only the intended entry is updated. |
| Identity and migration, APIs 21 and 37.1 | Post `"Aa"` and `"BB"`, update one and cancel the other. Check two tags sharing an integer and update a legacy `(null, 2)` entry. Resolve two service keys concurrently and again in reverse order after process death. Verify stable, distinct IDs and updates to the intended entries in the shade or instrumentation. |
| Animation, APIs 24, 28, 30 and 37.1 plus another manufacturer | Record A,B → A,B,C with an expanded shade and the same key. Compare recovered style, complete list with stable timestamps and complete list with regenerated timestamps. Keep animation scale, screen, order and alerts fixed. Check content alongside the recording. Verify the text fallback on 21–23. |
| Reconstruction | Test ordinary process death between A and B on 21/22 and 23+, prior dismissal, another source style, 26 messages, edits and two out-of-order revisions. Check that the app retains history and the notification reflects the latest valid revision. |
| Actions, APIs 24, 31, 34 and 37.1 | Give two conversations the same buttons. After process recreation, reply to the older one and mark it as read. Check destination, payload and reply UI. Swipe, Clear all, open and app-cancel separately. Verify existing native tokens keep their identity and a repost updates only its own button extras. Test opening with an empty back stack and an existing Activity. |
| Permissions and channels, APIs 25, 26, 28 and 33+ | Compare priority and importance. Register a channel twice after muting it in Settings and after changing language. Check group-before-channel creation, native state vs declared defaults, legacy priority/sound, and missing-channel settings fallback. Block its group, deny permission, restore it and post. Delete a disposable group and verify its children disappear. |
| Bluetooth service, APIs 26, 31, 33, 34 and 37.1 | Start from a visible screen, rotate and leave the UI. Confirm one session and one entry with the same ID. Update status and rebind. Test the disconnect button, swipe dismissal while unlocked and “Stop” in Task Manager. Check socket, service and notification independently. |
| Service with notification permission denied, API 33+ | Grant Bluetooth access and deny notification permission. Check promotion, connection, presence in Task Manager and disconnection from the app. Then revoke Bluetooth access and verify that failure is reported without leaving a pending connection. |
| Build compatibility and new APIs | Resolve the minimum dependency graph with Core 1.17.0 from a minSdk 21 app. Verify the Kotlin compiler and `minCompileSdk`. On 36.0, 36.1 and 37.1 exercise guards for minor SDK members. Post a native style through the Android notification overload. |

Use the animation results to decide whether to expose `append`. If stable timestamps give a full-list update the expected transition on the tested devices, callers can keep the simpler list API and Toki can keep less internal state.
