# Android SDK 37.2 notification inventory

[Coverage summary and priorities](README.md).

Public and protected declarations in the Android SDK notification families, including nested types. Permissions, Settings, Context and service classes include only notification-related members. The history covers API 21 onward and includes members introduced before 21 that were still available then. SDK metadata supplies introduction and removal levels. A dash means the public stub declares the member and the history has no matching record, for example for an override.

## android.Manifest.permission

[API reference](https://developer.android.com/reference/android/Manifest.permission).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `android.Manifest.permission` | 1 | Reference | — | Supporting framework declaration |
| `static final String ACCESS_NOTIFICATION_POLICY` | 23 | External | [P3 · L](README.md#zen) | System policy access |
| `static final String BIND_CONDITION_PROVIDER_SERVICE` | 24 | External | [P3 · L](README.md#zen) | System policy access |
| `static final String BIND_NOTIFICATION_LISTENER_SERVICE` | 18 | External | [P3 · L](README.md#listener) | System binding permission |
| `static final String FOREGROUND_SERVICE` | 28 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_CAMERA` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_CONNECTED_DEVICE` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_DATA_SYNC` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_HEALTH` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_LOCATION` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_MEDIA_PLAYBACK` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_MEDIA_PROCESSING` | 35 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_MEDIA_PROJECTION` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_MICROPHONE` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_PHONE_CALL` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_REMOTE_MESSAGING` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_SPECIAL_USE` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String FOREGROUND_SERVICE_SYSTEM_EXEMPTED` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final String POST_NOTIFICATIONS` | 33 | Partial | [P2 · S](README.md#app) | getBlockReason checks permission. The app requests it |
| `static final String POST_PROMOTED_NOTIFICATIONS` | 36.1 | External | [P2 · M](README.md#expanded-progress) | App manifest declaration |
| `static final String USE_FULL_SCREEN_INTENT` | 29 | External | [P3 · M](README.md#fullscreen) | App manifest and user authorization |

## android.app.AutomaticZenRule

[API reference](https://developer.android.com/reference/android/app/AutomaticZenRule).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `AutomaticZenRule` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule(Parcel)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule(String, ComponentName, ComponentName, Uri, ZenPolicy, int, boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule(String, ComponentName, Uri, int, boolean)` | 24; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final Parcelable.Creator<AutomaticZenRule> CREATOR` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_BEDTIME` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_DRIVING` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_IMMERSIVE` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_MANAGED` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_OTHER` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_SCHEDULE_CALENDAR` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_SCHEDULE_TIME` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_THEATER` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_TRANSIT` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int TYPE_UNKNOWN` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Uri getConditionId()` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ComponentName getConfigurationActivity()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `long getCreationTime()` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects getDeviceEffects()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getIconResId()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getInterruptionFilter()` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `String getName()` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ComponentName getOwner()` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `String getTriggerDescription()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getType()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy getZenPolicy()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isEnabled()` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `boolean isManualInvocationAllowed()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `void setConditionId(Uri)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `void setConfigurationActivity(ComponentName)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `void setDeviceEffects(ZenDeviceEffects)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `void setEnabled(boolean)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `void setInterruptionFilter(int)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `void setName(String)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `void setZenPolicy(ZenPolicy)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.AutomaticZenRule.Builder

[API reference](https://developer.android.com/reference/android/app/AutomaticZenRule.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `AutomaticZenRule.Builder` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder(AutomaticZenRule)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder(String, Uri)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule build()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setConditionId(Uri)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setConfigurationActivity(ComponentName)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setDeviceEffects(ZenDeviceEffects)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setEnabled(boolean)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setIconResId(int)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setInterruptionFilter(int)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setManualInvocationAllowed(boolean)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setName(String)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setOwner(ComponentName)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setTriggerDescription(String)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setType(int)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `AutomaticZenRule.Builder setZenPolicy(ZenPolicy)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |

## android.app.Notification

[API reference](https://developer.android.com/reference/android/app/Notification).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification` | 1 | Interop | — | Available through the platform or AndroidX types |
| `Notification()` | 1 | Interop | — | Available through the platform or AndroidX types |
| `Notification(Parcel)` | 1 | Interop | — | Available through the platform or AndroidX types |
| `Notification(int, CharSequence, long)` | 1; deprecated 15 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String ACTION_BRIDGED_NOTIFICATION_PREFERENCES` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final AudioAttributes AUDIO_ATTRIBUTES_DEFAULT` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BADGE_ICON_LARGE` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BADGE_ICON_NONE` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BADGE_ICON_SMALL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_ALARM` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_CALL` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_EMAIL` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_ERROR` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_EVENT` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_LOCATION_SHARING` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_MESSAGE` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_MISSED_CALL` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_NAVIGATION` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_PROGRESS` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_PROMO` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_RECOMMENDATION` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_REMINDER` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_SERVICE` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_SOCIAL` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_STATUS` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_STOPWATCH` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_SYSTEM` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_TRANSPORT` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_VOICEMAIL` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_WORKOUT` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int COLOR_DEFAULT` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final Parcelable.Creator<Notification> CREATOR` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_ALL` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_LIGHTS` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_SOUND` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_VIBRATE` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_ANSWER_COLOR` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_ANSWER_INTENT` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_AUDIO_CONTENTS_URI` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_BACKGROUND_IMAGE_URI` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_BIG_TEXT` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CALL_IS_VIDEO` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CALL_PERSON` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CALL_TYPE` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CHANNEL_GROUP_ID` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CHANNEL_ID` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CHRONOMETER_COUNT_DOWN` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_COLORIZED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_COMPACT_ACTIONS` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CONVERSATION_TITLE` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_DECLINE_COLOR` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_DECLINE_INTENT` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_HANG_UP_INTENT` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_HISTORIC_MESSAGES` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_INFO_TEXT` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_IS_GROUP_CONVERSATION` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_LARGE_ICON` | 19; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_LARGE_ICON_BIG` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_MEDIA_SESSION` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_MESSAGES` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_MESSAGING_PERSON` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_NOTIFICATION_ID` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_NOTIFICATION_TAG` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PEOPLE` | 19; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PEOPLE_LIST` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PICTURE` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PICTURE_CONTENT_DESCRIPTION` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PICTURE_ICON` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PREFER_SMALL_ICON` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_INDETERMINATE` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_MAX` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_REMOTE_INPUT_DRAFT` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_REMOTE_INPUT_HISTORY` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_REQUEST_PROMOTED_ONGOING` | 36.1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SELF_DISPLAY_NAME` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SHOW_BIG_PICTURE_WHEN_COLLAPSED` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SHOW_CHRONOMETER` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SHOW_WHEN` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SMALL_ICON` | 19; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SUB_TEXT` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SUMMARY_TEXT` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TEMPLATE` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TEXT` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TEXT_LINES` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TITLE` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TITLE_BIG` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_VERIFICATION_ICON` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_VERIFICATION_TEXT` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_AUTO_CANCEL` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_BUBBLE` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_FOREGROUND_SERVICE` | 5 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_GROUP_SUMMARY` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_HIGH_PRIORITY` | 11; deprecated 16 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_INSISTENT` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_LOCAL_ONLY` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_NO_CLEAR` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_ONGOING_EVENT` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_ONLY_ALERT_ONCE` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_PROMOTED_ONGOING` | 36 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_SHOW_LIGHTS` | 1; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FOREGROUND_SERVICE_DEFAULT` | 31 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_DEFERRED` | 31 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_IMMEDIATE` | 31 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int GROUP_ALERT_ALL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int GROUP_ALERT_CHILDREN` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int GROUP_ALERT_SUMMARY` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String INTENT_CATEGORY_NOTIFICATION_PREFERENCES` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_DEFAULT` | 16; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_HIGH` | 16; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_LOW` | 16; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_MAX` | 16; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_MIN` | 16; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_STYLE_CAUTION` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_STYLE_DANGER` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_STYLE_INFO` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_STYLE_SAFE` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_STYLE_UNSPECIFIED` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STREAM_DEFAULT` | 1; deprecated 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int VISIBILITY_PRIVATE` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int VISIBILITY_PUBLIC` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int VISIBILITY_SECRET` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Action[] actions` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `AudioAttributes audioAttributes` | 21; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int audioStreamType` | 1; deprecated 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `android.widget.RemoteViews bigContentView` | 16; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String category` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification clone()` | 9 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int color` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `PendingIntent contentIntent` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `android.widget.RemoteViews contentView` | 1; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static android.text.Annotation createSemanticStyleAnnotation(int)` | 37 | Interop | — | Available through the platform or AndroidX types |
| `int defaults` | 1; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `PendingIntent deleteIntent` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Bundle extras` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `android.util.Pair<RemoteInput, Notification.Action> findRemoteInputActionPair(boolean)` | 30 | Interop | — | Available through the platform or AndroidX types |
| `int flags` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `PendingIntent fullScreenIntent` | 9 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getAllowSystemGeneratedContextualActions()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `int getBadgeIconType()` | 26 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BridgedNotificationMetadata getBridgedNotificationMetadata()` | 37 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BubbleMetadata getBubbleMetadata()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `String getChannelId()` | 26 | Interop | — | Available through the platform or AndroidX types |
| `List<Notification.Action> getContextualActions()` | 30 | Interop | — | Available through the platform or AndroidX types |
| `String getGroup()` | 20 | Interop | — | Available through the platform or AndroidX types |
| `int getGroupAlertBehavior()` | 26 | Interop | — | Available through the platform or AndroidX types |
| `Icon getLargeIcon()` | 23 | Interop | — | Available through the platform or AndroidX types |
| `LocusId getLocusId()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `CharSequence getSettingsText()` | 26 | Interop | — | Available through the platform or AndroidX types |
| `String getShortCriticalText()` | 36 | Interop | — | Available through the platform or AndroidX types |
| `String getShortcutId()` | 26 | Interop | — | Available through the platform or AndroidX types |
| `Icon getSmallIcon()` | 23 | Interop | — | Available through the platform or AndroidX types |
| `String getSortKey()` | 20 | Interop | — | Available through the platform or AndroidX types |
| `long getTimeoutAfter()` | 26 | Interop | — | Available through the platform or AndroidX types |
| `boolean hasImage()` | 31 | Interop | — | Available through the platform or AndroidX types |
| `boolean hasPromotableCharacteristics()` | 36 | Interop | — | Available through the platform or AndroidX types |
| `boolean hasSummarizedContent()` | 36.1 | Interop | — | Available through the platform or AndroidX types |
| `android.widget.RemoteViews headsUpContentView` | 21; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int icon` | 1; deprecated 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int iconLevel` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isRequestPromotedOngoing()` | 36.1 | Interop | — | Available through the platform or AndroidX types |
| `Bitmap largeIcon` | 11; deprecated 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int ledARGB` | 1; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int ledOffMS` | 1; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int ledOnMS` | 1; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int number` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int priority` | 16; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification publicVersion` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `setLatestEventInfo(Landroid/content/Context;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/app/PendingIntent;)V` | 1; deprecated 15; removed 23 | Reference | — | Historical SDK signature |
| `Uri sound` | 1; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence tickerText` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `android.widget.RemoteViews tickerView` | 11; deprecated 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `long[] vibrate` | 1; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int visibility` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `long when` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Action

[API reference](https://developer.android.com/reference/android/app/Notification.Action).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Action` | 19 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Notification.Action(int, CharSequence, PendingIntent)` | 19; deprecated 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final Parcelable.Creator<Notification.Action> CREATOR` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EMPHASIS_AUTO` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EMPHASIS_PRIMARY` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EMPHASIS_SECONDARY` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_ARCHIVE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_CALL` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_DELETE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_MARK_AS_READ` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_MARK_AS_UNREAD` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_MUTE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_NONE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_PAUSE` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_PLAY` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_REPLY` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_STOP` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_THUMBS_DOWN` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_THUMBS_UP` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_UNMUTE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STYLE_AUTO` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STYLE_ICON_AND_TEXT` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STYLE_ICON_ONLY` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STYLE_TEXT_ONLY` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `PendingIntent actionIntent` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Action clone()` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getAllowGeneratedReplies()` | 24 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `RemoteInput[] getDataOnlyRemoteInputs()` | 26 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `int getEmphasisHint()` | 37 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Bundle getExtras()` | 20 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `Icon getIcon()` | 23 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `RemoteInput[] getRemoteInputs()` | 20 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `int getSemanticAction()` | 28 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `int getStyleHint()` | 37 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `int icon` | 19; deprecated 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isAuthenticationRequired()` | 31 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `boolean isContextual()` | 29 | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `CharSequence title` | 19 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Action.Builder

[API reference](https://developer.android.com/reference/android/app/Notification.Action.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Action.Builder` | 20 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Notification.Action.Builder(Icon, CharSequence, PendingIntent)` | 23 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Notification.Action.Builder(Notification.Action)` | 20 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Notification.Action.Builder(int, CharSequence, PendingIntent)` | 20; deprecated 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Action.Builder addExtras(Bundle)` | 20 | Implemented | — | Corresponding TokiAction options |
| `Notification.Action.Builder addRemoteInput(RemoteInput)` | 20 | Implemented | — | TokiAction input and inputs support text and MIME data |
| `Notification.Action build()` | 20 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Notification.Action.Builder extend(Notification.Action.Extender)` | 20 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Bundle getExtras()` | 20 | Implemented | — | Corresponding TokiAction options |
| `Notification.Action.Builder setAllowGeneratedReplies(boolean)` | 24 | Implemented | — | Corresponding TokiAction options |
| `Notification.Action.Builder setAuthenticationRequired(boolean)` | 31 | Implemented | — | Corresponding TokiAction options |
| `Notification.Action.Builder setContextual(boolean)` | 29 | Implemented | — | Corresponding TokiAction options |
| `Notification.Action.Builder setEmphasisHint(int)` | 37 | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `Notification.Action.Builder setSemanticAction(int)` | 28 | Implemented | — | Corresponding TokiAction options |
| `Notification.Action.Builder setStyleHint(int)` | 37 | Interop | [P2 · M](README.md#actions) | Native action or input type |

## android.app.Notification.Action.Extender

[API reference](https://developer.android.com/reference/android/app/Notification.Action.Extender).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Action.Extender` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `abstract Notification.Action.Builder extend(Notification.Action.Builder)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.Action.WearableExtender

[API reference](https://developer.android.com/reference/android/app/Notification.Action.WearableExtender).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Action.WearableExtender` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Action.WearableExtender()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Action.WearableExtender(Notification.Action)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Action.WearableExtender clone()` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Action.Builder extend(Notification.Action.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `CharSequence getCancelLabel()` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getConfirmLabel()` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintDisplayActionInline()` | 25 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean getHintLaunchesActivity()` | 24 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `CharSequence getInProgressLabel()` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isAvailableOffline()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Action.WearableExtender setAvailableOffline(boolean)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Action.WearableExtender setCancelLabel(CharSequence)` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Action.WearableExtender setConfirmLabel(CharSequence)` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Action.WearableExtender setHintDisplayActionInline(boolean)` | 25 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Action.WearableExtender setHintLaunchesActivity(boolean)` | 24 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Action.WearableExtender setInProgressLabel(CharSequence)` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.BigPictureStyle

[API reference](https://developer.android.com/reference/android/app/Notification.BigPictureStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.BigPictureStyle` | 16 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BigPictureStyle()` | 16 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BigPictureStyle(Notification.Builder)` | 16; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.BigPictureStyle bigLargeIcon(Bitmap)` | 16 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `Notification.BigPictureStyle bigLargeIcon(Icon)` | 23 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `Notification.BigPictureStyle bigPicture(Bitmap)` | 16 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `Notification.BigPictureStyle bigPicture(Icon)` | 31 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `Notification.BigPictureStyle setBigContentTitle(CharSequence)` | 16 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `Notification.BigPictureStyle setContentDescription(CharSequence)` | 31 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `Notification.BigPictureStyle setSummaryText(CharSequence)` | 16 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `Notification.BigPictureStyle showBigPictureWhenCollapsed(boolean)` | 31 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |

## android.app.Notification.BigTextStyle

[API reference](https://developer.android.com/reference/android/app/Notification.BigTextStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.BigTextStyle` | 16 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BigTextStyle()` | 16 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BigTextStyle(Notification.Builder)` | 16; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.BigTextStyle bigText(CharSequence)` | 16 | Implemented | — | TokiBigTextStyle options |
| `Notification.BigTextStyle setBigContentTitle(CharSequence)` | 16 | Implemented | — | TokiBigTextStyle options |
| `Notification.BigTextStyle setSummaryText(CharSequence)` | 16 | Implemented | — | TokiBigTextStyle options |

## android.app.Notification.BridgedNotificationMetadata

[API reference](https://developer.android.com/reference/android/app/Notification.BridgedNotificationMetadata).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.BridgedNotificationMetadata` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.BridgedNotificationMetadata(String, String, String, Icon)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static final Parcelable.Creator<Notification.BridgedNotificationMetadata> CREATOR` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Icon getAppIcon()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String getChannelId()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String getOriginDeviceName()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String getPackageName()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.BubbleMetadata

[API reference](https://developer.android.com/reference/android/app/Notification.BubbleMetadata).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.BubbleMetadata` | 29 | Interop | — | Available through the platform or AndroidX types |
| `static final Parcelable.Creator<Notification.BubbleMetadata> CREATOR` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getAutoExpandBubble()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `PendingIntent getDeleteIntent()` | 29 | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `int getDesiredHeight()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `int getDesiredHeightResId()` | 29 | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `Icon getIcon()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `PendingIntent getIntent()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `String getShortcutId()` | 30 | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `boolean isBubbleSuppressable()` | 31 | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `boolean isBubbleSuppressed()` | 31 | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `boolean isNotificationSuppressed()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.BubbleMetadata.Builder

[API reference](https://developer.android.com/reference/android/app/Notification.BubbleMetadata.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.BubbleMetadata.Builder` | 29 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BubbleMetadata.Builder()` | 29; deprecated 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.BubbleMetadata.Builder(PendingIntent, Icon)` | 30 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BubbleMetadata.Builder(String)` | 30 | Interop | [P2 · M](README.md#bubbles) | Shortcut-only target or additional bubble settings |
| `Notification.BubbleMetadata build()` | 29 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BubbleMetadata.Builder setAutoExpandBubble(boolean)` | 29 | Implemented | — | TokiBubble options |
| `Notification.BubbleMetadata.Builder setDeleteIntent(PendingIntent)` | 29 | Interop | [P2 · M](README.md#bubbles) | Shortcut-only target or additional bubble settings |
| `Notification.BubbleMetadata.Builder setDesiredHeight(int)` | 29 | Implemented | — | TokiBubble options |
| `Notification.BubbleMetadata.Builder setDesiredHeightResId(int)` | 29 | Interop | [P2 · M](README.md#bubbles) | Shortcut-only target or additional bubble settings |
| `Notification.BubbleMetadata.Builder setIcon(Icon)` | 29 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BubbleMetadata.Builder setIntent(PendingIntent)` | 29 | Interop | — | Available through the platform or AndroidX types |
| `Notification.BubbleMetadata.Builder setSuppressNotification(boolean)` | 29 | Implemented | — | TokiBubble options |
| `Notification.BubbleMetadata.Builder setSuppressableBubble(boolean)` | 31 | Interop | [P2 · M](README.md#bubbles) | Shortcut-only target or additional bubble settings |

## android.app.Notification.Builder

[API reference](https://developer.android.com/reference/android/app/Notification.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Builder` | 11 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Builder(Context)` | 11; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder(Context, String)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Builder addAction(Notification.Action)` | 20 | Partial | [P2 · M](README.md#actions) | TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop |
| `Notification.Builder addAction(int, CharSequence, PendingIntent)` | 16; deprecated 23 | Implemented | — | TokiAction icon, label and target |
| `Notification.Builder addExtras(Bundle)` | 20 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Builder addPerson(Person)` | 28 | Interop | [P2 · M](README.md#conversation) | Additional builder metadata |
| `Notification.Builder addPerson(String)` | 21; deprecated 28 | Interop | [P2 · M](README.md#conversation) | Additional builder metadata |
| `Notification build()` | 16 | Implemented | — | TokiNotification.toAndroidNotification |
| `android.widget.RemoteViews createBigContentView()` | 24; deprecated 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `android.widget.RemoteViews createContentView()` | 24; deprecated 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `android.widget.RemoteViews createHeadsUpContentView()` | 24; deprecated 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder extend(Notification.Extender)` | 20 | Interop | [P3 · L](README.md#extensions) | Builder option |
| `Bundle getExtras()` | 20 | Interop | — | Available through the platform or AndroidX types |
| `Notification getNotification()` | 11; deprecated 16 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Style getStyle()` | 28 | Interop | — | Available through the platform or AndroidX types |
| `static Notification.Builder recoverBuilder(Context, Notification)` | 24 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Builder setActions(Notification.Action...)` | 24 | Partial | [P2 · M](README.md#actions) | TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop |
| `Notification.Builder setAllowSystemGeneratedContextualActions(boolean)` | 29 | Implemented | — | Corresponding TokiNotification option on API 29+ |
| `Notification.Builder setAutoCancel(boolean)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setBadgeIconType(int)` | 26 | Implemented | — | TokiNotification badgeIconType and settingsText on API 26+ |
| `Notification.Builder setBubbleMetadata(Notification.BubbleMetadata)` | 29 | Partial | [P2 · M](README.md#bubbles) | TokiBubble covers explicit activity, icon, height in dp, expansion and notification suppression |
| `Notification.Builder setCategory(String)` | 21 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setChannelId(String)` | 26 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setChronometerCountDown(boolean)` | 24 | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `Notification.Builder setColor(int)` | 21 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setColorized(boolean)` | 26 | Implemented | — | TokiNotification number and colorized options |
| `Notification.Builder setContent(android.widget.RemoteViews)` | 11; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setContentInfo(CharSequence)` | 11; deprecated 24 | Implemented | — | TokiNotification contentInfo for legacy presentation |
| `Notification.Builder setContentIntent(PendingIntent)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setContentText(CharSequence)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setContentTitle(CharSequence)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setCustomBigContentView(android.widget.RemoteViews)` | 24 | Interop | [P3 · L](README.md#extensions) | Builder option |
| `Notification.Builder setCustomContentView(android.widget.RemoteViews)` | 24 | Interop | [P3 · L](README.md#extensions) | Builder option |
| `Notification.Builder setCustomHeadsUpContentView(android.widget.RemoteViews)` | 24 | Interop | [P3 · L](README.md#extensions) | Builder option |
| `Notification.Builder setDefaults(int)` | 11; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setDeleteIntent(PendingIntent)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setExtras(Bundle)` | 19 | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `Notification.Builder setFlag(int, boolean)` | 30 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Builder setForegroundServiceBehavior(int)` | 31 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Builder setFullScreenIntent(PendingIntent, boolean)` | 11 | Interop | [P3 · M](README.md#fullscreen) | Builder option |
| `Notification.Builder setGroup(String)` | 20 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setGroupAlertBehavior(int)` | 26 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setGroupSummary(boolean)` | 20 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setHasSummarizedContent(boolean)` | 36.1 | Interop | [P2 · M](README.md#expanded-progress) | Builder option |
| `Notification.Builder setLargeIcon(Bitmap)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setLargeIcon(Icon)` | 23 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setLights(int, int, int)` | 11; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setLocalOnly(boolean)` | 20 | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `Notification.Builder setLocusId(LocusId)` | 29 | Interop | [P2 · M](README.md#conversation) | Additional builder metadata |
| `Notification.Builder setNumber(int)` | 11 | Implemented | — | TokiNotification number and colorized options |
| `Notification.Builder setOngoing(boolean)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setOnlyAlertOnce(boolean)` | 11 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setPriority(int)` | 16; deprecated 26 | Implemented | — | TokiPriority applies on API 21–25. On API 26+ use channel importance |
| `Notification.Builder setProgress(int, int, boolean)` | 14 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setPublicVersion(Notification)` | 21 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setRemoteInputHistory(CharSequence[])` | 24 | Implemented | — | TokiNotification remoteInputHistory on API 24+ |
| `Notification.Builder setRequestPromotedOngoing(boolean)` | 36.1 | Interop | [P2 · M](README.md#expanded-progress) | Builder option |
| `Notification.Builder setSettingsText(CharSequence)` | 26 | Implemented | — | TokiNotification badgeIconType and settingsText on API 26+ |
| `Notification.Builder setShortCriticalText(String)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Builder option |
| `Notification.Builder setShortcutId(String)` | 26 | Partial | [P2 · M](README.md#conversation) | TokiBubble supplies the shortcut ID for a bubble |
| `Notification.Builder setShowWhen(boolean)` | 17 | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `Notification.Builder setSmallIcon(Icon)` | 23 | Implemented | — | TokiNotification smallIconOverride accepts a TokiIcon on API 23+ |
| `Notification.Builder setSmallIcon(int)` | 11 | Implemented | — | TokiNotification.smallIcon accepts a resource ID |
| `Notification.Builder setSmallIcon(int, int)` | 11 | Implemented | — | TokiNotification smallIcon and smallIconLevel |
| `Notification.Builder setSortKey(String)` | 20 | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `Notification.Builder setSound(Uri)` | 11; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setSound(Uri, AudioAttributes)` | 21; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setSound(Uri, int)` | 11; deprecated 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setStyle(Notification.Style)` | 16 | Partial | — | TokiNotification.style covers big text, big picture, inbox and messaging |
| `Notification.Builder setSubText(CharSequence)` | 16 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setTicker(CharSequence)` | 11 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Builder setTicker(CharSequence, android.widget.RemoteViews)` | 11; deprecated 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setTimeoutAfter(long)` | 26 | Implemented | — | TokiNotification.expiresAfter applies on API 26+ |
| `Notification.Builder setUsesChronometer(boolean)` | 16 | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `Notification.Builder setVibrate(long[])` | 11; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder setVisibility(int)` | 21 | Implemented | — | Corresponding TokiNotification option |
| `Notification.Builder setWhen(long)` | 11 | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |

## android.app.Notification.CallStyle

[API reference](https://developer.android.com/reference/android/app/Notification.CallStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.CallStyle` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `static final int CALL_TYPE_INCOMING` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_ONGOING` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_SCREENING` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_UNKNOWN` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static Notification.CallStyle forIncomingCall(Person, PendingIntent, PendingIntent)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `static Notification.CallStyle forOngoingCall(Person, PendingIntent)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `static Notification.CallStyle forScreeningCall(Person, PendingIntent, PendingIntent)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.CallStyle setAnswerButtonColorHint(int)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.CallStyle setDeclineButtonColorHint(int)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.CallStyle setIsVideo(boolean)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.CallStyle setVerificationIcon(Icon)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.CallStyle setVerificationText(CharSequence)` | 31 | Interop | [P3 · L](README.md#media) | Media or call style |

## android.app.Notification.CarExtender

[API reference](https://developer.android.com/reference/android/app/Notification.CarExtender).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.CarExtender` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender(Notification)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Builder extend(Notification.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getColor()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Bitmap getLargeIcon()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender.UnreadConversation getUnreadConversation()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender setColor(int)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender setLargeIcon(Bitmap)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender setUnreadConversation(Notification.CarExtender.UnreadConversation)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.CarExtender.Builder

[API reference](https://developer.android.com/reference/android/app/Notification.CarExtender.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.CarExtender.Builder` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender.Builder(String)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender.Builder addMessage(String)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender.UnreadConversation build()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender.Builder setLatestTimestamp(long)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender.Builder setReadPendingIntent(PendingIntent)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.CarExtender.Builder setReplyAction(PendingIntent, RemoteInput)` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.CarExtender.UnreadConversation

[API reference](https://developer.android.com/reference/android/app/Notification.CarExtender.UnreadConversation).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.CarExtender.UnreadConversation` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `long getLatestTimestamp()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String[] getMessages()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String getParticipant()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String[] getParticipants()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getReadPendingIntent()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `RemoteInput getRemoteInput()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getReplyPendingIntent()` | 23 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.DecoratedCustomViewStyle

[API reference](https://developer.android.com/reference/android/app/Notification.DecoratedCustomViewStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.DecoratedCustomViewStyle` | 24 | Interop | — | Available through the platform or AndroidX types |
| `Notification.DecoratedCustomViewStyle()` | 24 | Interop | — | Available through the platform or AndroidX types |

## android.app.Notification.DecoratedMediaCustomViewStyle

[API reference](https://developer.android.com/reference/android/app/Notification.DecoratedMediaCustomViewStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.DecoratedMediaCustomViewStyle` | 24 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.DecoratedMediaCustomViewStyle()` | 24 | Interop | [P3 · L](README.md#media) | Media or call style |

## android.app.Notification.Extender

[API reference](https://developer.android.com/reference/android/app/Notification.Extender).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Extender` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `abstract Notification.Builder extend(Notification.Builder)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.InboxStyle

[API reference](https://developer.android.com/reference/android/app/Notification.InboxStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.InboxStyle` | 16 | Interop | — | Available through the platform or AndroidX types |
| `Notification.InboxStyle()` | 16 | Interop | — | Available through the platform or AndroidX types |
| `Notification.InboxStyle(Notification.Builder)` | 16; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.InboxStyle addLine(CharSequence)` | 16 | Implemented | — | TokiInboxStyle options |
| `Notification.InboxStyle setBigContentTitle(CharSequence)` | 16 | Implemented | — | TokiInboxStyle options |
| `Notification.InboxStyle setSummaryText(CharSequence)` | 16 | Implemented | — | TokiInboxStyle options |

## android.app.Notification.MediaStyle

[API reference](https://developer.android.com/reference/android/app/Notification.MediaStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.MediaStyle` | 21 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.MediaStyle()` | 21 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.MediaStyle(Notification.Builder)` | 21; deprecated 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.MediaStyle setMediaSession(session.MediaSession.Token)` | 21 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.MediaStyle setRemotePlaybackInfo(CharSequence, int, PendingIntent)` | 34 | Interop | [P3 · L](README.md#media) | Media or call style |
| `Notification.MediaStyle setShowActionsInCompactView(int...)` | 21 | Interop | [P3 · L](README.md#media) | Media or call style |

## android.app.Notification.MessagingStyle

[API reference](https://developer.android.com/reference/android/app/Notification.MessagingStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.MessagingStyle` | 24 | Interop | — | Available through the platform or AndroidX types |
| `Notification.MessagingStyle(CharSequence)` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.MessagingStyle(Person)` | 28 | Interop | — | Available through the platform or AndroidX types |
| `static final int MAXIMUM_RETAINED_MESSAGES` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.MessagingStyle addHistoricMessage(Notification.MessagingStyle.Message)` | 26 | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `Notification.MessagingStyle addMessage(CharSequence, long, CharSequence)` | 24; deprecated 28 | Implemented | — | TokiMessage text, timestamp and sender |
| `Notification.MessagingStyle addMessage(CharSequence, long, Person)` | 28 | Implemented | — | TokiMessage text, timestamp and sender |
| `Notification.MessagingStyle addMessage(Notification.MessagingStyle.Message)` | 24 | Implemented | — | TokiMessage includes attachments and extras |
| `CharSequence getConversationTitle()` | 24 | Interop | — | Available through the platform or AndroidX types |
| `List<Notification.MessagingStyle.Message> getHistoricMessages()` | 26 | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `List<Notification.MessagingStyle.Message> getMessages()` | 24 | Interop | — | Available through the platform or AndroidX types |
| `Person getUser()` | 28 | Interop | — | Available through the platform or AndroidX types |
| `CharSequence getUserDisplayName()` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isGroupConversation()` | 28 | Interop | — | Available through the platform or AndroidX types |
| `Notification.MessagingStyle setConversationTitle(CharSequence)` | 24 | Implemented | — | TokiMessagingStyle options and AndroidX compatibility behavior |
| `Notification.MessagingStyle setGroupConversation(boolean)` | 28 | Implemented | — | TokiMessagingStyle options and AndroidX compatibility behavior |

## android.app.Notification.MessagingStyle.Message

[API reference](https://developer.android.com/reference/android/app/Notification.MessagingStyle.Message).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.MessagingStyle.Message` | 24 | Interop | — | Available through the platform or AndroidX types |
| `Notification.MessagingStyle.Message(CharSequence, long, CharSequence)` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.MessagingStyle.Message(CharSequence, long, Person)` | 28 | Interop | — | Available through the platform or AndroidX types |
| `String getDataMimeType()` | 24 | Implemented | — | TokiMessage.attachment and extras |
| `Uri getDataUri()` | 24 | Implemented | — | TokiMessage.attachment and extras |
| `Bundle getExtras()` | 26 | Implemented | — | TokiMessage.attachment and extras |
| `static List<Notification.MessagingStyle.Message> getMessagesFromBundleArray(Parcelable[])` | 30 | Interop | — | Available through the platform or AndroidX types |
| `CharSequence getSender()` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Person getSenderPerson()` | 28 | Interop | — | Available through the platform or AndroidX types |
| `CharSequence getText()` | 24 | Interop | — | Available through the platform or AndroidX types |
| `long getTimestamp()` | 24 | Interop | — | Available through the platform or AndroidX types |
| `Notification.MessagingStyle.Message setData(String, Uri)` | 24 | Implemented | — | TokiMessage.attachment and extras |

## android.app.Notification.Metric

[API reference](https://developer.android.com/reference/android/app/Notification.Metric).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric(Notification.Metric.MetricValue, CharSequence)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric(Notification.Metric.MetricValue, CharSequence, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getLabel()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getSemanticStyle()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.MetricValue getValue()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Metric.FixedDate

[API reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedDate).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric.FixedDate` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedDate(java.time.LocalDate)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedDate(java.time.LocalDate, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static final int FORMAT_AUTOMATIC` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FORMAT_LONG_DATE` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FORMAT_SHORT_DATE` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getFormat()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `java.time.LocalDate getValue()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Metric.FixedFloat

[API reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedFloat).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric.FixedFloat` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedFloat(float)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedFloat(float, CharSequence)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedFloat(float, CharSequence, int, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getMaxFractionDigits()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getMinFractionDigits()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `CharSequence getUnit()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `float getValue()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Metric.FixedInt

[API reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedInt).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric.FixedInt` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedInt(int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedInt(int, CharSequence)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getUnit()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getValue()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Metric.FixedText

[API reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedText).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric.FixedText` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedText(CharSequence)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedText(CharSequence, CharSequence)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getUnit()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `CharSequence getValue()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Metric.FixedTime

[API reference](https://developer.android.com/reference/android/app/Notification.Metric.FixedTime).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric.FixedTime` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Metric.FixedTime(java.time.LocalTime)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `java.time.LocalTime getValue()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.Metric.MetricValue

[API reference](https://developer.android.com/reference/android/app/Notification.Metric.MetricValue).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric.MetricValue` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.Metric.TimeDifference

[API reference](https://developer.android.com/reference/android/app/Notification.Metric.TimeDifference).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Metric.TimeDifference` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static final int FORMAT_ADAPTIVE` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FORMAT_CHRONOMETER` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static Notification.Metric.TimeDifference forPausedStopwatch(java.time.Duration, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static Notification.Metric.TimeDifference forPausedTimer(java.time.Duration, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static Notification.Metric.TimeDifference forStopwatch(java.time.Instant, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static Notification.Metric.TimeDifference forStopwatch(long, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static Notification.Metric.TimeDifference forTimer(java.time.Instant, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static Notification.Metric.TimeDifference forTimer(long, int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getFormat()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `java.time.Duration getPausedDuration()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Long getZeroElapsedRealtime()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `java.time.Instant getZeroTime()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isStopwatch()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean isTimer()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.MetricStyle

[API reference](https://developer.android.com/reference/android/app/Notification.MetricStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.MetricStyle` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.MetricStyle()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static final int METRIC_INDEX_NONE` | 37 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.MetricStyle addMetric(Notification.Metric)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Metric getCriticalMetric()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `List<Notification.Metric> getMetrics()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.MetricStyle setCriticalMetric(int)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.MetricStyle setMetrics(List<Notification.Metric>)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Notification.ProgressStyle

[API reference](https://developer.android.com/reference/android/app/Notification.ProgressStyle).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.ProgressStyle` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle addProgressPoint(Notification.ProgressStyle.Point)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle addProgressSegment(Notification.ProgressStyle.Segment)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getProgress()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Icon getProgressEndIcon()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getProgressMax()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `List<Notification.ProgressStyle.Point> getProgressPoints()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `List<Notification.ProgressStyle.Segment> getProgressSegments()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Icon getProgressStartIcon()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Icon getProgressTrackerIcon()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `boolean isProgressIndeterminate()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `boolean isStyledByProgress()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setProgress(int)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setProgressEndIcon(Icon)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setProgressIndeterminate(boolean)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setProgressPoints(List<Notification.ProgressStyle.Point>)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setProgressSegments(List<Notification.ProgressStyle.Segment>)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setProgressStartIcon(Icon)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setProgressTrackerIcon(Icon)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle setStyledByProgress(boolean)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |

## android.app.Notification.ProgressStyle.Point

[API reference](https://developer.android.com/reference/android/app/Notification.ProgressStyle.Point).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.ProgressStyle.Point` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle.Point(int)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getColor()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getId()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getPosition()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getSemanticStyle()` | 37 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.ProgressStyle.Point setColor(int)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle.Point setId(int)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle.Point setSemanticStyle(int)` | 37 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |

## android.app.Notification.ProgressStyle.Segment

[API reference](https://developer.android.com/reference/android/app/Notification.ProgressStyle.Segment).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.ProgressStyle.Segment` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle.Segment(int)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getColor()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getId()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getLength()` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getSemanticStyle()` | 37 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.ProgressStyle.Segment setColor(int)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle.Segment setId(int)` | 36 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `Notification.ProgressStyle.Segment setSemanticStyle(int)` | 37 | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |

## android.app.Notification.ProjectedExtender

[API reference](https://developer.android.com/reference/android/app/Notification.ProjectedExtender).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.ProjectedExtender` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.ProjectedExtender()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.ProjectedExtender(Notification)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Builder extend(Notification.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getContentIntent()` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.ProjectedExtender setContentIntent(PendingIntent)` | 37 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.Style

[API reference](https://developer.android.com/reference/android/app/Notification.Style).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.Style` | 16 | Interop | — | Available through the platform or AndroidX types |
| `Notification.Style()` | 16; deprecated 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification build()` | 16 | Interop | — | Available through the platform or AndroidX types |
| `protected void checkBuilder()` | 16 | Interop | — | Available through the platform or AndroidX types |
| `protected android.widget.RemoteViews getStandardView(int)` | 16 | Interop | — | Available through the platform or AndroidX types |
| `protected void internalSetBigContentTitle(CharSequence)` | 16 | Interop | — | Available through the platform or AndroidX types |
| `protected void internalSetSummaryText(CharSequence)` | 16 | Interop | — | Available through the platform or AndroidX types |
| `protected Notification.Builder mBuilder` | 16 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void setBuilder(Notification.Builder)` | 16 | Interop | — | Available through the platform or AndroidX types |

## android.app.Notification.TvExtender

[API reference](https://developer.android.com/reference/android/app/Notification.TvExtender).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.TvExtender` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.TvExtender()` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.TvExtender(Notification)` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.Builder extend(Notification.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String getChannelId()` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getContentIntent()` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getDeleteIntent()` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean isAvailableOnTv()` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean isSuppressShowOverApps()` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.TvExtender setChannelId(String)` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.TvExtender setContentIntent(PendingIntent)` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.TvExtender setDeleteIntent(PendingIntent)` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.TvExtender setSuppressShowOverApps(boolean)` | 35 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.Notification.WearableExtender

[API reference](https://developer.android.com/reference/android/app/Notification.WearableExtender).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Notification.WearableExtender` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender(Notification)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static final int SCREEN_TIMEOUT_LONG` | 22; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SCREEN_TIMEOUT_SHORT` | 22; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_DEFAULT` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_FULL_SCREEN` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_LARGE` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_MEDIUM` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_SMALL` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_XSMALL` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int UNSET_ACTION_INDEX` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender addAction(Notification.Action)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender addActions(List<Notification.Action>)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender addPage(Notification)` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender addPages(List<Notification>)` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender clearActions()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender clearPages()` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender clone()` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.Builder extend(Notification.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `List<Notification.Action> getActions()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `getBackground()Landroid/graphics/Bitmap;` | 20; deprecated 29; removed 35 | Reference | — | Historical SDK signature |
| `String getBridgeTag()` | 26 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getContentAction()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getContentIcon()` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getContentIconGravity()` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getContentIntentAvailableOffline()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getCustomContentHeight()` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getCustomSizePreset()` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String getDismissalId()` | 24 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getDisplayIntent()` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getGravity()` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintAmbientBigPicture()` | 24; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintAvoidBackgroundClipping()` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintContentIntentLaunchesActivity()` | 24 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean getHintHideIcon()` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getHintScreenTimeout()` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintShowBackgroundOnly()` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `List<Notification> getPages()` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getStartScrollBottom()` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `setBackground(Landroid/graphics/Bitmap;)Landroid/app/Notification$WearableExtender;` | 20; deprecated 29; removed 35 | Reference | — | Historical SDK signature |
| `Notification.WearableExtender setBridgeTag(String)` | 26 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender setContentAction(int)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender setContentIcon(int)` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setContentIconGravity(int)` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setContentIntentAvailableOffline(boolean)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender setCustomContentHeight(int)` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setCustomSizePreset(int)` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setDismissalId(String)` | 24 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender setDisplayIntent(PendingIntent)` | 20; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setGravity(int)` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setHintAmbientBigPicture(boolean)` | 24; deprecated 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setHintAvoidBackgroundClipping(boolean)` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setHintContentIntentLaunchesActivity(boolean)` | 24 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Notification.WearableExtender setHintHideIcon(boolean)` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setHintScreenTimeout(int)` | 22; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setHintShowBackgroundOnly(boolean)` | 20; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Notification.WearableExtender setStartScrollBottom(boolean)` | 20 | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## android.app.NotificationChannel

[API reference](https://developer.android.com/reference/android/app/NotificationChannel).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannel` | 26 | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannel(String, CharSequence, int)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `static final Parcelable.Creator<NotificationChannel> CREATOR` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String DEFAULT_CHANNEL_ID` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EDIT_CONVERSATION` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EDIT_IMPORTANCE` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EDIT_LAUNCHER` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EDIT_LOCKED_DEVICE` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EDIT_SOUND` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EDIT_VIBRATION` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EDIT_ZEN` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean canBubble()` | 29 | Implemented | — | TokiRegisteredChannel snapshot |
| `boolean canBypassDnd()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean canShowBadge()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void enableLights(boolean)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `void enableVibration(boolean)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `AudioAttributes getAudioAttributes()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `String getConversationId()` | 30 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `String getDescription()` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `String getGroup()` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `String getId()` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `int getImportance()` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `int getLightColor()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `int getLockscreenVisibility()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `CharSequence getName()` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `int getOriginalImportance()` | 36.1 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `String getParentChannelId()` | 30 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `Uri getSound()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `VibrationEffect getVibrationEffect()` | 35 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `long[] getVibrationPattern()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean hasUserSetImportance()` | 29 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean hasUserSetSound()` | 30 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isBlockable()` | 33 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean isConversation()` | 31 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean isDemoted()` | 31 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean isImportantConversation()` | 30 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `void setAllowBubbles(boolean)` | 29 | Partial | — | TokiChannel.allowBubblesOnAndroid10 applies on API 29 |
| `void setBlockable(boolean)` | 33 | Interop | — | Available through the platform or AndroidX types |
| `void setBypassDnd(boolean)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `void setConversationId(String, String)` | 30 | Interop | [P2 · M](README.md#conversation) | Register via a NotificationChannelCompat builder |
| `void setDescription(String)` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `void setGroup(String)` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `void setImportance(int)` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `void setLightColor(int)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `void setLockscreenVisibility(int)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `void setName(CharSequence)` | 26 | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `void setShowBadge(boolean)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `void setSound(Uri, AudioAttributes)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `void setVibrationEffect(VibrationEffect)` | 35 | Interop | — | Available through the platform or AndroidX types |
| `void setVibrationPattern(long[])` | 26 | Interop | — | Available through the platform or AndroidX types |
| `boolean shouldShowLights()` | 26 | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean shouldVibrate()` | 26 | Implemented | — | TokiRegisteredChannel snapshot |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.NotificationChannelGroup

[API reference](https://developer.android.com/reference/android/app/NotificationChannelGroup).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelGroup` | 26 | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannelGroup(String, CharSequence)` | 26 | Interop | — | Available through the platform or AndroidX types |
| `static final Parcelable.Creator<NotificationChannelGroup> CREATOR` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationChannelGroup clone()` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `List<NotificationChannel> getChannels()` | 26 | Implemented | — | TokiRegisteredChannelGroup.channels |
| `String getDescription()` | 28 | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `String getId()` | 26 | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `CharSequence getName()` | 26 | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isBlocked()` | 28 | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `void setDescription(String)` | 28 | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.NotificationManager

[API reference](https://developer.android.com/reference/android/app/NotificationManager).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationManager` | 1 | External | — | Direct Android or AndroidX integration |
| `static final String ACTION_APP_BLOCK_STATE_CHANGED` | 28 | Pending | [P2 · M](README.md#observation) | Invalidate settings snapshots on supported broadcasts |
| `static final String ACTION_AUTOMATIC_ZEN_RULE` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String ACTION_AUTOMATIC_ZEN_RULE_STATUS_CHANGED` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String ACTION_CONSOLIDATED_NOTIFICATION_POLICY_CHANGED` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String ACTION_INTERRUPTION_FILTER_CHANGED` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED` | 28 | Pending | [P2 · M](README.md#observation) | Invalidate settings snapshots on supported broadcasts |
| `static final String ACTION_NOTIFICATION_CHANNEL_GROUP_BLOCK_STATE_CHANGED` | 28 | Pending | [P2 · M](README.md#observation) | Invalidate settings snapshots on supported broadcasts |
| `static final String ACTION_NOTIFICATION_POLICY_ACCESS_GRANTED_CHANGED` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String ACTION_NOTIFICATION_POLICY_CHANGED` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int AUTOMATIC_RULE_STATUS_ACTIVATED` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int AUTOMATIC_RULE_STATUS_DEACTIVATED` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int AUTOMATIC_RULE_STATUS_DISABLED` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int AUTOMATIC_RULE_STATUS_ENABLED` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int AUTOMATIC_RULE_STATUS_REMOVED` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int AUTOMATIC_RULE_STATUS_UNKNOWN` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BUBBLE_PREFERENCE_ALL` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BUBBLE_PREFERENCE_NONE` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BUBBLE_PREFERENCE_SELECTED` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_AUTOMATIC_RULE_ID` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_AUTOMATIC_ZEN_RULE_ID` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_AUTOMATIC_ZEN_RULE_STATUS` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_BLOCKED_STATE` | 28 | Pending | [P2 · M](README.md#observation) | Invalidate settings snapshots on supported broadcasts |
| `static final String EXTRA_NOTIFICATION_CHANNEL_GROUP_ID` | 28 | Pending | [P2 · M](README.md#observation) | Invalidate settings snapshots on supported broadcasts |
| `static final String EXTRA_NOTIFICATION_CHANNEL_ID` | 28 | Pending | [P2 · M](README.md#observation) | Invalidate settings snapshots on supported broadcasts |
| `static final String EXTRA_NOTIFICATION_POLICY` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_DEFAULT` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_HIGH` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_LOW` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_MAX` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_MIN` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_NONE` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_UNSPECIFIED` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_ALARMS` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_ALL` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_NONE` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_PRIORITY` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_UNKNOWN` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_AUTOMATIC_RULE_TYPE` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_RULE_INSTANCE_LIMIT` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String addAutomaticZenRule(AutomaticZenRule)` | 24 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `boolean areAutomaticZenRulesUserManaged()` | 35 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `boolean areBubblesAllowed()` | 29; deprecated 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean areBubblesEnabled()` | 31 | Implemented | — | Toki.bubbleSettings |
| `boolean areNotificationsEnabled()` | 24 | Partial | [P2 · S](README.md#app) | Used by getBlockReason for ordinary posting |
| `boolean areNotificationsPaused()` | 29 | Pending | [P2 · S](README.md#app) | App-level operation |
| `boolean canNotifyAsPackage(String)` | 29 | External | [P3 · L](README.md#delegation) | Optional delegation integration |
| `boolean canPostPromotedNotifications()` | 36 | Implemented | — | Toki.canPostPromotedNotifications |
| `boolean canUseFullScreenIntent()` | 34 | Implemented | — | Toki.canUseFullScreenIntent |
| `void cancel(String, int)` | 5 | Implemented | — | Toki.cancel / cancelNative. Use a null native tag for an untagged entry |
| `void cancel(int)` | 1 | Implemented | — | Toki.cancel / cancelNative. Use a null native tag for an untagged entry |
| `void cancelAll()` | 1 | Pending | [P2 · S](README.md#app) | App-level operation |
| `void cancelAsPackage(String, String, int)` | 30 | External | [P3 · L](README.md#delegation) | Optional delegation integration |
| `void createNotificationChannel(NotificationChannel)` | 26 | Implemented | — | Toki.registerChannel / registerChannelGroup |
| `void createNotificationChannelGroup(NotificationChannelGroup)` | 26 | Implemented | — | Toki.registerChannel / registerChannelGroup |
| `void createNotificationChannelGroups(List<NotificationChannelGroup>)` | 26 | Implemented | — | Toki registers validated channel and group batches |
| `void createNotificationChannels(List<NotificationChannel>)` | 26 | Implemented | — | Toki registers validated channel and group batches |
| `void deleteNotificationChannel(String)` | 26 | Implemented | — | Toki.deleteChannel / deleteChannelGroup |
| `void deleteNotificationChannelGroup(String)` | 26 | Implemented | — | Toki.deleteChannel / deleteChannelGroup |
| `StatusBarNotification[] getActiveNotifications()` | 23 | Implemented | — | Toki.getActiveNotifications, with opt-in delegated entries |
| `AutomaticZenRule getAutomaticZenRule(String)` | 24 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `int getAutomaticZenRuleState(String)` | 35 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `Map<String, AutomaticZenRule> getAutomaticZenRules()` | 24 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `int getBubblePreference()` | 31 | Implemented | — | Toki.bubbleSettings |
| `NotificationManager.Policy getConsolidatedNotificationPolicy()` | 30 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `final int getCurrentInterruptionFilter()` | 23 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `int getImportance()` | 24 | Pending | [P2 · S](README.md#app) | App-level operation |
| `NotificationChannel getNotificationChannel(String)` | 26 | Implemented | — | Toki.findChannel returns a Toki snapshot on API 26+ |
| `NotificationChannel getNotificationChannel(String, String)` | 30 | Implemented | — | Toki.findConversationChannel returns a Toki snapshot |
| `NotificationChannelGroup getNotificationChannelGroup(String)` | 28 | Implemented | — | Toki.findChannelGroup uses the native lookup on API 28+ and the group list on API 26–27 |
| `List<NotificationChannelGroup> getNotificationChannelGroups()` | 26 | Implemented | — | Toki.channelCatalog |
| `List<NotificationChannel> getNotificationChannels()` | 26 | Implemented | — | Toki.channelCatalog |
| `String getNotificationDelegate()` | 29 | External | [P3 · L](README.md#delegation) | Optional delegation integration |
| `NotificationManager.Policy getNotificationPolicy()` | 23 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `boolean isNotificationListenerAccessGranted(ComponentName)` | 27 | External | [P3 · L](README.md#listener) | Listener integration |
| `boolean isNotificationPolicyAccessGranted()` | 23 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `boolean matchesCallFilter(Uri)` | 33 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `void notify(String, int, Notification)` | 5 | Implemented | — | Toki.post / postNative use the framework path |
| `void notify(int, Notification)` | 1 | Implemented | — | Toki.post / postNative use the framework path |
| `void notifyAsPackage(String, String, int, Notification)` | 29 | External | [P3 · L](README.md#delegation) | Optional delegation integration |
| `boolean removeAutomaticZenRule(String)` | 24 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `void setAutomaticZenRuleState(String, Condition)` | 29 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `final void setInterruptionFilter(int)` | 23 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `void setNotificationDelegate(String)` | 29 | External | [P3 · L](README.md#delegation) | Optional delegation integration |
| `void setNotificationPolicy(NotificationManager.Policy)` | 23 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `boolean shouldHideSilentStatusBarIcons()` | 29 | External | [P3 · L](README.md#listener) | Listener integration |
| `boolean updateAutomaticZenRule(String, AutomaticZenRule)` | 24 | External | [P3 · L](README.md#zen) | Policy access and automatic rules |

## android.app.NotificationManager.Policy

[API reference](https://developer.android.com/reference/android/app/NotificationManager.Policy).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationManager.Policy` | 23 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `NotificationManager.Policy(int, int, int)` | 23 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `NotificationManager.Policy(int, int, int, int)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `NotificationManager.Policy(int, int, int, int, int)` | 30 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `static final int CONVERSATION_SENDERS_ANYONE` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CONVERSATION_SENDERS_IMPORTANT` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CONVERSATION_SENDERS_NONE` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final Parcelable.Creator<NotificationManager.Policy> CREATOR` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_ALARMS` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_CALLS` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_CONVERSATIONS` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_EVENTS` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_MEDIA` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_MESSAGES` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_REMINDERS` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_REPEAT_CALLERS` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_CATEGORY_SYSTEM` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_SENDERS_ANY` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_SENDERS_CONTACTS` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_SENDERS_STARRED` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_AMBIENT` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_BADGE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_FULL_SCREEN_INTENT` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_LIGHTS` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_NOTIFICATION_LIST` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_PEEK` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_SCREEN_OFF` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_SCREEN_ON` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_STATUS_BAR` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final int priorityCallSenders` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final int priorityCategories` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static String priorityCategoriesToString(int)` | 23 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `final int priorityConversationSenders` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final int priorityMessageSenders` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static String prioritySendersToString(int)` | 23 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `static String suppressedEffectsToString(int)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `final int suppressedVisualEffects` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.PendingIntent

[API reference](https://developer.android.com/reference/android/app/PendingIntent).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `PendingIntent` | 1 | Interop | — | Available through the platform or AndroidX types |
| `static final Parcelable.Creator<PendingIntent> CREATOR` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_ALLOW_UNSAFE_IMPLICIT_INTENT` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_CANCEL_CURRENT` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_IMMUTABLE` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_MUTABLE` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_NO_CREATE` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_ONE_SHOT` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_UPDATE_CURRENT` | 3 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void cancel()` | 1 | Interop | — | Available through the platform or AndroidX types |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static PendingIntent getActivities(Context, int, Intent[], int)` | 11 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getActivities(Context, int, Intent[], int, Bundle)` | 16 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getActivity(Context, int, Intent, int)` | 1 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getActivity(Context, int, Intent, int, Bundle)` | 16 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getBroadcast(Context, int, Intent, int)` | 1 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `String getCreatorPackage()` | 17 | Interop | — | Available through the platform or AndroidX types |
| `int getCreatorUid()` | 17 | Interop | — | Available through the platform or AndroidX types |
| `UserHandle getCreatorUserHandle()` | 17 | Interop | — | Available through the platform or AndroidX types |
| `static PendingIntent getForegroundService(Context, int, Intent, int)` | 26 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `IntentSender getIntentSender()` | 4 | Interop | — | Available through the platform or AndroidX types |
| `static PendingIntent getService(Context, int, Intent, int)` | 1 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `String getTargetPackage()` | 1; deprecated 17 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isActivity()` | 31 | Interop | — | Available through the platform or AndroidX types |
| `boolean isBroadcast()` | 31 | Interop | — | Available through the platform or AndroidX types |
| `boolean isForegroundService()` | 31 | Interop | — | Available through the platform or AndroidX types |
| `boolean isImmutable()` | 31 | Interop | — | Available through the platform or AndroidX types |
| `boolean isService()` | 31 | Interop | — | Available through the platform or AndroidX types |
| `static PendingIntent readPendingIntentOrNullFromParcel(Parcel)` | 1 | Interop | — | Available through the platform or AndroidX types |
| `void send() throws PendingIntent.CanceledException` | 1 | Interop | — | Available through the platform or AndroidX types |
| `void send(Bundle) throws PendingIntent.CanceledException` | 34 | Interop | — | Available through the platform or AndroidX types |
| `void send(Context, int, Intent) throws PendingIntent.CanceledException` | 1 | Interop | — | Available through the platform or AndroidX types |
| `void send(Context, int, Intent, PendingIntent.OnFinished, Handler) throws PendingIntent.CanceledException` | 1 | Interop | — | Available through the platform or AndroidX types |
| `void send(Context, int, Intent, PendingIntent.OnFinished, Handler, String) throws PendingIntent.CanceledException` | 14 | Interop | — | Available through the platform or AndroidX types |
| `void send(Context, int, Intent, PendingIntent.OnFinished, Handler, String, Bundle) throws PendingIntent.CanceledException` | 23 | Interop | — | Available through the platform or AndroidX types |
| `void send(int) throws PendingIntent.CanceledException` | 1 | Interop | — | Available through the platform or AndroidX types |
| `void send(int, PendingIntent.OnFinished, Handler) throws PendingIntent.CanceledException` | 1 | Interop | — | Available through the platform or AndroidX types |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static void writePendingIntentOrNullToParcel(PendingIntent, Parcel)` | 1 | Interop | — | Available through the platform or AndroidX types |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.PendingIntent.CanceledException

[API reference](https://developer.android.com/reference/android/app/PendingIntent.CanceledException).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `PendingIntent.CanceledException` | 1 | Interop | — | Available through the platform or AndroidX types |
| `PendingIntent.CanceledException()` | 1 | Interop | — | Available through the platform or AndroidX types |
| `PendingIntent.CanceledException(Exception)` | 1 | Interop | — | Available through the platform or AndroidX types |
| `PendingIntent.CanceledException(String)` | 1 | Interop | — | Available through the platform or AndroidX types |

## android.app.PendingIntent.OnFinished

[API reference](https://developer.android.com/reference/android/app/PendingIntent.OnFinished).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `PendingIntent.OnFinished` | 1 | Interop | — | Available through the platform or AndroidX types |
| `abstract void onSendFinished(PendingIntent, Intent, int, String, Bundle)` | 1 | Interop | — | Available through the platform or AndroidX types |

## android.app.Person

[API reference](https://developer.android.com/reference/android/app/Person).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Person` | 28 | Interop | — | Available through the platform or AndroidX types |
| `static final Parcelable.Creator<Person> CREATOR` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Icon getIcon()` | 28 | Implemented | — | TokiPerson fields |
| `String getKey()` | 28 | Implemented | — | TokiPerson fields |
| `CharSequence getName()` | 28 | Implemented | — | TokiPerson fields |
| `String getUri()` | 28 | Implemented | — | TokiPerson fields |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isBot()` | 28 | Implemented | — | TokiPerson fields |
| `boolean isImportant()` | 28 | Implemented | — | TokiPerson fields |
| `Person.Builder toBuilder()` | 28 | Interop | — | Available through the platform or AndroidX types |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.Person.Builder

[API reference](https://developer.android.com/reference/android/app/Person.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Person.Builder` | 28 | Interop | — | Available through the platform or AndroidX types |
| `Person.Builder()` | 28 | Interop | — | Available through the platform or AndroidX types |
| `Person build()` | 28 | Implemented | — | TokiPerson constructor |
| `Person.Builder setBot(boolean)` | 28 | Implemented | — | TokiPerson constructor |
| `Person.Builder setIcon(Icon)` | 28 | Implemented | — | TokiPerson constructor |
| `Person.Builder setImportant(boolean)` | 28 | Implemented | — | TokiPerson constructor |
| `Person.Builder setKey(String)` | 28 | Implemented | — | TokiPerson constructor |
| `Person.Builder setName(CharSequence)` | 28 | Implemented | — | TokiPerson constructor |
| `Person.Builder setUri(String)` | 28 | Implemented | — | TokiPerson constructor |

## android.app.RemoteInput

[API reference](https://developer.android.com/reference/android/app/RemoteInput).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `RemoteInput` | 20 | Interop | [P2 · L](README.md#replies) | Native action or input type |
| `static final Parcelable.Creator<RemoteInput> CREATOR` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EDIT_CHOICES_BEFORE_SENDING_AUTO` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EDIT_CHOICES_BEFORE_SENDING_DISABLED` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EDIT_CHOICES_BEFORE_SENDING_ENABLED` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_RESULTS_DATA` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String RESULTS_CLIP_LABEL` | 20 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_CHOICE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_FREE_FORM_INPUT` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static void addDataResultToIntent(RemoteInput, Intent, Map<String, Uri>)` | 26 | Implemented | — | TokiInputResult and Intent reply extensions |
| `static void addResultsToIntent(RemoteInput[], Intent, Bundle)` | 20 | Partial | [P2 · L](README.md#replies) | Typed reply text by result key |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getAllowFreeFormInput()` | 20 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `Set<String> getAllowedDataTypes()` | 26 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `CharSequence[] getChoices()` | 20 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static Map<String, Uri> getDataResultsFromIntent(Intent, String)` | 26 | Implemented | — | TokiInputResult and Intent reply extensions |
| `int getEditChoicesBeforeSending()` | 29 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `Bundle getExtras()` | 20 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `CharSequence getLabel()` | 20 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `String getResultKey()` | 20 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static Bundle getResultsFromIntent(Intent)` | 20 | Partial | [P2 · L](README.md#replies) | Typed reply text by result key |
| `static int getResultsSource(Intent)` | 28 | Implemented | — | TokiInputResult and Intent reply extensions |
| `boolean isDataOnly()` | 26 | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static void setResultsSource(Intent, int)` | 28 | Implemented | — | TokiInputResult and Intent reply extensions |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.app.RemoteInput.Builder

[API reference](https://developer.android.com/reference/android/app/RemoteInput.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `RemoteInput.Builder` | 20 | Interop | [P2 · L](README.md#replies) | Native action or input type |
| `RemoteInput.Builder(String)` | 20 | Interop | [P2 · L](README.md#replies) | Native action or input type |
| `RemoteInput.Builder addExtras(Bundle)` | 20 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput build()` | 20 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `Bundle getExtras()` | 20 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setAllowDataType(String, boolean)` | 26 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setAllowFreeFormInput(boolean)` | 20 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setChoices(CharSequence[])` | 20 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setEditChoicesBeforeSending(int)` | 29 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setLabel(CharSequence)` | 20 | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |

## android.app.Service

[API reference](https://developer.android.com/reference/android/app/Service).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Service` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int STOP_FOREGROUND_DETACH` | 24 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int STOP_FOREGROUND_LEGACY` | 33; deprecated 33 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int STOP_FOREGROUND_REMOVE` | 24 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final int getForegroundServiceType()` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `void onTimeout(int)` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `void onTimeout(int, int)` | 35 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final void startForeground(int, Notification)` | 5 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final void startForeground(int, Notification, int)` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final void stopForeground(boolean)` | 5; deprecated 33 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final void stopForeground(int)` | 24 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final void stopSelf()` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final void stopSelf(int)` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `final boolean stopSelfResult(int)` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |

## android.content.Context

[API reference](https://developer.android.com/reference/android/content/Context).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Context` | 1 | Reference | — | Supporting framework declaration |
| `static final String NOTIFICATION_SERVICE` | 1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `abstract boolean bindService(Intent, ServiceConnection, int)` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle |
| `boolean bindService(Intent, Context.BindServiceFlags, concurrent.Executor, ServiceConnection)` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle |
| `boolean bindService(Intent, ServiceConnection, Context.BindServiceFlags)` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle |
| `boolean bindService(Intent, int, concurrent.Executor, ServiceConnection)` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle |
| `abstract ComponentName startForegroundService(Intent)` | 26 | External | [P3 · L](README.md#foreground) | App service lifecycle |
| `abstract ComponentName startService(Intent)` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle |
| `abstract boolean stopService(Intent)` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle |
| `abstract void unbindService(ServiceConnection)` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle |

## android.content.pm.ServiceInfo

[API reference](https://developer.android.com/reference/android/content/pm/ServiceInfo).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `pm.ServiceInfo` | 1 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_CAMERA` | 30 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_DATA_SYNC` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_HEALTH` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_LOCATION` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_MANIFEST` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING` | 35 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_MICROPHONE` | 30 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_NONE` | 29; deprecated 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_PHONE_CALL` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_SHORT_SERVICE` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_SPECIAL_USE` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED` | 34 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `int getForegroundServiceType()` | 29 | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |

## android.provider.Settings

[API reference](https://developer.android.com/reference/android/provider/Settings).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `android.provider.Settings` | 1 | Reference | — | Supporting framework declaration |
| `static final String ACTION_ALL_APPS_NOTIFICATION_SETTINGS` | 33 | Pending | [P2 · S](README.md#settings) | Settings intent |
| `static final String ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS` | 29 | Pending | [P2 · S](README.md#settings) | Settings intent |
| `static final String ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS` | 36 | External | [P2 · M](README.md#expanded-progress) | Promotion settings intent |
| `static final String ACTION_APP_NOTIFICATION_SETTINGS` | 26 | Pending | [P2 · S](README.md#settings) | App and channel settings navigation lives in the sample |
| `static final String ACTION_CHANNEL_NOTIFICATION_SETTINGS` | 26 | Pending | [P2 · S](README.md#settings) | App and channel settings navigation lives in the sample |
| `static final String ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT` | 34 | External | [P3 · M](README.md#fullscreen) | Full-screen authorization settings |
| `static final String ACTION_NOTIFICATION_ASSISTANT_SETTINGS` | 29 | External | [P3 · L](README.md#listener) | Listener settings intent |
| `static final String ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS` | 30 | External | [P3 · L](README.md#listener) | Listener settings intent |
| `static final String ACTION_NOTIFICATION_LISTENER_SETTINGS` | 22 | External | [P3 · L](README.md#listener) | Listener settings intent |
| `static final String ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS` | 23 | External | [P3 · L](README.md#zen) | Policy settings intent |
| `static final String ACTION_ZEN_MODE_PRIORITY_SETTINGS` | 26 | External | [P3 · L](README.md#zen) | Policy settings intent |
| `static final String EXTRA_APP_PACKAGE` | 26 | Pending | [P2 · S](README.md#settings) | App and channel settings navigation lives in the sample |
| `static final String EXTRA_CHANNEL_FILTER_LIST` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CHANNEL_ID` | 26 | Pending | [P2 · S](README.md#settings) | App and channel settings navigation lives in the sample |
| `static final String EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME` | 30 | External | [P3 · L](README.md#listener) | Listener settings intent |

## android.service.notification.Condition

[API reference](https://developer.android.com/reference/android/service/notification/Condition).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Condition` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `Condition(Parcel)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `Condition(Uri, String, String, String, int, int, int)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `Condition(Uri, String, String, String, int, int, int, int)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `Condition(Uri, String, int)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `Condition(Uri, String, int, int)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `static final Parcelable.Creator<Condition> CREATOR` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_RELEVANT_ALWAYS` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_RELEVANT_NOW` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String SCHEME` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_CONTEXT` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_SCHEDULE` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_UNKNOWN` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_USER_ACTION` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STATE_ERROR` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STATE_FALSE` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STATE_TRUE` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STATE_UNKNOWN` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `Condition copy()` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final int flags` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final int icon` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final Uri id` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static boolean isValidId(Uri, String)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `final String line1` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final String line2` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static Uri.Builder newId(Context)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `static String relevanceToString(int)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `final int source` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final int state` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static String stateToString(int)` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `final String summary` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.service.notification.ConditionProviderService

[API reference](https://developer.android.com/reference/android/service/notification/ConditionProviderService).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `ConditionProviderService` | 24 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ConditionProviderService()` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_RULE_ID` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_CONFIGURATION_ACTIVITY` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_RULE_INSTANCE_LIMIT` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_RULE_TYPE` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String SERVICE_INTERFACE` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final void notifyCondition(Condition)` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final void notifyConditions(Condition...)` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `IBinder onBind(Intent)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `abstract void onConnected()` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void onRequestConditions(int)` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `abstract void onSubscribe(Uri)` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `abstract void onUnsubscribe(Uri)` | 24; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final void requestRebind(ComponentName)` | 26; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final void requestUnbind()` | 26; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.service.notification.NotificationListenerService

[API reference](https://developer.android.com/reference/android/service/notification/NotificationListenerService).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationListenerService` | 18 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `NotificationListenerService()` | 18 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `static final String ACTION_SETTINGS_HOME` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_FILTER_TYPE_ALERTING` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_FILTER_TYPE_CONVERSATIONS` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_FILTER_TYPE_ONGOING` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_FILTER_TYPE_SILENT` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int HINT_HOST_DISABLE_CALL_EFFECTS` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int HINT_HOST_DISABLE_EFFECTS` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int HINT_HOST_DISABLE_NOTIFICATION_EFFECTS` | 24 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_ALARMS` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_ALL` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_NONE` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_PRIORITY` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_UNKNOWN` | 23 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_DEFAULT_AUTOBIND` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_DEFAULT_FILTER_TYPES` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String META_DATA_DISABLED_FILTER_TYPES` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int NOTIFICATION_CHANNEL_OR_GROUP_ADDED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int NOTIFICATION_CHANNEL_OR_GROUP_DELETED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int NOTIFICATION_CHANNEL_OR_GROUP_UPDATED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_APP_CANCEL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_APP_CANCEL_ALL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_ASSISTANT_CANCEL` | 33 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_BUNDLE_DISMISSED` | 36.1 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_CANCEL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_CANCEL_ALL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_CHANNEL_BANNED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_CHANNEL_REMOVED` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_CLEAR_DATA` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_CLICK` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_ERROR` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_GROUP_OPTIMIZATION` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_GROUP_SUMMARY_CANCELED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_LISTENER_CANCEL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_LISTENER_CANCEL_ALL` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_LOCKDOWN` | 34 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_PACKAGE_BANNED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_PACKAGE_CHANGED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_PACKAGE_SUSPENDED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_PROFILE_TURNED_OFF` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_SNOOZED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_TIMEOUT` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_UNAUTOBUNDLED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int REASON_USER_STOPPED` | 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String SERVICE_INTERFACE` | 18 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_SCREEN_OFF` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SUPPRESSED_EFFECT_SCREEN_ON` | 24; deprecated 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `protected void attachBaseContext(Context)` | — | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void cancelAllNotifications()` | 18 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void cancelNotification(String)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void cancelNotification(String, String, int)` | 18; deprecated 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `final void cancelNotifications(String[])` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void clearRequestedListenerHints()` | 29 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final NotificationChannel createConversationNotificationChannelForPackage(String, UserHandle, String, String)` | 36 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void deleteConversationNotificationChannel(String, UserHandle, String)` | 37 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `StatusBarNotification[] getActiveNotifications()` | 18 | External | [P3 · L](README.md#listener) | Used by the optional toki-listener module |
| `StatusBarNotification[] getActiveNotifications(String[])` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final int getCurrentInterruptionFilter()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final int getCurrentListenerHints()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `NotificationListenerService.RankingMap getCurrentRanking()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final List<NotificationChannelGroup> getNotificationChannelGroups(String, UserHandle)` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final List<NotificationChannel> getNotificationChannels(String, UserHandle)` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final StatusBarNotification[] getSnoozedNotifications()` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void migrateNotificationFilter(int, List<String>)` | 31 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `IBinder onBind(Intent)` | — | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onDestroy()` | — | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onInterruptionFilterChanged(int)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onListenerConnected()` | 21 | External | [P3 · L](README.md#listener) | Used by the optional toki-listener module |
| `void onListenerDisconnected()` | 24 | External | [P3 · L](README.md#listener) | Used by the optional toki-listener module |
| `void onListenerHintsChanged(int)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onNotificationChannelGroupModified(String, UserHandle, NotificationChannelGroup, int)` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onNotificationChannelModified(String, UserHandle, NotificationChannel, int)` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onNotificationPosted(StatusBarNotification)` | 18 | External | [P3 · L](README.md#listener) | Used by the optional toki-listener module |
| `void onNotificationPosted(StatusBarNotification, NotificationListenerService.RankingMap)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onNotificationRankingUpdate(NotificationListenerService.RankingMap)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onNotificationRemoved(StatusBarNotification)` | 18 | External | [P3 · L](README.md#listener) | Used by the optional toki-listener module |
| `void onNotificationRemoved(StatusBarNotification, NotificationListenerService.RankingMap)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onNotificationRemoved(StatusBarNotification, NotificationListenerService.RankingMap, int)` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void onSilentStatusBarIconsVisibilityChanged(boolean)` | 29 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void requestInterruptionFilter(int)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void requestListenerHints(int)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `static void requestRebind(ComponentName)` | 24 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void requestUnbind()` | 24 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `static void requestUnbind(ComponentName)` | 34 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void setNotificationsShown(String[])` | 23 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void snoozeNotification(String, long)` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `final void updateNotificationChannel(String, UserHandle, NotificationChannel)` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |

## android.service.notification.NotificationListenerService.Ranking

[API reference](https://developer.android.com/reference/android/service/notification/NotificationListenerService.Ranking).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationListenerService.Ranking` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `NotificationListenerService.Ranking()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `static final int USER_SENTIMENT_NEGATIVE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int USER_SENTIMENT_NEUTRAL` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int USER_SENTIMENT_POSITIVE` | 28 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int VISIBILITY_NO_OVERRIDE` | 31 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean canBubble()` | 29 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `boolean canShowBadge()` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationChannel getChannel()` | 26 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `pm.ShortcutInfo getConversationShortcutInfo()` | 31 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `int getImportance()` | 24 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `CharSequence getImportanceExplanation()` | 24 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `String getKey()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `long getLastAudiblyAlertedMillis()` | 29 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `int getLockscreenVisibilityOverride()` | 31 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `String getOverrideGroupKey()` | 24 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `int getRank()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `List<Notification.Action> getSmartActions()` | 29 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `List<CharSequence> getSmartReplies()` | 29 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `String getSummarization()` | 36.1 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `int getSuppressedVisualEffects()` | 24 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `int getUserSentiment()` | 28 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `boolean isAmbient()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `boolean isConversation()` | 31 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `boolean isSuspended()` | 28 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `boolean matchesInterruptionFilter()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |

## android.service.notification.NotificationListenerService.RankingMap

[API reference](https://developer.android.com/reference/android/service/notification/NotificationListenerService.RankingMap).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationListenerService.RankingMap` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `static final Parcelable.Creator<NotificationListenerService.RankingMap> CREATOR` | 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String[] getOrderedKeys()` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `boolean getRanking(String, NotificationListenerService.Ranking)` | 21 | External | [P3 · L](README.md#listener) | Opt-in listener or assistant service |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.service.notification.StatusBarNotification

[API reference](https://developer.android.com/reference/android/service/notification/StatusBarNotification).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `StatusBarNotification` | 18 | Interop | — | Available through the platform or AndroidX types |
| `StatusBarNotification(Parcel)` | 18 | Interop | — | Available through the platform or AndroidX types |
| `StatusBarNotification(String, String, int, String, int, int, int, Notification, UserHandle, long)` | 18; deprecated 26 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final Parcelable.Creator<StatusBarNotification> CREATOR` | 18 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `StatusBarNotification clone()` | 18 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String getGroupKey()` | 21 | Implemented | — | TokiStatusBarNotification snapshot |
| `int getId()` | 18 | Implemented | — | TokiStatusBarNotification snapshot |
| `String getKey()` | 20 | Implemented | — | TokiStatusBarNotification snapshot |
| `Notification getNotification()` | 18 | Implemented | — | TokiStatusBarNotification snapshot |
| `String getOpPkg()` | 29 | Implemented | — | TokiStatusBarNotification snapshot |
| `String getOverrideGroupKey()` | 24 | Implemented | — | TokiStatusBarNotification snapshot with version guards |
| `String getPackageName()` | 18 | Implemented | — | TokiStatusBarNotification snapshot |
| `long getPostTime()` | 18 | Implemented | — | TokiStatusBarNotification snapshot |
| `String getTag()` | 18 | Implemented | — | TokiStatusBarNotification snapshot |
| `int getUid()` | 29 | Implemented | — | TokiStatusBarNotification snapshot with version guards |
| `UserHandle getUser()` | 21 | Implemented | — | TokiStatusBarNotification snapshot |
| `int getUserId()` | 18; deprecated 21 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isAppGroup()` | 30 | Implemented | — | TokiStatusBarNotification snapshot with version guards |
| `boolean isClearable()` | 18 | Implemented | — | TokiStatusBarNotification snapshot |
| `boolean isGroup()` | 24 | Implemented | — | TokiStatusBarNotification snapshot with version guards |
| `boolean isOngoing()` | 18 | Implemented | — | TokiStatusBarNotification snapshot |
| `void setOverrideGroupKey(String)` | 24 | Interop | — | Available through the platform or AndroidX types |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.service.notification.ZenDeviceEffects

[API reference](https://developer.android.com/reference/android/service/notification/ZenDeviceEffects).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `ZenDeviceEffects` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `static final Parcelable.Creator<ZenDeviceEffects> CREATOR` | 35 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean shouldDimWallpaper()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `boolean shouldDisplayGrayscale()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `boolean shouldSuppressAmbientDisplay()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `boolean shouldUseNightMode()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.service.notification.ZenDeviceEffects.Builder

[API reference](https://developer.android.com/reference/android/service/notification/ZenDeviceEffects.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `ZenDeviceEffects.Builder` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects.Builder()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects.Builder(ZenDeviceEffects)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects build()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects.Builder setShouldDimWallpaper(boolean)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects.Builder setShouldDisplayGrayscale(boolean)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects.Builder setShouldSuppressAmbientDisplay(boolean)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenDeviceEffects.Builder setShouldUseNightMode(boolean)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |

## android.service.notification.ZenPolicy

[API reference](https://developer.android.com/reference/android/service/notification/ZenPolicy).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `ZenPolicy` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `static final int CONVERSATION_SENDERS_ANYONE` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CONVERSATION_SENDERS_IMPORTANT` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CONVERSATION_SENDERS_NONE` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CONVERSATION_SENDERS_UNSET` | 30 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final Parcelable.Creator<ZenPolicy> CREATOR` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PEOPLE_TYPE_ANYONE` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PEOPLE_TYPE_CONTACTS` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PEOPLE_TYPE_NONE` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PEOPLE_TYPE_STARRED` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PEOPLE_TYPE_UNSET` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STATE_ALLOW` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STATE_DISALLOW` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STATE_UNSET` | 29 | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int describeContents()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getPriorityCallSenders()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryAlarms()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryCalls()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryConversations()` | 30 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryEvents()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryMedia()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryMessages()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryReminders()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategoryRepeatCallers()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityCategorySystem()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityChannelsAllowed()` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityConversationSenders()` | 30 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getPriorityMessageSenders()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getVisualEffectAmbient()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getVisualEffectBadge()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getVisualEffectFullScreenIntent()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getVisualEffectLights()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getVisualEffectNotificationList()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getVisualEffectPeek()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int getVisualEffectStatusBar()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String toString()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void writeToParcel(Parcel, int)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## android.service.notification.ZenPolicy.Builder

[API reference](https://developer.android.com/reference/android/service/notification/ZenPolicy.Builder).

| Declaration | Since | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `ZenPolicy.Builder` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowAlarms(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowAllSounds()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowCalls(int)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowConversations(int)` | 30 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowEvents(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowMedia(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowMessages(int)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowPriorityChannels(boolean)` | 35 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowReminders(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowRepeatCallers(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder allowSystem(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy build()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder disallowAllSounds()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder hideAllVisualEffects()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showAllVisualEffects()` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showBadges(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showFullScreenIntent(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showInAmbientDisplay(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showInNotificationList(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showLights(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showPeeking(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |
| `ZenPolicy.Builder showStatusBarIcons(boolean)` | 29 | External | [P3 · L](README.md#zen) | Interruption policy integration |

