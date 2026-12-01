"""Coverage and priority decisions for the Toki notification API inventory."""

from dataclasses import dataclass


@dataclass(frozen=True)
class Work:
    title: str
    effort: str
    priority: str
    scope: str


WORK = {
    "channel-pruning": Work("Delete unlisted channels", "M", "P2",
                            "Define the retained channel and conversation IDs before deleting channels managed by other code in the same app."),
    "actions": Work("Advanced action presentation", "M", "P2",
                    "Cover newer platform emphasis and visual style hints and action extenders."),
    "replies": Work("Typed reply commands", "L", "P2",
                    "Define a receiver contract for typed commands and verify delivery after process recreation."),
    "conversation": Work("Conversation metadata", "M", "P2",
                          "Support notification-level people and shortcut or locus metadata independently of bubbles."),
    "bubbles": Work("Bubble targets and options", "M", "P2",
                    "Model shortcut-only and explicit activity targets, dismissal, resource height and platform suppression on supported devices."),
    "app": Work("App notification settings", "S", "P2",
                "Expose enablement, importance and suspended state. Define app-wide cancellation separately because it affects posts from other code in the app."),
    "settings": Work("Notification settings destinations", "S", "P2",
                     "The sample opens app and channel settings with a system app details fallback. Revisit library helpers when a consumer needs them."),
    "expanded-progress": Work("Segmented progress and promotion", "M", "P2",
                               "Provide a basic progress fallback and keep a promotion request separate from eligibility."),
    "fullscreen": Work("Full-screen requests", "M", "P3",
                       "Define the activity target, authorization checks and ordinary fallback behavior."),
    "media": Work("Media and call notifications", "L", "P3",
                   "Integrate with MediaSession and Telecom and let Android evaluate posting exemptions."),
    "extensions": Work("Specialized presentation", "L", "P3",
                        "RemoteViews, device extenders, bridged notifications and metric styles."),
    "delegation": Work("Delegated publishing", "L", "P3",
                       "Model the package explicitly for delegated post and cancellation and test authorization."),
    "listener": Work("Listener and ranking integration", "L", "P3",
                     "The optional toki-listener module exposes live active notifications. Ranking and assistant operations remain available through Android."),
    "zen": Work("Do Not Disturb and automatic rules", "L", "P3",
                "Policy access, interruption filters, automatic rules and target SDK behavior form one integration."),
    "foreground": Work("Foreground-service notifications", "L", "P3",
                       "Deferred. Android requires an integer notification ID. A string-key API would need stable identity and restart behavior."),
    "observation": Work("Posting settings change signals", "M", "P2",
                        "Read a fresh snapshot on block-state broadcasts. Refresh other channel fields on return from Settings."),
}


# Each rule names the platform surface. AndroidX equivalents reuse the same classification
# when they have the same role. JVM signatures and name/arity selectors distinguish overloads.
RULES = {}


def mark(owner, members, status, detail, work=""):
    for member in members.split():
        key = (owner, member)
        if key in RULES:
            raise ValueError(f"Duplicate coverage decision: {key}")
        RULES[key] = status, detail, work


mark("NotificationManager", "notify/2 notify/3", "Implemented", "Toki.post / postNative use the framework path")
mark("NotificationManager", "notify/1", "Implemented", "Toki.postAll and postAllNative submit entries in order")
mark("NotificationManager", "cancel/1 cancel/2", "Implemented", "Toki.cancel / cancelNative. Use a null native tag for an untagged entry")
mark("NotificationManager", "getActiveNotifications", "Implemented", "Toki.getActiveNotifications, with opt-in delegated entries")
mark("NotificationManager", "areNotificationsEnabled", "Partial", "Used by getBlockReason for ordinary posting", "app")
mark("NotificationManager", "getNotificationChannel/2 getNotificationChannelCompat/2", "Implemented", "Toki.findConversationChannel returns a Toki snapshot")
mark("NotificationManager", "getNotificationChannel/1 getNotificationChannelCompat/1", "Implemented",
     "Toki.findChannel returns a Toki snapshot on API 26+")
mark("NotificationManager", "getNotificationChannelGroup getNotificationChannelGroupCompat", "Implemented",
     "Toki.findChannelGroup uses the native lookup on API 28+ and the group list on API 26–27")
mark("NotificationManager", "getNotificationChannels getNotificationChannelGroups "
     "getNotificationChannelsCompat getNotificationChannelGroupsCompat", "Implemented", "Toki.channelCatalog")
mark("NotificationManager", "createNotificationChannel createNotificationChannelGroup", "Implemented",
     "Toki.registerChannel / registerChannelGroup")
mark("NotificationManager", "deleteNotificationChannel deleteNotificationChannelGroup", "Implemented",
     "Toki.deleteChannel / deleteChannelGroup")
mark("NotificationManager", "createNotificationChannels createNotificationChannelGroups "
     "createNotificationChannelsCompat createNotificationChannelGroupsCompat",
     "Implemented", "Toki registers validated channel and group batches")
mark("NotificationManager", "deleteUnlistedNotificationChannels", "Pending", "Explicit channel cleanup", "channel-pruning")
mark("NotificationManager", "areBubblesEnabled getBubblePreference", "Implemented", "Toki.bubbleSettings")
mark("NotificationManager", "canUseFullScreenIntent", "Implemented", "Toki.canUseFullScreenIntent")
mark("NotificationManager", "canPostPromotedNotifications", "Implemented", "Toki.canPostPromotedNotifications")
mark("NotificationManager", "cancelAll areNotificationsPaused getImportance", "Pending",
     "App-level operation", "app")
mark("NotificationManager", "getNotificationDelegate setNotificationDelegate canNotifyAsPackage "
     "notifyAsPackage cancelAsPackage", "External", "Optional delegation integration", "delegation")
mark("NotificationManager", "isNotificationListenerAccessGranted shouldHideSilentStatusBarIcons getEnabledListenerPackages",
     "External", "Listener integration", "listener")
mark("NotificationManager", "getCurrentInterruptionFilter setInterruptionFilter isNotificationPolicyAccessGranted "
     "getNotificationPolicy setNotificationPolicy getConsolidatedNotificationPolicy matchesCallFilter "
     "getAutomaticZenRules getAutomaticZenRule getAutomaticZenRuleState addAutomaticZenRule "
     "removeAutomaticZenRule updateAutomaticZenRule setAutomaticZenRuleState areAutomaticZenRulesUserManaged",
     "External", "Policy access and automatic rules", "zen")
mark("NotificationManager", "ACTION_APP_BLOCK_STATE_CHANGED ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED "
     "ACTION_NOTIFICATION_CHANNEL_GROUP_BLOCK_STATE_CHANGED EXTRA_BLOCKED_STATE EXTRA_NOTIFICATION_CHANNEL_ID "
     "EXTRA_NOTIFICATION_CHANNEL_GROUP_ID", "Pending", "Invalidate settings snapshots on supported broadcasts", "observation")

mark("Notification.Builder", "build/0", "Implemented", "TokiNotification.toAndroidNotification")
mark("Notification.Builder", "setContentTitle setContentText setContentIntent "
     "setDeleteIntent setAutoCancel setSilent setNotificationSilent setVisibility setPublicVersion "
     "setGroup setGroupSummary setGroupAlertBehavior setOnlyAlertOnce setProgress/3 setChannelId",
     "Implemented", "Corresponding TokiNotification option")
mark("Notification.Builder", "setPriority", "Implemented", "TokiPriority applies on API 21–25. On API 26+ use channel importance")
mark("Notification.Builder", "setSmallIcon(I)Landroid/app/Notification$Builder; setSmallIcon(I)Landroidx/core/app/NotificationCompat$Builder;",
     "Implemented", "TokiNotification.smallIcon accepts a resource ID")
mark("Notification.Builder", "setLargeIcon setColor setOngoing setCategory setSubText", "Implemented",
     "Corresponding TokiNotification option")
mark("Notification.Builder", "setWhen setShowWhen setUsesChronometer setChronometerCountDown", "Implemented",
     "TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24")
mark("Notification.Builder", "setNumber setColorized", "Implemented", "TokiNotification number and colorized options")
mark("Notification.Builder", "setSmallIcon/2", "Implemented", "TokiNotification smallIcon and smallIconLevel")
mark("Notification.Builder", "setSmallIcon", "Implemented", "TokiNotification smallIconOverride accepts a TokiIcon on API 23+")
mark("Notification.Builder", "setContentInfo", "Implemented", "TokiNotification contentInfo for legacy presentation")
mark("Notification.Builder", "setSortKey setLocalOnly setExtras", "Implemented",
     "TokiNotification sortKey, localOnly and extras")
mark("Notification.Builder", "setBadgeIconType setSettingsText", "Implemented",
     "TokiNotification badgeIconType and settingsText on API 26+")
mark("Notification.Builder", "setStyle", "Partial", "TokiNotification.style covers big text, big picture, inbox and messaging")
mark("Notification.Builder", "setTimeoutAfter", "Implemented", "TokiNotification.expiresAfter applies on API 26+")
mark("Notification.Builder", "addAction/3", "Implemented", "TokiAction icon, label and target")
mark("Notification.Builder", "addAction/1 setActions clearActions", "Partial",
     "TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop", "actions")
mark("Notification.Builder", "addInvisibleAction clearInvisibleActions", "Implemented", "TokiNotification.invisibleActions")
mark("Notification.Builder", "setAllowSystemGeneratedContextualActions", "Implemented", "Corresponding TokiNotification option on API 29+")
mark("Notification", "getAction getActionCount getInvisibleActions", "Implemented", "Toki action snapshot lists")
mark("Notification.Builder", "setBubbleMetadata", "Partial",
     "TokiBubble covers explicit activity, icon, height in dp, expansion and notification suppression", "bubbles")
mark("Notification.Builder", "setShortcutId", "Partial", "TokiBubble supplies the shortcut ID for a bubble", "conversation")
mark("Notification.Builder", "setShortcutInfo setLocusId addPerson", "Interop", "Additional builder metadata", "conversation")
mark("Notification.Builder", "setRemoteInputHistory", "Implemented", "TokiNotification remoteInputHistory on API 24+")
mark("Notification.Builder", "setFullScreenIntent", "Interop", "Builder option", "fullscreen")
mark("Notification.Builder", "setRequestPromotedOngoing setShortCriticalText setHasSummarizedContent",
     "Interop", "Builder option", "expanded-progress")
mark("Notification.Builder", "setCustomContentView setCustomBigContentView setCustomHeadsUpContentView extend",
     "Interop", "Builder option", "extensions")
mark("Notification.Action.Builder", "addRemoteInput", "Implemented", "TokiAction input and inputs support text and MIME data")
mark("Notification.Action", "getTitle getActionIntent getIcon()Landroid/graphics/drawable/Icon; getIconCompat getSemanticAction getExtras getAllowGeneratedReplies "
     "getShowsUserInterface isContextual isAuthenticationRequired getRemoteInputs getDataOnlyRemoteInputs",
     "Implemented", "TokiActionSnapshot exposes the posted action and inputs")
mark("Notification.Action.Builder", "setSemanticAction setAllowGeneratedReplies setContextual "
     "setAuthenticationRequired setShowsUserInterface addExtras getExtras", "Implemented", "Corresponding TokiAction options")
mark("Notification.BigTextStyle", "bigText setBigContentTitle setSummaryText", "Implemented", "TokiBigTextStyle options")
mark("Notification.BigPictureStyle", "bigPicture bigLargeIcon setBigContentTitle setSummaryText setContentDescription showBigPictureWhenCollapsed",
     "Implemented", "TokiBigPictureStyle options with a bitmap fallback before API 31")
mark("Notification.InboxStyle", "addLine setBigContentTitle setSummaryText", "Implemented", "TokiInboxStyle options")
mark("Notification.MessagingStyle", "addMessage/3", "Implemented", "TokiMessage text, timestamp and sender")
mark("Notification.MessagingStyle", "addMessage/1", "Implemented", "TokiMessage includes attachments and extras")
mark("Notification.MessagingStyle", "setConversationTitle setGroupConversation", "Implemented", "TokiMessagingStyle options and AndroidX compatibility behavior")
mark("Notification.MessagingStyle", "addHistoricMessage getHistoricMessages extractMessagingStyleFromNotification",
     "Implemented", "TokiMessagingStyle.historicMessages and getMessagingStyle")
mark("Notification.MessagingStyle.Message", "setData getDataMimeType getDataUri getExtras",
     "Implemented", "TokiMessage.attachment and extras")
mark("Notification.BubbleMetadata.Builder", "setDesiredHeight setAutoExpandBubble setSuppressNotification",
     "Implemented", "TokiBubble options")
mark("Notification.BubbleMetadata.Builder", "<init>/1 setDeleteIntent setDesiredHeightResId setSuppressableBubble",
     "Interop", "Shortcut-only target or additional bubble settings", "bubbles")
mark("Notification.BubbleMetadata", "getDeleteIntent getDesiredHeightResId getShortcutId isBubbleSuppressable isBubbleSuppressed",
     "Interop", "Framework or AndroidX bubble metadata readback", "bubbles")
mark("StatusBarNotification", "getPackageName getOpPkg getUser getId getTag getKey "
     "getNotification getPostTime getGroupKey isOngoing isClearable", "Implemented",
     "TokiStatusBarNotification snapshot")
mark("StatusBarNotification", "getUid getOverrideGroupKey isGroup isAppGroup", "Implemented",
     "TokiStatusBarNotification snapshot with version guards")
mark("NotificationChannel", "getId getName setName getDescription setDescription getGroup setGroup "
     "getImportance setImportance", "Implemented", "TokiChannel and TokiRegisteredChannel")
mark("NotificationChannel", "shouldVibrate canBubble", "Implemented", "TokiRegisteredChannel snapshot")
mark("NotificationChannel", "setAllowBubbles", "Partial", "TokiChannel.allowBubblesOnAndroid10 applies on API 29")
mark("NotificationChannel", "getSound getAudioAttributes getVibrationPattern getVibrationEffect getLightColor "
     "shouldShowLights canShowBadge canBypassDnd getLockscreenVisibility getConversationId getParentChannelId "
     "getOriginalImportance isImportantConversation hasUserSetImportance hasUserSetSound isBlockable isConversation isDemoted",
     "Implemented", "TokiRegisteredChannel snapshot with version guards")
mark("NotificationChannel", "setConversationId", "Interop", "Register via a NotificationChannelCompat builder", "conversation")
mark("NotificationChannel.Builder", "setDescription setGroup setImportance setName", "Implemented", "Corresponding TokiChannel option")
mark("NotificationChannel.Builder", "setConversationId", "Interop", "Register via Toki.registerChannel(NotificationChannelCompat)", "conversation")
mark("NotificationChannel.Builder", "setLightColor setLightsEnabled setShowBadge setSound setVibrationEnabled setVibrationPattern",
     "Interop", "Register via Toki.registerChannel(NotificationChannelCompat)")
mark("NotificationChannelGroup", "getId getName getDescription setDescription isBlocked", "Implemented",
     "TokiChannelGroup and TokiRegisteredChannelGroup")
mark("NotificationChannelGroup", "getChannels", "Implemented", "TokiRegisteredChannelGroup.channels")
mark("NotificationChannelGroup.Builder", "setName setDescription", "Implemented", "Corresponding TokiChannelGroup option")
mark("PendingIntent", "getActivity getActivities getBroadcast getService getForegroundService", "Partial",
     "TokiTarget creates tokens for the matching destination with library-managed flags")
mark("Person", "getName getIcon getUri getKey isBot isImportant", "Implemented", "TokiPerson fields")
mark("Person", "toBundle fromBundle", "Implemented", "TokiPerson supports the AndroidX bundle format")
mark("Person.Builder", "build setName setIcon setUri setKey setBot setImportant", "Implemented", "TokiPerson constructor")
mark("RemoteInput", "getResultKey getLabel getChoices getAllowFreeFormInput getAllowedDataTypes "
     "getEditChoicesBeforeSending getExtras isDataOnly", "Implemented", "TokiTextInput options and AndroidX conversion")
mark("RemoteInput.Builder", "setLabel setChoices setAllowFreeFormInput setAllowDataType setEditChoicesBeforeSending addExtras getExtras build",
     "Implemented", "TokiTextInput.toAndroidRemoteInputCompat")
mark("RemoteInput", "getDataResultsFromIntent getResultsSource setResultsSource addDataResultToIntent",
     "Implemented", "TokiInputResult and Intent reply extensions")
mark("RemoteInput", "getResultsFromIntent addResultsToIntent", "Partial", "Typed reply text by result key", "replies")

mark("Manifest.permission", "POST_NOTIFICATIONS", "Partial", "getBlockReason checks permission. The app requests it", "app")
mark("Manifest.permission", "ACCESS_NOTIFICATION_POLICY BIND_CONDITION_PROVIDER_SERVICE", "External", "System policy access", "zen")
mark("Manifest.permission", "BIND_NOTIFICATION_LISTENER_SERVICE", "External", "System binding permission", "listener")
mark("Manifest.permission", "USE_FULL_SCREEN_INTENT", "External", "App manifest and user authorization", "fullscreen")
mark("Manifest.permission", "POST_PROMOTED_NOTIFICATIONS", "External", "App manifest declaration", "expanded-progress")
mark("Settings", "ACTION_APP_NOTIFICATION_SETTINGS ACTION_CHANNEL_NOTIFICATION_SETTINGS EXTRA_APP_PACKAGE EXTRA_CHANNEL_ID",
     "Pending", "App and channel settings navigation lives in the sample", "settings")
mark("Settings", "ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS ACTION_ALL_APPS_NOTIFICATION_SETTINGS",
     "Pending", "Settings intent", "settings")
mark("Settings", "ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS ACTION_ZEN_MODE_PRIORITY_SETTINGS", "External", "Policy settings intent", "zen")
mark("Settings", "ACTION_NOTIFICATION_LISTENER_SETTINGS ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS "
     "ACTION_NOTIFICATION_ASSISTANT_SETTINGS EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME", "External", "Listener settings intent", "listener")
mark("NotificationListenerService", "getActiveNotifications/0 onListenerConnected onListenerDisconnected "
     "onNotificationPosted/1 onNotificationRemoved/1", "External", "Used by the optional toki-listener module", "listener")
mark("Settings", "ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT", "External", "Full-screen authorization settings", "fullscreen")
mark("Settings", "ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS", "External", "Promotion settings intent", "expanded-progress")


def normalized_owner(name):
    return (name.rsplit("/", 1)[-1].replace("$", ".")
            .replace("NotificationManagerCompat", "NotificationManager")
            .replace("NotificationChannelGroupCompat", "NotificationChannelGroup")
            .replace("NotificationChannelCompat", "NotificationChannel")
            .replace("NotificationCompat", "Notification")
            .replace("PendingIntentCompat", "PendingIntent"))


def classify(api):
    owner = normalized_owner(api.owner)
    if api.removed:
        return "Reference", "Historical SDK signature", ""
    decision = (RULES.get((owner, api.key)) or RULES.get((owner, f"{api.name}/{api.arity}"))
                or RULES.get((owner, api.name)))
    if decision:
        return decision
    if owner in {"Service", "ServiceCompat", "ServiceInfo"} or api.name.startswith("FOREGROUND_SERVICE"):
        return "External", "App service lifecycle or declaration", "foreground"
    if owner == "Context" and api.name in {"startForegroundService", "startService", "stopService", "bindService", "unbindService"}:
        return "External", "App service lifecycle", "foreground"
    if api.deprecated or api.kind == "field" or api.name in {
        "describeContents", "writeToParcel", "equals", "hashCode", "toString", "clone",
    }:
        return "Reference", "SDK constant, deprecated member or object infrastructure", ""
    if owner == "NotificationSideChannelService":
        return "Reference", "Legacy AndroidX side channel for API 19 and earlier", ""
    if owner.startswith(("NotificationListener", "NotificationAssistantService")):
        return "External", "Opt-in listener or assistant service", "listener"
    if owner.startswith(("AutomaticZenRule", "Zen", "NotificationManager.Policy", "Condition")):
        return "External", "Interruption policy integration", "zen"
    if owner.startswith(("Notification.ProgressStyle", "Notification.ProgressSegment", "Notification.ProgressPoint")):
        return "Interop", "Progress style builder", "expanded-progress"
    if owner.startswith(("Notification.CallStyle", "Notification.MediaStyle", "Notification.DecoratedMedia")):
        return "Interop", "Media or call style", "media"
    if "Extender" in owner or owner.startswith(("Notification.Metric", "Notification.Bridged")):
        return "Interop", "Specialized platform presentation", "extensions"
    if owner.startswith(("Notification.Action", "RemoteInput")):
        return "Interop", "Native action or input type", "actions" if owner.startswith("Notification.Action") else "replies"
    if owner == "NotificationManager.NotificationWithIdAndTag":
        return "Implemented", "Toki.Post and Toki.NativePost describe batch entries", ""
    if owner.startswith("NotificationManager"):
        return "External", "Direct Android or AndroidX integration", ""
    if owner in {"Context", "Manifest.permission", "Settings"}:
        return "Reference", "Supporting framework declaration", ""
    return "Interop", "Available through the platform or AndroidX types", ""
