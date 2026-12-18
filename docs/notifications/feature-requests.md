# Pending feature requests

## Foreground notifications for persistent work

Toki now supports app-owned foreground services, and the optional `toki-workmanager` module integrates WorkManager workers. Service keys are reusable and persist without expiration. The WorkManager integration uses the worker's request ID and removes finished assignments. See the [foreground notification API](public-api.md#foreground-notifications) and [foreground service comparison](research.md#foreground-service-notifications-in-open-source-projects).

## Typed notification actions

Toki now provides `TokiTarget.typedAction`, with `TokiAction.action` and `TokiAction.textInput` to present typed targets as buttons. See the [implemented API and sample](../../README.md#typed-actions-and-replies). The earlier proposals below document the alternatives considered.

### Candidate for the first prototype: parcelable commands and typed replies

These examples sketch a proposed API. The app uses Kotlin Parcelize for its command classes. Toki would supply the two interfaces and the base receiver.

#### Declare the commands

```kotlin
// Proposed library types
interface TokiCommand : Parcelable
interface TokiTextReplyCommand : TokiCommand

// App types
@Parcelize
data class MarkAsRead(val chatId: String, val messageId: String) : TokiCommand

@Parcelize
data class Reply(val chatId: String) : TokiTextReplyCommand
```

#### Post a notification with both buttons

```kotlin
fun notifyMessage(chatId: String, messageId: String, sender: String, body: String) {
    val markAsRead = TokiAction(
        id = "markRead",
        label = "Mark as read",
        target = TokiTarget.action<ChatActionReceiver>(MarkAsRead(chatId, messageId)),
    )
    val reply = TokiAction(
        id = "reply",
        label = "Reply",
        target = TokiTarget.textReply<ChatActionReceiver>(
            Reply(chatId),
            prompt = "Write a reply",
        ),
    )
    val notification = TokiNotification(
        channelId = "messages",
        smallIcon = R.drawable.ic_message,
        title = sender,
        text = body,
        actions = listOf(markAsRead, reply),
    )
    Toki.getInstance().post("chat/$chatId", notification)
}
```

#### Handle the action in the app

The app registers its receiver in the manifest. Toki would create an explicit broadcast PendingIntent targeting that class. Each independently posted button needs its own intent identity so a reply to Ada still reaches Ada after posting the same button for Sam.

```xml
<!-- Inside the app's <application> element -->
<receiver android:name=".ChatActionReceiver" android:exported="false" />
```

```kotlin
class ChatActionReceiver : TokiActionReceiver() {
    override fun onCommand(context: Context, command: TokiCommand) {
        val repository = (context.applicationContext as ChatApplication).messagesRepository
        when (command) {
            is MarkAsRead -> repository.enqueueMarkAsRead(command.chatId, command.messageId)
        }
    }

    override fun onTextReply(context: Context, command: TokiTextReplyCommand, text: String) {
        val repository = (context.applicationContext as ChatApplication).messagesRepository
        when (command) {
            is Reply -> repository.enqueueReply(command.chatId, text)
        }
    }
}
```

Here `ChatApplication` provides the repository in the process that receives the broadcast. Its enqueue methods hand off work before the callback returns. For example, pressing **Reply** on Ada's notification and entering “See you at six” delivers `Reply(chatId = "ada")` and the string `"See you at six"` to the same callback.

#### How Toki would decode the intent

When building a target, Toki would put the command under a private `EXTRA_COMMAND` key. For a reply button it would also attach a RemoteInput with a private `REPLY_TEXT` result key. The corresponding base receiver could look like this:

```kotlin
abstract class TokiActionReceiver : BroadcastReceiver() {
    final override fun onReceive(context: Context, intent: Intent) {
        val command = IntentCompat.getParcelableExtra(intent, EXTRA_COMMAND, TokiCommand::class.java)
            ?: return
        when (command) {
            is TokiTextReplyCommand -> {
                val text = RemoteInput.getResultsFromIntent(intent)
                    ?.getCharSequence(REPLY_TEXT)?.toString() ?: return
                onTextReply(context, command, text)
            }
            else -> onCommand(context, command)
        }
    }

    abstract fun onCommand(context: Context, command: TokiCommand)
    abstract fun onTextReply(context: Context, command: TokiTextReplyCommand, text: String)
}
```

Scope the prototype to one text field per button. The reply target owns the prompt, internal result key and PendingIntent mutability. Test that a normal command reaches only the normal callback, that a missing result never triggers a reply, and that replying to the older of two chats after process recreation delivers its chat ID and the submitted text together. This design can be prototyped without a custom compiler or Gradle plugin.

### Transport and action identity review

Prefer factories on `TokiAction` for the prototype. A `command` factory can supply the broadcast target, and a `textReply` factory can construct the complete action, including its `TokiTextInput`. In the current model, adding a broadcast target alone leaves the action's input unset. An app-owned, non-exported manifest receiver can resolve repositories from its application context and hand work off promptly. [Toki action model](../../toki/src/main/java/com/elianfabian/toki/TokiNotification.kt) · [Android broadcast receiver lifecycle](https://developer.android.com/develop/background-work/background-tasks/broadcasts).

Each target needs a distinct Android identity when multiple buttons can be active at once. Use an explicit receiver and place the identity in the intent data. Keeping it on the target also supports standalone action and notification conversions, which receive no posting key. Use separate delivery paths for plain commands and replies, with mutable tokens reserved for replies on versions that support them. [Android PendingIntent identity](https://developer.android.com/reference/android/app/PendingIntent) · [Direct reply actions](https://developer.android.com/develop/ui/compose/notifications/create-notification#reply-action).

Keep the command transport replaceable inside Toki. Android documents cases where a system component modifying extras can discard an app-defined parcelable. Telegram's reply receiver uses primitive identifiers and reads the text from RemoteInput separately. For a `Parcelable` prototype, set the receiver's class loader before reading extras and use `IntentCompat.getParcelableExtra`. Exercise missing payloads, obsolete commands after an app upgrade and two simultaneous chats before committing to the transport. A versioned bundle of primitive fields is the fallback if the transport proves unreliable. [Android parcelables across processes](https://developer.android.com/guide/components/activities/parcelables-and-bundles#sending-between-processes) · [AndroidX parcelable decoding](https://developer.android.com/reference/androidx/core/content/IntentCompat) · [Telegram reply receiver](https://github.com/TelegramMessenger/Telegram-Android/blob/master/TMessagesProj/src/main/java/org/telegram/messenger/WearReplyReceiver.java#L418-L457).

An isolated sample APK added an app-defined `Parcelable` with a chat ID and version field to the existing reply intent. Entering a unique reply in the shade reached the manifest receiver with both fields and the submitted text on API 24 and API 35. The host verified the sample process was absent before sending the reply. It used `am kill` on API 35 and terminated the verified sample PID under its own UID on API 24. The receiver recorded success only after validating both fields. This exercises the transport with the current APK and a single chat. The proposed public factories and compatibility across app versions still need their own tests. [Cold-start test used for the UI sequence](../../.github/scripts/check-notification-cold-start.py).

### Alternative: commands with an action handler

**Design candidate.** Keep `TokiAction` as the button description. Allow its target to carry a command such as `TokiTarget.action(MarkAsReadAction(chatId, messageId))`. A separate interface such as `TokiActionHandler` would give the command an `onAction(input)` method. Delivery supplies the application context and optional reply text. Commands carry small values such as IDs and resolve dependencies in the receiving process.

```kotlin
interface TokiActionHandler : Parcelable {
    fun onAction(input: TokiActionInput)
}

@Parcelize
data class MarkAsReadAction(val chatId: String, val messageId: String) : TokiActionHandler {
    override fun onAction(input: TokiActionInput) {
        val app = input.context.applicationContext as ChatApplication
        app.messagesRepository.enqueueMarkAsRead(chatId, messageId)
    }
}
```

A single non-exported manifest receiver in the library could serve all commands. Each button would use an explicit broadcast PendingIntent targeting that receiver. Give each independently built command token a unique intent data URI so that posting a second chat cannot replace the first chat's arguments. The command type identifies the handler; the token identity distinguishes deliveries. Direct reply also needs a mutable token on Android 12+ and the configured RemoteInput result key.

Two implementations can share this public shape:

- Prototype with a hand-written dispatcher in the sample. Encode a stable command type and primitive arguments, reconstruct the command at delivery and invoke it. This tests receiver routing and cold-process delivery without introducing a build plugin.
- If the dispatcher becomes repetitive, generate the codecs and type-to-handler table from annotated command classes. Design how the receiver discovers that table in a fresh process (for example, an app-level generated dispatcher named in manifest metadata). A symbol processor could inspect class declarations and constructors without rewriting lambda bodies. Use explicit stable command names and specify how unknown types or old payload versions are handled.

An alternative prototype could pass an app-defined Parcelable directly and invoke the interface after decoding. Parcelize generates serialization, but does not register a receiver or define payload compatibility across app updates. Verify delivery through System UI, including mutable inline replies, before relying on app-defined parcelables in intent extras. [Android guidance on parcelables across processes](https://developer.android.com/guide/components/activities/parcelables-and-bundles#sending-between-processes)

Acceptance cases: post actions for two chats with the same button ID, terminate the background app process while leaving the notifications posted, invoke the older button, and verify only its message is marked as read. Repeat for an inline reply and verify its text and chat ID. Exercise an obsolete command payload after upgrading the app.

## Compiler-generated action blocks

**Deferred.** Typed handlers cover the supported action and reply workflows. Revisit compiler-generated blocks when there is a concrete use case beyond those handlers. The proposed optional plugin adds `TokiTarget.block { … }` wherever a notification is constructed, including in a ViewModel, a controller or a top-level function. The app writes the action next to the button. The Kotlin compiler plugin analyzes the block and rewrites the call. The Gradle integration packages the generated components and contributes their declarations to the merged manifest.

### Captures and owner lifetime

The block's references determine what it needs at delivery time. A block that uses supported captured values and operations available at delivery can run after process recreation. This also applies to a block declared inside a ViewModel that captures only IDs or other supported values. A top-level function can still capture a local object that exists only in the posting process.

A block that reads an instance member, such as an injected repository, needs the original instance unless the app explicitly obtains that dependency at delivery. Any future live-owner support needs an owner token and a reliable way to expire it. A generated ViewModel cleanup hook would apply only to ViewModels. Other owners may have different lifetimes, and a plain Kotlin object may have no observable end of use. A weak reference can avoid retaining the object but cannot tell Toki when it has stopped being usable.

For the initial plugin prototype, compile blocks that can run from captured values and delivery-time dependencies. Report a diagnostic for instance-bound captures until Toki defines which owner lifetimes it can support. The live ViewModel examples below explore one such lifetime. The app-facing block syntax and manifest delivery are independent of the owner type.

### App syntax for a live-owner example

Both ViewModels import the `Toki` singleton and use it directly. Their repositories are ordinary constructor-injected app dependencies. Each enqueue method hands a command to the app within the receiver callback. The proposed block input supplies the delivery context and, for a text action, the submitted text.

```kotlin
class ChatViewModel(
    private val chatRepository: ChatRepository,
) : ViewModel() {
    fun postChat(chatId: String, messageId: String) {
        val confirmation = "Marked message as read in chat $chatId"
        val notification = TokiNotification(
            channelId = "chats",
            smallIcon = android.R.drawable.ic_dialog_email,
            title = "New chat message",
            actions = listOf(
                TokiAction(
                    id = "markRead",
                    label = "Mark as read",
                    target = TokiTarget.block { input ->
                        chatRepository.enqueueMarkRead(chatId, messageId)
                        Toast.makeText(input.context, confirmation, Toast.LENGTH_SHORT).show()
                    },
                ),
                TokiAction(
                    id = "reply",
                    label = "Reply",
                    input = TokiTextInput(resultKey = "replyText", prompt = "Write a message"),
                    target = TokiTarget.block { input ->
                        val text = input.text?.toString() ?: return@block
                        chatRepository.enqueueReply(chatId, text)
                    },
                ),
            ),
        )
        toki.post("chat/$chatId", notification)
    }
}

class GroupViewModel(
    private val groupRepository: GroupRepository,
) : ViewModel() {
    fun postGroup(groupId: String, messageId: String) {
        val notification = TokiNotification(
            channelId = "groups",
            smallIcon = android.R.drawable.ic_dialog_email,
            title = "New group message",
            actions = listOf(
                TokiAction(
                    id = "markRead",
                    label = "Mark as read",
                    target = TokiTarget.block {
                        groupRepository.enqueueMarkRead(groupId, messageId)
                    },
                ),
            ),
        )
        toki.post("group/$groupId", notification)
    }
}
```

### Illustrative lowering for a live ViewModel

The following sketch shows capture analysis and dispatch if Toki can reliably locate a live ViewModel at delivery time. The notification constructors and `toki.post` calls stay as written above. The compiler would replace the three target expressions and generate code with access to each enclosing class's private members. The lookup and its lifecycle still need a design before this can be implemented.

| Value in the app block | Generated behavior |
| --- | --- |
| `chatId`, `messageId`, `groupId`, local `confirmation` | Detect referenced parameters and locals, validate their Kotlin types and snapshot the values when creating the target. Emit `bundleOf` and matching typed reads. Only values used by that block travel with it. |
| `chatRepository`, `groupRepository` | Resolve a member access on the original owner. A generated Kotlin `inner` receiver can read the private injected instance directly. |
| `input.context`, `input.text` | Obtain the context from Android at delivery. For a reply, read the result for the declared `TokiTextInput.resultKey` from the delivered intent. |
| Unsupported capture, such as a function-local UI callback | Report a diagnostic at that capture during compilation. The prototype needs an explicit set of supported Bundle types and nullability rules. |

A button ID identifies a slot within a notification. The compiler generates a **handler UUID** for each block declaration. One candidate seed combines the module namespace, qualified enclosing function signature and constant button ID. The two `markRead` declarations therefore get different UUIDs, while posting chat A and chat B from the same function reuses one UUID. A duplicate or ambiguous key needs a compiler diagnostic. Stable keys for blocks outside buttons, collisions across generated component names and migration when declarations move still need a design. Source line numbers and block positions would change when adjacent code is edited.

```kotlin
// Illustrative generated constants shared by targets and dispatch.
private const val CHAT_READ = "4495472e-bb1c-3916-8410-a9ca7255984f"
private const val CHAT_REPLY = "816a424d-1cc3-3ee7-a545-9ef091c9daac"
private const val GROUP_READ = "7969d456-722e-3334-a9a7-b673e776ede6"

// ChatViewModel.postChat: replacement for the first target expression.
TokiTarget.generatedBlock(
    receiver = ChatViewModel.TokiManifestReceiver::class.java,
    handlerId = CHAT_READ,
    liveReceiver = tokiReceiver,
    arguments = bundleOf(
        "chatId" to chatId, "messageId" to messageId, "confirmation" to confirmation,
    ),
)

// ChatViewModel.postChat: replacement for the reply target expression.
TokiTarget.generatedBlock(
    receiver = ChatViewModel.TokiManifestReceiver::class.java,
    handlerId = CHAT_REPLY,
    liveReceiver = tokiReceiver,
    arguments = bundleOf("chatId" to chatId),
)

// GroupViewModel.postGroup: replacement for its target expression.
TokiTarget.generatedBlock(
    receiver = GroupViewModel.TokiManifestReceiver::class.java,
    handlerId = GROUP_READ,
    liveReceiver = tokiReceiver,
    arguments = bundleOf("groupId" to groupId, "messageId" to messageId),
)
```

```kotlin
// Members generated inside ChatViewModel.
private val tokiReceiver = TokiReceiver()

private inner class TokiReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.action ?: return
        val args = intent.getBundleExtra("toki.arguments") ?: return
        val chatId = args.getString("chatId") ?: return
        when (id) {
            CHAT_READ -> {
                val messageId = args.getString("messageId") ?: return
                val confirmation = args.getString("confirmation") ?: return
                chatRepository.enqueueMarkRead(chatId, messageId)
                Toast.makeText(context, confirmation, Toast.LENGTH_SHORT).show()
            }
            CHAT_REPLY -> {
                val text = RemoteInput.getResultsFromIntent(intent)
                    ?.getCharSequence("replyText")?.toString() ?: return
                chatRepository.enqueueReply(chatId, text)
            }
        }
    }
}
```

```kotlin
// Members generated inside GroupViewModel.
private val tokiReceiver = TokiReceiver()

private inner class TokiReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.action ?: return
        val args = intent.getBundleExtra("toki.arguments") ?: return
        if (id != GROUP_READ) return
        val groupId = args.getString("groupId") ?: return
        val messageId = args.getString("messageId") ?: return
        groupRepository.enqueueMarkRead(groupId, messageId)
    }
}
```

### Generated receivers and manifest

Android constructs the manifest component independently. In this sketch, the Kotlin `inner` receiver is created by the original ViewModel and can access its repository. The separately constructed `TokiManifestReceiver` uses a runtime lookup to reach it. Where the manifest component is declared in Kotlin has no effect on that lookup. Generating it inside the ViewModel changes its class name and leaves the instance problem unresolved. The two manifest entries illustrate routing for two declaring classes. [Android broadcast delivery](https://developer.android.com/develop/background-work/background-tasks/broadcasts#manifest-declared-receivers), [Kotlin inner classes](https://kotlinlang.org/docs/nested-classes.html).

```kotlin
// Also generated inside ChatViewModel.
class TokiManifestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        TokiLiveActions.dispatch(TokiManifestReceiver::class.java, context, intent)
    }
}

// Also generated inside GroupViewModel.
class TokiManifestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        TokiLiveActions.dispatch(TokiManifestReceiver::class.java, context, intent)
    }
}
```

```xml
<!-- Plugin contribution, shown in the merged application manifest. -->
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application>
        <receiver android:name="com.example.chat.ChatViewModel$TokiManifestReceiver"
                  android:exported="false" />
        <receiver android:name="com.example.chat.GroupViewModel$TokiManifestReceiver"
                  android:exported="false" />
    </application>
</manifest>
```

The manifest receiver owns the Android delivery, including any `goAsync()` call. The inner receiver runs the example's synchronous callback and enqueues any longer work. A custom `AppComponentFactory` could control receiver construction starting on API 28. That hook leaves API 21–27 and delivery after the original ViewModel disappears unresolved. [BroadcastReceiver.goAsync](https://developer.android.com/reference/android/content/BroadcastReceiver#goAsync()), [AppComponentFactory.instantiateReceiver](https://developer.android.com/reference/android/app/AppComponentFactory#instantiateReceiver(java.lang.ClassLoader,java.lang.String,android.content.Intent)).

### From a posted button to the right instance

The sketch assumes that `spec.toAndroidNotification()` or `toki.post` can associate an opaque **owner token** with the original instance. The token distinguishes two ViewModels using the same block. Implementing the lookup requires a way to know when that instance is cleared, preserve it across recreation that retains the ViewModel, and avoid keeping it alive through the notification. Manifest registration handles Android delivery independently of all three.

```kotlin
// Proposed internal code while rendering an action.
val ownerToken = TokiLiveActions.tokenFor(target.receiver, target.liveReceiver)
val intent = Intent(appContext, target.receiver)
    .setAction(target.handlerId)
    .setData(Uri.Builder().scheme("toki").authority(appContext.packageName)
        .appendPath("live").appendPath(ownerToken).build())
    .putExtra("toki.arguments", target.arguments)

val token = PendingIntent.getBroadcast(
    appContext, requestCodeFor(notificationKey, "action/" + action.id),
    intent, pendingIntentFlags(reply = action.input != null),
)

// Inside TokiLiveActions, called by either generated receiver.
fun dispatch(receiver: Class<out BroadcastReceiver>, context: Context, intent: Intent) {
    val ownerToken = intent.data?.lastPathSegment ?: return
    val liveReceiver = findLiveReceiver(receiver, ownerToken) ?: return
    liveReceiver.onReceive(context, intent)
}
```

The UUID is used as the generated broadcast’s `Intent.action`. App code supplies no Android action string or route. The request code distinguishes the same button on two posted chats. The owner token in the URI distinguishes two instances of the same ViewModel, even when they post under the same key. Updating one chat can replace its own extras. Toki uses its ordinary immutable-token rules for buttons and permits system fill-in for inline reply. [PendingIntent identity](https://developer.android.com/reference/android/app/PendingIntent), [AndroidX RemoteInput](https://developer.android.com/reference/androidx/core/app/RemoteInput).

### Process death and open design questions

A retained ViewModel can receive a tap after rotation. Once the owner is cleared, its block must expire. Ordinary process death also drops the entire lookup. Android can start the process and deliver the old broadcast, but the injected repository belonged to the previous ViewModel. In that case the illustrated lookup returns without executing the block. The prototype still needs to establish how to detect owner expiry automatically, avoid retaining cleared owners and communicate an expired action in the notification. A plain Kotlin object may lack an observable lifecycle. Support for live captures in those contexts remains open.

A block that uses only encoded arguments and operations available from the delivery context could instead run directly in generated receiver code after process recreation. That path also applies to a top-level helper. A durable dependency must be obtainable on cold start through an existing app mechanism. The plugin cannot infer how to recreate an arbitrary constructor-injected repository. Today an explicit intent to an app manifest receiver is the available option for an action that must run after ordinary process death. [Registration research](research.md#manifest-versus-runtime-registration).

For example, this proposed target can be built in a top-level function. Its generated receiver can execute the entire block on a cold tap.

```kotlin
fun acknowledge(downloadId: String) = TokiAction(
    id = "acknowledge",
    label = "Acknowledge",
    target = TokiTarget.block { input ->
        input.context.getSharedPreferences("downloads", Context.MODE_PRIVATE)
            .edit().putBoolean(downloadId, true).apply()
    },
)

// At the call site the plugin emits a target for DownloadActionsTokiReceiver,
// its generated handler UUID and bundleOf("downloadId" to downloadId).
// The plugin also contributes this receiver to the manifest as exported=false.
class DownloadActionsTokiReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != DOWNLOAD_ACKNOWLEDGE_ID) return
        val downloadId = intent.getBundleExtra("toki.arguments")
            ?.getString("downloadId") ?: return
        context.getSharedPreferences("downloads", Context.MODE_PRIVATE)
            .edit().putBoolean(downloadId, true).apply()
    }
}
```

Before promoting blocks to the public API, verify these cases on a device.

- Post two chats from the same ViewModel. Update one and reply to the other. Verify the chat ID, submitted text and repository call.
- Post from two instances of the same ViewModel and from the group ViewModel. Rotate, clear one instance and tap its old action. A replacement instance must never receive that tap or lose its own notification when the old owner expires.
- Kill the process with notifications still posted. Verify a durable action runs using its captured values and a live action cannot dispatch to a new owner.
- Declare equivalent value-only blocks in a top-level function, a plain controller and a ViewModel. Verify they run after process recreation. For a block that accesses a member of an unsupported owner, verify the diagnostic identifies the reference requiring the live instance.
- Insert and reorder blocks, then update the app with a notification still posted. Verify stable handler IDs, component names and compatible payloads. Specify diagnostics for ambiguous captures and incompatible changes.

## Automatic refresh when the app language changes

**Status — Pending.** When the effective app language changes, render app-authored text again using the app’s translated resources. This includes channel and channel-group labels and descriptions, plus titles, button labels and reply prompts on active notifications whose content the app can rebuild. Preserve chat messages and sender names as supplied.

Observe the effective app locale while the process is alive and reconcile on startup for changes made while it was closed. Support apps with private locale overrides. LocaleEasy is a design reference only. The feature must work independently of it.

**Acceptance example.** With the device in English, switch the app to Spanish while a chat is active and its channel is muted. Its reply prompt and channel label should switch to Spanish, its messages should keep their original wording, and the channel should stay muted. Refresh the existing entry silently. Skip entries whose active state cannot be established, and exercise the dismissal race before promising stronger guarantees. See the [locale design and prototype cases](api-proposal.md#changes-to-the-app-language).

## Library distribution

The four artifacts have release publications, a shared MIT license and a Kotlin binary API check. The standalone release consumer exercises R8 and delivery after an application upgrade. See the [installation and release verification instructions](../../README.md#installation). Only `toki-workmanager` depends on WorkManager. JitPack distributes all four modules. Only `toki-extensions` also depends on ActivityProvider.
