# AndroidX Core 1.17.0 notification inventory

[Coverage summary and priorities](README.md).

Public and protected declarations in the pinned Core AAR. Restricted and synthetic declarations are excluded. Device annotations list explicit member-level RequiresApi entries. The implementation and reference describe device fallback behavior.

## androidx.core.app.NotificationChannelCompat

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelCompat` | — | Interop | — | Available through the platform or AndroidX types |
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
| `NotificationChannelCompat.Builder toBuilder()` | — | Interop | — | Available through the platform or AndroidX types |

## androidx.core.app.NotificationChannelCompat.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelCompat.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelCompat.Builder` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannelCompat.Builder(String, int)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannelCompat build()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannelCompat.Builder setConversationId(String, String)` | — | Interop | [P2 · M](README.md#conversation) | Register via Toki.registerChannel(NotificationChannelCompat) |
| `NotificationChannelCompat.Builder setDescription(String)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setGroup(String)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setImportance(int)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setLightColor(int)` | — | Interop | — | Register via Toki.registerChannel(NotificationChannelCompat) |
| `NotificationChannelCompat.Builder setLightsEnabled(boolean)` | — | Interop | — | Register via Toki.registerChannel(NotificationChannelCompat) |
| `NotificationChannelCompat.Builder setName(CharSequence)` | — | Implemented | — | Corresponding TokiChannel option |
| `NotificationChannelCompat.Builder setShowBadge(boolean)` | — | Interop | — | Register via Toki.registerChannel(NotificationChannelCompat) |
| `NotificationChannelCompat.Builder setSound(Uri, AudioAttributes)` | — | Interop | — | Register via Toki.registerChannel(NotificationChannelCompat) |
| `NotificationChannelCompat.Builder setVibrationEnabled(boolean)` | — | Interop | — | Register via Toki.registerChannel(NotificationChannelCompat) |
| `NotificationChannelCompat.Builder setVibrationPattern(long[])` | — | Interop | — | Register via Toki.registerChannel(NotificationChannelCompat) |

## androidx.core.app.NotificationChannelGroupCompat

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelGroupCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelGroupCompat` | — | Interop | — | Available through the platform or AndroidX types |
| `List<NotificationChannelCompat> getChannels()` | — | Implemented | — | TokiRegisteredChannelGroup.channels |
| `String getDescription()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `String getId()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `CharSequence getName()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `boolean isBlocked()` | — | Implemented | — | TokiChannelGroup and TokiRegisteredChannelGroup |
| `NotificationChannelGroupCompat.Builder toBuilder()` | — | Interop | — | Available through the platform or AndroidX types |

## androidx.core.app.NotificationChannelGroupCompat.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationChannelGroupCompat.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationChannelGroupCompat.Builder` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannelGroupCompat.Builder(String)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannelGroupCompat build()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationChannelGroupCompat.Builder setDescription(String)` | — | Implemented | — | Corresponding TokiChannelGroup option |
| `NotificationChannelGroupCompat.Builder setName(CharSequence)` | — | Implemented | — | Corresponding TokiChannelGroup option |

## androidx.core.app.NotificationCompat

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat` | — | Interop | — | Available through the platform or AndroidX types |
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
| `static boolean getAllowSystemGeneratedContextualActions(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean getAutoCancel(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static int getBadgeIconType(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static NotificationCompat.BubbleMetadata getBubbleMetadata(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static String getCategory(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static String getChannelId(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static int getColor(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static CharSequence getContentInfo(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static CharSequence getContentText(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static CharSequence getContentTitle(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static Bundle getExtras(Notification)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static String getGroup(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static int getGroupAlertBehavior(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static List<NotificationCompat.Action> getInvisibleActions(Notification)` | 21 | Implemented | — | Toki action snapshot lists |
| `static boolean getLocalOnly(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static androidx.core.content.LocusIdCompat getLocusId(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean getOngoing(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean getOnlyAlertOnce(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static List<Person> getPeople(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static Notification getPublicVersion(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static CharSequence getSettingsText(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static String getShortCriticalText(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static String getShortcutId(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean getShowWhen(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static String getSortKey(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static CharSequence getSubText(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static long getTimeoutAfter(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean getUsesChronometer(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static int getVisibility(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean hasPromotableCharacteristics(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean isGroupSummary(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static boolean isRequestPromotedOngoing(Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `static Bitmap reduceLargeIconSize(Context, Bitmap)` | — | Interop | — | Available through the platform or AndroidX types |

## androidx.core.app.NotificationCompat.Action

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `NotificationCompat.Action(IconCompat, CharSequence, PendingIntent)` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `NotificationCompat.Action(int, CharSequence, PendingIntent)` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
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
| `NotificationCompat.Action.Builder` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `NotificationCompat.Action.Builder(IconCompat, CharSequence, PendingIntent)` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `NotificationCompat.Action.Builder(NotificationCompat.Action)` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `NotificationCompat.Action.Builder(int, CharSequence, PendingIntent)` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `NotificationCompat.Action.Builder addExtras(Bundle)` | — | Implemented | — | Corresponding TokiAction options |
| `NotificationCompat.Action.Builder addRemoteInput(RemoteInput)` | — | Implemented | — | TokiAction input and inputs support text and MIME data |
| `NotificationCompat.Action build()` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
| `NotificationCompat.Action.Builder extend(NotificationCompat.Action.Extender)` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |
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
| `NotificationCompat.Action.Extender` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `abstract NotificationCompat.Action.Builder extend(NotificationCompat.Action.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## androidx.core.app.NotificationCompat.Action.SemanticAction

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.SemanticAction).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action.SemanticAction` | — | Interop | [P2 · M](README.md#actions) | Native action or input type |

## androidx.core.app.NotificationCompat.Action.WearableExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Action.WearableExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Action.WearableExtender` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Action.WearableExtender()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Action.WearableExtender(NotificationCompat.Action)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Action.WearableExtender clone()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Action.Builder extend(NotificationCompat.Action.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `CharSequence getCancelLabel()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getConfirmLabel()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintDisplayActionInline()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean getHintLaunchesActivity()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `CharSequence getInProgressLabel()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isAvailableOffline()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Action.WearableExtender setAvailableOffline(boolean)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Action.WearableExtender setCancelLabel(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Action.WearableExtender setConfirmLabel(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Action.WearableExtender setHintDisplayActionInline(boolean)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Action.WearableExtender setHintLaunchesActivity(boolean)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Action.WearableExtender setInProgressLabel(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |

## androidx.core.app.NotificationCompat.BigPictureStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BigPictureStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.BigPictureStyle` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BigPictureStyle()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BigPictureStyle(NotificationCompat.Builder)` | — | Interop | — | Available through the platform or AndroidX types |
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
| `NotificationCompat.BigTextStyle` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BigTextStyle()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BigTextStyle(NotificationCompat.Builder)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BigTextStyle bigText(CharSequence)` | — | Implemented | — | TokiBigTextStyle options |
| `NotificationCompat.BigTextStyle setBigContentTitle(CharSequence)` | — | Implemented | — | TokiBigTextStyle options |
| `NotificationCompat.BigTextStyle setSummaryText(CharSequence)` | — | Implemented | — | TokiBigTextStyle options |

## androidx.core.app.NotificationCompat.BubbleMetadata

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BubbleMetadata).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.BubbleMetadata` | — | Interop | — | Available through the platform or AndroidX types |
| `static NotificationCompat.BubbleMetadata fromPlatform(Notification.BubbleMetadata)` | — | Interop | — | Available through the platform or AndroidX types |
| `boolean getAutoExpandBubble()` | — | Interop | — | Available through the platform or AndroidX types |
| `PendingIntent getDeleteIntent()` | — | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `int getDesiredHeight()` | — | Interop | — | Available through the platform or AndroidX types |
| `int getDesiredHeightResId()` | — | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `IconCompat getIcon()` | — | Interop | — | Available through the platform or AndroidX types |
| `PendingIntent getIntent()` | — | Interop | — | Available through the platform or AndroidX types |
| `String getShortcutId()` | — | Interop | [P2 · M](README.md#bubbles) | Framework or AndroidX bubble metadata readback |
| `boolean isNotificationSuppressed()` | — | Interop | — | Available through the platform or AndroidX types |
| `static Notification.BubbleMetadata toPlatform(NotificationCompat.BubbleMetadata)` | — | Interop | — | Available through the platform or AndroidX types |

## androidx.core.app.NotificationCompat.BubbleMetadata.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.BubbleMetadata.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.BubbleMetadata.Builder` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BubbleMetadata.Builder()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.BubbleMetadata.Builder(PendingIntent, IconCompat)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BubbleMetadata.Builder(String)` | 30 | Interop | [P2 · M](README.md#bubbles) | Shortcut-only target or additional bubble settings |
| `NotificationCompat.BubbleMetadata build()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BubbleMetadata.Builder setAutoExpandBubble(boolean)` | — | Implemented | — | TokiBubble options |
| `NotificationCompat.BubbleMetadata.Builder setDeleteIntent(PendingIntent)` | — | Interop | [P2 · M](README.md#bubbles) | Shortcut-only target or additional bubble settings |
| `NotificationCompat.BubbleMetadata.Builder setDesiredHeight(int)` | — | Implemented | — | TokiBubble options |
| `NotificationCompat.BubbleMetadata.Builder setDesiredHeightResId(int)` | — | Interop | [P2 · M](README.md#bubbles) | Shortcut-only target or additional bubble settings |
| `NotificationCompat.BubbleMetadata.Builder setIcon(IconCompat)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BubbleMetadata.Builder setIntent(PendingIntent)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.BubbleMetadata.Builder setSuppressNotification(boolean)` | — | Implemented | — | TokiBubble options |

## androidx.core.app.NotificationCompat.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Builder` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder(Context)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder(Context, Notification)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder(Context, String)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder addAction(NotificationCompat.Action)` | — | Partial | [P2 · M](README.md#actions) | TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop |
| `NotificationCompat.Builder addAction(int, CharSequence, PendingIntent)` | — | Implemented | — | TokiAction icon, label and target |
| `NotificationCompat.Builder addExtras(Bundle)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder addInvisibleAction(NotificationCompat.Action)` | 21 | Implemented | — | TokiNotification.invisibleActions |
| `NotificationCompat.Builder addInvisibleAction(int, CharSequence, PendingIntent)` | 21 | Implemented | — | TokiNotification.invisibleActions |
| `NotificationCompat.Builder addPerson(Person)` | — | Interop | [P2 · M](README.md#conversation) | Additional builder metadata |
| `NotificationCompat.Builder addPerson(String)` | —; deprecated | Interop | [P2 · M](README.md#conversation) | Additional builder metadata |
| `Notification build()` | — | Implemented | — | TokiNotification.toAndroidNotification |
| `NotificationCompat.Builder clearActions()` | — | Partial | [P2 · M](README.md#actions) | TokiAction covers presentation and typed inputs. Extenders and newer style hints use interop |
| `NotificationCompat.Builder clearInvisibleActions()` | — | Implemented | — | TokiNotification.invisibleActions |
| `NotificationCompat.Builder clearPeople()` | — | Interop | — | Available through the platform or AndroidX types |
| `android.widget.RemoteViews createBigContentView()` | — | Interop | — | Available through the platform or AndroidX types |
| `android.widget.RemoteViews createContentView()` | — | Interop | — | Available through the platform or AndroidX types |
| `android.widget.RemoteViews createHeadsUpContentView()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder extend(NotificationCompat.Extender)` | — | Interop | [P3 · L](README.md#extensions) | Builder option |
| `Bundle getExtras()` | — | Interop | — | Available through the platform or AndroidX types |
| `Notification getNotification()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `protected static CharSequence limitCharSequenceLength(CharSequence)` | — | Interop | — | Available through the platform or AndroidX types |
| `ArrayList<String> mPeople` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder setAllowSystemGeneratedContextualActions(boolean)` | — | Implemented | — | Corresponding TokiNotification option on API 29+ |
| `NotificationCompat.Builder setAutoCancel(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setBadgeIconType(int)` | — | Implemented | — | TokiNotification badgeIconType and settingsText on API 26+ |
| `NotificationCompat.Builder setBubbleMetadata(NotificationCompat.BubbleMetadata)` | — | Partial | [P2 · M](README.md#bubbles) | TokiBubble covers explicit activity, icon, height in dp, expansion and notification suppression |
| `NotificationCompat.Builder setCategory(String)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setChannelId(String)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setChronometerCountDown(boolean)` | 24 | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `NotificationCompat.Builder setColor(int)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setColorized(boolean)` | — | Implemented | — | TokiNotification number and colorized options |
| `NotificationCompat.Builder setContent(android.widget.RemoteViews)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setContentInfo(CharSequence)` | — | Implemented | — | TokiNotification contentInfo for legacy presentation |
| `NotificationCompat.Builder setContentIntent(PendingIntent)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setContentText(CharSequence)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setContentTitle(CharSequence)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setCustomBigContentView(android.widget.RemoteViews)` | — | Interop | [P3 · L](README.md#extensions) | Builder option |
| `NotificationCompat.Builder setCustomContentView(android.widget.RemoteViews)` | — | Interop | [P3 · L](README.md#extensions) | Builder option |
| `NotificationCompat.Builder setCustomHeadsUpContentView(android.widget.RemoteViews)` | — | Interop | [P3 · L](README.md#extensions) | Builder option |
| `NotificationCompat.Builder setDefaults(int)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setDeleteIntent(PendingIntent)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setExtras(Bundle)` | — | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `NotificationCompat.Builder setForegroundServiceBehavior(int)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setFullScreenIntent(PendingIntent, boolean)` | — | Interop | [P3 · M](README.md#fullscreen) | Builder option |
| `NotificationCompat.Builder setGroup(String)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setGroupAlertBehavior(int)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setGroupSummary(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setLargeIcon(Bitmap)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setLargeIcon(Icon)` | 23 | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setLights(int, int, int)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setLocalOnly(boolean)` | — | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `NotificationCompat.Builder setLocusId(androidx.core.content.LocusIdCompat)` | — | Interop | [P2 · M](README.md#conversation) | Additional builder metadata |
| `NotificationCompat.Builder setNotificationSilent()` | —; deprecated | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setNumber(int)` | — | Implemented | — | TokiNotification number and colorized options |
| `NotificationCompat.Builder setOngoing(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setOnlyAlertOnce(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setPriority(int)` | — | Implemented | — | TokiPriority applies on API 21–25. On API 26+ use channel importance |
| `NotificationCompat.Builder setProgress(int, int, boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setPublicVersion(Notification)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setRemoteInputHistory(CharSequence[])` | — | Implemented | — | TokiNotification remoteInputHistory on API 24+ |
| `NotificationCompat.Builder setRequestPromotedOngoing(boolean)` | — | Interop | [P2 · M](README.md#expanded-progress) | Builder option |
| `NotificationCompat.Builder setSettingsText(CharSequence)` | — | Implemented | — | TokiNotification badgeIconType and settingsText on API 26+ |
| `NotificationCompat.Builder setShortCriticalText(String)` | — | Interop | [P2 · M](README.md#expanded-progress) | Builder option |
| `NotificationCompat.Builder setShortcutId(String)` | — | Partial | [P2 · M](README.md#conversation) | TokiBubble supplies the shortcut ID for a bubble |
| `NotificationCompat.Builder setShortcutInfo(androidx.core.content.pm.ShortcutInfoCompat)` | — | Interop | [P2 · M](README.md#conversation) | Additional builder metadata |
| `NotificationCompat.Builder setShowWhen(boolean)` | — | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `NotificationCompat.Builder setSilent(boolean)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setSmallIcon(IconCompat)` | 23 | Implemented | — | TokiNotification smallIconOverride accepts a TokiIcon on API 23+ |
| `NotificationCompat.Builder setSmallIcon(int)` | — | Implemented | — | TokiNotification.smallIcon accepts a resource ID |
| `NotificationCompat.Builder setSmallIcon(int, int)` | — | Implemented | — | TokiNotification smallIcon and smallIconLevel |
| `NotificationCompat.Builder setSortKey(String)` | — | Implemented | — | TokiNotification sortKey, localOnly and extras |
| `NotificationCompat.Builder setSound(Uri)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setSound(Uri, int)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setStyle(NotificationCompat.Style)` | — | Partial | — | TokiNotification.style covers big text, big picture, inbox and messaging |
| `NotificationCompat.Builder setSubText(CharSequence)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setTicker(CharSequence)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setTicker(CharSequence, android.widget.RemoteViews)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder setTimeoutAfter(long)` | — | Implemented | — | TokiNotification.expiresAfter applies on API 26+ |
| `NotificationCompat.Builder setUsesChronometer(boolean)` | — | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |
| `NotificationCompat.Builder setVibrate(long[])` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Builder setVisibility(int)` | — | Implemented | — | Corresponding TokiNotification option |
| `NotificationCompat.Builder setWhen(long)` | — | Implemented | — | TokiNotificationTime selects the timestamp or chronometer. Countdown starts on API 24 |

## androidx.core.app.NotificationCompat.CallStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CallStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CallStyle` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle()` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle(NotificationCompat.Builder)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `static final int CALL_TYPE_INCOMING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_ONGOING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_SCREENING` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int CALL_TYPE_UNKNOWN` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static NotificationCompat.CallStyle forIncomingCall(Person, PendingIntent, PendingIntent)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `static NotificationCompat.CallStyle forOngoingCall(Person, PendingIntent)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `static NotificationCompat.CallStyle forScreeningCall(Person, PendingIntent, PendingIntent)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle setAnswerButtonColorHint(int)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle setDeclineButtonColorHint(int)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle setIsVideo(boolean)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle setVerificationIcon(Bitmap)` | — | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle setVerificationIcon(Icon)` | 23 | Interop | [P3 · L](README.md#media) | Media or call style |
| `NotificationCompat.CallStyle setVerificationText(CharSequence)` | — | Interop | [P3 · L](README.md#media) | Media or call style |

## androidx.core.app.NotificationCompat.CarExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CarExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CarExtender` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender(Notification)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getColor()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Bitmap getLargeIcon()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender.UnreadConversation getUnreadConversation()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.CarExtender setColor(int)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender setLargeIcon(Bitmap)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender setUnreadConversation(NotificationCompat.CarExtender.UnreadConversation)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |

## androidx.core.app.NotificationCompat.CarExtender.UnreadConversation

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CarExtender.UnreadConversation).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CarExtender.UnreadConversation` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `long getLatestTimestamp()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String[] getMessages()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String getParticipant()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String[] getParticipants()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getReadPendingIntent()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `RemoteInput getRemoteInput()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getReplyPendingIntent()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## androidx.core.app.NotificationCompat.CarExtender.UnreadConversation.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.CarExtender.UnreadConversation.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.CarExtender.UnreadConversation.Builder` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender.UnreadConversation.Builder(String)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender.UnreadConversation.Builder addMessage(String)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender.UnreadConversation build()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender.UnreadConversation.Builder setLatestTimestamp(long)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender.UnreadConversation.Builder setReadPendingIntent(PendingIntent)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.CarExtender.UnreadConversation.Builder setReplyAction(PendingIntent, RemoteInput)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## androidx.core.app.NotificationCompat.DecoratedCustomViewStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.DecoratedCustomViewStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.DecoratedCustomViewStyle` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.DecoratedCustomViewStyle()` | — | Interop | — | Available through the platform or AndroidX types |
| `static List<CharSequence> getTextsFromContentView(Context, Notification)` | 24 | Interop | — | Available through the platform or AndroidX types |

## androidx.core.app.NotificationCompat.Extender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Extender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Extender` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `abstract NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## androidx.core.app.NotificationCompat.InboxStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.InboxStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.InboxStyle` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.InboxStyle()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.InboxStyle(NotificationCompat.Builder)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.InboxStyle addLine(CharSequence)` | — | Implemented | — | TokiInboxStyle options |
| `NotificationCompat.InboxStyle setBigContentTitle(CharSequence)` | — | Implemented | — | TokiInboxStyle options |
| `NotificationCompat.InboxStyle setSummaryText(CharSequence)` | — | Implemented | — | TokiInboxStyle options |

## androidx.core.app.NotificationCompat.MessagingStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.MessagingStyle` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.MessagingStyle(CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.MessagingStyle(Person)` | — | Interop | — | Available through the platform or AndroidX types |
| `static final int MAXIMUM_RETAINED_MESSAGES` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `void addCompatExtras(Bundle)` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.MessagingStyle addHistoricMessage(NotificationCompat.MessagingStyle.Message)` | — | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `NotificationCompat.MessagingStyle addMessage(CharSequence, long, CharSequence)` | —; deprecated | Implemented | — | TokiMessage text, timestamp and sender |
| `NotificationCompat.MessagingStyle addMessage(CharSequence, long, Person)` | — | Implemented | — | TokiMessage text, timestamp and sender |
| `NotificationCompat.MessagingStyle addMessage(NotificationCompat.MessagingStyle.Message)` | — | Implemented | — | TokiMessage includes attachments and extras |
| `static NotificationCompat.MessagingStyle extractMessagingStyleFromNotification(Notification)` | — | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `CharSequence getConversationTitle()` | — | Interop | — | Available through the platform or AndroidX types |
| `List<NotificationCompat.MessagingStyle.Message> getHistoricMessages()` | — | Implemented | — | TokiMessagingStyle.historicMessages and getMessagingStyle |
| `List<NotificationCompat.MessagingStyle.Message> getMessages()` | — | Interop | — | Available through the platform or AndroidX types |
| `Person getUser()` | — | Interop | — | Available through the platform or AndroidX types |
| `CharSequence getUserDisplayName()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isGroupConversation()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.MessagingStyle setConversationTitle(CharSequence)` | — | Implemented | — | TokiMessagingStyle options and AndroidX compatibility behavior |
| `NotificationCompat.MessagingStyle setGroupConversation(boolean)` | — | Implemented | — | TokiMessagingStyle options and AndroidX compatibility behavior |

## androidx.core.app.NotificationCompat.MessagingStyle.Message

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle.Message).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.MessagingStyle.Message` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.MessagingStyle.Message(CharSequence, long, CharSequence)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.MessagingStyle.Message(CharSequence, long, Person)` | — | Interop | — | Available through the platform or AndroidX types |
| `String getDataMimeType()` | — | Implemented | — | TokiMessage.attachment and extras |
| `Uri getDataUri()` | — | Implemented | — | TokiMessage.attachment and extras |
| `Bundle getExtras()` | — | Implemented | — | TokiMessage.attachment and extras |
| `Person getPerson()` | — | Interop | — | Available through the platform or AndroidX types |
| `CharSequence getSender()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `CharSequence getText()` | — | Interop | — | Available through the platform or AndroidX types |
| `long getTimestamp()` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.MessagingStyle.Message setData(String, Uri)` | — | Implemented | — | TokiMessage.attachment and extras |

## androidx.core.app.NotificationCompat.ProgressStyle

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.ProgressStyle).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.ProgressStyle` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle addProgressPoint(NotificationCompat.ProgressStyle.Point)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle addProgressSegment(NotificationCompat.ProgressStyle.Segment)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getProgress()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `IconCompat getProgressEndIcon()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getProgressMax()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `List<NotificationCompat.ProgressStyle.Point> getProgressPoints()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `List<NotificationCompat.ProgressStyle.Segment> getProgressSegments()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `IconCompat getProgressStartIcon()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `IconCompat getProgressTrackerIcon()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `boolean isProgressIndeterminate()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `boolean isStyledByProgress()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setProgress(int)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setProgressEndIcon(IconCompat)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setProgressIndeterminate(boolean)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setProgressPoints(List<NotificationCompat.ProgressStyle.Point>)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setProgressSegments(List<NotificationCompat.ProgressStyle.Segment>)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setProgressStartIcon(IconCompat)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setProgressTrackerIcon(IconCompat)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle setStyledByProgress(boolean)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |

## androidx.core.app.NotificationCompat.ProgressStyle.Point

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.ProgressStyle.Point).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.ProgressStyle.Point` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle.Point(int)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getColor()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getId()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getPosition()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle.Point setColor(int)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle.Point setId(int)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |

## androidx.core.app.NotificationCompat.ProgressStyle.Segment

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.ProgressStyle.Segment).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.ProgressStyle.Segment` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle.Segment(int)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getColor()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getId()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `int getLength()` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle.Segment setColor(int)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |
| `NotificationCompat.ProgressStyle.Segment setId(int)` | — | Interop | [P2 · M](README.md#expanded-progress) | Progress style builder |

## androidx.core.app.NotificationCompat.Style

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.Style).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.Style` | — | Interop | — | Available through the platform or AndroidX types |
| `NotificationCompat.Style()` | — | Interop | — | Available through the platform or AndroidX types |
| `Notification build()` | — | Interop | — | Available through the platform or AndroidX types |
| `void setBuilder(NotificationCompat.Builder)` | — | Interop | — | Available through the platform or AndroidX types |

## androidx.core.app.NotificationCompat.TvExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.TvExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.TvExtender` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.TvExtender()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.TvExtender(Notification)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `String getChannelId()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getContentIntent()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getDeleteIntent()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean isAvailableOnTv()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean isSuppressShowOverApps()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.TvExtender setChannelId(String)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.TvExtender setContentIntent(PendingIntent)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.TvExtender setDeleteIntent(PendingIntent)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.TvExtender setSuppressShowOverApps(boolean)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## androidx.core.app.NotificationCompat.WearableExtender

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompat.WearableExtender).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompat.WearableExtender` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender(Notification)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `static final int SCREEN_TIMEOUT_LONG` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SCREEN_TIMEOUT_SHORT` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_DEFAULT` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_FULL_SCREEN` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_LARGE` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_MEDIUM` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_SMALL` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SIZE_XSMALL` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int UNSET_ACTION_INDEX` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender addAction(NotificationCompat.Action)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender addActions(List<NotificationCompat.Action>)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender addPage(Notification)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender addPages(List<Notification>)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender clearActions()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender clearPages()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender clone()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.Builder extend(NotificationCompat.Builder)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `List<NotificationCompat.Action> getActions()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `Bitmap getBackground()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String getBridgeTag()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getContentAction()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getContentIcon()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getContentIconGravity()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getContentIntentAvailableOffline()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `int getCustomContentHeight()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getCustomSizePreset()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `String getDismissalId()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `PendingIntent getDisplayIntent()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getGravity()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintAmbientBigPicture()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintAvoidBackgroundClipping()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintContentIntentLaunchesActivity()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `boolean getHintHideIcon()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `int getHintScreenTimeout()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getHintShowBackgroundOnly()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `List<Notification> getPages()` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean getStartScrollBottom()` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender setBackground(Bitmap)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setBridgeTag(String)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender setContentAction(int)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender setContentIcon(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setContentIconGravity(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setContentIntentAvailableOffline(boolean)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender setCustomContentHeight(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setCustomSizePreset(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setDismissalId(String)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender setDisplayIntent(PendingIntent)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setGravity(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintAmbientBigPicture(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintAvoidBackgroundClipping(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintContentIntentLaunchesActivity(boolean)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |
| `NotificationCompat.WearableExtender setHintHideIcon(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintScreenTimeout(int)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setHintShowBackgroundOnly(boolean)` | —; deprecated | Reference | — | SDK constant, deprecated member or object infrastructure |
| `NotificationCompat.WearableExtender setStartScrollBottom(boolean)` | — | Interop | [P3 · L](README.md#extensions) | Specialized platform presentation |

## androidx.core.app.NotificationCompatExtras

[API reference](https://developer.android.com/reference/androidx/core/app/NotificationCompatExtras).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `NotificationCompatExtras` | — | Interop | — | Available through the platform or AndroidX types |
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
| `boolean areNotificationsEnabled()` | — | Partial | [P2 · S](README.md#app) | Used by getBlockReason for ordinary posting |
| `boolean canPostPromotedNotifications()` | — | Implemented | — | Toki.canPostPromotedNotifications |
| `boolean canUseFullScreenIntent()` | — | Implemented | — | Toki.canUseFullScreenIntent |
| `void cancel(String, int)` | — | Implemented | — | Toki.cancel / cancelNative. Use a null native tag for an untagged entry |
| `void cancel(int)` | — | Implemented | — | Toki.cancel / cancelNative. Use a null native tag for an untagged entry |
| `void cancelAll()` | — | Pending | [P2 · S](README.md#app) | App-level operation |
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
| `void deleteUnlistedNotificationChannels(Collection<String>)` | — | Pending | [P2 · M](README.md#channel-pruning) | Explicit channel cleanup |
| `static NotificationManagerCompat from(Context)` | — | External | — | Direct Android or AndroidX integration |
| `List<StatusBarNotification> getActiveNotifications()` | — | Implemented | — | Toki.getActiveNotifications, with opt-in delegated entries |
| `int getCurrentInterruptionFilter()` | — | External | [P3 · L](README.md#zen) | Policy access and automatic rules |
| `static Set<String> getEnabledListenerPackages(Context)` | — | External | [P3 · L](README.md#listener) | Listener integration |
| `int getImportance()` | — | Pending | [P2 · S](README.md#app) | App-level operation |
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
| `PendingIntentCompat` | — | Interop | — | Available through the platform or AndroidX types |
| `static PendingIntent getActivities(Context, int, Intent[], int, Bundle, boolean)` | — | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getActivities(Context, int, Intent[], int, boolean)` | — | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getActivity(Context, int, Intent, int, Bundle, boolean)` | — | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getActivity(Context, int, Intent, int, boolean)` | — | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getBroadcast(Context, int, Intent, int, boolean)` | — | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getForegroundService(Context, int, Intent, int, boolean)` | 26 | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static PendingIntent getService(Context, int, Intent, int, boolean)` | — | Partial | — | TokiTarget creates tokens for the matching destination with library-managed flags |
| `static void send(PendingIntent, Context, int, Intent, PendingIntent.OnFinished, Handler) throws PendingIntent.CanceledException` | — | Interop | — | Available through the platform or AndroidX types |
| `static void send(PendingIntent, Context, int, Intent, PendingIntent.OnFinished, Handler, String, Bundle) throws PendingIntent.CanceledException` | — | Interop | — | Available through the platform or AndroidX types |
| `static void send(PendingIntent, int, PendingIntent.OnFinished, Handler) throws PendingIntent.CanceledException` | — | Interop | — | Available through the platform or AndroidX types |

## androidx.core.app.Person

[API reference](https://developer.android.com/reference/androidx/core/app/Person).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Person` | — | Interop | — | Available through the platform or AndroidX types |
| `boolean equals(Object)` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static Person fromBundle(Bundle)` | — | Implemented | — | TokiPerson supports the AndroidX bundle format |
| `IconCompat getIcon()` | — | Implemented | — | TokiPerson fields |
| `String getKey()` | — | Implemented | — | TokiPerson fields |
| `CharSequence getName()` | — | Implemented | — | TokiPerson fields |
| `String getUri()` | — | Implemented | — | TokiPerson fields |
| `int hashCode()` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `boolean isBot()` | — | Implemented | — | TokiPerson fields |
| `boolean isImportant()` | — | Implemented | — | TokiPerson fields |
| `Person.Builder toBuilder()` | — | Interop | — | Available through the platform or AndroidX types |
| `Bundle toBundle()` | — | Implemented | — | TokiPerson supports the AndroidX bundle format |

## androidx.core.app.Person.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/Person.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `Person.Builder` | — | Interop | — | Available through the platform or AndroidX types |
| `Person.Builder()` | — | Interop | — | Available through the platform or AndroidX types |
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
| `RemoteInput` | — | Interop | [P2 · L](README.md#replies) | Native action or input type |
| `static final int EDIT_CHOICES_BEFORE_SENDING_AUTO` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EDIT_CHOICES_BEFORE_SENDING_DISABLED` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int EDIT_CHOICES_BEFORE_SENDING_ENABLED` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String EXTRA_RESULTS_DATA` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final String RESULTS_CLIP_LABEL` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_CHOICE` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static final int SOURCE_FREE_FORM_INPUT` | — | Reference | — | SDK constant, deprecated member or object infrastructure |
| `static void addDataResultToIntent(RemoteInput, Intent, Map<String, Uri>)` | — | Implemented | — | TokiInputResult and Intent reply extensions |
| `static void addResultsToIntent(RemoteInput[], Intent, Bundle)` | — | Partial | [P2 · L](README.md#replies) | Typed reply text by result key |
| `boolean getAllowFreeFormInput()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `Set<String> getAllowedDataTypes()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `CharSequence[] getChoices()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static Map<String, Uri> getDataResultsFromIntent(Intent, String)` | — | Implemented | — | TokiInputResult and Intent reply extensions |
| `int getEditChoicesBeforeSending()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `Bundle getExtras()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `CharSequence getLabel()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `String getResultKey()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static Bundle getResultsFromIntent(Intent)` | — | Partial | [P2 · L](README.md#replies) | Typed reply text by result key |
| `static int getResultsSource(Intent)` | — | Implemented | — | TokiInputResult and Intent reply extensions |
| `boolean isDataOnly()` | — | Implemented | — | TokiTextInput options and AndroidX conversion |
| `static void setResultsSource(Intent, int)` | — | Implemented | — | TokiInputResult and Intent reply extensions |

## androidx.core.app.RemoteInput.Builder

[API reference](https://developer.android.com/reference/androidx/core/app/RemoteInput.Builder).

| Declaration | Device annotation | Coverage | Work | Notes |
| --- | --- | --- | --- | --- |
| `RemoteInput.Builder` | — | Interop | [P2 · L](README.md#replies) | Native action or input type |
| `RemoteInput.Builder(String)` | — | Interop | [P2 · L](README.md#replies) | Native action or input type |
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
| `static void startForeground(Service, int, Notification, int)` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |
| `static void stopForeground(Service, int)` | — | External | [P3 · L](README.md#foreground) | App service lifecycle or declaration |

