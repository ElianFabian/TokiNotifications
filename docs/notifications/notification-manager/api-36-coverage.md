# Android 36 NotificationManager coverage in Toki

The public SDK declares **47 methods and 39 fields** on `NotificationManager`. Its nested `Policy` declares **3 constructors, 8 methods and 30 fields**. All declarations were compared with the API 36 public jar using `javap -public -constants -s`. The [signature list](snapshots/api-36.txt) contains every overload and constant value. The mapping below describes the library as implemented in [AndroidToki](../../../toki/src/main/java/com/elianfabian/toki/AndroidToki.kt).

## Methods

| Platform member(s) | What an app can do through Toki today |
| --- | --- |
| `notify(id, notification)`, `notify(tag, id, notification)` | Post with a Toki key or address the exact native identity. A null native tag selects the integer-only identity. |
| `cancel(id)`, `cancel(tag, id)` | Toki declares cancellation for both identity forms. |
| `cancelAll()` | No app-wide cancellation operation. This includes notifications posted independently of Toki. |
| `getActiveNotifications()` | `active(key)` and `getActiveNotifications()` inspect this app's entries. `getActiveNotifications(includeDelegated = true)` returns the full framework list, preserving each entry's owning package. |
| `createNotificationChannel(channel)` | `registerChannel` accepts ID, name, importance, description and group ID. The AndroidX overload supports advanced channel settings. |
| `createNotificationChannels(channels)`, `createNotificationChannelGroup(group)`, `createNotificationChannelGroups(groups)` | `registerChannelGroup(id, name)` creates one group. Batch registration uses the platform. |
| `getNotificationChannel(id)`, `getNotificationChannelGroup(id)` | `channelCatalog()` exposes both by ID in maps. `getBlockReason` reads individual settings. |
| `getNotificationChannels()`, `getNotificationChannelGroups()` | `channelCatalog()` returns both collections, including items created outside Toki. |
| `getNotificationChannel(parentId, conversationId)` | Toki uses it in `getBlockReason` when a conversation ID is supplied and exposes it via `findConversationChannel`. Android falls back to the parent channel if the conversation channel is missing and returns null if neither exists. |
| `deleteNotificationChannel(id)`, `deleteNotificationChannelGroup(id)` | Toki offers explicit deletion methods. Deleting a group also deletes its member channels. |
| `areNotificationsEnabled()` | Used through AndroidX in posting diagnostics. A caller gets a block reason rather than a standalone app-level preference. |
| `getImportance()`, `areNotificationsPaused()` | No app importance or temporary suspension query. A successful submission can coexist with temporary hiding. |
| `areBubblesAllowed()`, `areBubblesEnabled()`, `getBubblePreference()` | `presentationCapabilities()` returns global enablement and the app's bubble preference from API 31. The older combined query is deprecated. |
| `canUseFullScreenIntent()`, `canPostPromotedNotifications()` | `presentationCapabilities()` uses the AndroidX queries. Each describes eligibility for a specific presentation. |
| `getNotificationDelegate()`, `setNotificationDelegate(package)`, `canNotifyAsPackage(package)`, `notifyAsPackage(...)`, `cancelAsPackage(...)` | No delegation API. A native tag and integer identify an entry within a package. They do not select the package. |
| `isNotificationListenerAccessGranted(component)`, `shouldHideSilentStatusBarIcons()` | No listener access or silent-icon preference query. The latter is available to authorized notification listeners. |
| `isNotificationPolicyAccessGranted()`, `getCurrentInterruptionFilter()`, `setInterruptionFilter(filter)` | No Do Not Disturb access or interruption filter API. Ordinary posting permission and policy access are separate grants. |
| `getNotificationPolicy()`, `getConsolidatedNotificationPolicy()`, `setNotificationPolicy(policy)` | No policy API. The consolidated policy reflects active rules. For most apps targeting 35+, writing policy creates or updates an app-associated rule. |
| `matchesCallFilter(uri)` | No caller-specific interruption check. Android documents listener access, contacts permission or system permission, and recommends running it off the main thread. |
| `getAutomaticZenRules()`, `getAutomaticZenRule(id)`, `addAutomaticZenRule(rule)`, `updateAutomaticZenRule(id, rule)`, `removeAutomaticZenRule(id)` | No discovery or management of the app's automatic Do Not Disturb rules. |
| `getAutomaticZenRuleState(id)`, `setAutomaticZenRuleState(id, condition)`, `areAutomaticZenRulesUserManaged()` | No rule-state or user-management query. Updating a rule's definition and reporting its current condition are different operations. |

## Fields and Policy

| Public members | Relevance |
| --- | --- |
| Three block-state actions for app, channel and group, plus `EXTRA_BLOCKED_STATE`, `EXTRA_NOTIFICATION_CHANNEL_ID` and `EXTRA_NOTIFICATION_CHANNEL_GROUP_ID` | Toki can check current settings on demand. It exposes no subscription for a UI that wants to react to user changes. These broadcasts can trigger a fresh read. |
| Four change actions for interruption filter, policy access, policy and consolidated policy, plus `EXTRA_NOTIFICATION_POLICY` | These are inputs to a policy-aware UI or integration. Toki exposes no observer. |
| `ACTION_AUTOMATIC_ZEN_RULE`, `EXTRA_AUTOMATIC_RULE_ID`, both `META_DATA_*` keys | Activity intent and metadata for rule configuration. Toki has no configuration activity integration. |
| `ACTION_AUTOMATIC_ZEN_RULE_STATUS_CHANGED`, both `EXTRA_AUTOMATIC_ZEN_RULE_*` keys and six `AUTOMATIC_RULE_STATUS_*` values | Rule lifecycle and activation events. These can change independently of ordinary posting settings. |
| Seven importance values, five interruption filters and three bubble preferences | Toki exposes four initial channel importance choices and detects a blocked channel. App importance, interruption filters and bubble preferences are separate settings. |
| `Policy` | Its fields cover priority categories, allowed senders, conversation senders, suppressed visual effects, instance values and the Parcelable creator. Its methods support parceling, equality, hashing and string representation. Toki exposes no policy model. |

## Why the Java source contains more public declarations

The Android 36 Java source includes APIs for the OS, test suites and privileged clients. For example, the ordinary SDK includes `canPostPromotedNotifications()`. Its setter `setCanPostPromotedNotifications(pkg, uid, allowed)` is marked `@hide` and `@TestApi`. Likewise, the one-argument `addAutomaticZenRule(rule)` is public SDK, while the overload with `fromUser` is test-only. `registerCallNotificationEventListener(...)` is marked `@SystemApi` and requires privileged permissions. None of these three extra signatures is in the public jar. [Android NotificationManager reference](https://developer.android.com/reference/android/app/NotificationManager)
