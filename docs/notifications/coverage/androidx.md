# AndroidX Core 1.17.0 notification inventory

[Coverage summary and priorities](README.md).

Public and protected declarations in the pinned Core AAR. Restricted and synthetic declarations are excluded. Device annotations list explicit member-level RequiresApi entries. The implementation and reference describe device fallback behavior.

## androidx.core.app.NotificationChannelCompat

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelCompat` | — | Implemented | — | TokiChannel or TokiChannelGroup and Android conversions |
| `static final String DEFAULT_CHANNEL_ID` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean canBubble()` | — | Implemented | — | TokiRegisteredChannel snapshot |
| `boolean canBypassDnd()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean canShowBadge()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `AudioAttributes getAudioAttributes()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `String getConversationId()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `String getDescription()` | — | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `String getGroup()` | — | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `String getId()` | — | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `int getImportance()` | — | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `int getLightColor()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `int getLockscreenVisibility()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `CharSequence getName()` | — | Implemented | — | TokiChannel and TokiRegisteredChannel |
| `String getParentChannelId()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `Uri getSound()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `long[] getVibrationPattern()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean isImportantConversation()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean shouldShowLights()` | — | Implemented | — | TokiRegisteredChannel snapshot with version guards |
| `boolean shouldVibrate()` | — | Implemented | — | TokiRegisteredChannel snapshot |
| `NotificationChannelCompat.Builder toBuilder()` | — | Implemented | — | TokiRegisteredChannel exports editable AndroidX settings |

## androidx.core.app.NotificationChannelCompat.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelCompat.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelCompat.Builder` | — | Implemented | — | TokiChannel or TokiChannelGroup and Android conversions |
| `NotificationChannelCompat.Builder(String, int)` | — | Implemented | — | TokiChannel or TokiChannelGroup and Android conversions |
| `NotificationChannelCompat build()` | — | Implemented | — | TokiChannel exports an AndroidX channel |
| `NotificationChannelCompat.Builder setConversationId(String, String)` | — | Implemented | — | TokiChannel.conversation on API 30+ |
| `NotificationChannelCompat.Builder setDescription(String)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setGroup(String)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setImportance(int)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setLightColor(int)` | — | Implemented | — | Corresponding TokiChannel options |
| `NotificationChannelCompat.Builder setLightsEnabled(boolean)` | — | Implemented | — | Corresponding TokiChannel options |
| `NotificationChannelCompat.Builder setName(CharSequence)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setShowBadge(boolean)` | — | Implemented | — | Corresponding TokiChannel options |
| `NotificationChannelCompat.Builder setSound(Uri, AudioAttributes)` | — | Implemented | — | Corresponding TokiChannel options |
| `NotificationChannelCompat.Builder setVibrationEnabled(boolean)` | — | Implemented | — | Corresponding TokiChannel options |
| `NotificationChannelCompat.Builder setVibrationPattern(long[])` | — | Implemented | — | Corresponding TokiChannel options |

## androidx.core.app.NotificationChannelGroupCompat

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelGroupCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelGroupCompat` | — | Implemented | — | TokiChannel or TokiChannelGroup and Android conversions |
| `List<NotificationChannelCompat> getChannels()` | — | Implemented | — | TokiRegisteredChannelGroup.channels |
| `String getDescription()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `String getId()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `CharSequence getName()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `boolean isBlocked()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `NotificationChannelGroupCompat.Builder toBuilder()` | — | Implemented | — | TokiRegisteredChannelGroup exports editable AndroidX settings |

## androidx.core.app.NotificationChannelGroupCompat.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelGroupCompat.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelGroupCompat.Builder` | — | Implemented | — | TokiChannel or TokiChannelGroup and Android conversions |
| `NotificationChannelGroupCompat.Builder(String)` | — | Implemented | — | TokiChannel or TokiChannelGroup and Android conversions |
| `NotificationChannelGroupCompat build()` | — | Implemented | — | TokiChannelGroup exports an AndroidX group |
| `NotificationChannelGroupCompat.Builder setDescription(String)` | — | Implemented | — | Corresponding TokiChannelGroup option |
| `NotificationChannelGroupCompat.Builder setName(CharSequence)` | — | Implemented | — | Corresponding TokiChannelGroup option |

## androidx.core.app.NotificationCompat

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat` | — | Implemented | — | TokiNotification builds Android notifications and reads snapshots |
| `NotificationCompat()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BADGE_ICON_LARGE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BADGE_ICON_NONE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int BADGE_ICON_SMALL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_ALARM` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_CALL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_EMAIL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_ERROR` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_EVENT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_LOCATION_SHARING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_MESSAGE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_MISSED_CALL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_NAVIGATION` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_PROGRESS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_PROMO` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_RECOMMENDATION` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_REMINDER` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_SERVICE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_SOCIAL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_STATUS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_STOPWATCH` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_SYSTEM` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_TRANSPORT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_VOICEMAIL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String CATEGORY_WORKOUT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int COLOR_DEFAULT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_ALL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_LIGHTS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_SOUND` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int DEFAULT_VIBRATE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_ANSWER_COLOR` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_ANSWER_INTENT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_AUDIO_CONTENTS_URI` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_BACKGROUND_IMAGE_URI` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_BIG_TEXT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CALL_IS_VIDEO` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CALL_PERSON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CALL_PERSON_COMPAT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CALL_TYPE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CHANNEL_GROUP_ID` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CHANNEL_ID` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CHRONOMETER_COUNT_DOWN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_COLORIZED` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_COMPACT_ACTIONS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_COMPAT_TEMPLATE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_CONVERSATION_TITLE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_DECLINE_COLOR` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_DECLINE_INTENT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_HANG_UP_INTENT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_HIDDEN_CONVERSATION_TITLE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_HISTORIC_MESSAGES` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_INFO_TEXT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_IS_GROUP_CONVERSATION` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_LARGE_ICON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_LARGE_ICON_BIG` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_MEDIA_SESSION` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_MESSAGES` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_MESSAGING_STYLE_USER` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_NOTIFICATION_ID` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_NOTIFICATION_TAG` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PEOPLE` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PEOPLE_LIST` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PICTURE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PICTURE_CONTENT_DESCRIPTION` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PICTURE_ICON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_END_ICON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_INDETERMINATE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_MAX` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_POINTS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_SEGMENTS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_START_ICON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_PROGRESS_TRACKER_ICON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_REMOTE_INPUT_HISTORY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_REQUEST_PROMOTED_ONGOING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SELF_DISPLAY_NAME` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SHORT_CRITICAL_TEXT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SHOW_BIG_PICTURE_WHEN_COLLAPSED` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SHOW_CHRONOMETER` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SHOW_WHEN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SMALL_ICON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_STYLED_BY_PROGRESS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SUB_TEXT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SUMMARY_TEXT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TEMPLATE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TEXT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TEXT_LINES` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TITLE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_TITLE_BIG` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_VERIFICATION_ICON` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_VERIFICATION_ICON_COMPAT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_VERIFICATION_TEXT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_AUTO_CANCEL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_BUBBLE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_FOREGROUND_SERVICE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_GROUP_SUMMARY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_HIGH_PRIORITY` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_INSISTENT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_LOCAL_ONLY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_NO_CLEAR` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_ONGOING_EVENT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_ONLY_ALERT_ONCE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FLAG_SHOW_LIGHTS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int FOREGROUND_SERVICE_DEFAULT` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_DEFERRED` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int FOREGROUND_SERVICE_IMMEDIATE` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int GROUP_ALERT_ALL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int GROUP_ALERT_CHILDREN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int GROUP_ALERT_SUMMARY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String GROUP_KEY_SILENT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String INTENT_CATEGORY_NOTIFICATION_PREFERENCES` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_DEFAULT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_HIGH` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_LOW` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_MAX` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int PRIORITY_MIN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int STREAM_DEFAULT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int VISIBILITY_PRIVATE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int VISIBILITY_PUBLIC` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int VISIBILITY_SECRET` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static NotificationCompat.Action getAction(Notification, int)` | — | Implemented | — | Toki action snapshot lists |
| `static int getActionCount(Notification)` | — | Implemented | — | Toki action snapshot lists |
| `static boolean getAllowSystemGeneratedContextualActions(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static boolean getAutoCancel(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static int getBadgeIconType(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static NotificationCompat.BubbleMetadata getBubbleMetadata(Notification)` | — | Implemented | — | Notification.getTokiBubbleMetadata |
| `static String getCategory(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static String getChannelId(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static int getColor(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static CharSequence getContentInfo(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static CharSequence getContentText(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static CharSequence getContentTitle(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static Bundle getExtras(Notification)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static String getGroup(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static int getGroupAlertBehavior(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static List<NotificationCompat.Action> getInvisibleActions(Notification)` | 21 | Implemented | — | Toki action snapshot lists |
| `static boolean getLocalOnly(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static androidx.core.content.LocusIdCompat getLocusId(Notification)` | — | Implemented | — | Toki conversation metadata inspection |
| `static boolean getOngoing(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static boolean getOnlyAlertOnce(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static List<Person> getPeople(Notification)` | — | Implemented | — | Toki conversation metadata inspection |
| `static Notification getPublicVersion(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static CharSequence getSettingsText(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static String getShortCriticalText(Notification)` | — | Implemented | — | Toki promotion and short critical text inspection |
| `static String getShortcutId(Notification)` | — | Implemented | — | Toki conversation metadata inspection |
| `static boolean getShowWhen(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static String getSortKey(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static CharSequence getSubText(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static long getTimeoutAfter(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static boolean getUsesChronometer(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static int getVisibility(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static boolean hasPromotableCharacteristics(Notification)` | — | Implemented | — | Toki promotion and short critical text inspection |
| `static boolean isGroupSummary(Notification)` | — | Implemented | — | Notification.toTokiNotificationSnapshot |
| `static boolean isRequestPromotedOngoing(Notification)` | — | Implemented | — | Toki promotion and short critical text inspection |
| `static Bitmap reduceLargeIconSize(Context, Bitmap)` | — | Implemented | — | TokiIcon.toAndroidLargeIconBitmap applies AndroidX's icon sizing |

## androidx.core.app.NotificationCompat.Action

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action` | — | Implemented | — | TokiAction or TokiTextInput and its Android conversions |
| `NotificationCompat.Action(IconCompat, CharSequence, PendingIntent)` | — | Implemented | — | TokiAction constructor and Android conversions |
| `NotificationCompat.Action(int, CharSequence, PendingIntent)` | — | Implemented | — | TokiAction constructor and Android conversions |
| `static final int SEMANTIC_ACTION_ARCHIVE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_CALL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_DELETE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_MARK_AS_READ` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_MARK_AS_UNREAD` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_MUTE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_NONE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_REPLY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_THUMBS_DOWN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_THUMBS_UP` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SEMANTIC_ACTION_UNMUTE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `PendingIntent actionIntent` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `PendingIntent getActionIntent()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `boolean getAllowGeneratedReplies()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `RemoteInput[] getDataOnlyRemoteInputs()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `Bundle getExtras()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `int getIcon()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `IconCompat getIconCompat()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `RemoteInput[] getRemoteInputs()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `int getSemanticAction()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `boolean getShowsUserInterface()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `CharSequence getTitle()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `int icon` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isAuthenticationRequired()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `boolean isContextual()` | — | Implemented | — | TokiActionSnapshot exposes the posted action and inputs |
| `CharSequence title` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## androidx.core.app.NotificationCompat.Action.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action.Builder` | — | Implemented | — | TokiAction or TokiTextInput and its Android conversions |
| `NotificationCompat.Action.Builder(IconCompat, CharSequence, PendingIntent)` | — | Implemented | — | TokiAction constructor and Android conversions |
| `NotificationCompat.Action.Builder(NotificationCompat.Action)` | — | Implemented | — | Toki action builder conversions copy editable actions and keep data-only inputs |
| `NotificationCompat.Action.Builder(int, CharSequence, PendingIntent)` | — | Implemented | — | TokiAction constructor and Android conversions |
| `NotificationCompat.Action.Builder addExtras(Bundle)` | — | Implemented | — | Corresponding TokiAction options |
| `NotificationCompat.Action.Builder addRemoteInput(RemoteInput)` | — | Implemented | — | TokiAction input and inputs support text and MIME data |
| `NotificationCompat.Action build()` | — | Implemented | — | TokiAction Android conversions |
| `NotificationCompat.Action.Builder extend(NotificationCompat.Action.Extender)` | — | Implemented | — | Toki builds actions with an app-supplied Android or AndroidX extender |
| `Bundle getExtras()` | — | Implemented | — | Corresponding TokiAction options |
| `NotificationCompat.Action.Builder setAllowGeneratedReplies(boolean)` | — | Implemented | — | Corresponding TokiAction options |
| `NotificationCompat.Action.Builder setAuthenticationRequired(boolean)` | — | Implemented | — | Corresponding TokiAction options |
| `NotificationCompat.Action.Builder setContextual(boolean)` | — | Implemented | — | Corresponding TokiAction options |
| `NotificationCompat.Action.Builder setSemanticAction(int)` | — | Implemented | — | Corresponding TokiAction options |
| `NotificationCompat.Action.Builder setShowsUserInterface(boolean)` | — | Implemented | — | Corresponding TokiAction options |

## androidx.core.app.NotificationCompat.Action.Extender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.Extender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action.Extender` | — | Implemented | — | Toki's Android and AndroidX conversions accept app-supplied extenders |
| `abstract NotificationCompat.Action.Builder extend(NotificationCompat.Action.Builder)` | — | Implemented | — | Toki applies the supplied action extender to the editable builder |

## androidx.core.app.NotificationCompat.Action.SemanticAction

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.SemanticAction).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action.SemanticAction` | — | Implemented | — | TokiSemanticAction selects and reads action semantics |

## androidx.core.app.NotificationCompat.Action.WearableExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.WearableExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action.WearableExtender` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `NotificationCompat.Action.WearableExtender()` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `NotificationCompat.Action.WearableExtender(NotificationCompat.Action)` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `NotificationCompat.Action.WearableExtender clone()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Action.Builder extend(NotificationCompat.Action.Builder)` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `CharSequence getCancelLabel()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getConfirmLabel()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintDisplayActionInline()` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `boolean getHintLaunchesActivity()` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `CharSequence getInProgressLabel()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isAvailableOffline()` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `NotificationCompat.Action.WearableExtender setAvailableOffline(boolean)` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `NotificationCompat.Action.WearableExtender setCancelLabel(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Action.WearableExtender setConfirmLabel(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Action.WearableExtender setHintDisplayActionInline(boolean)` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `NotificationCompat.Action.WearableExtender setHintLaunchesActivity(boolean)` | — | Implemented | — | TokiWearableActionOptions and TokiActionSnapshot.wearable |
| `NotificationCompat.Action.WearableExtender setInProgressLabel(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |

## androidx.core.app.NotificationCompat.BigPictureStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BigPictureStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.BigPictureStyle` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.BigPictureStyle()` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.BigPictureStyle(NotificationCompat.Builder)` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.BigPictureStyle bigLargeIcon(Bitmap)` | — | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `NotificationCompat.BigPictureStyle bigLargeIcon(Icon)` | 23 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `NotificationCompat.BigPictureStyle bigPicture(Bitmap)` | — | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `NotificationCompat.BigPictureStyle bigPicture(Icon)` | 31 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `NotificationCompat.BigPictureStyle setBigContentTitle(CharSequence)` | — | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `NotificationCompat.BigPictureStyle setContentDescription(CharSequence)` | 31 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `NotificationCompat.BigPictureStyle setSummaryText(CharSequence)` | — | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |
| `NotificationCompat.BigPictureStyle showBigPictureWhenCollapsed(boolean)` | 31 | Implemented | — | TokiBigPictureStyle options with a bitmap fallback before API 31 |

## androidx.core.app.NotificationCompat.BigTextStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BigTextStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.BigTextStyle` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.BigTextStyle()` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.BigTextStyle(NotificationCompat.Builder)` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.BigTextStyle bigText(CharSequence)` | — | Implemented | — | TokiBigTextStyle options |
| `NotificationCompat.BigTextStyle setBigContentTitle(CharSequence)` | — | Implemented | — | TokiBigTextStyle options |
| `NotificationCompat.BigTextStyle setSummaryText(CharSequence)` | — | Implemented | — | TokiBigTextStyle options |

## androidx.core.app.NotificationCompat.BubbleMetadata

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BubbleMetadata).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.BubbleMetadata` | — | Implemented | — | Toki bubble models and their Android conversion |
| `static NotificationCompat.BubbleMetadata fromPlatform(Notification.BubbleMetadata)` | — | Implemented | — | TokiBubbleSnapshot converts between native and AndroidX metadata, retaining supported target and appearance options |
| `boolean getAutoExpandBubble()` | — | Implemented | — | TokiBubbleSnapshot |
| `PendingIntent getDeleteIntent()` | — | Implemented | — | TokiBubbleSnapshot |
| `int getDesiredHeight()` | — | Implemented | — | TokiBubbleSnapshot |
| `int getDesiredHeightResId()` | — | Implemented | — | TokiBubbleSnapshot |
| `IconCompat getIcon()` | — | Implemented | — | TokiBubbleSnapshot |
| `PendingIntent getIntent()` | — | Implemented | — | TokiBubbleSnapshot |
| `String getShortcutId()` | — | Implemented | — | TokiBubbleSnapshot |
| `boolean isNotificationSuppressed()` | — | Implemented | — | TokiBubbleSnapshot |
| `static Notification.BubbleMetadata toPlatform(NotificationCompat.BubbleMetadata)` | — | Implemented | — | TokiBubbleSnapshot converts between native and AndroidX metadata, retaining supported target and appearance options |

## androidx.core.app.NotificationCompat.BubbleMetadata.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BubbleMetadata.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.BubbleMetadata.Builder` | — | Implemented | — | Toki bubble models and their Android conversion |
| `NotificationCompat.BubbleMetadata.Builder()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.BubbleMetadata.Builder(PendingIntent, IconCompat)` | — | Implemented | — | TokiBubble and TokiShortcutBubble build either supported target |
| `NotificationCompat.BubbleMetadata.Builder(String)` | 30 | Implemented | — | TokiBubble and TokiShortcutBubble build either supported target |
| `NotificationCompat.BubbleMetadata build()` | — | Implemented | — | TokiBubble and TokiShortcutBubble build either supported target |
| `NotificationCompat.BubbleMetadata.Builder setAutoExpandBubble(boolean)` | — | Implemented | — | TokiBubble options |
| `NotificationCompat.BubbleMetadata.Builder setDeleteIntent(PendingIntent)` | — | Implemented | — | TokiBubble options |
| `NotificationCompat.BubbleMetadata.Builder setDesiredHeight(int)` | — | Implemented | — | TokiBubble options |
| `NotificationCompat.BubbleMetadata.Builder setDesiredHeightResId(int)` | — | Implemented | — | TokiBubble options |
| `NotificationCompat.BubbleMetadata.Builder setIcon(IconCompat)` | — | Implemented | — | TokiBubble and TokiShortcutBubble build either supported target |
| `NotificationCompat.BubbleMetadata.Builder setIntent(PendingIntent)` | — | Implemented | — | TokiBubble and TokiShortcutBubble build either supported target |
| `NotificationCompat.BubbleMetadata.Builder setSuppressNotification(boolean)` | — | Implemented | — | TokiBubble options |

## androidx.core.app.NotificationCompat.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Builder` | — | Implemented | — | Toki exports editable framework and AndroidX notification builders |
| `NotificationCompat.Builder(Context)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder(Context, Notification)` | — | Implemented | — | Toki exports editable framework and AndroidX notification builders |
| `NotificationCompat.Builder(Context, String)` | — | Implemented | — | Toki exports editable framework and AndroidX notification builders |
| `NotificationCompat.Builder addAction(NotificationCompat.Action)` | — | Partial | [P2 · M](README.md#actions) | TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop |
| `NotificationCompat.Builder addAction(int, CharSequence, PendingIntent)` | — | Implemented | — | TokiAction icon, label and target |
| `NotificationCompat.Builder addExtras(Bundle)` | — | Implemented | — | TokiNotification.withAdditionalExtras merges app metadata |
| `NotificationCompat.Builder addInvisibleAction(NotificationCompat.Action)` | 21 | Implemented | — | TokiNotification.invisibleActions |
| `NotificationCompat.Builder addInvisibleAction(int, CharSequence, PendingIntent)` | 21 | Implemented | — | TokiNotification.invisibleActions |
| `NotificationCompat.Builder addPerson(Person)` | — | Implemented | — | TokiNotification conversation metadata |
| `NotificationCompat.Builder addPerson(String)` | —; deprecated | Implemented | — | TokiNotification conversation metadata |
| `Notification build()` | — | Implemented | — | TokiNotification.toAndroidNotification |
| `NotificationCompat.Builder clearActions()` | — | Partial | [P2 · M](README.md#actions) | TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop |
| `NotificationCompat.Builder clearInvisibleActions()` | — | Implemented | — | TokiNotification.invisibleActions |
| `NotificationCompat.Builder clearPeople()` | — | Implemented | — | TokiNotification.copy(people = emptyList()) returns a draft with no notification-level people |
| `android.widget.RemoteViews createBigContentView()` | — | Implemented | — | Notification.createTokiContentView generates collapsed, expanded and heads-up views |
| `android.widget.RemoteViews createContentView()` | — | Implemented | — | Notification.createTokiContentView generates collapsed, expanded and heads-up views |
| `android.widget.RemoteViews createHeadsUpContentView()` | — | Implemented | — | Notification.createTokiContentView generates collapsed, expanded and heads-up views |
| `NotificationCompat.Builder extend(NotificationCompat.Extender)` | — | Implemented | — | Toki builds with an app-supplied Android or AndroidX extender |
| `Bundle getExtras()` | — | Partial | — | TokiNotificationSnapshot.extras copies published metadata, and the recovered framework builder exposes editable extras |
| `Notification getNotification()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `protected static CharSequence limitCharSequenceLength(CharSequence)` | — | Implemented | — | CharSequence.limitToAndroidXNotificationLength applies AndroidX's text limit |
| `ArrayList<String> mPeople` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder setAllowSystemGeneratedContextualActions(boolean)` | — | Implemented | — | Corresponding TokiNotification option on API 29+ |
| `NotificationCompat.Builder setAutoCancel(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setBadgeIconType(int)` | — | Implemented | — | TokiNotification badgeIconType and settingsText on API 26+ |
| `NotificationCompat.Builder setBubbleMetadata(NotificationCompat.BubbleMetadata)` | — | Implemented | — | TokiBubble and TokiShortcutBubble support both targets, sizing, dismissal, expansion and suppression |
| `NotificationCompat.Builder setCategory(String)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setChannelId(String)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setChronometerCountDown(boolean)` | 24 | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `NotificationCompat.Builder setColor(int)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setColorized(boolean)` | — | Implemented | — | TokiNotification number and colorized options |
| `NotificationCompat.Builder setContent(android.widget.RemoteViews)` | — | Implemented | — | TokiCustomViews.legacyCollapsed uses the legacy AndroidX content view path |
| `NotificationCompat.Builder setContentInfo(CharSequence)` | — | Implemented | — | TokiNotification contentInfo for legacy presentation |
| `NotificationCompat.Builder setContentIntent(PendingIntent)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setContentText(CharSequence)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setContentTitle(CharSequence)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setCustomBigContentView(android.widget.RemoteViews)` | — | Implemented | — | TokiCustomViews |
| `NotificationCompat.Builder setCustomContentView(android.widget.RemoteViews)` | — | Implemented | — | TokiCustomViews |
| `NotificationCompat.Builder setCustomHeadsUpContentView(android.widget.RemoteViews)` | — | Implemented | — | TokiCustomViews |
| `NotificationCompat.Builder setDefaults(int)` | — | Implemented | — | TokiLegacyAlerts on API 21–25 |
| `NotificationCompat.Builder setDeleteIntent(PendingIntent)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setExtras(Bundle)` | — | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `NotificationCompat.Builder setForegroundServiceBehavior(int)` | — | Implemented | — | TokiNotification.foregroundServiceBehavior applies on API 31+ |
| `NotificationCompat.Builder setFullScreenIntent(PendingIntent, boolean)` | — | Implemented | — | TokiFullScreenIntent with activity target validation |
| `NotificationCompat.Builder setGroup(String)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setGroupAlertBehavior(int)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setGroupSummary(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setLargeIcon(Bitmap)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setLargeIcon(Icon)` | 23 | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setLights(int, int, int)` | — | Implemented | — | TokiLegacyAlerts on API 21–25 |
| `NotificationCompat.Builder setLocalOnly(boolean)` | — | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `NotificationCompat.Builder setLocusId(androidx.core.content.LocusIdCompat)` | — | Implemented | — | TokiNotification conversation metadata |
| `NotificationCompat.Builder setNotificationSilent()` | —; deprecated | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setNumber(int)` | — | Implemented | — | TokiNotification number and colorized options |
| `NotificationCompat.Builder setOngoing(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setOnlyAlertOnce(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setPriority(int)` | — | Implemented | — | TokiPriority applies on API 21–25. On API 26+ use channel importance |
| `NotificationCompat.Builder setProgress(int, int, boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setPublicVersion(Notification)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setRemoteInputHistory(CharSequence[])` | — | Implemented | — | TokiNotification remoteInputHistory on API 24+ |
| `NotificationCompat.Builder setRequestPromotedOngoing(boolean)` | — | Implemented | — | TokiNotification promotion request and short critical text |
| `NotificationCompat.Builder setSettingsText(CharSequence)` | — | Implemented | — | TokiNotification badgeIconType and settingsText on API 26+ |
| `NotificationCompat.Builder setShortCriticalText(String)` | — | Implemented | — | TokiNotification promotion request and short critical text |
| `NotificationCompat.Builder setShortcutId(String)` | — | Implemented | — | TokiNotification conversation metadata |
| `NotificationCompat.Builder setShortcutInfo(androidx.core.content.pm.ShortcutInfoCompat)` | — | Partial | [P2 · M](README.md#conversation) | TokiNotification.shortcut supplies the shortcut ID and default locus. Toki requires explicit content title |
| `NotificationCompat.Builder setShowWhen(boolean)` | — | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `NotificationCompat.Builder setSilent(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setSmallIcon(IconCompat)` | 23 | Implemented | — | TokiNotification smallIconOverride accepts a TokiIcon on API 23+ |
| `NotificationCompat.Builder setSmallIcon(int)` | — | Implemented | — | TokiNotification.smallIcon accepts a resource ID |
| `NotificationCompat.Builder setSmallIcon(int, int)` | — | Implemented | — | TokiNotification smallIcon and smallIconLevel |
| `NotificationCompat.Builder setSortKey(String)` | — | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `NotificationCompat.Builder setSound(Uri)` | — | Implemented | — | TokiLegacyAlerts on API 21–25 |
| `NotificationCompat.Builder setSound(Uri, int)` | — | Implemented | — | TokiLegacyAlerts on API 21–25 |
| `NotificationCompat.Builder setStyle(NotificationCompat.Style)` | — | Partial | — | TokiNotification.style covers big text, big picture, inbox and messaging |
| `NotificationCompat.Builder setSubText(CharSequence)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setTicker(CharSequence)` | — | Implemented | — | TokiNotification.tickerText |
| `NotificationCompat.Builder setTicker(CharSequence, android.widget.RemoteViews)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder setTimeoutAfter(long)` | — | Implemented | — | TokiNotification.expiresAfter applies on API 26+ |
| `NotificationCompat.Builder setUsesChronometer(boolean)` | — | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `NotificationCompat.Builder setVibrate(long[])` | — | Implemented | — | TokiLegacyAlerts on API 21–25 |
| `NotificationCompat.Builder setVisibility(int)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setWhen(long)` | — | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |

## androidx.core.app.NotificationCompat.CallStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CallStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CallStyle` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `NotificationCompat.CallStyle()` | — | Partial | [P3 · L](README.md#media) | Toki reconstructs a configured call style from notification metadata |
| `NotificationCompat.CallStyle(NotificationCompat.Builder)` | — | Implemented | — | TokiCallStyle.toAndroidCallStyleCompat attaches a configured call style to a builder |
| `static final int CALL_TYPE_INCOMING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_ONGOING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_SCREENING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_UNKNOWN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static NotificationCompat.CallStyle forIncomingCall(Person, PendingIntent, PendingIntent)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `static NotificationCompat.CallStyle forOngoingCall(Person, PendingIntent)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `static NotificationCompat.CallStyle forScreeningCall(Person, PendingIntent, PendingIntent)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `NotificationCompat.CallStyle setAnswerButtonColorHint(int)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `NotificationCompat.CallStyle setDeclineButtonColorHint(int)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `NotificationCompat.CallStyle setIsVideo(boolean)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `NotificationCompat.CallStyle setVerificationIcon(Bitmap)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `NotificationCompat.CallStyle setVerificationIcon(Icon)` | 23 | Implemented | — | TokiCallStyle and its AndroidX conversion |
| `NotificationCompat.CallStyle setVerificationText(CharSequence)` | — | Implemented | — | TokiCallStyle and its AndroidX conversion |

## androidx.core.app.NotificationCompat.CarExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CarExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CarExtender` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender(Notification)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `int getColor()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `Bitmap getLargeIcon()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender.UnreadConversation getUnreadConversation()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.CarExtender setColor(int)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender setLargeIcon(Bitmap)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender setUnreadConversation(NotificationCompat.CarExtender.UnreadConversation)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |

## androidx.core.app.NotificationCompat.CarExtender.UnreadConversation

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CarExtender.UnreadConversation).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CarExtender.UnreadConversation` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `long getLatestTimestamp()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `String[] getMessages()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `String getParticipant()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `String[] getParticipants()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `PendingIntent getReadPendingIntent()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `RemoteInput getRemoteInput()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `PendingIntent getReplyPendingIntent()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |

## androidx.core.app.NotificationCompat.CarExtender.UnreadConversation.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CarExtender.UnreadConversation.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CarExtender.UnreadConversation.Builder` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender.UnreadConversation.Builder(String)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender.UnreadConversation.Builder addMessage(String)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender.UnreadConversation build()` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender.UnreadConversation.Builder setLatestTimestamp(long)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender.UnreadConversation.Builder setReadPendingIntent(PendingIntent)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |
| `NotificationCompat.CarExtender.UnreadConversation.Builder setReplyAction(PendingIntent, RemoteInput)` | — | Implemented | — | TokiCarOptions, TokiCarConversation and Notification.getTokiCarOptions |

## androidx.core.app.NotificationCompat.DecoratedCustomViewStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.DecoratedCustomViewStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.DecoratedCustomViewStyle` | — | Implemented | — | TokiDecoratedCustomViewStyle |
| `NotificationCompat.DecoratedCustomViewStyle()` | — | Implemented | — | TokiDecoratedCustomViewStyle |
| `static List<CharSequence> getTextsFromContentView(Context, Notification)` | 24 | Implemented | — | Notification.getTokiContentViewTexts reads decorated content on API 24+ |

## androidx.core.app.NotificationCompat.Extender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Extender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Extender` | — | Implemented | — | Toki's Android and AndroidX conversions accept app-supplied extenders |
| `abstract NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Implemented | — | Toki applies the supplied notification extender to the editable builder |

## androidx.core.app.NotificationCompat.InboxStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.InboxStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.InboxStyle` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.InboxStyle()` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.InboxStyle(NotificationCompat.Builder)` | — | Implemented | — | Toki style models and their typed Android conversions |
| `NotificationCompat.InboxStyle addLine(CharSequence)` | — | Implemented | — | TokiInboxStyle options |
| `NotificationCompat.InboxStyle setBigContentTitle(CharSequence)` | — | Implemented | — | TokiInboxStyle options |
| `NotificationCompat.InboxStyle setSummaryText(CharSequence)` | — | Implemented | — | TokiInboxStyle options |

## androidx.core.app.NotificationCompat.MessagingStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.MessagingStyle` | — | Implemented | — | TokiMessagingStyle or TokiMessage |
| `NotificationCompat.MessagingStyle(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.MessagingStyle(Person)` | — | Implemented | — | TokiMessagingStyle or TokiMessage |
| `static final int MAXIMUM_RETAINED_MESSAGES` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void addCompatExtras(Bundle)` | — | Implemented | — | TokiMessagingStyle.toAndroidMessagingExtras encodes the AndroidX payload |
| `NotificationCompat.MessagingStyle addHistoricMessage(NotificationCompat.MessagingStyle.Message)` | — | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `NotificationCompat.MessagingStyle addMessage(CharSequence, long, CharSequence)` | —; deprecated | Implemented | — | TokiMessage text, timestamp and sender |
| `NotificationCompat.MessagingStyle addMessage(CharSequence, long, Person)` | — | Implemented | — | TokiMessage text, timestamp and sender |
| `NotificationCompat.MessagingStyle addMessage(NotificationCompat.MessagingStyle.Message)` | — | Implemented | — | TokiMessage includes attachments and extras |
| `static NotificationCompat.MessagingStyle extractMessagingStyleFromNotification(Notification)` | — | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `CharSequence getConversationTitle()` | — | Implemented | — | TokiMessagingStyle and framework messaging style conversion |
| `List<NotificationCompat.MessagingStyle.Message> getHistoricMessages()` | — | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `List<NotificationCompat.MessagingStyle.Message> getMessages()` | — | Implemented | — | TokiMessagingStyle and framework messaging style conversion |
| `Person getUser()` | — | Implemented | — | TokiMessagingStyle and framework messaging style conversion |
| `CharSequence getUserDisplayName()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isGroupConversation()` | — | Implemented | — | TokiMessagingStyle and framework messaging style conversion |
| `NotificationCompat.MessagingStyle setConversationTitle(CharSequence)` | — | Implemented | — | TokiMessagingStyle options and AndroidX compatibility behavior |
| `NotificationCompat.MessagingStyle setGroupConversation(boolean)` | — | Implemented | — | TokiMessagingStyle options and AndroidX compatibility behavior |

## androidx.core.app.NotificationCompat.MessagingStyle.Message

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle.Message).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.MessagingStyle.Message` | — | Implemented | — | TokiMessagingStyle or TokiMessage |
| `NotificationCompat.MessagingStyle.Message(CharSequence, long, CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.MessagingStyle.Message(CharSequence, long, Person)` | — | Implemented | — | TokiMessagingStyle or TokiMessage |
| `String getDataMimeType()` | — | Implemented | — | TokiMessage.attachment and extras |
| `Uri getDataUri()` | — | Implemented | — | TokiMessage.attachment and extras |
| `Bundle getExtras()` | — | Implemented | — | TokiMessage.attachment and extras |
| `Person getPerson()` | — | Implemented | — | TokiMessage and framework messaging message conversion |
| `CharSequence getSender()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getText()` | — | Implemented | — | TokiMessage and framework messaging message conversion |
| `long getTimestamp()` | — | Implemented | — | TokiMessage and framework messaging message conversion |
| `NotificationCompat.MessagingStyle.Message setData(String, Uri)` | — | Implemented | — | TokiMessage.attachment and extras |

## androidx.core.app.NotificationCompat.ProgressStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.ProgressStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.ProgressStyle` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle addProgressPoint(NotificationCompat.ProgressStyle.Point)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle addProgressSegment(NotificationCompat.ProgressStyle.Segment)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getProgress()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `IconCompat getProgressEndIcon()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getProgressMax()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `List<NotificationCompat.ProgressStyle.Point> getProgressPoints()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `List<NotificationCompat.ProgressStyle.Segment> getProgressSegments()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `IconCompat getProgressStartIcon()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `IconCompat getProgressTrackerIcon()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `boolean isProgressIndeterminate()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `boolean isStyledByProgress()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setProgress(int)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setProgressEndIcon(IconCompat)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setProgressIndeterminate(boolean)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setProgressPoints(List<NotificationCompat.ProgressStyle.Point>)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setProgressSegments(List<NotificationCompat.ProgressStyle.Segment>)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setProgressStartIcon(IconCompat)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setProgressTrackerIcon(IconCompat)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle setStyledByProgress(boolean)` | — | Implemented | — | TokiProgressStyle or its Android conversion |

## androidx.core.app.NotificationCompat.ProgressStyle.Point

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.ProgressStyle.Point).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.ProgressStyle.Point` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle.Point(int)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getColor()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getId()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getPosition()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle.Point setColor(int)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle.Point setId(int)` | — | Implemented | — | TokiProgressStyle or its Android conversion |

## androidx.core.app.NotificationCompat.ProgressStyle.Segment

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.ProgressStyle.Segment).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.ProgressStyle.Segment` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle.Segment(int)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getColor()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getId()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `int getLength()` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle.Segment setColor(int)` | — | Implemented | — | TokiProgressStyle or its Android conversion |
| `NotificationCompat.ProgressStyle.Segment setId(int)` | — | Implemented | — | TokiProgressStyle or its Android conversion |

## androidx.core.app.NotificationCompat.Style

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Style).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Style` | — | Partial | [P3 · L](README.md#extensions) | TokiNotificationStyle converts supported templates for Android and AndroidX |
| `NotificationCompat.Style()` | — | Partial | [P3 · L](README.md#extensions) | Toki can construct and attach a concrete AndroidX style from custom views |
| `Notification build()` | — | Partial | [P3 · L](README.md#extensions) | Toki attaches a converted style to an Android or AndroidX builder that can build the notification |
| `void setBuilder(NotificationCompat.Builder)` | — | Partial | [P3 · L](README.md#extensions) | Toki styles can attach to Android and AndroidX builders |

## androidx.core.app.NotificationCompat.TvExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.TvExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.TvExtender` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `NotificationCompat.TvExtender()` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `NotificationCompat.TvExtender(Notification)` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `String getChannelId()` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `PendingIntent getContentIntent()` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `PendingIntent getDeleteIntent()` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `boolean isAvailableOnTv()` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `boolean isSuppressShowOverApps()` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `NotificationCompat.TvExtender setChannelId(String)` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `NotificationCompat.TvExtender setContentIntent(PendingIntent)` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `NotificationCompat.TvExtender setDeleteIntent(PendingIntent)` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |
| `NotificationCompat.TvExtender setSuppressShowOverApps(boolean)` | — | Implemented | — | TokiTvOptions and Notification.getTokiTvOptions |

## androidx.core.app.NotificationCompat.WearableExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.WearableExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.WearableExtender` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender(Notification)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `static final int SCREEN_TIMEOUT_LONG` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SCREEN_TIMEOUT_SHORT` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_DEFAULT` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_FULL_SCREEN` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_LARGE` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_MEDIUM` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_SMALL` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_XSMALL` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int UNSET_ACTION_INDEX` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender addAction(NotificationCompat.Action)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender addActions(List<NotificationCompat.Action>)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender addPage(Notification)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender addPages(List<Notification>)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender clearActions()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender clearPages()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender clone()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `List<NotificationCompat.Action> getActions()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `Bitmap getBackground()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String getBridgeTag()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `int getContentAction()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `int getContentIcon()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getContentIconGravity()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getContentIntentAvailableOffline()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `int getCustomContentHeight()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getCustomSizePreset()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String getDismissalId()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `PendingIntent getDisplayIntent()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getGravity()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintAmbientBigPicture()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintAvoidBackgroundClipping()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintContentIntentLaunchesActivity()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `boolean getHintHideIcon()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getHintScreenTimeout()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintShowBackgroundOnly()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `List<Notification> getPages()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getStartScrollBottom()` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender setBackground(Bitmap)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setBridgeTag(String)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender setContentAction(int)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender setContentIcon(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setContentIconGravity(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setContentIntentAvailableOffline(boolean)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender setCustomContentHeight(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setCustomSizePreset(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setDismissalId(String)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender setDisplayIntent(PendingIntent)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setGravity(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintAmbientBigPicture(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintAvoidBackgroundClipping(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintContentIntentLaunchesActivity(boolean)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |
| `NotificationCompat.WearableExtender setHintHideIcon(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintScreenTimeout(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintShowBackgroundOnly(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setStartScrollBottom(boolean)` | — | Implemented | — | TokiWearableOptions and Notification.getTokiWearableOptions |

## androidx.core.app.NotificationCompatExtras

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompatExtras).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompatExtras` | — | Partial | — | Toki reads archived AndroidX grouping and per-action extras through a typed model |
| `static final String EXTRA_ACTION_EXTRAS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_GROUP_KEY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_GROUP_SUMMARY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_LOCAL_ONLY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_REMOTE_INPUTS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_SORT_KEY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |

## androidx.core.app.NotificationCompatSideChannelService

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompatSideChannelService).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompatSideChannelService` | — | Reference | — | Legacy AndroidX side channel for API 19 and earlier |
| `NotificationCompatSideChannelService()` | — | Reference | — | Legacy AndroidX side channel for API 19 and earlier |
| `abstract void cancel(String, int, String)` | — | Reference | — | Legacy AndroidX side channel for API 19 and earlier |
| `abstract void cancelAll(String)` | — | Reference | — | Legacy AndroidX side channel for API 19 and earlier |
| `abstract void notify(String, int, String, Notification)` | — | Reference | — | Legacy AndroidX side channel for API 19 and earlier |
| `IBinder onBind(Intent)` | — | Reference | — | Legacy AndroidX side channel for API 19 and earlier |

## androidx.core.app.NotificationManagerCompat

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationManagerCompat` | — | External | — | Direct Android or AndroidX integration |
| `static final String ACTION_BIND_SIDE_CHANNEL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_USE_SIDE_CHANNEL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_DEFAULT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_HIGH` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_LOW` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_MAX` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_MIN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_NONE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int IMPORTANCE_UNSPECIFIED` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_ALARMS` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_ALL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_NONE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_PRIORITY` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int INTERRUPTION_FILTER_UNKNOWN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean areNotificationsEnabled()` | — | Implemented | — | Toki.areNotificationsEnabled |
| `boolean canPostPromotedNotifications()` | — | Implemented | — | Toki.canPostPromotedNotifications |
| `boolean canUseFullScreenIntent()` | — | Implemented | — | Toki.canUseFullScreenIntent |
| `void cancel(String, int)` | — | Implemented | — | Toki.cancel / cancelNative. Use a null native tag for an untagged entry |
| `void cancel(int)` | — | Implemented | — | Toki.cancel / cancelNative. Use a null native tag for an untagged entry |
| `void cancelAll()` | — | Implemented | — | Toki.cancelAll and active notification refresh |
| `void createNotificationChannel(NotificationChannel)` | — | Implemented | — | Toki.registerChannel / registerChannelGroup |
| `void createNotificationChannel(NotificationChannelCompat)` | — | Implemented | — | Toki.registerChannel / registerChannelGroup |
| `void createNotificationChannelGroup(NotificationChannelGroup)` | — | Implemented | — | Toki.registerChannel / registerChannelGroup |
| `void createNotificationChannelGroup(NotificationChannelGroupCompat)` | — | Implemented | — | Toki.registerChannel / registerChannelGroup |
| `void createNotificationChannelGroups(List<NotificationChannelGroup>)` | — | Implemented | — | Toki registers validated channel and group batches |
| `void createNotificationChannelGroupsCompat(List<NotificationChannelGroupCompat>)` | — | Implemented | — | Toki registers validated channel and group batches |
| `void createNotificationChannels(List<NotificationChannel>)` | — | Implemented | — | Toki registers validated channel and group batches |
| `void createNotificationChannelsCompat(List<NotificationChannelCompat>)` | — | Implemented | — | Toki registers validated channel and group batches |
| `void deleteNotificationChannel(String)` | — | Implemented | — | Toki.deleteChannel / deleteChannelGroup |
| `void deleteNotificationChannelGroup(String)` | — | Implemented | — | Toki.deleteChannel / deleteChannelGroup |
| `void deleteUnlistedNotificationChannels(Collection<String>)` | — | Implemented | — | Toki.deleteUnlistedChannels retains listed channels and their conversation children |
| `static NotificationManagerCompat from(Context)` | — | External | — | Direct Android or AndroidX integration |
| `List<StatusBarNotification> getActiveNotifications()` | — | Implemented | — | Toki.getActiveNotifications, with opt-in delegated entries |
| `int getCurrentInterruptionFilter()` | — | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `static Set<String> getEnabledListenerPackages(Context)` | — | External | [P3 · L](README.md#listener) | Listener integration |
| `int getImportance()` | — | Implemented | — | Toki.getAppNotificationImportance |
| `NotificationChannel getNotificationChannel(String)` | — | Implemented | — | Toki.findChannel returns a Toki snapshot on API 26+ |
| `NotificationChannel getNotificationChannel(String, String)` | — | Implemented | — | Toki.findConversationChannel returns a Toki snapshot |
| `NotificationChannelCompat getNotificationChannelCompat(String)` | — | Implemented | — | Toki.findChannel returns a Toki snapshot on API 26+ |
| `NotificationChannelCompat getNotificationChannelCompat(String, String)` | — | Implemented | — | Toki.findConversationChannel returns a Toki snapshot |
| `NotificationChannelGroup getNotificationChannelGroup(String)` | — | Implemented | — | Toki.findChannelGroup uses the native lookup on API 28+ and the group list on API 26–27 |
| `NotificationChannelGroupCompat getNotificationChannelGroupCompat(String)` | — | Implemented | — | Toki.findChannelGroup uses the native lookup on API 28+ and the group list on API 26–27 |
| `List<NotificationChannelGroup> getNotificationChannelGroups()` | — | Implemented | — | Toki.channelCatalog |
| `List<NotificationChannelGroupCompat> getNotificationChannelGroupsCompat()` | — | Implemented | — | Toki.channelCatalog |
| `List<NotificationChannel> getNotificationChannels()` | — | Implemented | — | Toki.channelCatalog |
| `List<NotificationChannelCompat> getNotificationChannelsCompat()` | — | Implemented | — | Toki.channelCatalog |
| `void notify(List<NotificationManagerCompat.NotificationWithIdAndTag>)` | — | Implemented | — | Toki.postAll and postAllNative submit entries in order |
| `void notify(String, int, Notification)` | — | Implemented | — | Toki.post / postNative use the framework path |
| `void notify(int, Notification)` | — | Implemented | — | Toki.post / postNative use the framework path |

## androidx.core.app.NotificationManagerCompat.NotificationWithIdAndTag

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat.NotificationWithIdAndTag).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationManagerCompat.NotificationWithIdAndTag` | — | Implemented | — | Toki.Post and Toki.NativePost describe batch entries |
| `NotificationManagerCompat.NotificationWithIdAndTag(String, int, Notification)` | — | Implemented | — | Toki.Post and Toki.NativePost describe batch entries |
| `NotificationManagerCompat.NotificationWithIdAndTag(int, Notification)` | — | Implemented | — | Toki.Post and Toki.NativePost describe batch entries |

## androidx.core.app.PendingIntentCompat

[API reference](https://developer.android.com/reference/androidx/core/app/PendingIntentCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `PendingIntentCompat` | — | Implemented | — | TokiTarget wraps or resolves an Android token |
| `static PendingIntent getActivities(Context, int, Intent[], int, Bundle, boolean)` | — | Partial | — | TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens |
| `static PendingIntent getActivities(Context, int, Intent[], int, boolean)` | — | Partial | — | TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens |
| `static PendingIntent getActivity(Context, int, Intent, int, Bundle, boolean)` | — | Partial | — | TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens |
| `static PendingIntent getActivity(Context, int, Intent, int, boolean)` | — | Partial | — | TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens |
| `static PendingIntent getBroadcast(Context, int, Intent, int, boolean)` | — | Partial | — | TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens |
| `static PendingIntent getForegroundService(Context, int, Intent, int, boolean)` | 26 | Partial | — | TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens |
| `static PendingIntent getService(Context, int, Intent, int, boolean)` | — | Partial | — | TokiTarget creates tokens with typed reuse and lifetime options, and can look up existing tokens |
| `static void send(PendingIntent, Context, int, Intent, PendingIntent.OnFinished, Handler) throws PendingIntent.CanceledException` | — | Implemented | — | PendingIntent.sendTokiPendingIntent with typed submission and completion |
| `static void send(PendingIntent, Context, int, Intent, PendingIntent.OnFinished, Handler, String, Bundle) throws PendingIntent.CanceledException` | — | Implemented | — | PendingIntent.sendTokiPendingIntent with typed submission and completion |
| `static void send(PendingIntent, int, PendingIntent.OnFinished, Handler) throws PendingIntent.CanceledException` | — | Implemented | — | PendingIntent.sendTokiPendingIntent with typed submission and completion |

## androidx.core.app.Person

[API reference](https://developer.android.com/reference/androidx/core/app/Person).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Person` | — | Implemented | — | TokiPerson and its Android conversions |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static Person fromBundle(Bundle)` | — | Implemented | — | TokiPerson supports the AndroidX bundle format |
| `IconCompat getIcon()` | — | Implemented | — | TokiPerson fields |
| `String getKey()` | — | Implemented | — | TokiPerson fields |
| `CharSequence getName()` | — | Implemented | — | TokiPerson fields |
| `String getUri()` | — | Implemented | — | TokiPerson fields |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isBot()` | — | Implemented | — | TokiPerson fields |
| `boolean isImportant()` | — | Implemented | — | TokiPerson fields |
| `Person.Builder toBuilder()` | — | Implemented | — | TokiPerson converts to an editable AndroidX or framework builder |
| `Bundle toBundle()` | — | Implemented | — | TokiPerson supports the AndroidX bundle format |

## androidx.core.app.Person.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/Person.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Person.Builder` | — | Implemented | — | TokiPerson and its Android conversions |
| `Person.Builder()` | — | Implemented | — | TokiPerson and its Android conversions |
| `Person build()` | — | Implemented | — | TokiPerson constructor |
| `Person.Builder setBot(boolean)` | — | Implemented | — | TokiPerson constructor |
| `Person.Builder setIcon(IconCompat)` | — | Implemented | — | TokiPerson constructor |
| `Person.Builder setImportant(boolean)` | — | Implemented | — | TokiPerson constructor |
| `Person.Builder setKey(String)` | — | Implemented | — | TokiPerson constructor |
| `Person.Builder setName(CharSequence)` | — | Implemented | — | TokiPerson constructor |
| `Person.Builder setUri(String)` | — | Implemented | — | TokiPerson constructor |

## androidx.core.app.RemoteInput

[API reference](https://developer.android.com/reference/androidx/core/app/RemoteInput).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `RemoteInput` | — | Implemented | — | TokiAction or TokiTextInput and its Android conversions |
| `static final int EDIT_CHOICES_BEFORE_SENDING_AUTO` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EDIT_CHOICES_BEFORE_SENDING_DISABLED` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EDIT_CHOICES_BEFORE_SENDING_ENABLED` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_RESULTS_DATA` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String RESULTS_CLIP_LABEL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_CHOICE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_FREE_FORM_INPUT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static void addDataResultToIntent(RemoteInput, Intent, Map<String, Uri>)` | — | Implemented | — | TokiInputResult and Intent reply extensions |
| `static void addResultsToIntent(RemoteInput[], Intent, Bundle)` | — | Implemented | — | Intent.getTokiTextResults and addTokiInputResults support multiple keys |
| `boolean getAllowFreeFormInput()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `Set<String> getAllowedDataTypes()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `CharSequence[] getChoices()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static Map<String, Uri> getDataResultsFromIntent(Intent, String)` | — | Implemented | — | TokiInputResult and Intent reply extensions |
| `int getEditChoicesBeforeSending()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `Bundle getExtras()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `CharSequence getLabel()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `String getResultKey()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static Bundle getResultsFromIntent(Intent)` | — | Implemented | — | Intent.getTokiTextResults and addTokiInputResults support multiple keys |
| `static int getResultsSource(Intent)` | — | Implemented | — | TokiInputResult and Intent reply extensions |
| `boolean isDataOnly()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static void setResultsSource(Intent, int)` | — | Implemented | — | TokiInputResult and Intent reply extensions |

## androidx.core.app.RemoteInput.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/RemoteInput.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `RemoteInput.Builder` | — | Implemented | — | TokiAction or TokiTextInput and its Android conversions |
| `RemoteInput.Builder(String)` | — | Implemented | — | TokiTextInput constructor and Android conversions |
| `RemoteInput.Builder addExtras(Bundle)` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput build()` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `Bundle getExtras()` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setAllowDataType(String, boolean)` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setAllowFreeFormInput(boolean)` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setChoices(CharSequence[])` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setEditChoicesBeforeSending(int)` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |
| `RemoteInput.Builder setLabel(CharSequence)` | — | Implemented | — | TokiTextInput.toAndroidRemoteInputCompat |

## androidx.core.app.ServiceCompat

[API reference](https://developer.android.com/reference/androidx/core/app/ServiceCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `ServiceCompat` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int START_STICKY` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int STOP_FOREGROUND_DETACH` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static final int STOP_FOREGROUND_REMOVE` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static void startForeground(Service, int, Notification, int)` | — | Partial | [P3 · L](README.md#foreground) | Toki.startForeground delegates to ServiceCompat with Toki's assigned ID |
| `static void stopForeground(Service, int)` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |

