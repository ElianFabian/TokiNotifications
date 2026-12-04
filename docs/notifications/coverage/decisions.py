"""Coverage and priority decisions for the Toki notification API inventory."""

from dataclasses import dataclass


@dataclass(frozen=True)
class Work:
    title: str
    effort: str
    priority: str
    scope: str


WORK = {
    "actions": Work("Advanced action presentation", "M", "P2",
                    "Toki supports API 37 emphasis and visual hints, editable action copies, and app-supplied framework or AndroidX extenders."),
    "conversation": Work("Conversation metadata", "M", "P2",
                          "Review shortcut objects and the notification builder defaults they supply."),
    "bubbles": Work("Bubble targets and options", "M", "P2",
                    "Toki supports platform bubble suppression and standalone framework and AndroidX metadata conversions."),
    "app": Work("App notification settings", "S", "P2",
                "Toki can query enablement, importance and temporary hiding. App-wide cancellation also affects posts from other code in the app."),
    "settings": Work("Notification settings destinations", "S", "P2",
                     "The optional toki-extensions module opens app, channel, bubble and all-app notification settings using ActivityProvider."),
    "expanded-progress": Work("Segmented progress and promotion", "M", "P2",
                               "Toki supports semantic styles on API 37 and the summarized content flag on API 36.1. The optional settings extension opens the app's promotion settings from API 36."),
    "fullscreen": Work("Full-screen requests", "M", "P3",
                       "Toki attaches an activity target and queries availability. The app owns the permission and settings."),
    "media": Work("Media and call notifications", "L", "P3",
                   "Toki supports media playback and call presentation. The app owns its media session and Telecom integration."),
    "extensions": Work("Specialized presentation", "L", "P3",
                        "Toki supports projection targets, bridge metadata, metric styles and custom extenders. Low-level style construction and subclass hooks remain."),
    "delegation": Work("Delegated publishing", "L", "P3",
                       "Model the package explicitly for delegated post and cancellation and test authorization."),
    "listener": Work("Listener and ranking integration", "L", "P3",
                     "The optional toki-listener module exposes live active notifications with rank, importance and interruption-filter status. Advanced ranking metadata and assistant operations remain available through Android."),
    "zen": Work("Do Not Disturb and automatic rules", "L", "P3",
                "Policy access, interruption filters, automatic rules and target SDK behavior form one integration."),
    "foreground": Work("Foreground-service notifications", "L", "P3",
                       "Toki publishes foreground notifications for an app-owned service using a persistent string key. The main module's WorkManager integration supplies a distinct notification ID per work request and cleans up terminal requests. Android and WorkManager own service start, stop, and restart behavior."),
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
mark("Service", "startForeground", "Partial", "Toki.startForeground promotes an app-owned service with an ID assigned from a stable string key", "foreground")
mark("ServiceCompat", "startForeground", "Partial", "Toki.startForeground delegates to ServiceCompat with Toki's assigned ID", "foreground")
mark("NotificationListenerService", "getCurrentRanking onNotificationRankingUpdate", "Implemented", "TokiNotificationListener.rankedNotifications", "listener")
mark("NotificationListenerService.Ranking", "getRank getImportance matchesInterruptionFilter", "Implemented", "TokiNotificationRanking", "listener")
mark("NotificationListenerService.RankingMap", "getRanking", "Implemented", "Toki joins ranking to active notifications by their system key", "listener")
mark("NotificationListenerService.RankingMap", "getOrderedKeys", "Partial", "Toki emits active notifications sorted by their Android rank", "listener")
mark("NotificationManager", "areNotificationsEnabled", "Implemented", "Toki.areNotificationsEnabled")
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
mark("NotificationManager", "deleteUnlistedNotificationChannels", "Implemented",
     "Toki.deleteUnlistedChannels retains listed channels and their conversation children")
mark("NotificationManager", "areBubblesEnabled getBubblePreference", "Implemented", "Toki.getBubbleSettings")
mark("NotificationManager", "canUseFullScreenIntent", "Implemented", "Toki.canUseFullScreenIntent")
mark("NotificationManager", "canPostPromotedNotifications", "Implemented", "Toki.canPostPromotedNotifications")
mark("NotificationManager", "getImportance", "Implemented", "Toki.getAppNotificationImportance")
mark("NotificationManager", "areNotificationsPaused", "Implemented", "Toki.areNotificationsPaused on API 29+")
mark("NotificationManager", "cancelAll", "Implemented", "Toki.cancelAll and active notification refresh")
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
     "EXTRA_NOTIFICATION_CHANNEL_GROUP_ID", "Implemented", "Toki.blockStateChanges emits typed app, channel and group events on API 28+")

mark("Notification.Builder", "build/0", "Implemented", "TokiNotification.toAndroidNotification")
mark("Notification.Builder", "addExtras", "Implemented", "TokiNotification.withAdditionalExtras merges app metadata")
mark("Notification.Builder", "recoverBuilder getStyle", "Implemented",
     "Toki recovers an editable framework copy and exposes its style")
mark("Notification.Builder", "getExtras", "Partial",
     "TokiNotificationSnapshot.extras copies published metadata, and the recovered framework builder exposes editable extras")
mark("Notification.DecoratedCustomViewStyle", "getTextsFromContentView", "Implemented",
     "Notification.getTokiContentViewTexts reads decorated content on API 24+")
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
mark("Notification.Builder", "setForegroundServiceBehavior", "Implemented",
     "TokiNotification.foregroundServiceBehavior applies on API 31+")
mark("Notification.MediaStyle", "setMediaSession setShowActionsInCompactView", "Implemented", "TokiMediaStyle")
mark("Notification.MediaStyle", "setRemotePlaybackInfo", "Implemented",
     "TokiRemotePlaybackInfo and native style conversion on API 34+")
mark("Notification.Builder", "addAction/3", "Implemented", "TokiAction icon, label and target")
mark("Notification.Builder", "addAction/1 setActions clearActions", "Partial",
     "TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop", "actions")
mark("Notification.Builder", "addInvisibleAction clearInvisibleActions", "Implemented", "TokiNotification.invisibleActions")
mark("Notification.Builder", "setAllowSystemGeneratedContextualActions", "Implemented", "Corresponding TokiNotification option on API 29+")
mark("Notification", "getAction getActionCount getInvisibleActions", "Implemented", "Toki action snapshot lists")
mark("Notification.Builder", "setBubbleMetadata", "Implemented",
     "TokiBubble and TokiShortcutBubble support both targets, sizing, dismissal, expansion and suppression")
mark("Notification.Builder", "setShortcutId setLocusId addPerson", "Implemented", "TokiNotification conversation metadata")
mark("Notification.Builder", "setShortcutInfo", "Partial",
     "TokiNotification.shortcut supplies the shortcut ID and default locus. Toki requires explicit content title", "conversation")
mark("Notification", "getPeople getShortcutId getLocusId", "Implemented", "Toki conversation metadata inspection")
mark("Notification", "getContentTitle getContentText getSubText getContentInfo getCategory getColor "
     "getChannelId getGroup getSortKey isGroupSummary getGroupAlertBehavior getBadgeIconType "
     "getAutoCancel getOngoing getOnlyAlertOnce getLocalOnly getShowWhen getUsesChronometer getVisibility "
     "getPublicVersion getSettingsText getTimeoutAfter getAllowSystemGeneratedContextualActions hasImage "
     "getSmallIcon getLargeIcon",
     "Implemented", "Notification.toTokiNotificationSnapshot")
mark("Notification.Builder", "setRemoteInputHistory", "Implemented", "TokiNotification remoteInputHistory on API 24+")
mark("Notification.Builder", "setFullScreenIntent", "Implemented", "TokiFullScreenIntent with activity target validation")
mark("Notification.Builder", "setRequestPromotedOngoing setShortCriticalText",
     "Implemented", "TokiNotification promotion request and short critical text")
mark("Notification.Builder", "setHasSummarizedContent", "Implemented", "TokiNotification.hasSummarizedContent on API 36.1+")
mark("Notification", "hasSummarizedContent", "Implemented", "TokiNotificationSnapshot.hasSummarizedContent on API 36.1+")
mark("Notification", "getShortCriticalText isRequestPromotedOngoing hasPromotableCharacteristics",
     "Implemented", "Toki promotion and short critical text inspection")
mark("Notification.Builder", "setCustomContentView setCustomBigContentView setCustomHeadsUpContentView",
     "Implemented", "TokiCustomViews")
mark("Notification.Builder", "setTicker/1", "Implemented", "TokiNotification.tickerText")
mark("Notification.Builder", "extend", "Implemented", "Toki builds with an app-supplied Android or AndroidX extender")
mark("Notification.Builder", "setFlag", "Implemented", "Notification.withAndroidFlags applies the flag mask to a copy")
mark("Notification.Builder", "clearPeople", "Implemented", "TokiNotification.copy(people = emptyList()) returns a draft with no notification-level people")
mark("Notification.Builder", "setContent(Landroid/widget/RemoteViews;)Landroidx/core/app/NotificationCompat$Builder;",
     "Implemented", "TokiCustomViews.legacyCollapsed uses the legacy AndroidX content view path")
mark("Notification.Builder", "limitCharSequenceLength", "Implemented", "CharSequence.limitToAndroidXNotificationLength applies AndroidX's text limit")
mark("Notification", "reduceLargeIconSize", "Implemented", "TokiIcon.toAndroidLargeIconBitmap applies AndroidX's icon sizing")
mark("Notification.Action.Builder", "extend", "Implemented", "Toki builds actions with an app-supplied Android or AndroidX extender")
mark("Notification.Extender", "extend", "Implemented", "Toki applies the supplied notification extender to the editable builder")
mark("Notification.Action.Extender", "extend", "Implemented", "Toki applies the supplied action extender to the editable builder")
mark("Notification.Style", "setBuilder", "Partial", "Toki styles can attach to Android and AndroidX builders", "extensions")
mark("Notification.Style", "build", "Partial",
     "Toki attaches a converted style to an Android or AndroidX builder that can build the notification", "extensions")
mark("Notification.Style", "internalSetBigContentTitle internalSetSummaryText", "Partial",
     "Toki edits expanded headings on recovered big-text, big-picture and inbox styles", "extensions")
mark("Notification.Style", "checkBuilder", "Partial",
     "Notification.Style.buildTokiNotification invokes Android's builder check when building the style", "extensions")
mark("Notification.Style", "getStandardView", "Partial",
     "Toki can render the framework-selected template without custom view overrides", "extensions")
mark("PendingIntent.CanceledException", "<init>/0 <init>/1", "Implemented",
     "createTokiPendingIntentCancellation constructs the framework exception with an optional message or cause")
mark("Notification.Action.Builder", "addRemoteInput", "Implemented", "TokiAction input and inputs support text and MIME data")
mark("Notification.Action.Builder", "build", "Implemented", "TokiAction Android conversions")
mark("Notification.Action.Builder", "<init>/1", "Implemented", "Toki action builder conversions copy editable actions and keep data-only inputs")
mark("Notification", "getContextualActions findRemoteInputActionPair", "Implemented",
     "Toki contextual action and direct-reply selection queries")
mark("Notification.Action", "getTitle getActionIntent getIcon()Landroid/graphics/drawable/Icon; getIconCompat getSemanticAction getExtras getAllowGeneratedReplies "
     "getShowsUserInterface isContextual isAuthenticationRequired getRemoteInputs getDataOnlyRemoteInputs",
     "Implemented", "TokiActionSnapshot exposes the posted action and inputs")
mark("Notification.Action", "getEmphasisHint getStyleHint", "Implemented", "TokiActionSnapshot reads framework hints on API 37+")
mark("Notification.Action.Builder", "setEmphasisHint setStyleHint", "Implemented",
     "TokiAction supports emphasis and style hints on framework actions on API 37+")
mark("Notification.Action.Builder", "setSemanticAction setAllowGeneratedReplies setContextual "
     "setAuthenticationRequired setShowsUserInterface addExtras getExtras", "Implemented", "Corresponding TokiAction options")
mark("Notification.BigTextStyle", "bigText setBigContentTitle setSummaryText", "Implemented", "TokiBigTextStyle options")
mark("Notification.BigPictureStyle", "bigPicture bigLargeIcon setBigContentTitle setSummaryText setContentDescription showBigPictureWhenCollapsed",
     "Implemented", "TokiBigPictureStyle options with a bitmap fallback before API 31")
mark("Notification.InboxStyle", "addLine setBigContentTitle setSummaryText", "Implemented", "TokiInboxStyle options")
mark("Notification.MessagingStyle.Message", "getMessagesFromBundleArray", "Implemented", "readTokiMessages decodes Android message parcels")
mark("Notification.MessagingStyle", "addCompatExtras", "Implemented", "TokiMessagingStyle.toAndroidMessagingExtras encodes the AndroidX payload")
mark("Notification", "<init>/1", "Implemented", "Parcel.readTokiNotification restores an Android notification")
mark("PendingIntent", "readPendingIntentOrNullFromParcel writePendingIntentOrNullToParcel",
     "Implemented", "Toki reads and writes nullable Android tokens using the native parcel format")
mark("Notification.BubbleMetadata", "fromPlatform toPlatform", "Implemented",
     "TokiBubbleSnapshot converts between native and AndroidX metadata, retaining supported target and appearance options")
mark("Notification.MessagingStyle", "addMessage/3", "Implemented", "TokiMessage text, timestamp and sender")
mark("Notification.MessagingStyle", "addMessage/1", "Implemented", "TokiMessage includes attachments and extras")
mark("Notification.MessagingStyle", "setConversationTitle setGroupConversation", "Implemented", "TokiMessagingStyle options and AndroidX compatibility behavior")
mark("Notification.MessagingStyle", "addHistoricMessage getHistoricMessages extractMessagingStyleFromNotification",
     "Implemented", "TokiMessagingStyle.historicMessages and getMessagingStyle")
mark("Notification.MessagingStyle", "getConversationTitle getMessages getUser isGroupConversation",
     "Implemented", "TokiMessagingStyle and framework messaging style conversion")
mark("Notification.MessagingStyle.Message", "setData getDataMimeType getDataUri getExtras",
     "Implemented", "TokiMessage.attachment and extras")
mark("Notification.MessagingStyle.Message", "getSenderPerson getPerson getText getTimestamp",
     "Implemented", "TokiMessage and framework messaging message conversion")
mark("Notification.BubbleMetadata.Builder", "setDesiredHeight setDesiredHeightResId setDeleteIntent setAutoExpandBubble setSuppressNotification",
     "Implemented", "TokiBubble options")
mark("Notification.BubbleMetadata.Builder", "<init>/1 <init>/2 build setIcon setIntent",
     "Implemented", "TokiBubble and TokiShortcutBubble build either supported target")
mark("Notification.BubbleMetadata.Builder", "setSuppressableBubble",
     "Implemented", "TokiBubble.suppressible and TokiShortcutBubble.suppressible on API 31+")
mark("Notification", "getBubbleMetadata", "Implemented", "Notification.getTokiBubbleMetadata")
mark("Notification", "getBridgedNotificationMetadata", "Implemented",
     "Notification.getTokiBridgedNotificationMetadata on API 37+")
mark("Notification", "createSemanticStyleAnnotation", "Implemented",
     "TokiSemanticStyle.toAndroidSemanticStyleAnnotation on API 37+")
mark("Notification.Metric", "getLabel getSemanticStyle getValue", "Implemented", "TokiMetric and framework conversions")
mark("Notification.MetricStyle", "addMetric setMetrics getMetrics setCriticalMetric getCriticalMetric", "Implemented",
     "TokiMetricStyle metrics and critical selection on API 37+")
mark("Notification.Metric.FixedInt", "getValue getUnit", "Implemented", "TokiMetricValue.FixedInt")
mark("Notification.Metric.FixedFloat", "getValue getUnit getMinFractionDigits getMaxFractionDigits",
     "Implemented", "TokiMetricValue.FixedFloat")
mark("Notification.Metric.FixedText", "getValue getUnit", "Implemented", "TokiMetricValue.FixedText")
mark("Notification.Metric.FixedDate", "getValue getFormat", "Implemented", "TokiMetricValue.FixedDate")
mark("Notification.Metric.FixedTime", "getValue", "Implemented", "TokiMetricValue.FixedTime")
mark("Notification.Metric.TimeDifference", "forPausedStopwatch forPausedTimer forStopwatch forTimer "
     "getFormat getPausedDuration getZeroElapsedRealtime getZeroTime isStopwatch isTimer", "Implemented",
     "TokiMetricValue.TimeDifference clock, direction and format")
mark("Notification.BridgedNotificationMetadata", "<init> getAppIcon getChannelId getOriginDeviceName getPackageName",
     "Implemented", "TokiBridgedNotificationMetadata and framework conversions")
mark("Notification.BubbleMetadata", "getAutoExpandBubble getDeleteIntent getDesiredHeight getDesiredHeightResId getIcon getIntent "
     "getShortcutId isBubbleSuppressable isBubbleSuppressed isNotificationSuppressed",
     "Implemented", "TokiBubbleSnapshot")
mark("StatusBarNotification", "getPackageName getOpPkg getUser getId getTag getKey "
     "getNotification getPostTime getGroupKey isOngoing isClearable", "Implemented",
     "TokiStatusBarNotification snapshot")
mark("StatusBarNotification", "getUid getOverrideGroupKey isGroup isAppGroup", "Implemented",
     "TokiStatusBarNotification snapshot with version guards")
mark("StatusBarNotification", "setOverrideGroupKey", "Implemented",
     "TokiStatusBarNotification.withOverrideGroupKey returns a regrouped local copy")
mark("StatusBarNotification", "<init>/1", "Implemented", "Parcel.readTokiStatusBarNotification")
mark("NotificationChannel", "getId getName setName getDescription setDescription getGroup setGroup "
     "getImportance setImportance", "Implemented", "TokiChannel and TokiRegisteredChannel")
mark("NotificationChannel", "shouldVibrate canBubble", "Implemented", "TokiRegisteredChannel snapshot")
mark("NotificationChannel", "setAllowBubbles", "Partial", "TokiChannel.allowBubblesOnAndroid10 applies on API 29")
mark("NotificationChannel", "getSound getAudioAttributes getVibrationPattern getVibrationEffect getLightColor "
     "shouldShowLights canShowBadge canBypassDnd getLockscreenVisibility getConversationId getParentChannelId "
     "getOriginalImportance isImportantConversation hasUserSetImportance hasUserSetSound isBlockable isConversation isDemoted",
     "Implemented", "TokiRegisteredChannel snapshot with version guards")
mark("NotificationChannel", "setConversationId", "Implemented", "TokiChannel.conversation on API 30+")
mark("NotificationChannel", "enableLights setLightColor enableVibration setVibrationPattern setVibrationEffect "
     "setShowBadge setSound setBypassDnd setBlockable",
     "Implemented", "TokiChannel configures initial channel settings on the supported Android versions")
mark("NotificationChannel", "setLockscreenVisibility", "Implemented",
     "TokiChannel.lockscreenVisibility sets the value on the framework channel")
mark("NotificationChannel.Builder", "setDescription setGroup setImportance setName", "Implemented", "Corresponding TokiChannel option")
mark("NotificationChannel.Builder", "setConversationId", "Implemented", "TokiChannel.conversation on API 30+")
mark("NotificationChannel.Builder", "setLightColor setLightsEnabled setShowBadge setSound setVibrationEnabled setVibrationPattern",
     "Implemented", "Corresponding TokiChannel options")
mark("NotificationChannelGroup", "getId getName getDescription setDescription isBlocked", "Implemented",
     "TokiChannelGroup and TokiRegisteredChannelGroup")
mark("NotificationChannelGroup", "getChannels", "Implemented", "TokiRegisteredChannelGroup.channels")
mark("NotificationChannelGroup.Builder", "setName setDescription", "Implemented", "Corresponding TokiChannelGroup option")
mark("NotificationChannel", "toBuilder", "Implemented", "TokiRegisteredChannel exports editable AndroidX settings")
mark("NotificationChannelGroup", "toBuilder", "Implemented", "TokiRegisteredChannelGroup exports editable AndroidX settings")
mark("NotificationChannel.Builder", "build", "Implemented", "TokiChannel exports an AndroidX channel")
mark("NotificationChannelGroup.Builder", "build", "Implemented", "TokiChannelGroup exports an AndroidX group")
mark("PendingIntent", "getActivity getActivities getBroadcast getService getForegroundService", "Partial",
     "TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens")
mark("PendingIntent", "getCreatorPackage getCreatorUid getCreatorUserHandle getIntentSender "
     "isActivity isBroadcast isService isForegroundService isImmutable", "Implemented", "TokiPendingIntentSnapshot")
mark("PendingIntent", "cancel", "Implemented", "TokiTarget.cancelPendingIntent resolves and cancels an existing token")
mark("PendingIntent", "send", "Implemented", "PendingIntent.sendTokiPendingIntent with typed submission and completion")
mark("PendingIntent.OnFinished", "onSendFinished", "Implemented", "TokiPendingIntentDelivery callback")
mark("Person", "getName getIcon getUri getKey isBot isImportant", "Implemented", "TokiPerson fields")
mark("Person", "toBundle fromBundle", "Implemented", "TokiPerson supports the AndroidX bundle format")
mark("Person", "toBuilder", "Implemented", "TokiPerson converts to an editable AndroidX or framework builder")
mark("Person.Builder", "build setName setIcon setUri setKey setBot setImportant", "Implemented", "TokiPerson constructor")
mark("RemoteInput", "getResultKey getLabel getChoices getAllowFreeFormInput getAllowedDataTypes "
     "getEditChoicesBeforeSending getExtras isDataOnly", "Implemented", "TokiTextInput options and AndroidX conversion")
mark("RemoteInput.Builder", "setLabel setChoices setAllowFreeFormInput setAllowDataType setEditChoicesBeforeSending addExtras getExtras build",
     "Implemented", "TokiTextInput.toAndroidRemoteInputCompat")
mark("RemoteInput", "getDataResultsFromIntent getResultsSource setResultsSource addDataResultToIntent",
     "Implemented", "TokiInputResult and Intent reply extensions")
mark("RemoteInput", "getResultsFromIntent addResultsToIntent", "Implemented",
     "Intent.getTokiTextResults and addTokiInputResults support multiple keys")
mark("RemoteInput.Builder", "<init>", "Implemented", "TokiTextInput constructor and Android conversions")
mark("Notification.ProgressStyle.Point", "getSemanticStyle setSemanticStyle", "Implemented",
     "TokiProgressStyle.Point.semanticStyle on API 37+")
mark("Notification.ProgressStyle.Segment", "getSemanticStyle setSemanticStyle", "Implemented",
     "TokiProgressStyle.Segment.semanticStyle on API 37+")

mark("Manifest.permission", "POST_NOTIFICATIONS", "Partial", "getBlockReason checks permission. The app requests it", "app")
mark("Manifest.permission", "ACCESS_NOTIFICATION_POLICY BIND_CONDITION_PROVIDER_SERVICE", "External", "System policy access", "zen")
mark("Manifest.permission", "BIND_NOTIFICATION_LISTENER_SERVICE", "External", "System binding permission", "listener")
mark("Manifest.permission", "USE_FULL_SCREEN_INTENT", "External", "App manifest and user authorization", "fullscreen")
mark("Manifest.permission", "POST_PROMOTED_NOTIFICATIONS", "External", "App manifest declaration", "expanded-progress")
mark("Settings", "ACTION_APP_NOTIFICATION_SETTINGS ACTION_CHANNEL_NOTIFICATION_SETTINGS EXTRA_APP_PACKAGE EXTRA_CHANNEL_ID",
     "Implemented", "Optional toki-extensions app and channel settings helpers supply package and channel IDs", "settings")
mark("Settings", "ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS ACTION_ALL_APPS_NOTIFICATION_SETTINGS",
     "Implemented", "Optional toki-extensions bubble and all-app settings helpers check the Android version", "settings")
mark("Settings", "ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS ACTION_ZEN_MODE_PRIORITY_SETTINGS", "External", "Policy settings intent", "zen")
mark("Settings", "ACTION_NOTIFICATION_LISTENER_SETTINGS ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS "
     "ACTION_NOTIFICATION_ASSISTANT_SETTINGS EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME", "External", "Listener settings intent", "listener")
mark("NotificationListenerService", "getActiveNotifications/0 onListenerConnected onListenerDisconnected "
     "onNotificationPosted/1 onNotificationRemoved/1", "External", "Used by the optional toki-listener module", "listener")
mark("Settings", "ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT", "External", "Full-screen authorization settings", "fullscreen")
mark("Settings", "ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS", "Implemented",
     "Optional toki-extensions helper opens this app's promotion settings from API 36", "expanded-progress")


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
    if owner == "Notification" and api.kind == "type":
        return "Implemented", "TokiNotification builds Android notifications and reads snapshots", ""
    if api.owner == "android/app/Notification" and api.kind == "constructor" and api.arity == 0:
        return "Implemented", "createTokiAndroidNotification creates an empty framework notification for interop", ""
    if owner == "Notification.Builder" and (api.kind == "type" or (api.kind == "constructor" and api.arity == 2)):
        return "Implemented", "Toki exports editable framework and AndroidX notification builders", ""
    if owner in {"Notification.BigTextStyle", "Notification.BigPictureStyle", "Notification.InboxStyle"}:
        if api.kind in {"type", "constructor"}:
            return "Implemented", "Toki style models and their typed Android conversions", ""
    if api.owner == "androidx/core/app/NotificationCompat$Builder" and api.name in {
        "createContentView", "createBigContentView", "createHeadsUpContentView",
    }:
        return "Implemented", "Notification.createTokiContentView generates collapsed, expanded and heads-up views", ""
    if owner == "Notification.DecoratedCustomViewStyle" and api.kind in {"type", "constructor"}:
        return "Implemented", "TokiDecoratedCustomViewStyle", ""
    if owner == "Notification.TvExtender":
        return "Implemented", "TokiTvOptions and Notification.getTokiTvOptions", ""
    if owner == "Notification.ProjectedExtender":
        return "Implemented", "TokiProjectedOptions and Notification.getTokiProjectedOpen on API 37+", ""
    if owner == "Notification.BridgedNotificationMetadata" and api.kind == "type":
        return "Implemented", "TokiBridgedNotificationMetadata and framework conversions", ""
    if owner in {"Notification.BubbleMetadata", "Notification.BubbleMetadata.Builder"} and api.kind == "type":
        return "Implemented", "Toki bubble models and their Android conversion", ""
    if owner in {"Notification.MessagingStyle", "Notification.MessagingStyle.Message"} and api.kind in {"type", "constructor"}:
        return "Implemented", "TokiMessagingStyle or TokiMessage", ""
    if owner in {"Person", "Person.Builder"} and (api.kind == "type" or
                                                 (owner == "Person.Builder" and api.kind == "constructor" and api.arity == 0)):
        return "Implemented", "TokiPerson and its Android conversions", ""
    if owner in {"Notification.MediaStyle", "Notification.DecoratedMediaCustomViewStyle"} and api.kind in {"type", "constructor"}:
        return "Implemented", "TokiMediaStyle with optional decorated custom views", ""
    if owner == "PendingIntent" and api.kind == "type":
        return "Implemented", "TokiTarget wraps or resolves an Android token", ""
    if owner == "PendingIntent.CanceledException" and api.kind == "type":
        return "Implemented", "PendingIntent.sendTokiPendingIntentOrThrow propagates the framework cancellation exception", ""
    if owner in {"Notification.Extender", "Notification.Action.Extender"} and api.kind == "type":
        return "Implemented", "Toki's Android and AndroidX conversions accept app-supplied extenders", ""
    if owner == "Notification.Action.SemanticAction" and api.kind == "type":
        return "Implemented", "TokiSemanticAction selects and reads action semantics", ""
    if owner == "Notification.Style" and api.kind == "type":
        return "Partial", "TokiNotificationStyle converts supported templates for Android and AndroidX", "extensions"
    if owner == "StatusBarNotification" and api.kind == "type":
        return "Implemented", "TokiStatusBarNotification and Android conversion", ""
    if owner in {"NotificationChannel", "NotificationChannelGroup", "NotificationChannel.Builder",
                 "NotificationChannelGroup.Builder"} and api.kind in {"type", "constructor"}:
        return "Implemented", "TokiChannel or TokiChannelGroup and Android conversions", ""
    if owner == "PendingIntent.OnFinished" and api.kind == "type":
        return "Implemented", "TokiPendingIntentDelivery callback", ""
    if owner in {
        "Notification.Metric", "Notification.MetricStyle", "Notification.Metric.MetricValue", "Notification.Metric.FixedInt",
        "Notification.Metric.FixedFloat", "Notification.Metric.FixedText", "Notification.Metric.FixedDate",
        "Notification.Metric.FixedTime", "Notification.Metric.TimeDifference",
    } and api.kind in {"type", "constructor"}:
        return "Implemented", "TokiMetricStyle, TokiMetric and native value conversions", ""
    if owner in {"Notification.Action", "Notification.Action.Builder", "RemoteInput", "RemoteInput.Builder"} and api.kind == "type":
        return "Implemented", "TokiAction or TokiTextInput and its Android conversions", ""
    if owner in {"Notification.Action", "Notification.Action.Builder"} and api.kind == "constructor" and api.arity == 3:
        return "Implemented", "TokiAction constructor and Android conversions", ""
    if owner == "Notification.WearableExtender":
        return "Implemented", "TokiWearableOptions and Notification.getTokiWearableOptions", ""
    if owner == "Notification.Action.WearableExtender":
        return "Implemented", "TokiWearableActionOptions and TokiActionSnapshot.wearable", ""
    if owner in {"Notification.CarExtender", "Notification.CarExtender.Builder",
                 "Notification.CarExtender.UnreadConversation", "Notification.CarExtender.UnreadConversation.Builder"}:
        return "Implemented", "TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions", ""
    if owner == "Notification.CallStyle" and api.kind in {"type", "method"}:
        return "Implemented", "TokiCallStyle and its AndroidX conversion", ""
    if owner == "Notification.CallStyle" and api.kind == "constructor" and api.arity == 1:
        return "Implemented", "TokiCallStyle.toAndroidCallStyleCompat attaches a configured call style to a builder", ""
    if owner == "Notification.CallStyle" and api.kind == "constructor" and api.arity == 0:
        return "Partial", "Toki reconstructs a configured call style from notification metadata", "media"
    if api.owner == "androidx/core/app/NotificationCompatExtras" and api.kind == "type":
        return "Partial", "Toki reads archived AndroidX grouping and per-action extras through a typed model", ""
    if owner == "Notification.Style" and api.kind == "constructor":
        return "Partial", "Toki can construct and attach a concrete AndroidX style from custom views", "extensions"
    if api.owner == "androidx/core/app/NotificationCompat$Builder" and api.name in {
        "setSound", "setVibrate", "setLights", "setDefaults",
    }:
        return "Implemented", "TokiLegacyAlerts on API 21–25", ""
    if owner == "NotificationSideChannelService":
        return "Reference", "Legacy AndroidX side channel for API 19 and earlier", ""
    if owner.startswith(("NotificationListener", "NotificationAssistantService")):
        return "External", "Opt-in listener or assistant service", "listener"
    if owner.startswith(("AutomaticZenRule", "Zen", "NotificationManager.Policy", "Condition")):
        return "External", "Interruption policy integration", "zen"
    if owner in {"Notification.ProgressStyle", "Notification.ProgressStyle.Point", "Notification.ProgressStyle.Segment"}:
        if api.kind in {"type", "constructor"} or api.name in {
            "addProgressPoint", "addProgressSegment", "getProgress", "getProgressMax",
            "getProgressEndIcon", "getProgressStartIcon", "getProgressTrackerIcon",
            "getProgressPoints", "getProgressSegments", "isProgressIndeterminate", "isStyledByProgress",
            "setProgress", "setProgressIndeterminate", "setStyledByProgress", "setProgressPoints",
            "setProgressSegments", "setProgressEndIcon", "setProgressStartIcon", "setProgressTrackerIcon",
            "getLength", "getPosition", "getId", "setId", "getColor", "setColor",
        }:
            return "Implemented", "TokiProgressStyle or its Android conversion", ""
        return "Interop", "Progress style builder", "expanded-progress"
    if owner.startswith(("Notification.CallStyle", "Notification.MediaStyle", "Notification.DecoratedMedia")):
        return "Interop", "Media or call style", "media"
    if "Extender" in owner or owner.startswith(("Notification.Metric", "Notification.Bridged")):
        return "Interop", "Specialized platform presentation", "extensions"
    if owner.startswith(("Notification.Action", "RemoteInput")):
        return "Interop", "Native action or input type", "actions" if owner.startswith("Notification.Action") else ""
    if owner == "NotificationManager.NotificationWithIdAndTag":
        return "Implemented", "Toki.Post and Toki.NativePost describe batch entries", ""
    if owner.startswith("NotificationManager"):
        return "External", "Direct Android or AndroidX integration", ""
    if owner in {"Context", "Manifest.permission", "Settings"}:
        return "Reference", "Supporting framework declaration", ""
    return "Interop", "Available through the platform or AndroidX types", ""
