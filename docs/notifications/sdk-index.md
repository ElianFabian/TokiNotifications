# Android notification API index through SDK 37.1

Android SDK Platform 37.1 revision 1 lists 66 types and 1,236 fields, constructors and methods in the selected families and supporting classes. Look up a signature here to find its introduction level. The [platform research](research.md) explains when to use it and which behaviors depend on the app’s target SDK.

The source is `platforms/android-37.1/data/api-versions.xml`, distributed with Android SDK Platform 37.1. Coverage includes the public classes in `android.service.notification` and the `Notification`, `NotificationManager`, `NotificationChannel`, `NotificationChannelGroup`, `AutomaticZenRule`, `Person`, `RemoteInput` and `PendingIntent` families in `android.app`, including nested types. The final sections index relevant members of `Service`, `Context`, `ServiceInfo`, `Manifest.permission` and `Settings` for service operations, permissions and settings. Each class links to the official reference for parameters, full types and contracts. [Official 37 to 37.1 API diff](https://developer.android.com/sdk/api_diff/37.1/changes/changes-summary).

The [notification API tracker](coverage/README.md) adds coverage status, effort and priority for the platform and AndroidX inventories.

Rows are grouped by the API level that introduced each symbol. Entries before API 21 show what was already available at the start of the research period. Members, overloads, deprecations and removals come from the SDK XML. Signatures use abbreviated JVM types. The main study covers related APIs in other packages, permissions, behavior changes and AndroidX.

## AutomaticZenRule

Available since API 24. [AutomaticZenRule reference](https://developer.android.com/reference/android/app/AutomaticZenRule).

| API | Members |
| --- | --- |
| 24 | `CREATOR` |
| 24 | `AutomaticZenRule(Parcel)` · `AutomaticZenRule(String, ComponentName, Uri, int, boolean)` (deprecated in 29) · `getConditionId() → Uri` · `getCreationTime() → long` · `getInterruptionFilter() → int` |
| 24 | `getName() → String` · `getOwner() → ComponentName` · `isEnabled() → boolean` · `setConditionId(Uri) → void` · `setEnabled(boolean) → void` |
| 24 | `setInterruptionFilter(int) → void` · `setName(String) → void` |
| 29 | `AutomaticZenRule(String, ComponentName, ComponentName, Uri, ZenPolicy, int, boolean)` · `getConfigurationActivity() → ComponentName` · `getZenPolicy() → ZenPolicy` · `setConfigurationActivity(ComponentName) → void` · `setZenPolicy(ZenPolicy) → void` |
| 35 | `TYPE_BEDTIME` · `TYPE_DRIVING` · `TYPE_IMMERSIVE` · `TYPE_MANAGED` · `TYPE_OTHER` |
| 35 | `TYPE_SCHEDULE_CALENDAR` · `TYPE_SCHEDULE_TIME` · `TYPE_THEATER` · `TYPE_UNKNOWN` |
| 35 | `getDeviceEffects() → ZenDeviceEffects` · `getIconResId() → int` · `getTriggerDescription() → String` · `getType() → int` · `isManualInvocationAllowed() → boolean` |
| 35 | `setDeviceEffects(ZenDeviceEffects) → void` |
| 37 | `TYPE_TRANSIT` |

## AutomaticZenRule.Builder

Available since API 35. [AutomaticZenRule.Builder reference](https://developer.android.com/reference/android/app/AutomaticZenRule.Builder).

| API | Members |
| --- | --- |
| 35 | `Builder(AutomaticZenRule)` · `Builder(String, Uri)` · `build() → AutomaticZenRule` · `setConditionId(Uri) → AutomaticZenRule.Builder` · `setConfigurationActivity(ComponentName) → AutomaticZenRule.Builder` |
| 35 | `setDeviceEffects(ZenDeviceEffects) → AutomaticZenRule.Builder` · `setEnabled(boolean) → AutomaticZenRule.Builder` · `setIconResId(int) → AutomaticZenRule.Builder` · `setInterruptionFilter(int) → AutomaticZenRule.Builder` · `setManualInvocationAllowed(boolean) → AutomaticZenRule.Builder` |
| 35 | `setName(String) → AutomaticZenRule.Builder` · `setOwner(ComponentName) → AutomaticZenRule.Builder` · `setTriggerDescription(String) → AutomaticZenRule.Builder` · `setType(int) → AutomaticZenRule.Builder` · `setZenPolicy(ZenPolicy) → AutomaticZenRule.Builder` |

## Notification

Available since API 1. [Notification reference](https://developer.android.com/reference/android/app/Notification).

| API | Members |
| --- | --- |
| 1 | `CREATOR` · `DEFAULT_ALL` · `DEFAULT_LIGHTS` · `DEFAULT_SOUND` · `DEFAULT_VIBRATE` |
| 1 | `FLAG_AUTO_CANCEL` · `FLAG_INSISTENT` · `FLAG_NO_CLEAR` · `FLAG_ONGOING_EVENT` · `FLAG_ONLY_ALERT_ONCE` |
| 1 | `FLAG_SHOW_LIGHTS` (deprecated in 26) · `STREAM_DEFAULT` (deprecated in 21) · `audioStreamType` (deprecated in 21) · `contentIntent` · `contentView` (deprecated in 24) |
| 1 | `defaults` (deprecated in 26) · `deleteIntent` · `flags` · `icon` (deprecated in 23) · `iconLevel` |
| 1 | `ledARGB` (deprecated in 26) · `ledOffMS` (deprecated in 26) · `ledOnMS` (deprecated in 26) · `number` · `sound` (deprecated in 26) |
| 1 | `tickerText` · `vibrate` (deprecated in 26) · `when` |
| 1 | `Notification()` · `Notification(int, CharSequence, long)` (deprecated in 15) · `Notification(Parcel)` · `setLatestEventInfo(Context, CharSequence, CharSequence, PendingIntent) → void` (deprecated in 15) (removed in 23) |
| 5 | `FLAG_FOREGROUND_SERVICE` |
| 9 | `fullScreenIntent` |
| 9 | `clone() → Notification` |
| 11 | `FLAG_HIGH_PRIORITY` (deprecated in 16) · `largeIcon` (deprecated in 23) · `tickerView` (deprecated in 21) |
| 16 | `PRIORITY_DEFAULT` (deprecated in 26) · `PRIORITY_HIGH` (deprecated in 26) · `PRIORITY_LOW` (deprecated in 26) · `PRIORITY_MAX` (deprecated in 26) · `PRIORITY_MIN` (deprecated in 26) |
| 16 | `bigContentView` (deprecated in 24) · `priority` (deprecated in 26) |
| 19 | `EXTRA_INFO_TEXT` · `EXTRA_LARGE_ICON` (deprecated in 26) · `EXTRA_LARGE_ICON_BIG` · `EXTRA_PEOPLE` (deprecated in 28) · `EXTRA_PICTURE` |
| 19 | `EXTRA_PROGRESS` · `EXTRA_PROGRESS_INDETERMINATE` · `EXTRA_PROGRESS_MAX` · `EXTRA_SHOW_CHRONOMETER` · `EXTRA_SHOW_WHEN` |
| 19 | `EXTRA_SMALL_ICON` (deprecated in 26) · `EXTRA_SUB_TEXT` · `EXTRA_SUMMARY_TEXT` · `EXTRA_TEXT` · `EXTRA_TEXT_LINES` |
| 19 | `EXTRA_TITLE` · `EXTRA_TITLE_BIG` · `actions` · `extras` |
| 20 | `FLAG_GROUP_SUMMARY` · `FLAG_LOCAL_ONLY` |
| 20 | `getGroup() → String` · `getSortKey() → String` |
| 21 | `AUDIO_ATTRIBUTES_DEFAULT` · `CATEGORY_ALARM` · `CATEGORY_CALL` · `CATEGORY_EMAIL` · `CATEGORY_ERROR` |
| 21 | `CATEGORY_EVENT` · `CATEGORY_MESSAGE` · `CATEGORY_PROGRESS` · `CATEGORY_PROMO` · `CATEGORY_RECOMMENDATION` |
| 21 | `CATEGORY_SERVICE` · `CATEGORY_SOCIAL` · `CATEGORY_STATUS` · `CATEGORY_SYSTEM` · `CATEGORY_TRANSPORT` |
| 21 | `COLOR_DEFAULT` · `EXTRA_BACKGROUND_IMAGE_URI` · `EXTRA_BIG_TEXT` · `EXTRA_COMPACT_ACTIONS` · `EXTRA_MEDIA_SESSION` |
| 21 | `EXTRA_TEMPLATE` · `INTENT_CATEGORY_NOTIFICATION_PREFERENCES` · `VISIBILITY_PRIVATE` · `VISIBILITY_PUBLIC` · `VISIBILITY_SECRET` |
| 21 | `audioAttributes` (deprecated in 26) · `category` · `color` · `headsUpContentView` (deprecated in 24) · `publicVersion` |
| 21 | `visibility` |
| 23 | `CATEGORY_REMINDER` |
| 23 | `getLargeIcon() → Icon` · `getSmallIcon() → Icon` |
| 24 | `EXTRA_CHRONOMETER_COUNT_DOWN` · `EXTRA_CONVERSATION_TITLE` · `EXTRA_MESSAGES` · `EXTRA_REMOTE_INPUT_HISTORY` · `EXTRA_SELF_DISPLAY_NAME` (deprecated in 28) |
| 26 | `BADGE_ICON_LARGE` · `BADGE_ICON_NONE` · `BADGE_ICON_SMALL` · `EXTRA_AUDIO_CONTENTS_URI` · `EXTRA_CHANNEL_ID` |
| 26 | `EXTRA_COLORIZED` · `EXTRA_HISTORIC_MESSAGES` · `EXTRA_NOTIFICATION_ID` · `EXTRA_NOTIFICATION_TAG` · `GROUP_ALERT_ALL` |
| 26 | `GROUP_ALERT_CHILDREN` · `GROUP_ALERT_SUMMARY` |
| 26 | `getBadgeIconType() → int` · `getChannelId() → String` · `getGroupAlertBehavior() → int` · `getSettingsText() → CharSequence` · `getShortcutId() → String` |
| 26 | `getTimeoutAfter() → long` |
| 28 | `CATEGORY_NAVIGATION` · `EXTRA_CHANNEL_GROUP_ID` · `EXTRA_IS_GROUP_CONVERSATION` · `EXTRA_MESSAGING_PERSON` · `EXTRA_PEOPLE_LIST` |
| 28 | `EXTRA_REMOTE_INPUT_DRAFT` |
| 29 | `FLAG_BUBBLE` |
| 29 | `getAllowSystemGeneratedContextualActions() → boolean` · `getBubbleMetadata() → Notification.BubbleMetadata` · `getLocusId() → LocusId` |
| 30 | `findRemoteInputActionPair(boolean) → Pair` · `getContextualActions() → List` |
| 31 | `CATEGORY_LOCATION_SHARING` · `CATEGORY_MISSED_CALL` · `CATEGORY_STOPWATCH` · `CATEGORY_WORKOUT` · `EXTRA_ANSWER_COLOR` |
| 31 | `EXTRA_ANSWER_INTENT` · `EXTRA_CALL_IS_VIDEO` · `EXTRA_CALL_PERSON` · `EXTRA_DECLINE_COLOR` · `EXTRA_DECLINE_INTENT` |
| 31 | `EXTRA_HANG_UP_INTENT` · `EXTRA_PICTURE_CONTENT_DESCRIPTION` · `EXTRA_PICTURE_ICON` · `EXTRA_SHOW_BIG_PICTURE_WHEN_COLLAPSED` · `EXTRA_VERIFICATION_ICON` |
| 31 | `EXTRA_VERIFICATION_TEXT` · `FOREGROUND_SERVICE_DEFAULT` · `FOREGROUND_SERVICE_DEFERRED` · `FOREGROUND_SERVICE_IMMEDIATE` |
| 31 | `hasImage() → boolean` |
| 34 | `EXTRA_CALL_TYPE` |
| 35 | `CATEGORY_VOICEMAIL` |
| 36 | `FLAG_PROMOTED_ONGOING` |
| 36 | `getShortCriticalText() → String` · `hasPromotableCharacteristics() → boolean` |
| 36.1 | `EXTRA_REQUEST_PROMOTED_ONGOING` |
| 36.1 | `hasSummarizedContent() → boolean` · `isRequestPromotedOngoing() → boolean` |
| 37 | `ACTION_BRIDGED_NOTIFICATION_PREFERENCES` · `EXTRA_PREFER_SMALL_ICON` · `SEMANTIC_STYLE_CAUTION` · `SEMANTIC_STYLE_DANGER` · `SEMANTIC_STYLE_INFO` |
| 37 | `SEMANTIC_STYLE_SAFE` · `SEMANTIC_STYLE_UNSPECIFIED` |
| 37 | `createSemanticStyleAnnotation(int) → Annotation` · `getBridgedNotificationMetadata() → Notification.BridgedNotificationMetadata` |

## Notification.Action

Available since API 19. [Notification.Action reference](https://developer.android.com/reference/android/app/Notification.Action).

| API | Members |
| --- | --- |
| 19 | `CREATOR` · `actionIntent` · `icon` (deprecated in 23) · `title` |
| 19 | `Action(int, CharSequence, PendingIntent)` (deprecated in 23) · `clone() → Notification.Action` |
| 20 | `getExtras() → Bundle` · `getRemoteInputs() → RemoteInput[]` |
| 23 | `getIcon() → Icon` |
| 24 | `getAllowGeneratedReplies() → boolean` |
| 26 | `getDataOnlyRemoteInputs() → RemoteInput[]` |
| 28 | `SEMANTIC_ACTION_ARCHIVE` · `SEMANTIC_ACTION_CALL` · `SEMANTIC_ACTION_DELETE` · `SEMANTIC_ACTION_MARK_AS_READ` · `SEMANTIC_ACTION_MARK_AS_UNREAD` |
| 28 | `SEMANTIC_ACTION_MUTE` · `SEMANTIC_ACTION_NONE` · `SEMANTIC_ACTION_REPLY` · `SEMANTIC_ACTION_THUMBS_DOWN` · `SEMANTIC_ACTION_THUMBS_UP` |
| 28 | `SEMANTIC_ACTION_UNMUTE` |
| 28 | `getSemanticAction() → int` |
| 29 | `isContextual() → boolean` |
| 31 | `isAuthenticationRequired() → boolean` |
| 37 | `EMPHASIS_AUTO` · `EMPHASIS_PRIMARY` · `EMPHASIS_SECONDARY` · `SEMANTIC_ACTION_PAUSE` · `SEMANTIC_ACTION_PLAY` |
| 37 | `SEMANTIC_ACTION_STOP` · `STYLE_AUTO` · `STYLE_ICON_AND_TEXT` · `STYLE_ICON_ONLY` · `STYLE_TEXT_ONLY` |
| 37 | `getEmphasisHint() → int` · `getStyleHint() → int` |

## Notification.Action.Builder

Available since API 20. [Notification.Action.Builder reference](https://developer.android.com/reference/android/app/Notification.Action.Builder).

| API | Members |
| --- | --- |
| 20 | `Builder(int, CharSequence, PendingIntent)` (deprecated in 23) · `Builder(Notification.Action)` · `addExtras(Bundle) → Notification.Action.Builder` · `addRemoteInput(RemoteInput) → Notification.Action.Builder` · `build() → Notification.Action` |
| 20 | `extend(Notification.Action.Extender) → Notification.Action.Builder` · `getExtras() → Bundle` |
| 23 | `Builder(Icon, CharSequence, PendingIntent)` |
| 24 | `setAllowGeneratedReplies(boolean) → Notification.Action.Builder` |
| 28 | `setSemanticAction(int) → Notification.Action.Builder` |
| 29 | `setContextual(boolean) → Notification.Action.Builder` |
| 31 | `setAuthenticationRequired(boolean) → Notification.Action.Builder` |
| 37 | `setEmphasisHint(int) → Notification.Action.Builder` · `setStyleHint(int) → Notification.Action.Builder` |

## Notification.Action.Extender

Available since API 20. [Notification.Action.Extender reference](https://developer.android.com/reference/android/app/Notification.Action.Extender).

| API | Members |
| --- | --- |
| 20 | `extend(Notification.Action.Builder) → Notification.Action.Builder` |

## Notification.Action.WearableExtender

Available since API 20. [Notification.Action.WearableExtender reference](https://developer.android.com/reference/android/app/Notification.Action.WearableExtender).

| API | Members |
| --- | --- |
| 20 | `WearableExtender()` · `WearableExtender(Notification.Action)` · `clone() → Notification.Action.WearableExtender` · `isAvailableOffline() → boolean` · `setAvailableOffline(boolean) → Notification.Action.WearableExtender` |
| 22 | `getCancelLabel() → CharSequence` (deprecated in 28) · `getConfirmLabel() → CharSequence` (deprecated in 28) · `getInProgressLabel() → CharSequence` (deprecated in 28) · `setCancelLabel(CharSequence) → Notification.Action.WearableExtender` (deprecated in 28) · `setConfirmLabel(CharSequence) → Notification.Action.WearableExtender` (deprecated in 28) |
| 22 | `setInProgressLabel(CharSequence) → Notification.Action.WearableExtender` (deprecated in 28) |
| 24 | `getHintLaunchesActivity() → boolean` · `setHintLaunchesActivity(boolean) → Notification.Action.WearableExtender` |
| 25 | `getHintDisplayActionInline() → boolean` · `setHintDisplayActionInline(boolean) → Notification.Action.WearableExtender` |

## Notification.BigPictureStyle

Available since API 16. [Notification.BigPictureStyle reference](https://developer.android.com/reference/android/app/Notification.BigPictureStyle).

| API | Members |
| --- | --- |
| 16 | `BigPictureStyle()` · `BigPictureStyle(Notification.Builder)` (deprecated in 24) · `bigLargeIcon(Bitmap) → Notification.BigPictureStyle` · `bigPicture(Bitmap) → Notification.BigPictureStyle` · `setBigContentTitle(CharSequence) → Notification.BigPictureStyle` |
| 16 | `setSummaryText(CharSequence) → Notification.BigPictureStyle` |
| 23 | `bigLargeIcon(Icon) → Notification.BigPictureStyle` |
| 31 | `bigPicture(Icon) → Notification.BigPictureStyle` · `setContentDescription(CharSequence) → Notification.BigPictureStyle` · `showBigPictureWhenCollapsed(boolean) → Notification.BigPictureStyle` |

## Notification.BigTextStyle

Available since API 16. [Notification.BigTextStyle reference](https://developer.android.com/reference/android/app/Notification.BigTextStyle).

| API | Members |
| --- | --- |
| 16 | `BigTextStyle()` · `BigTextStyle(Notification.Builder)` (deprecated in 24) · `bigText(CharSequence) → Notification.BigTextStyle` · `setBigContentTitle(CharSequence) → Notification.BigTextStyle` · `setSummaryText(CharSequence) → Notification.BigTextStyle` |

## Notification.BridgedNotificationMetadata

Available since API 37. [Notification.BridgedNotificationMetadata reference](https://developer.android.com/reference/android/app/Notification.BridgedNotificationMetadata).

| API | Members |
| --- | --- |
| 37 | `CREATOR` |
| 37 | `BridgedNotificationMetadata(String, String, String, Icon)` · `getAppIcon() → Icon` · `getChannelId() → String` · `getOriginDeviceName() → String` · `getPackageName() → String` |

## Notification.BubbleMetadata

Available since API 29. [Notification.BubbleMetadata reference](https://developer.android.com/reference/android/app/Notification.BubbleMetadata).

| API | Members |
| --- | --- |
| 29 | `CREATOR` |
| 29 | `getAutoExpandBubble() → boolean` · `getDeleteIntent() → PendingIntent` · `getDesiredHeight() → int` · `getDesiredHeightResId() → int` · `getIcon() → Icon` |
| 29 | `getIntent() → PendingIntent` · `isNotificationSuppressed() → boolean` |
| 30 | `getShortcutId() → String` |
| 31 | `isBubbleSuppressable() → boolean` · `isBubbleSuppressed() → boolean` |

## Notification.BubbleMetadata.Builder

Available since API 29. [Notification.BubbleMetadata.Builder reference](https://developer.android.com/reference/android/app/Notification.BubbleMetadata.Builder).

| API | Members |
| --- | --- |
| 29 | `Builder()` (deprecated in 30) · `build() → Notification.BubbleMetadata` · `setAutoExpandBubble(boolean) → Notification.BubbleMetadata.Builder` · `setDeleteIntent(PendingIntent) → Notification.BubbleMetadata.Builder` · `setDesiredHeight(int) → Notification.BubbleMetadata.Builder` |
| 29 | `setDesiredHeightResId(int) → Notification.BubbleMetadata.Builder` · `setIcon(Icon) → Notification.BubbleMetadata.Builder` · `setIntent(PendingIntent) → Notification.BubbleMetadata.Builder` · `setSuppressNotification(boolean) → Notification.BubbleMetadata.Builder` |
| 30 | `Builder(PendingIntent, Icon)` · `Builder(String)` |
| 31 | `setSuppressableBubble(boolean) → Notification.BubbleMetadata.Builder` |

## Notification.Builder

Available since API 11. [Notification.Builder reference](https://developer.android.com/reference/android/app/Notification.Builder).

| API | Members |
| --- | --- |
| 11 | `Builder(Context)` (deprecated in 26) · `getNotification() → Notification` (deprecated in 16) · `setAutoCancel(boolean) → Notification.Builder` · `setContent(RemoteViews) → Notification.Builder` (deprecated in 24) · `setContentInfo(CharSequence) → Notification.Builder` (deprecated in 24) |
| 11 | `setContentIntent(PendingIntent) → Notification.Builder` · `setContentText(CharSequence) → Notification.Builder` · `setContentTitle(CharSequence) → Notification.Builder` · `setDefaults(int) → Notification.Builder` (deprecated in 26) · `setDeleteIntent(PendingIntent) → Notification.Builder` |
| 11 | `setFullScreenIntent(PendingIntent, boolean) → Notification.Builder` · `setLargeIcon(Bitmap) → Notification.Builder` · `setLights(int, int, int) → Notification.Builder` (deprecated in 26) · `setNumber(int) → Notification.Builder` · `setOngoing(boolean) → Notification.Builder` |
| 11 | `setOnlyAlertOnce(boolean) → Notification.Builder` · `setSmallIcon(int) → Notification.Builder` · `setSmallIcon(int, int) → Notification.Builder` · `setSound(Uri) → Notification.Builder` (deprecated in 26) · `setSound(Uri, int) → Notification.Builder` (deprecated in 21) |
| 11 | `setTicker(CharSequence) → Notification.Builder` · `setTicker(CharSequence, RemoteViews) → Notification.Builder` (deprecated in 21) · `setVibrate(long[]) → Notification.Builder` (deprecated in 26) · `setWhen(long) → Notification.Builder` |
| 14 | `setProgress(int, int, boolean) → Notification.Builder` |
| 16 | `addAction(int, CharSequence, PendingIntent) → Notification.Builder` (deprecated in 23) · `build() → Notification` · `setPriority(int) → Notification.Builder` (deprecated in 26) · `setStyle(Notification.Style) → Notification.Builder` · `setSubText(CharSequence) → Notification.Builder` |
| 16 | `setUsesChronometer(boolean) → Notification.Builder` |
| 17 | `setShowWhen(boolean) → Notification.Builder` |
| 19 | `setExtras(Bundle) → Notification.Builder` |
| 20 | `addAction(Notification.Action) → Notification.Builder` · `addExtras(Bundle) → Notification.Builder` · `extend(Notification.Extender) → Notification.Builder` · `getExtras() → Bundle` · `setGroup(String) → Notification.Builder` |
| 20 | `setGroupSummary(boolean) → Notification.Builder` · `setLocalOnly(boolean) → Notification.Builder` · `setSortKey(String) → Notification.Builder` |
| 21 | `addPerson(String) → Notification.Builder` (deprecated in 28) · `setCategory(String) → Notification.Builder` · `setColor(int) → Notification.Builder` · `setPublicVersion(Notification) → Notification.Builder` · `setSound(Uri, AudioAttributes) → Notification.Builder` (deprecated in 26) |
| 21 | `setVisibility(int) → Notification.Builder` |
| 23 | `setLargeIcon(Icon) → Notification.Builder` · `setSmallIcon(Icon) → Notification.Builder` |
| 24 | `createBigContentView() → RemoteViews` (deprecated in 35) · `createContentView() → RemoteViews` (deprecated in 35) · `createHeadsUpContentView() → RemoteViews` (deprecated in 35) · `recoverBuilder(Context, Notification) → Notification.Builder` · `setActions(Notification.Action[]) → Notification.Builder` |
| 24 | `setChronometerCountDown(boolean) → Notification.Builder` · `setCustomBigContentView(RemoteViews) → Notification.Builder` · `setCustomContentView(RemoteViews) → Notification.Builder` · `setCustomHeadsUpContentView(RemoteViews) → Notification.Builder` · `setRemoteInputHistory(CharSequence[]) → Notification.Builder` |
| 26 | `Builder(Context, String)` · `setBadgeIconType(int) → Notification.Builder` · `setChannelId(String) → Notification.Builder` · `setColorized(boolean) → Notification.Builder` · `setGroupAlertBehavior(int) → Notification.Builder` |
| 26 | `setSettingsText(CharSequence) → Notification.Builder` · `setShortcutId(String) → Notification.Builder` · `setTimeoutAfter(long) → Notification.Builder` |
| 28 | `addPerson(Person) → Notification.Builder` · `getStyle() → Notification.Style` |
| 29 | `setAllowSystemGeneratedContextualActions(boolean) → Notification.Builder` · `setBubbleMetadata(Notification.BubbleMetadata) → Notification.Builder` · `setLocusId(LocusId) → Notification.Builder` |
| 30 | `setFlag(int, boolean) → Notification.Builder` |
| 31 | `setForegroundServiceBehavior(int) → Notification.Builder` |
| 36 | `setShortCriticalText(String) → Notification.Builder` |
| 36.1 | `setHasSummarizedContent(boolean) → Notification.Builder` · `setRequestPromotedOngoing(boolean) → Notification.Builder` |

## Notification.CallStyle

Available since API 31. [Notification.CallStyle reference](https://developer.android.com/reference/android/app/Notification.CallStyle).

| API | Members |
| --- | --- |
| 31 | `forIncomingCall(Person, PendingIntent, PendingIntent) → Notification.CallStyle` · `forOngoingCall(Person, PendingIntent) → Notification.CallStyle` · `forScreeningCall(Person, PendingIntent, PendingIntent) → Notification.CallStyle` · `setAnswerButtonColorHint(int) → Notification.CallStyle` · `setDeclineButtonColorHint(int) → Notification.CallStyle` |
| 31 | `setIsVideo(boolean) → Notification.CallStyle` · `setVerificationIcon(Icon) → Notification.CallStyle` · `setVerificationText(CharSequence) → Notification.CallStyle` |
| 34 | `CALL_TYPE_INCOMING` · `CALL_TYPE_ONGOING` · `CALL_TYPE_SCREENING` · `CALL_TYPE_UNKNOWN` |

## Notification.CarExtender

Available since API 23. [Notification.CarExtender reference](https://developer.android.com/reference/android/app/Notification.CarExtender).

| API | Members |
| --- | --- |
| 23 | `CarExtender()` · `CarExtender(Notification)` · `getColor() → int` · `getLargeIcon() → Bitmap` · `getUnreadConversation() → Notification.CarExtender.UnreadConversation` |
| 23 | `setColor(int) → Notification.CarExtender` · `setLargeIcon(Bitmap) → Notification.CarExtender` · `setUnreadConversation(Notification.CarExtender.UnreadConversation) → Notification.CarExtender` |

## Notification.CarExtender.Builder

Available since API 23. [Notification.CarExtender.Builder reference](https://developer.android.com/reference/android/app/Notification.CarExtender.Builder).

| API | Members |
| --- | --- |
| 23 | `Builder(String)` · `addMessage(String) → Notification.CarExtender.Builder` · `build() → Notification.CarExtender.UnreadConversation` · `setLatestTimestamp(long) → Notification.CarExtender.Builder` · `setReadPendingIntent(PendingIntent) → Notification.CarExtender.Builder` |
| 23 | `setReplyAction(PendingIntent, RemoteInput) → Notification.CarExtender.Builder` |

## Notification.CarExtender.UnreadConversation

Available since API 23. [Notification.CarExtender.UnreadConversation reference](https://developer.android.com/reference/android/app/Notification.CarExtender.UnreadConversation).

| API | Members |
| --- | --- |
| 23 | `getLatestTimestamp() → long` · `getMessages() → String[]` · `getParticipant() → String` · `getParticipants() → String[]` · `getReadPendingIntent() → PendingIntent` |
| 23 | `getRemoteInput() → RemoteInput` · `getReplyPendingIntent() → PendingIntent` |

## Notification.DecoratedCustomViewStyle

Available since API 24. [Notification.DecoratedCustomViewStyle reference](https://developer.android.com/reference/android/app/Notification.DecoratedCustomViewStyle).

| API | Members |
| --- | --- |
| 24 | `DecoratedCustomViewStyle()` |

## Notification.DecoratedMediaCustomViewStyle

Available since API 24. [Notification.DecoratedMediaCustomViewStyle reference](https://developer.android.com/reference/android/app/Notification.DecoratedMediaCustomViewStyle).

| API | Members |
| --- | --- |
| 24 | `DecoratedMediaCustomViewStyle()` |

## Notification.Extender

Available since API 20. [Notification.Extender reference](https://developer.android.com/reference/android/app/Notification.Extender).

| API | Members |
| --- | --- |
| 20 | `extend(Notification.Builder) → Notification.Builder` |

## Notification.InboxStyle

Available since API 16. [Notification.InboxStyle reference](https://developer.android.com/reference/android/app/Notification.InboxStyle).

| API | Members |
| --- | --- |
| 16 | `InboxStyle()` · `InboxStyle(Notification.Builder)` (deprecated in 24) · `addLine(CharSequence) → Notification.InboxStyle` · `setBigContentTitle(CharSequence) → Notification.InboxStyle` · `setSummaryText(CharSequence) → Notification.InboxStyle` |

## Notification.MediaStyle

Available since API 21. [Notification.MediaStyle reference](https://developer.android.com/reference/android/app/Notification.MediaStyle).

| API | Members |
| --- | --- |
| 21 | `MediaStyle()` · `MediaStyle(Notification.Builder)` (deprecated in 24) · `setMediaSession(MediaSession.Token) → Notification.MediaStyle` · `setShowActionsInCompactView(int[]) → Notification.MediaStyle` |
| 34 | `setRemotePlaybackInfo(CharSequence, int, PendingIntent) → Notification.MediaStyle` |

## Notification.MessagingStyle

Available since API 24. [Notification.MessagingStyle reference](https://developer.android.com/reference/android/app/Notification.MessagingStyle).

| API | Members |
| --- | --- |
| 24 | `MAXIMUM_RETAINED_MESSAGES` |
| 24 | `MessagingStyle(CharSequence)` (deprecated in 28) · `addMessage(Notification.MessagingStyle.Message) → Notification.MessagingStyle` · `addMessage(CharSequence, long, CharSequence) → Notification.MessagingStyle` (deprecated in 28) · `getConversationTitle() → CharSequence` · `getMessages() → List` |
| 24 | `getUserDisplayName() → CharSequence` (deprecated in 28) · `setConversationTitle(CharSequence) → Notification.MessagingStyle` |
| 26 | `addHistoricMessage(Notification.MessagingStyle.Message) → Notification.MessagingStyle` · `getHistoricMessages() → List` |
| 28 | `MessagingStyle(Person)` · `addMessage(CharSequence, long, Person) → Notification.MessagingStyle` · `getUser() → Person` · `isGroupConversation() → boolean` · `setGroupConversation(boolean) → Notification.MessagingStyle` |

## Notification.MessagingStyle.Message

Available since API 24. [Notification.MessagingStyle.Message reference](https://developer.android.com/reference/android/app/Notification.MessagingStyle.Message).

| API | Members |
| --- | --- |
| 24 | `Message(CharSequence, long, CharSequence)` (deprecated in 28) · `getDataMimeType() → String` · `getDataUri() → Uri` · `getSender() → CharSequence` (deprecated in 28) · `getText() → CharSequence` |
| 24 | `getTimestamp() → long` · `setData(String, Uri) → Notification.MessagingStyle.Message` |
| 26 | `getExtras() → Bundle` |
| 28 | `Message(CharSequence, long, Person)` · `getSenderPerson() → Person` |
| 30 | `getMessagesFromBundleArray(Parcelable[]) → List` |

## Notification.Metric

Available since API 37. [Notification.Metric reference](https://developer.android.com/reference/android/app/Notification.Metric).

| API | Members |
| --- | --- |
| 37 | `Metric(Notification.Metric.MetricValue, CharSequence)` · `Metric(Notification.Metric.MetricValue, CharSequence, int)` · `getLabel() → CharSequence` · `getSemanticStyle() → int` · `getValue() → Notification.Metric.MetricValue` |

## Notification.Metric.FixedDate

Available since API 37. [Notification.Metric.FixedDate reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedDate).

| API | Members |
| --- | --- |
| 37 | `FORMAT_AUTOMATIC` · `FORMAT_LONG_DATE` · `FORMAT_SHORT_DATE` |
| 37 | `FixedDate(LocalDate)` · `FixedDate(LocalDate, int)` · `getFormat() → int` · `getValue() → LocalDate` |

## Notification.Metric.FixedFloat

Available since API 37. [Notification.Metric.FixedFloat reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedFloat).

| API | Members |
| --- | --- |
| 37 | `FixedFloat(float)` · `FixedFloat(float, CharSequence)` · `FixedFloat(float, CharSequence, int, int)` · `getMaxFractionDigits() → int` · `getMinFractionDigits() → int` |
| 37 | `getUnit() → CharSequence` · `getValue() → float` |

## Notification.Metric.FixedInt

Available since API 37. [Notification.Metric.FixedInt reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedInt).

| API | Members |
| --- | --- |
| 37 | `FixedInt(int)` · `FixedInt(int, CharSequence)` · `getUnit() → CharSequence` · `getValue() → int` |

## Notification.Metric.FixedText

Available since API 37. [Notification.Metric.FixedText reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedText).

| API | Members |
| --- | --- |
| 37 | `FixedText(CharSequence)` · `FixedText(CharSequence, CharSequence)` · `getUnit() → CharSequence` · `getValue() → CharSequence` |

## Notification.Metric.FixedTime

Available since API 37. [Notification.Metric.FixedTime reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedTime).

| API | Members |
| --- | --- |
| 37 | `FixedTime(LocalTime)` · `getValue() → LocalTime` |

## Notification.Metric.MetricValue

Available since API 37. [Notification.Metric.MetricValue reference](https://developer.android.com/reference/android/app/Notification.Metric.MetricValue).

The XML lists this type without any indexed members of its own.

## Notification.Metric.TimeDifference

Available since API 37. [Notification.Metric.TimeDifference reference](https://developer.android.com/reference/android/app/Notification.Metric.TimeDifference).

| API | Members |
| --- | --- |
| 37 | `FORMAT_ADAPTIVE` · `FORMAT_CHRONOMETER` |
| 37 | `forPausedStopwatch(Duration, int) → Notification.Metric.TimeDifference` · `forPausedTimer(Duration, int) → Notification.Metric.TimeDifference` · `forStopwatch(long, int) → Notification.Metric.TimeDifference` · `forStopwatch(Instant, int) → Notification.Metric.TimeDifference` · `forTimer(long, int) → Notification.Metric.TimeDifference` |
| 37 | `forTimer(Instant, int) → Notification.Metric.TimeDifference` · `getFormat() → int` · `getPausedDuration() → Duration` · `getZeroElapsedRealtime() → Long` · `getZeroTime() → Instant` |
| 37 | `isStopwatch() → boolean` · `isTimer() → boolean` |

## Notification.MetricStyle

Available since API 37. [Notification.MetricStyle reference](https://developer.android.com/reference/android/app/Notification.MetricStyle).

| API | Members |
| --- | --- |
| 37 | `METRIC_INDEX_NONE` |
| 37 | `MetricStyle()` · `addMetric(Notification.Metric) → Notification.MetricStyle` · `getCriticalMetric() → Notification.Metric` · `getMetrics() → List` · `setCriticalMetric(int) → Notification.MetricStyle` |
| 37 | `setMetrics(List) → Notification.MetricStyle` |

## Notification.ProgressStyle

Available since API 36. [Notification.ProgressStyle reference](https://developer.android.com/reference/android/app/Notification.ProgressStyle).

| API | Members |
| --- | --- |
| 36 | `ProgressStyle()` · `addProgressPoint(Notification.ProgressStyle.Point) → Notification.ProgressStyle` · `addProgressSegment(Notification.ProgressStyle.Segment) → Notification.ProgressStyle` · `getProgress() → int` · `getProgressEndIcon() → Icon` |
| 36 | `getProgressMax() → int` · `getProgressPoints() → List` · `getProgressSegments() → List` · `getProgressStartIcon() → Icon` · `getProgressTrackerIcon() → Icon` |
| 36 | `isProgressIndeterminate() → boolean` · `isStyledByProgress() → boolean` · `setProgress(int) → Notification.ProgressStyle` · `setProgressEndIcon(Icon) → Notification.ProgressStyle` · `setProgressIndeterminate(boolean) → Notification.ProgressStyle` |
| 36 | `setProgressPoints(List) → Notification.ProgressStyle` · `setProgressSegments(List) → Notification.ProgressStyle` · `setProgressStartIcon(Icon) → Notification.ProgressStyle` · `setProgressTrackerIcon(Icon) → Notification.ProgressStyle` · `setStyledByProgress(boolean) → Notification.ProgressStyle` |

## Notification.ProgressStyle.Point

Available since API 36. [Notification.ProgressStyle.Point reference](https://developer.android.com/reference/android/app/Notification.ProgressStyle.Point).

| API | Members |
| --- | --- |
| 36 | `Point(int)` · `getColor() → int` · `getId() → int` · `getPosition() → int` · `setColor(int) → Notification.ProgressStyle.Point` |
| 36 | `setId(int) → Notification.ProgressStyle.Point` |
| 37 | `getSemanticStyle() → int` · `setSemanticStyle(int) → Notification.ProgressStyle.Point` |

## Notification.ProgressStyle.Segment

Available since API 36. [Notification.ProgressStyle.Segment reference](https://developer.android.com/reference/android/app/Notification.ProgressStyle.Segment).

| API | Members |
| --- | --- |
| 36 | `Segment(int)` · `getColor() → int` · `getId() → int` · `getLength() → int` · `setColor(int) → Notification.ProgressStyle.Segment` |
| 36 | `setId(int) → Notification.ProgressStyle.Segment` |
| 37 | `getSemanticStyle() → int` · `setSemanticStyle(int) → Notification.ProgressStyle.Segment` |

## Notification.ProjectedExtender

Available since API 37. [Notification.ProjectedExtender reference](https://developer.android.com/reference/android/app/Notification.ProjectedExtender).

| API | Members |
| --- | --- |
| 37 | `ProjectedExtender()` · `ProjectedExtender(Notification)` · `getContentIntent() → PendingIntent` · `setContentIntent(PendingIntent) → Notification.ProjectedExtender` |

## Notification.Style

Available since API 16. [Notification.Style reference](https://developer.android.com/reference/android/app/Notification.Style).

| API | Members |
| --- | --- |
| 16 | `mBuilder` |
| 16 | `Style()` (deprecated in 35) · `build() → Notification` · `checkBuilder() → void` · `getStandardView(int) → RemoteViews` · `internalSetBigContentTitle(CharSequence) → void` |
| 16 | `internalSetSummaryText(CharSequence) → void` · `setBuilder(Notification.Builder) → void` |

## Notification.TvExtender

Available since API 35. [Notification.TvExtender reference](https://developer.android.com/reference/android/app/Notification.TvExtender).

| API | Members |
| --- | --- |
| 35 | `TvExtender()` · `TvExtender(Notification)` · `getChannelId() → String` · `getContentIntent() → PendingIntent` · `getDeleteIntent() → PendingIntent` |
| 35 | `isAvailableOnTv() → boolean` · `isSuppressShowOverApps() → boolean` · `setChannelId(String) → Notification.TvExtender` · `setContentIntent(PendingIntent) → Notification.TvExtender` · `setDeleteIntent(PendingIntent) → Notification.TvExtender` |
| 35 | `setSuppressShowOverApps(boolean) → Notification.TvExtender` |

## Notification.WearableExtender

Available since API 20. [Notification.WearableExtender reference](https://developer.android.com/reference/android/app/Notification.WearableExtender).

| API | Members |
| --- | --- |
| 20 | `SIZE_DEFAULT` (deprecated in 29) · `SIZE_FULL_SCREEN` (deprecated in 29) · `SIZE_LARGE` (deprecated in 29) · `SIZE_MEDIUM` (deprecated in 29) · `SIZE_SMALL` (deprecated in 29) |
| 20 | `SIZE_XSMALL` (deprecated in 29) · `UNSET_ACTION_INDEX` |
| 20 | `WearableExtender()` · `WearableExtender(Notification)` · `addAction(Notification.Action) → Notification.WearableExtender` · `addActions(List) → Notification.WearableExtender` · `addPage(Notification) → Notification.WearableExtender` (deprecated in 29) |
| 20 | `addPages(List) → Notification.WearableExtender` (deprecated in 29) · `clearActions() → Notification.WearableExtender` · `clearPages() → Notification.WearableExtender` (deprecated in 29) · `clone() → Notification.WearableExtender` · `getActions() → List` |
| 20 | `getBackground() → Bitmap` (deprecated in 29) (removed in 35) · `getContentAction() → int` · `getContentIcon() → int` (deprecated in 28) · `getContentIconGravity() → int` (deprecated in 28) · `getContentIntentAvailableOffline() → boolean` |
| 20 | `getCustomContentHeight() → int` (deprecated in 28) · `getCustomSizePreset() → int` (deprecated in 28) · `getDisplayIntent() → PendingIntent` (deprecated in 29) · `getGravity() → int` (deprecated in 28) · `getHintHideIcon() → boolean` (deprecated in 28) |
| 20 | `getHintShowBackgroundOnly() → boolean` (deprecated in 28) · `getPages() → List` (deprecated in 29) · `getStartScrollBottom() → boolean` · `setBackground(Bitmap) → Notification.WearableExtender` (deprecated in 29) (removed in 35) · `setContentAction(int) → Notification.WearableExtender` |
| 20 | `setContentIcon(int) → Notification.WearableExtender` (deprecated in 28) · `setContentIconGravity(int) → Notification.WearableExtender` (deprecated in 28) · `setContentIntentAvailableOffline(boolean) → Notification.WearableExtender` · `setCustomContentHeight(int) → Notification.WearableExtender` (deprecated in 28) · `setCustomSizePreset(int) → Notification.WearableExtender` (deprecated in 28) |
| 20 | `setDisplayIntent(PendingIntent) → Notification.WearableExtender` (deprecated in 29) · `setGravity(int) → Notification.WearableExtender` (deprecated in 28) · `setHintHideIcon(boolean) → Notification.WearableExtender` (deprecated in 28) · `setHintShowBackgroundOnly(boolean) → Notification.WearableExtender` (deprecated in 28) · `setStartScrollBottom(boolean) → Notification.WearableExtender` |
| 22 | `SCREEN_TIMEOUT_LONG` (deprecated in 29) · `SCREEN_TIMEOUT_SHORT` (deprecated in 29) |
| 22 | `getHintAvoidBackgroundClipping() → boolean` (deprecated in 28) · `getHintScreenTimeout() → int` (deprecated in 28) · `setHintAvoidBackgroundClipping(boolean) → Notification.WearableExtender` (deprecated in 28) · `setHintScreenTimeout(int) → Notification.WearableExtender` (deprecated in 28) |
| 24 | `getDismissalId() → String` · `getHintAmbientBigPicture() → boolean` (deprecated in 29) · `getHintContentIntentLaunchesActivity() → boolean` · `setDismissalId(String) → Notification.WearableExtender` · `setHintAmbientBigPicture(boolean) → Notification.WearableExtender` (deprecated in 29) |
| 24 | `setHintContentIntentLaunchesActivity(boolean) → Notification.WearableExtender` |
| 26 | `getBridgeTag() → String` · `setBridgeTag(String) → Notification.WearableExtender` |

## NotificationChannel

Available since API 26. [NotificationChannel reference](https://developer.android.com/reference/android/app/NotificationChannel).

| API | Members |
| --- | --- |
| 26 | `CREATOR` · `DEFAULT_CHANNEL_ID` |
| 26 | `NotificationChannel(String, CharSequence, int)` · `canBypassDnd() → boolean` · `canShowBadge() → boolean` · `enableLights(boolean) → void` · `enableVibration(boolean) → void` |
| 26 | `getAudioAttributes() → AudioAttributes` · `getDescription() → String` · `getGroup() → String` · `getId() → String` · `getImportance() → int` |
| 26 | `getLightColor() → int` · `getLockscreenVisibility() → int` · `getName() → CharSequence` · `getSound() → Uri` · `getVibrationPattern() → long[]` |
| 26 | `setBypassDnd(boolean) → void` · `setDescription(String) → void` · `setGroup(String) → void` · `setImportance(int) → void` · `setLightColor(int) → void` |
| 26 | `setLockscreenVisibility(int) → void` · `setName(CharSequence) → void` · `setShowBadge(boolean) → void` · `setSound(Uri, AudioAttributes) → void` · `setVibrationPattern(long[]) → void` |
| 26 | `shouldShowLights() → boolean` · `shouldVibrate() → boolean` |
| 29 | `canBubble() → boolean` · `hasUserSetImportance() → boolean` · `setAllowBubbles(boolean) → void` |
| 30 | `getConversationId() → String` · `getParentChannelId() → String` · `hasUserSetSound() → boolean` · `isImportantConversation() → boolean` · `setConversationId(String, String) → void` |
| 31 | `EDIT_CONVERSATION` · `EDIT_IMPORTANCE` · `EDIT_LAUNCHER` · `EDIT_LOCKED_DEVICE` · `EDIT_SOUND` |
| 31 | `EDIT_VIBRATION` · `EDIT_ZEN` |
| 31 | `isConversation() → boolean` · `isDemoted() → boolean` |
| 33 | `isBlockable() → boolean` · `setBlockable(boolean) → void` |
| 35 | `getVibrationEffect() → VibrationEffect` · `setVibrationEffect(VibrationEffect) → void` |
| 36.1 | `getOriginalImportance() → int` |

## NotificationChannelGroup

Available since API 26. [NotificationChannelGroup reference](https://developer.android.com/reference/android/app/NotificationChannelGroup).

| API | Members |
| --- | --- |
| 26 | `CREATOR` |
| 26 | `NotificationChannelGroup(String, CharSequence)` · `clone() → NotificationChannelGroup` · `getChannels() → List` · `getId() → String` · `getName() → CharSequence` |
| 28 | `getDescription() → String` · `isBlocked() → boolean` · `setDescription(String) → void` |

## NotificationManager

Available since API 1. [NotificationManager reference](https://developer.android.com/reference/android/app/NotificationManager).

| API | Members |
| --- | --- |
| 1 | `cancel(int) → void` · `cancelAll() → void` · `notify(int, Notification) → void` |
| 5 | `cancel(String, int) → void` · `notify(String, int, Notification) → void` |
| 23 | `ACTION_INTERRUPTION_FILTER_CHANGED` · `ACTION_NOTIFICATION_POLICY_ACCESS_GRANTED_CHANGED` · `ACTION_NOTIFICATION_POLICY_CHANGED` · `INTERRUPTION_FILTER_ALARMS` · `INTERRUPTION_FILTER_ALL` |
| 23 | `INTERRUPTION_FILTER_NONE` · `INTERRUPTION_FILTER_PRIORITY` · `INTERRUPTION_FILTER_UNKNOWN` |
| 23 | `getActiveNotifications() → StatusBarNotification[]` · `getCurrentInterruptionFilter() → int` · `getNotificationPolicy() → NotificationManager.Policy` · `isNotificationPolicyAccessGranted() → boolean` · `setInterruptionFilter(int) → void` |
| 23 | `setNotificationPolicy(NotificationManager.Policy) → void` |
| 24 | `IMPORTANCE_DEFAULT` · `IMPORTANCE_HIGH` · `IMPORTANCE_LOW` · `IMPORTANCE_MAX` · `IMPORTANCE_MIN` |
| 24 | `IMPORTANCE_NONE` · `IMPORTANCE_UNSPECIFIED` |
| 24 | `addAutomaticZenRule(AutomaticZenRule) → String` · `areNotificationsEnabled() → boolean` · `getAutomaticZenRule(String) → AutomaticZenRule` · `getAutomaticZenRules() → Map` · `getImportance() → int` |
| 24 | `removeAutomaticZenRule(String) → boolean` · `updateAutomaticZenRule(String, AutomaticZenRule) → boolean` |
| 26 | `createNotificationChannel(NotificationChannel) → void` · `createNotificationChannelGroup(NotificationChannelGroup) → void` · `createNotificationChannelGroups(List) → void` · `createNotificationChannels(List) → void` · `deleteNotificationChannel(String) → void` |
| 26 | `deleteNotificationChannelGroup(String) → void` · `getNotificationChannel(String) → NotificationChannel` · `getNotificationChannelGroups() → List` · `getNotificationChannels() → List` |
| 27 | `isNotificationListenerAccessGranted(ComponentName) → boolean` |
| 28 | `ACTION_APP_BLOCK_STATE_CHANGED` · `ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED` · `ACTION_NOTIFICATION_CHANNEL_GROUP_BLOCK_STATE_CHANGED` · `EXTRA_BLOCKED_STATE` · `EXTRA_NOTIFICATION_CHANNEL_GROUP_ID` |
| 28 | `EXTRA_NOTIFICATION_CHANNEL_ID` |
| 28 | `getNotificationChannelGroup(String) → NotificationChannelGroup` |
| 29 | `ACTION_AUTOMATIC_ZEN_RULE` · `EXTRA_AUTOMATIC_RULE_ID` · `META_DATA_AUTOMATIC_RULE_TYPE` · `META_DATA_RULE_INSTANCE_LIMIT` |
| 29 | `areBubblesAllowed() → boolean` (deprecated in 31) · `areNotificationsPaused() → boolean` · `canNotifyAsPackage(String) → boolean` · `getNotificationDelegate() → String` · `notifyAsPackage(String, String, int, Notification) → void` |
| 29 | `setAutomaticZenRuleState(String, Condition) → void` · `setNotificationDelegate(String) → void` · `shouldHideSilentStatusBarIcons() → boolean` |
| 30 | `ACTION_AUTOMATIC_ZEN_RULE_STATUS_CHANGED` · `AUTOMATIC_RULE_STATUS_DISABLED` · `AUTOMATIC_RULE_STATUS_ENABLED` · `AUTOMATIC_RULE_STATUS_REMOVED` · `AUTOMATIC_RULE_STATUS_UNKNOWN` |
| 30 | `EXTRA_AUTOMATIC_ZEN_RULE_ID` · `EXTRA_AUTOMATIC_ZEN_RULE_STATUS` |
| 30 | `cancelAsPackage(String, String, int) → void` · `getConsolidatedNotificationPolicy() → NotificationManager.Policy` · `getNotificationChannel(String, String) → NotificationChannel` |
| 31 | `BUBBLE_PREFERENCE_ALL` · `BUBBLE_PREFERENCE_NONE` · `BUBBLE_PREFERENCE_SELECTED` |
| 31 | `areBubblesEnabled() → boolean` · `getBubblePreference() → int` |
| 33 | `matchesCallFilter(Uri) → boolean` |
| 34 | `canUseFullScreenIntent() → boolean` |
| 35 | `ACTION_CONSOLIDATED_NOTIFICATION_POLICY_CHANGED` · `AUTOMATIC_RULE_STATUS_ACTIVATED` · `AUTOMATIC_RULE_STATUS_DEACTIVATED` · `EXTRA_NOTIFICATION_POLICY` |
| 35 | `areAutomaticZenRulesUserManaged() → boolean` · `getAutomaticZenRuleState(String) → int` |
| 36 | `canPostPromotedNotifications() → boolean` |

## NotificationManager.Policy

Available since API 23. [NotificationManager.Policy reference](https://developer.android.com/reference/android/app/NotificationManager.Policy).

| API | Members |
| --- | --- |
| 23 | `CREATOR` · `PRIORITY_CATEGORY_CALLS` · `PRIORITY_CATEGORY_EVENTS` · `PRIORITY_CATEGORY_MESSAGES` · `PRIORITY_CATEGORY_REMINDERS` |
| 23 | `PRIORITY_CATEGORY_REPEAT_CALLERS` · `PRIORITY_SENDERS_ANY` · `PRIORITY_SENDERS_CONTACTS` · `PRIORITY_SENDERS_STARRED` · `priorityCallSenders` |
| 23 | `priorityCategories` · `priorityMessageSenders` |
| 23 | `Policy(int, int, int)` · `priorityCategoriesToString(int) → String` · `prioritySendersToString(int) → String` |
| 24 | `SUPPRESSED_EFFECT_SCREEN_OFF` (deprecated in 28) · `SUPPRESSED_EFFECT_SCREEN_ON` (deprecated in 28) · `suppressedVisualEffects` |
| 24 | `Policy(int, int, int, int)` · `suppressedEffectsToString(int) → String` |
| 28 | `PRIORITY_CATEGORY_ALARMS` · `PRIORITY_CATEGORY_MEDIA` · `PRIORITY_CATEGORY_SYSTEM` · `SUPPRESSED_EFFECT_AMBIENT` · `SUPPRESSED_EFFECT_BADGE` |
| 28 | `SUPPRESSED_EFFECT_FULL_SCREEN_INTENT` · `SUPPRESSED_EFFECT_LIGHTS` · `SUPPRESSED_EFFECT_NOTIFICATION_LIST` · `SUPPRESSED_EFFECT_PEEK` · `SUPPRESSED_EFFECT_STATUS_BAR` |
| 30 | `CONVERSATION_SENDERS_ANYONE` · `CONVERSATION_SENDERS_IMPORTANT` · `CONVERSATION_SENDERS_NONE` · `PRIORITY_CATEGORY_CONVERSATIONS` · `priorityConversationSenders` |
| 30 | `Policy(int, int, int, int, int)` |

## PendingIntent

Available since API 1. [PendingIntent reference](https://developer.android.com/reference/android/app/PendingIntent).

| API | Members |
| --- | --- |
| 1 | `CREATOR` · `FLAG_CANCEL_CURRENT` · `FLAG_NO_CREATE` · `FLAG_ONE_SHOT` |
| 1 | `cancel() → void` · `getActivity(Context, int, Intent, int) → PendingIntent` · `getBroadcast(Context, int, Intent, int) → PendingIntent` · `getService(Context, int, Intent, int) → PendingIntent` · `getTargetPackage() → String` (deprecated in 17) |
| 1 | `readPendingIntentOrNullFromParcel(Parcel) → PendingIntent` · `send() → void` · `send(int) → void` · `send(int, PendingIntent.OnFinished, Handler) → void` · `send(Context, int, Intent) → void` |
| 1 | `send(Context, int, Intent, PendingIntent.OnFinished, Handler) → void` · `writePendingIntentOrNullToParcel(PendingIntent, Parcel) → void` |
| 3 | `FLAG_UPDATE_CURRENT` |
| 4 | `getIntentSender() → IntentSender` |
| 11 | `getActivities(Context, int, Intent[], int) → PendingIntent` |
| 14 | `send(Context, int, Intent, PendingIntent.OnFinished, Handler, String) → void` |
| 16 | `getActivities(Context, int, Intent[], int, Bundle) → PendingIntent` · `getActivity(Context, int, Intent, int, Bundle) → PendingIntent` |
| 17 | `getCreatorPackage() → String` · `getCreatorUid() → int` · `getCreatorUserHandle() → UserHandle` |
| 23 | `FLAG_IMMUTABLE` |
| 23 | `send(Context, int, Intent, PendingIntent.OnFinished, Handler, String, Bundle) → void` |
| 26 | `getForegroundService(Context, int, Intent, int) → PendingIntent` |
| 31 | `FLAG_MUTABLE` |
| 31 | `isActivity() → boolean` · `isBroadcast() → boolean` · `isForegroundService() → boolean` · `isImmutable() → boolean` · `isService() → boolean` |
| 34 | `FLAG_ALLOW_UNSAFE_IMPLICIT_INTENT` |
| 34 | `send(Bundle) → void` |

## PendingIntent.CanceledException

Available since API 1. [PendingIntent.CanceledException reference](https://developer.android.com/reference/android/app/PendingIntent.CanceledException).

| API | Members |
| --- | --- |
| 1 | `CanceledException()` · `CanceledException(Exception)` · `CanceledException(String)` |

## PendingIntent.OnFinished

Available since API 1. [PendingIntent.OnFinished reference](https://developer.android.com/reference/android/app/PendingIntent.OnFinished).

| API | Members |
| --- | --- |
| 1 | `onSendFinished(PendingIntent, Intent, int, String, Bundle) → void` |

## Person

Available since API 28. [Person reference](https://developer.android.com/reference/android/app/Person).

| API | Members |
| --- | --- |
| 28 | `CREATOR` |
| 28 | `getIcon() → Icon` · `getKey() → String` · `getName() → CharSequence` · `getUri() → String` · `isBot() → boolean` |
| 28 | `isImportant() → boolean` · `toBuilder() → Person.Builder` |

## Person.Builder

Available since API 28. [Person.Builder reference](https://developer.android.com/reference/android/app/Person.Builder).

| API | Members |
| --- | --- |
| 28 | `Builder()` · `build() → Person` · `setBot(boolean) → Person.Builder` · `setIcon(Icon) → Person.Builder` · `setImportant(boolean) → Person.Builder` |
| 28 | `setKey(String) → Person.Builder` · `setName(CharSequence) → Person.Builder` · `setUri(String) → Person.Builder` |

## RemoteInput

Available since API 20. [RemoteInput reference](https://developer.android.com/reference/android/app/RemoteInput).

| API | Members |
| --- | --- |
| 20 | `CREATOR` · `EXTRA_RESULTS_DATA` · `RESULTS_CLIP_LABEL` |
| 20 | `addResultsToIntent(RemoteInput[], Intent, Bundle) → void` · `getAllowFreeFormInput() → boolean` · `getChoices() → CharSequence[]` · `getExtras() → Bundle` · `getLabel() → CharSequence` |
| 20 | `getResultKey() → String` · `getResultsFromIntent(Intent) → Bundle` |
| 26 | `addDataResultToIntent(RemoteInput, Intent, Map) → void` · `getAllowedDataTypes() → Set` · `getDataResultsFromIntent(Intent, String) → Map` · `isDataOnly() → boolean` |
| 28 | `SOURCE_CHOICE` · `SOURCE_FREE_FORM_INPUT` |
| 28 | `getResultsSource(Intent) → int` · `setResultsSource(Intent, int) → void` |
| 29 | `EDIT_CHOICES_BEFORE_SENDING_AUTO` · `EDIT_CHOICES_BEFORE_SENDING_DISABLED` · `EDIT_CHOICES_BEFORE_SENDING_ENABLED` |
| 29 | `getEditChoicesBeforeSending() → int` |

## RemoteInput.Builder

Available since API 20. [RemoteInput.Builder reference](https://developer.android.com/reference/android/app/RemoteInput.Builder).

| API | Members |
| --- | --- |
| 20 | `Builder(String)` · `addExtras(Bundle) → RemoteInput.Builder` · `build() → RemoteInput` · `getExtras() → Bundle` · `setAllowFreeFormInput(boolean) → RemoteInput.Builder` |
| 20 | `setChoices(CharSequence[]) → RemoteInput.Builder` · `setLabel(CharSequence) → RemoteInput.Builder` |
| 26 | `setAllowDataType(String, boolean) → RemoteInput.Builder` |
| 29 | `setEditChoicesBeforeSending(int) → RemoteInput.Builder` |

## Condition

Available since API 24. [Condition reference](https://developer.android.com/reference/android/service/notification/Condition).

| API | Members |
| --- | --- |
| 24 | `CREATOR` · `FLAG_RELEVANT_ALWAYS` · `FLAG_RELEVANT_NOW` · `SCHEME` · `STATE_ERROR` |
| 24 | `STATE_FALSE` · `STATE_TRUE` · `STATE_UNKNOWN` · `flags` · `icon` |
| 24 | `id` · `line1` · `line2` · `state` · `summary` |
| 24 | `Condition(Uri, String, int)` · `Condition(Uri, String, String, String, int, int, int)` · `Condition(Parcel)` · `copy() → Condition` · `isValidId(Uri, String) → boolean` |
| 24 | `newId(Context) → Uri.Builder` · `relevanceToString(int) → String` · `stateToString(int) → String` |
| 35 | `SOURCE_CONTEXT` · `SOURCE_SCHEDULE` · `SOURCE_UNKNOWN` · `SOURCE_USER_ACTION` · `source` |
| 35 | `Condition(Uri, String, int, int)` · `Condition(Uri, String, String, String, int, int, int, int)` |

## ConditionProviderService

Available since API 24. [ConditionProviderService reference](https://developer.android.com/reference/android/service/notification/ConditionProviderService).

| API | Members |
| --- | --- |
| 24 | `EXTRA_RULE_ID` · `META_DATA_CONFIGURATION_ACTIVITY` · `META_DATA_RULE_INSTANCE_LIMIT` · `META_DATA_RULE_TYPE` · `SERVICE_INTERFACE` |
| 24 | `ConditionProviderService()` · `notifyCondition(Condition) → void` · `notifyConditions(Condition[]) → void` · `onConnected() → void` · `onRequestConditions(int) → void` |
| 24 | `onSubscribe(Uri) → void` · `onUnsubscribe(Uri) → void` |
| 26 | `requestRebind(ComponentName) → void` · `requestUnbind() → void` |

## NotificationListenerService

Available since API 18. [NotificationListenerService reference](https://developer.android.com/reference/android/service/notification/NotificationListenerService).

| API | Members |
| --- | --- |
| 18 | `SERVICE_INTERFACE` |
| 18 | `NotificationListenerService()` · `cancelAllNotifications() → void` · `cancelNotification(String, String, int) → void` (deprecated in 21) · `getActiveNotifications() → StatusBarNotification[]` · `onNotificationPosted(StatusBarNotification) → void` |
| 18 | `onNotificationRemoved(StatusBarNotification) → void` |
| 21 | `HINT_HOST_DISABLE_EFFECTS` · `INTERRUPTION_FILTER_ALL` · `INTERRUPTION_FILTER_NONE` · `INTERRUPTION_FILTER_PRIORITY` |
| 21 | `cancelNotification(String) → void` · `cancelNotifications(String[]) → void` · `getActiveNotifications(String[]) → StatusBarNotification[]` · `getCurrentInterruptionFilter() → int` · `getCurrentListenerHints() → int` |
| 21 | `getCurrentRanking() → NotificationListenerService.RankingMap` · `onInterruptionFilterChanged(int) → void` · `onListenerConnected() → void` · `onListenerHintsChanged(int) → void` · `onNotificationPosted(StatusBarNotification, NotificationListenerService.RankingMap) → void` |
| 21 | `onNotificationRankingUpdate(NotificationListenerService.RankingMap) → void` · `onNotificationRemoved(StatusBarNotification, NotificationListenerService.RankingMap) → void` · `requestInterruptionFilter(int) → void` · `requestListenerHints(int) → void` |
| 23 | `INTERRUPTION_FILTER_ALARMS` · `INTERRUPTION_FILTER_UNKNOWN` |
| 23 | `setNotificationsShown(String[]) → void` |
| 24 | `HINT_HOST_DISABLE_CALL_EFFECTS` · `HINT_HOST_DISABLE_NOTIFICATION_EFFECTS` · `SUPPRESSED_EFFECT_SCREEN_OFF` (deprecated in 28) · `SUPPRESSED_EFFECT_SCREEN_ON` (deprecated in 28) |
| 24 | `onListenerDisconnected() → void` · `requestRebind(ComponentName) → void` · `requestUnbind() → void` |
| 26 | `NOTIFICATION_CHANNEL_OR_GROUP_ADDED` · `NOTIFICATION_CHANNEL_OR_GROUP_DELETED` · `NOTIFICATION_CHANNEL_OR_GROUP_UPDATED` · `REASON_APP_CANCEL` · `REASON_APP_CANCEL_ALL` |
| 26 | `REASON_CANCEL` · `REASON_CANCEL_ALL` · `REASON_CHANNEL_BANNED` · `REASON_CLICK` · `REASON_ERROR` |
| 26 | `REASON_GROUP_OPTIMIZATION` · `REASON_GROUP_SUMMARY_CANCELED` · `REASON_LISTENER_CANCEL` · `REASON_LISTENER_CANCEL_ALL` · `REASON_PACKAGE_BANNED` |
| 26 | `REASON_PACKAGE_CHANGED` · `REASON_PACKAGE_SUSPENDED` · `REASON_PROFILE_TURNED_OFF` · `REASON_SNOOZED` · `REASON_TIMEOUT` |
| 26 | `REASON_UNAUTOBUNDLED` · `REASON_USER_STOPPED` |
| 26 | `getNotificationChannelGroups(String, UserHandle) → List` · `getNotificationChannels(String, UserHandle) → List` · `getSnoozedNotifications() → StatusBarNotification[]` · `onNotificationChannelGroupModified(String, UserHandle, NotificationChannelGroup, int) → void` · `onNotificationChannelModified(String, UserHandle, NotificationChannel, int) → void` |
| 26 | `onNotificationRemoved(StatusBarNotification, NotificationListenerService.RankingMap, int) → void` · `snoozeNotification(String, long) → void` · `updateNotificationChannel(String, UserHandle, NotificationChannel) → void` |
| 29 | `clearRequestedListenerHints() → void` · `onSilentStatusBarIconsVisibilityChanged(boolean) → void` |
| 31 | `FLAG_FILTER_TYPE_ALERTING` · `FLAG_FILTER_TYPE_CONVERSATIONS` · `FLAG_FILTER_TYPE_ONGOING` · `FLAG_FILTER_TYPE_SILENT` · `META_DATA_DEFAULT_FILTER_TYPES` |
| 31 | `META_DATA_DISABLED_FILTER_TYPES` · `REASON_CHANNEL_REMOVED` · `REASON_CLEAR_DATA` |
| 31 | `migrateNotificationFilter(int, List) → void` |
| 33 | `REASON_ASSISTANT_CANCEL` |
| 34 | `ACTION_SETTINGS_HOME` · `META_DATA_DEFAULT_AUTOBIND` · `REASON_LOCKDOWN` |
| 34 | `requestUnbind(ComponentName) → void` |
| 36 | `createConversationNotificationChannelForPackage(String, UserHandle, String, String) → NotificationChannel` |
| 36.1 | `REASON_BUNDLE_DISMISSED` |
| 37 | `deleteConversationNotificationChannel(String, UserHandle, String) → void` |

## NotificationListenerService.Ranking

Available since API 21. [NotificationListenerService.Ranking reference](https://developer.android.com/reference/android/service/notification/NotificationListenerService.Ranking).

| API | Members |
| --- | --- |
| 21 | `Ranking()` · `getKey() → String` · `getRank() → int` · `isAmbient() → boolean` · `matchesInterruptionFilter() → boolean` |
| 24 | `getImportance() → int` · `getImportanceExplanation() → CharSequence` · `getOverrideGroupKey() → String` · `getSuppressedVisualEffects() → int` |
| 26 | `canShowBadge() → boolean` · `getChannel() → NotificationChannel` |
| 28 | `USER_SENTIMENT_NEGATIVE` · `USER_SENTIMENT_NEUTRAL` · `USER_SENTIMENT_POSITIVE` |
| 28 | `getUserSentiment() → int` · `isSuspended() → boolean` |
| 29 | `canBubble() → boolean` · `getLastAudiblyAlertedMillis() → long` · `getSmartActions() → List` · `getSmartReplies() → List` |
| 31 | `VISIBILITY_NO_OVERRIDE` |
| 31 | `getConversationShortcutInfo() → ShortcutInfo` · `getLockscreenVisibilityOverride() → int` · `isConversation() → boolean` |
| 36.1 | `getSummarization() → String` |

## NotificationListenerService.RankingMap

Available since API 21. [NotificationListenerService.RankingMap reference](https://developer.android.com/reference/android/service/notification/NotificationListenerService.RankingMap).

| API | Members |
| --- | --- |
| 21 | `CREATOR` |
| 21 | `getOrderedKeys() → String[]` · `getRanking(String, NotificationListenerService.Ranking) → boolean` |

## StatusBarNotification

Available since API 18. [StatusBarNotification reference](https://developer.android.com/reference/android/service/notification/StatusBarNotification).

| API | Members |
| --- | --- |
| 18 | `CREATOR` |
| 18 | `StatusBarNotification(Parcel)` · `StatusBarNotification(String, String, int, String, int, int, int, Notification, UserHandle, long)` (deprecated in 26) · `clone() → StatusBarNotification` · `getId() → int` · `getNotification() → Notification` |
| 18 | `getPackageName() → String` · `getPostTime() → long` · `getTag() → String` · `getUserId() → int` (deprecated in 21) · `isClearable() → boolean` |
| 18 | `isOngoing() → boolean` |
| 20 | `getKey() → String` |
| 21 | `getGroupKey() → String` · `getUser() → UserHandle` |
| 24 | `getOverrideGroupKey() → String` · `isGroup() → boolean` · `setOverrideGroupKey(String) → void` |
| 29 | `getOpPkg() → String` · `getUid() → int` |
| 30 | `isAppGroup() → boolean` |

## ZenDeviceEffects

Available since API 35. [ZenDeviceEffects reference](https://developer.android.com/reference/android/service/notification/ZenDeviceEffects).

| API | Members |
| --- | --- |
| 35 | `CREATOR` |
| 35 | `shouldDimWallpaper() → boolean` · `shouldDisplayGrayscale() → boolean` · `shouldSuppressAmbientDisplay() → boolean` · `shouldUseNightMode() → boolean` |

## ZenDeviceEffects.Builder

Available since API 35. [ZenDeviceEffects.Builder reference](https://developer.android.com/reference/android/service/notification/ZenDeviceEffects.Builder).

| API | Members |
| --- | --- |
| 35 | `Builder()` · `Builder(ZenDeviceEffects)` · `build() → ZenDeviceEffects` · `setShouldDimWallpaper(boolean) → ZenDeviceEffects.Builder` · `setShouldDisplayGrayscale(boolean) → ZenDeviceEffects.Builder` |
| 35 | `setShouldSuppressAmbientDisplay(boolean) → ZenDeviceEffects.Builder` · `setShouldUseNightMode(boolean) → ZenDeviceEffects.Builder` |

## ZenPolicy

Available since API 29. [ZenPolicy reference](https://developer.android.com/reference/android/service/notification/ZenPolicy).

| API | Members |
| --- | --- |
| 29 | `CREATOR` · `PEOPLE_TYPE_ANYONE` · `PEOPLE_TYPE_CONTACTS` · `PEOPLE_TYPE_NONE` · `PEOPLE_TYPE_STARRED` |
| 29 | `PEOPLE_TYPE_UNSET` · `STATE_ALLOW` · `STATE_DISALLOW` · `STATE_UNSET` |
| 29 | `getPriorityCallSenders() → int` · `getPriorityCategoryAlarms() → int` · `getPriorityCategoryCalls() → int` · `getPriorityCategoryEvents() → int` · `getPriorityCategoryMedia() → int` |
| 29 | `getPriorityCategoryMessages() → int` · `getPriorityCategoryReminders() → int` · `getPriorityCategoryRepeatCallers() → int` · `getPriorityCategorySystem() → int` · `getPriorityMessageSenders() → int` |
| 29 | `getVisualEffectAmbient() → int` · `getVisualEffectBadge() → int` · `getVisualEffectFullScreenIntent() → int` · `getVisualEffectLights() → int` · `getVisualEffectNotificationList() → int` |
| 29 | `getVisualEffectPeek() → int` · `getVisualEffectStatusBar() → int` |
| 30 | `CONVERSATION_SENDERS_ANYONE` · `CONVERSATION_SENDERS_IMPORTANT` · `CONVERSATION_SENDERS_NONE` · `CONVERSATION_SENDERS_UNSET` |
| 30 | `getPriorityCategoryConversations() → int` · `getPriorityConversationSenders() → int` |
| 35 | `getPriorityChannelsAllowed() → int` |

## ZenPolicy.Builder

Available since API 29. [ZenPolicy.Builder reference](https://developer.android.com/reference/android/service/notification/ZenPolicy.Builder).

| API | Members |
| --- | --- |
| 29 | `Builder()` · `allowAlarms(boolean) → ZenPolicy.Builder` · `allowAllSounds() → ZenPolicy.Builder` · `allowCalls(int) → ZenPolicy.Builder` · `allowEvents(boolean) → ZenPolicy.Builder` |
| 29 | `allowMedia(boolean) → ZenPolicy.Builder` · `allowMessages(int) → ZenPolicy.Builder` · `allowReminders(boolean) → ZenPolicy.Builder` · `allowRepeatCallers(boolean) → ZenPolicy.Builder` · `allowSystem(boolean) → ZenPolicy.Builder` |
| 29 | `build() → ZenPolicy` · `disallowAllSounds() → ZenPolicy.Builder` · `hideAllVisualEffects() → ZenPolicy.Builder` · `showAllVisualEffects() → ZenPolicy.Builder` · `showBadges(boolean) → ZenPolicy.Builder` |
| 29 | `showFullScreenIntent(boolean) → ZenPolicy.Builder` · `showInAmbientDisplay(boolean) → ZenPolicy.Builder` · `showInNotificationList(boolean) → ZenPolicy.Builder` · `showLights(boolean) → ZenPolicy.Builder` · `showPeeking(boolean) → ZenPolicy.Builder` |
| 29 | `showStatusBarIcons(boolean) → ZenPolicy.Builder` |
| 30 | `allowConversations(int) → ZenPolicy.Builder` |
| 35 | `allowPriorityChannels(boolean) → ZenPolicy.Builder` |

## Manifest.permission

Available since API 1. [Manifest.permission reference](https://developer.android.com/reference/android/Manifest.permission).

| API | Members |
| --- | --- |
| 18 | `BIND_NOTIFICATION_LISTENER_SERVICE` |
| 23 | `ACCESS_NOTIFICATION_POLICY` |
| 24 | `BIND_CONDITION_PROVIDER_SERVICE` |
| 28 | `FOREGROUND_SERVICE` |
| 29 | `USE_FULL_SCREEN_INTENT` |
| 33 | `POST_NOTIFICATIONS` |
| 34 | `FOREGROUND_SERVICE_CAMERA` · `FOREGROUND_SERVICE_CONNECTED_DEVICE` · `FOREGROUND_SERVICE_DATA_SYNC` · `FOREGROUND_SERVICE_HEALTH` · `FOREGROUND_SERVICE_LOCATION` |
| 34 | `FOREGROUND_SERVICE_MEDIA_PLAYBACK` · `FOREGROUND_SERVICE_MEDIA_PROJECTION` · `FOREGROUND_SERVICE_MICROPHONE` · `FOREGROUND_SERVICE_PHONE_CALL` · `FOREGROUND_SERVICE_REMOTE_MESSAGING` |
| 34 | `FOREGROUND_SERVICE_SPECIAL_USE` · `FOREGROUND_SERVICE_SYSTEM_EXEMPTED` |
| 35 | `FOREGROUND_SERVICE_MEDIA_PROCESSING` |
| 36.1 | `POST_PROMOTED_NOTIFICATIONS` |

## Service

Available since API 1. [Service reference](https://developer.android.com/reference/android/app/Service).

| API | Members |
| --- | --- |
| 1 | `stopSelf() → void` · `stopSelf(int) → void` · `stopSelfResult(int) → boolean` |
| 5 | `startForeground(int, Notification) → void` · `stopForeground(boolean) → void` (deprecated in 33) |
| 24 | `STOP_FOREGROUND_DETACH` · `STOP_FOREGROUND_REMOVE` |
| 24 | `stopForeground(int) → void` |
| 29 | `getForegroundServiceType() → int` · `startForeground(int, Notification, int) → void` |
| 33 | `STOP_FOREGROUND_LEGACY` (deprecated in 33) |
| 34 | `onTimeout(int) → void` |
| 35 | `onTimeout(int, int) → void` |

## Context

Available since API 1. [Context reference](https://developer.android.com/reference/android/content/Context).

| API | Members |
| --- | --- |
| 1 | `NOTIFICATION_SERVICE` |
| 1 | `bindService(Intent, ServiceConnection, int) → boolean` · `startService(Intent) → ComponentName` · `stopService(Intent) → boolean` · `unbindService(ServiceConnection) → void` |
| 26 | `startForegroundService(Intent) → ComponentName` |
| 29 | `bindService(Intent, int, Executor, ServiceConnection) → boolean` |
| 34 | `bindService(Intent, Context.BindServiceFlags, Executor, ServiceConnection) → boolean` · `bindService(Intent, ServiceConnection, Context.BindServiceFlags) → boolean` |

## ServiceInfo

Available since API 1. [ServiceInfo reference](https://developer.android.com/reference/android/content/pm/ServiceInfo).

| API | Members |
| --- | --- |
| 29 | `FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE` · `FOREGROUND_SERVICE_TYPE_DATA_SYNC` · `FOREGROUND_SERVICE_TYPE_LOCATION` · `FOREGROUND_SERVICE_TYPE_MANIFEST` · `FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK` |
| 29 | `FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION` · `FOREGROUND_SERVICE_TYPE_NONE` (deprecated in 34) · `FOREGROUND_SERVICE_TYPE_PHONE_CALL` |
| 29 | `getForegroundServiceType() → int` |
| 30 | `FOREGROUND_SERVICE_TYPE_CAMERA` · `FOREGROUND_SERVICE_TYPE_MICROPHONE` |
| 34 | `FOREGROUND_SERVICE_TYPE_HEALTH` · `FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING` · `FOREGROUND_SERVICE_TYPE_SHORT_SERVICE` · `FOREGROUND_SERVICE_TYPE_SPECIAL_USE` · `FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED` |
| 35 | `FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING` |

## Settings

Available since API 1. [Settings reference](https://developer.android.com/reference/android/provider/Settings).

| API | Members |
| --- | --- |
| 22 | `ACTION_NOTIFICATION_LISTENER_SETTINGS` |
| 23 | `ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS` |
| 26 | `ACTION_APP_NOTIFICATION_SETTINGS` · `ACTION_CHANNEL_NOTIFICATION_SETTINGS` · `ACTION_ZEN_MODE_PRIORITY_SETTINGS` · `EXTRA_CHANNEL_ID` |
| 29 | `ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS` · `ACTION_NOTIFICATION_ASSISTANT_SETTINGS` |
| 30 | `ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS` · `EXTRA_EASY_CONNECT_CHANNEL_LIST` · `EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME` |
| 31 | `EXTRA_CHANNEL_FILTER_LIST` |
| 33 | `ACTION_ALL_APPS_NOTIFICATION_SETTINGS` |
| 34 | `ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT` |
| 36 | `ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS` |
