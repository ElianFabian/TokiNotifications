package com.elianfabian.toki

import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.LocusIdCompat
import androidx.core.graphics.drawable.IconCompat

/** Returns the Android notification represented by this value. Register the channel separately before posting on API 26+. */
public fun TokiNotification.toAndroidNotification(): Notification {
	validateNotification(this)
	return buildValidatedNotification()
}

/** Builds this notification with the identity used to route its typed actions. */
public fun TokiNotification.toAndroidNotification(key: String, id: Int = DEFAULT_NOTIFICATION_ID): Notification {
	validateNotification(this)
	return NotificationActionIdentity(key = key, id = id).bind(this).buildValidatedNotification()
}

internal fun validateNotification(notification: TokiNotification) {
	require(notification.channelId.isNotBlank()) { "Channel ID must not be blank" }
	require(notification.smallIcon != 0) { "A small icon resource is required" }
	(notification.style as? TokiProgressStyle)?.validate()
	(notification.style as? TokiMetricStyle)?.validate()
	(notification.style.template as? TokiCallStyle)?.validateTargets()
	(notification.style.template as? TokiMediaStyle)?.let {
		require(it.compactActionIndices.size <= 3 && it.compactActionIndices.all { index -> index in notification.actions.indices }) {
			"Media style requires up to three valid compact action indices"
		}
	}
	val shortcutId = notification.shortcutId
	val shortcut = notification.shortcut
	require(shortcutId == null || shortcutId.isNotBlank()) { "Shortcut ID must not be blank" }
	require(shortcut == null || (shortcut.id.isNotBlank() && (shortcutId == null || shortcutId == shortcut.id))) {
		"Notification shortcut and shortcut ID must match"
	}
	require(notification.locusId?.isNotBlank() != false) { "Locus ID must not be blank" }
	val bubbleShortcutId = notification.bubble?.shortcutId
	val notificationShortcutId = shortcutId ?: shortcut?.id
	require(notificationShortcutId == null || bubbleShortcutId == null || notificationShortcutId == bubbleShortcutId) {
		"Notification and bubble must use the same shortcut ID"
	}

	validateTarget(notification.open)
	validateTarget(notification.onDismiss)
	notification.fullScreenIntent?.target?.let {
		require(
			when (it) {
				is TokiTarget.Activity -> true
				is TokiTarget.Native -> Build.VERSION.SDK_INT < 31 || it.token.isActivity
				else -> false
			}
		) { "A full-screen notification requires an activity target" }
	}
	validateTarget(notification.bubble?.onDismiss)
	if (Build.VERSION.SDK_INT >= 26) {
		validateTarget(notification.tv?.open)
		validateTarget(notification.tv?.onDismiss)
	}
	if (Build.VERSION.SDK_INT >= 37) {
		validateTarget(notification.projected?.open)
	}
	if (Build.VERSION.SDK_INT >= 23) {
		notification.car?.unreadConversation?.let {
			validateTarget(it.onRead)
			it.reply?.let { reply ->
				validateTextInput(reply.input)
				validateTarget(reply.target, reply = true)
				validateHandlerTextInput(reply.target, reply.input)
			}
		}
	}
	validateActions(notification.actions)
	validateActions(notification.invisibleActions)
	notification.wearable?.let {
		validateActions(it.actions)
		val watchActions = it.actions.ifEmpty { notification.actions }
		require(it.primaryActionId == null || watchActions.any { action -> action.id == it.primaryActionId }) {
			"The primary wearable action ID must match an available action"
		}
	}
	notification.publicVersion?.let { validateNotification(it) }
}

private fun validateActions(actions: List<TokiAction>) {
	val automaticIds = mutableMapOf<String, Boolean>()
	for (action in actions) {
		val automatic = (action.target as? TokiTarget.Handler)?.actionType == action.id
		val previous = automaticIds.put(action.id, automatic)
		require(previous == null || previous && automatic) { "Duplicate action ID: ${action.id}" }
		validateAction(action)
	}
}

private fun validateAction(action: TokiAction) {
	require(action.id.isNotBlank()) { "Action ID must not be blank" }
	require(!action.isContextual || action.icon != null) { "Contextual actions require an icon" }
	val inputs = action.allInputs()
	val target = action.target
	validateHandlerTextInput(target, inputs.singleOrNull())
	val resultKeys = mutableSetOf<String>()
	for (input in inputs) {
		validateTextInput(input)
		require(resultKeys.add(input.resultKey)) { "Duplicate reply result key: ${input.resultKey}" }
	}
	validateTarget(target, reply = inputs.isNotEmpty())
}

private fun validateHandlerTextInput(target: TokiTarget, input: TokiTextInput?) {
	if (target is TokiTarget.Handler && target.kind == ActionHandlerKind.TextReply) {
		require(input?.resultKey == ACTION_REPLY_RESULT_KEY && !input.isDataOnly) {
			"A typed reply requires its original text input result key"
		}
	}
}

/**
 * Builds an editable AndroidX builder from this specification.
 * Framework-only fields, such as metric style and API 37 action hints, require [toAndroidNotification].
 */
public fun TokiNotification.toAndroidNotificationCompatBuilder(context: Context): NotificationCompat.Builder {
	validateNotification(this)
	return buildCompatBuilder(context, actionKey = null)
}

/** Builds an AndroidX notification with the identity used to route its typed actions. */
public fun TokiNotification.toAndroidNotificationCompatBuilder(
	context: Context,
	key: String,
	id: Int = DEFAULT_NOTIFICATION_ID,
): NotificationCompat.Builder {
	validateNotification(this)
	return NotificationActionIdentity(key = key, id = id).bind(this).buildCompatBuilder(context, actionKey = null)
}

internal fun TokiNotification.buildValidatedNotification(app: Context = TokiInitializer.appContext): Notification {
	val actionKey = nativeActionKey(actions)
	val semanticProgress = (style as? TokiProgressStyle)?.takeIf { Build.VERSION.SDK_INT >= 37 && it.hasSemanticStyles }
	val notification = buildCompatBuilder(app, actionKey, skipProgressStyle = semanticProgress != null).build()
	val suppressibleBubble = if (Build.VERSION.SDK_INT >= 31 && bubble?.suppressible == true) {
		notification.bubbleMetadata?.toSuppressibleBubble()
	}
	else {
		null
	}
	val nativeMetricStyle = if (Build.VERSION.SDK_INT >= 37) {
		(style as? TokiMetricStyle)?.toAndroidMetricStyle()
	}
	else {
		null
	}
	val result = if (Build.VERSION.SDK_INT >= 31 && (semanticProgress != null || suppressibleBubble != null || nativeMetricStyle != null)) {
		val nativeBuilder = Notification.Builder.recoverBuilder(app, notification)
		if (Build.VERSION.SDK_INT >= 37) {
			val nativeStyle = nativeMetricStyle ?: semanticProgress?.toAndroidProgressStyle(app)
			if (nativeStyle != null) {
				nativeBuilder.setStyle(nativeStyle)
			}
		}
		if (suppressibleBubble != null) {
			nativeBuilder.setBubbleMetadata(suppressibleBubble)
		}
		nativeBuilder.build()
	}
	else {
		notification
	}
	if (Build.VERSION.SDK_INT >= 26 && actionKey != null) {
		result.applyNativeActionOptions(actionKey, actions)
	}
	return result
}

private fun TokiNotification.buildCompatBuilder(
	app: Context,
	actionKey: String?,
	skipProgressStyle: Boolean = false,
): NotificationCompat.Builder {
	val shortcutBubble = bubble as? TokiShortcutBubble
	val progressStyle = style as? TokiProgressStyle
	val builder = NotificationCompat.Builder(app, channelId)
		.setSmallIcon(smallIcon, smallIconLevel ?: 0)
		.setContentTitle(title)
		.setContentText(text)
		.setOngoing(ongoing)
		.setLocalOnly(localOnly)
	if (foregroundServiceBehavior != TokiForegroundServiceBehavior.Default) {
		builder.setForegroundServiceBehavior(foregroundServiceBehavior.androidValue)
	}
	if (sortKey != null) {
		builder.setSortKey(sortKey)
	}
	if (extras != null) {
		builder.setExtras(Bundle(extras))
	}
	if (Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) {
		if (hasSummarizedContent != null) {
			// The marker is in the built notification's extras, separate from the builder's user extras.
			val nativeBuilder = Notification.Builder(app, channelId)
			val defaultKeys = nativeBuilder.build().extras.keySet().toSet()
			val summaryExtras = Bundle(nativeBuilder.setHasSummarizedContent(hasSummarizedContent).build().extras)
			defaultKeys.forEach(summaryExtras::remove)
			builder.addExtras(summaryExtras)
		}
	}
	if (requestPromotedOngoing != null) {
		builder.setRequestPromotedOngoing(requestPromotedOngoing)
	}
	if (shortCriticalText != null) {
		builder.setShortCriticalText(shortCriticalText)
	}
	if (shortcut != null) {
		builder.setShortcutInfo(shortcut)
	}
	else {
		val resolvedShortcutId = shortcutId ?: shortcutBubble?.shortcutId
		if (resolvedShortcutId != null) {
			builder.setShortcutId(resolvedShortcutId)
		}
	}
	if (locusId != null) {
		builder.setLocusId(LocusIdCompat(locusId))
	}
	people.forEach { builder.addPerson(it.toAndroidPersonCompat(app)) }
	if (Build.VERSION.SDK_INT >= 23) {
		if (smallIconOverride != null) {
			builder.setSmallIcon(smallIconOverride.toAndroidIconCompat(app))
		}
	}
	if (category != null) {
		builder.setCategory(category)
	}
	if (tickerText != null) {
		builder.setTicker(tickerText)
	}
	if (color != null) {
		builder.setColor(color)
	}
	if (subtext != null) {
		builder.setSubText(subtext)
	}
	if (contentInfo != null) {
		builder.setContentInfo(contentInfo)
	}
	if (number != null) {
		builder.setNumber(number)
	}
	if (time != null) {
		val countsDown = time.display == TokiTimeDisplay.CountDown && Build.VERSION.SDK_INT >= 24
		builder.setWhen(time.epochMillis)
			.setShowWhen(time.display != TokiTimeDisplay.Hidden)
			.setUsesChronometer(time.display == TokiTimeDisplay.CountUp || countsDown)
		if (Build.VERSION.SDK_INT >= 24 && countsDown) {
			builder.setChronometerCountDown(true)
		}
	}
	if (largeIcon != null) {
		if (Build.VERSION.SDK_INT >= 23) {
			builder.setLargeIcon(largeIcon.toAndroidIcon(app))
		}
		else {
			val bitmap = largeIcon.toAndroidLargeIconBitmap(app)
			if (bitmap != null) {
				builder.setLargeIcon(bitmap)
			}
		}
	}
	if (Build.VERSION.SDK_INT >= 26) {
		if (expiresAfter != null) {
			builder.setTimeoutAfter(expiresAfter.inWholeMilliseconds)
		}
		if (colorized != null) {
			builder.setColorized(colorized)
		}
		if (settingsText != null) {
			builder.setSettingsText(settingsText)
		}
		if (badgeIconType != null) {
			builder.setBadgeIconType(
				when (badgeIconType) {
					TokiBadgeIconType.None -> NotificationCompat.BADGE_ICON_NONE
					TokiBadgeIconType.Small -> NotificationCompat.BADGE_ICON_SMALL
					TokiBadgeIconType.Large -> NotificationCompat.BADGE_ICON_LARGE
				}
			)
		}
	}
	if (Build.VERSION.SDK_INT < 26) {
		builder.setPriority(
			when (priority) {
				TokiPriority.Min -> NotificationCompat.PRIORITY_MIN
				TokiPriority.Low -> NotificationCompat.PRIORITY_LOW
				TokiPriority.Default -> NotificationCompat.PRIORITY_DEFAULT
				TokiPriority.High -> NotificationCompat.PRIORITY_HIGH
				TokiPriority.Max -> NotificationCompat.PRIORITY_MAX
			}
		)
		legacyAlerts?.applyTo(builder)
	}
	if (open != null) {
		builder.setContentIntent(app.token(open))
	}
	if (onDismiss != null) {
		builder.setDeleteIntent(app.token(onDismiss))
	}
	if (fullScreenIntent != null) {
		builder.setFullScreenIntent(app.token(fullScreenIntent.target), fullScreenIntent.highPriority)
	}
	customViews?.applyToAndroidNotificationCompatBuilder(builder)
	if (Build.VERSION.SDK_INT >= 26) {
		if (tv != null) {
			builder.extend(
				NotificationCompat.TvExtender()
					.setChannelId(tv.channelId)
					.setContentIntent(tv.open?.let { app.token(it) })
					.setDeleteIntent(tv.onDismiss?.let { app.token(it) })
					.setSuppressShowOverApps(tv.suppressShowOverApps)
			)
		}
	}
	builder.addTokiActions(app, actions, actionKey)
	invisibleActions.forEach { builder.addInvisibleAction(it.buildAction(app, invisible = true)) }
	if (wearable != null) {
		builder.addExtras(buildWearableExtras(app, wearable))
	}
	if (Build.VERSION.SDK_INT >= 23) {
		if (car != null) {
			builder.addExtras(car.buildCarExtras(app, channelId))
		}
	}
	if (Build.VERSION.SDK_INT >= 37) {
		if (projected != null) {
			builder.addExtras(projected.toAndroidProjectedExtender(app).toExtras(app, channelId))
		}
	}
	if (Build.VERSION.SDK_INT >= 29) {
		if (allowSystemGeneratedContextualActions != null) {
			builder.setAllowSystemGeneratedContextualActions(allowSystemGeneratedContextualActions)
		}
	}
	if (Build.VERSION.SDK_INT >= 24 && remoteInputHistory.isNotEmpty()) {
		builder.setRemoteInputHistory(remoteInputHistory.toTypedArray())
	}
	style.template?.applyToAndroidNotificationCompatBuilder(app, builder)
	if (bubble is TokiBubble) {
		if (Build.VERSION.SDK_INT >= 29) {
			// System UI supplies launch information when opening the bubble.
			val flags = PendingIntent.FLAG_UPDATE_CURRENT or
				(if (Build.VERSION.SDK_INT >= 31) {
					PendingIntent.FLAG_MUTABLE
				}
				else {
					0
				})
			val intent = Intent(bubble.activityIntent).setIdentifier("toki.bubble/${bubble.shortcutId}")
			val activity = PendingIntent.getActivity(app, 0, intent, flags)
			builder.setShortcutId(bubble.shortcutId)
			val metadata = NotificationCompat.BubbleMetadata.Builder(activity, bubble.icon.toAndroidNotificationIconCompat(app))
			builder.setBubbleMetadata(
				metadata.build(
					context = app,
					heightDp = bubble.desiredHeightDp,
					heightResId = bubble.desiredHeightResId,
					autoExpand = bubble.autoExpand,
					suppressNotification = bubble.suppressNotification,
					onDismiss = bubble.onDismiss,
				)
			)
		}
	}
	if (Build.VERSION.SDK_INT >= 30) {
		if (shortcutBubble != null) {
			val metadata = NotificationCompat.BubbleMetadata.Builder(shortcutBubble.shortcutId)
			builder.setBubbleMetadata(
				metadata.build(
					context = app,
					heightDp = shortcutBubble.desiredHeightDp,
					heightResId = shortcutBubble.desiredHeightResId,
					autoExpand = shortcutBubble.autoExpand,
					suppressNotification = shortcutBubble.suppressNotification,
					onDismiss = shortcutBubble.onDismiss,
				)
			)
		}
	}
	builder.setAutoCancel(autoCancel)
	builder.setVisibility(
		when (visibility) {
			TokiVisibility.Public -> NotificationCompat.VISIBILITY_PUBLIC
			TokiVisibility.Private -> NotificationCompat.VISIBILITY_PRIVATE
			TokiVisibility.Secret -> NotificationCompat.VISIBILITY_SECRET
		}
	)
	if (publicVersion != null) {
		builder.setPublicVersion(publicVersion.buildValidatedNotification(app))
	}
	if (group != null) {
		builder.setGroup(group.key)
		builder.setGroupSummary(group.isSummary)
		builder.setGroupAlertBehavior(
			when (group.alertBehavior) {
				TokiGroupAlertBehavior.All -> NotificationCompat.GROUP_ALERT_ALL
				TokiGroupAlertBehavior.Summary -> NotificationCompat.GROUP_ALERT_SUMMARY
				TokiGroupAlertBehavior.Children -> NotificationCompat.GROUP_ALERT_CHILDREN
			},
		)
	}
	builder.setSilent(silent)
	builder.setOnlyAlertOnce(onlyAlertOnce)
	when (val indicator = (style as? TokiStyleWithProgress)?.progress ?: style as? TokiProgress) {
		is TokiProgress.Determinate -> builder.setProgress(indicator.max, indicator.value, false)
		TokiProgress.Indeterminate -> builder.setProgress(0, 0, true)
		null -> Unit
	}
	if (!skipProgressStyle) {
		if (progressStyle != null) {
			if (Build.VERSION.SDK_INT >= 36) {
				builder.setStyle(progressStyle.toAndroidProgressStyleCompat(app))
			}
			else {
				builder.setProgress(progressStyle.max, progressStyle.value ?: 0, progressStyle.value == null)
			}
		}
	}
	return builder
}

@RequiresApi(31)
internal fun Notification.BubbleMetadata.toSuppressibleBubble(): Notification.BubbleMetadata {
	val builder = shortcutId?.let { Notification.BubbleMetadata.Builder(it) }
		?: Notification.BubbleMetadata.Builder(requireNotNull(intent), requireNotNull(icon))
	if (desiredHeightResId == 0) {
		builder.setDesiredHeight(desiredHeight)
	}
	else {
		builder.setDesiredHeightResId(desiredHeightResId)
	}
	return builder.setDeleteIntent(deleteIntent)
		.setAutoExpandBubble(autoExpandBubble)
		.setSuppressNotification(isNotificationSuppressed)
		.setSuppressableBubble(true)
		.build()
}

private fun NotificationCompat.BubbleMetadata.Builder.build(
	context: Context,
	heightDp: Int,
	heightResId: Int?,
	autoExpand: Boolean,
	suppressNotification: Boolean,
	onDismiss: TokiTarget?,
): NotificationCompat.BubbleMetadata {
	setAutoExpandBubble(autoExpand)
	setSuppressNotification(suppressNotification)
	if (heightResId == null) {
		setDesiredHeight(heightDp)
	}
	else {
		setDesiredHeightResId(heightResId)
	}
	if (onDismiss != null) {
		setDeleteIntent(context.token(onDismiss))
	}
	return build()
}

private fun TokiLegacyAlerts.applyTo(builder: NotificationCompat.Builder) {
	if (sound != null) {
		if (audioStreamType == null) {
			builder.setSound(sound)
		}
		else {
			builder.setSound(sound, audioStreamType)
		}
	}
	if (vibrationTimingsMillis != null) {
		builder.setVibrate(vibrationTimingsMillis.toLongArray())
	}
	if (lights != null) {
		builder.setLights(lights.color, lights.onMillis, lights.offMillis)
	}
	if (defaults.isNotEmpty()) {
		val flags = defaults.fold(0) { accumulated, alert ->
			accumulated or when (alert) {
				TokiAlertDefault.Sound -> NotificationCompat.DEFAULT_SOUND
				TokiAlertDefault.Vibration -> NotificationCompat.DEFAULT_VIBRATE
				TokiAlertDefault.Lights -> NotificationCompat.DEFAULT_LIGHTS
			}
		}
		builder.setDefaults(flags)
	}
}

private fun TokiAction.allInputs(): List<TokiTextInput> = input?.let { listOf(it) + inputs } ?: inputs

private fun TokiNotification.buildWearableExtras(context: Context, options: TokiWearableOptions): Bundle {
	val extension = Notification.WearableExtender()
		.setContentIntentAvailableOffline(options.contentIntentAvailableOffline)
		.setStartScrollBottom(options.startScrollAtBottom)
	if (options.primaryActionId != null) {
		extension.setContentAction(options.actions.ifEmpty { actions }.indexOfFirst { it.id == options.primaryActionId })
	}
	if (Build.VERSION.SDK_INT >= 24) {
		extension.setHintContentIntentLaunchesActivity(options.contentIntentLaunchesActivity)
		extension.setDismissalId(options.dismissalId)
	}
	if (Build.VERSION.SDK_INT >= 26) {
		extension.setBridgeTag(options.bridgeTag)
	}
	if (options.actions.isNotEmpty()) {
		// The compat wearable extender drops some action flags and data-only inputs during conversion.
		// Build the same native actions as the main notification and let Android encode them.
		val actionBuilder = NotificationCompat.Builder(context, channelId)
		val actionIds = nativeActionKey(options.actions)
		actionBuilder.addTokiActions(context, options.actions, actionIds)
		val actionNotification = actionBuilder.build()
		if (Build.VERSION.SDK_INT >= 26 && actionIds != null) {
			actionNotification.applyNativeActionOptions(actionIds, options.actions)
		}
		extension.addActions(actionNotification.actions.toList())
	}
	return extension.toExtras(context, channelId)
}

@RequiresApi(23)
private fun TokiCarOptions.buildCarExtras(context: Context, channelId: String): Bundle {
	val extension = Notification.CarExtender()
	if (color != null) {
		extension.setColor(color)
	}
	if (largeIcon != null) {
		extension.setLargeIcon(largeIcon)
	}
	val conversation = unreadConversation
	if (conversation != null) {
		val builder = Notification.CarExtender.Builder(conversation.participant)
			.setLatestTimestamp(conversation.latestTimestampMillis)
		conversation.messages.forEach(builder::addMessage)
		if (conversation.onRead != null) {
			builder.setReadPendingIntent(context.token(conversation.onRead))
		}
		val reply = conversation.reply
		if (reply != null) {
			builder.setReplyAction(context.token(reply.target, reply = true), reply.input.toAndroidRemoteInput())
		}
		extension.setUnreadConversation(builder.build())
	}
	return extension.toExtras(context, channelId)
}

@Suppress("DEPRECATION")
private fun Notification.Extender.toExtras(context: Context, channelId: String): Bundle {
	val builder = if (Build.VERSION.SDK_INT >= 26) {
		Notification.Builder(context, channelId)
	}
	else {
		Notification.Builder(context)
	}
	return extend(builder).extras
}

/**
 * Builds a visible button using the identity it would have inside the keyed notification.
 * [occurrence] is its zero-based position among buttons with the same action ID.
 */
public fun TokiAction.toAndroidAction(context: Context, key: String, id: Int = DEFAULT_NOTIFICATION_ID, occurrence: Int = 0): Notification.Action =
	NotificationActionIdentity(key = key, id = id).bindButton(button = this, occurrence = occurrence).toAndroidAction(context)

/** AndroidX equivalent of the keyed framework action conversion. */
public fun TokiAction.toAndroidActionCompat(context: Context, key: String, id: Int = DEFAULT_NOTIFICATION_ID, occurrence: Int = 0): NotificationCompat.Action =
	NotificationActionIdentity(key = key, id = id).bindButton(button = this, occurrence = occurrence).toAndroidActionCompat(context)

/** Converts an action for use with an AndroidX notification builder. */
public fun TokiAction.toAndroidActionCompat(context: Context): NotificationCompat.Action =
	toAndroidActionCompatBuilder(context).build()

/** Converts an action into an editable AndroidX builder. */
public fun TokiAction.toAndroidActionCompatBuilder(context: Context): NotificationCompat.Action.Builder {
	validateAction(this)
	return buildActionCompatBuilder(context, invisible = false)
}

/** Converts an action for use with a framework notification builder. */
public fun TokiAction.toAndroidAction(context: Context): Notification.Action {
	val action = NotificationCompat.Builder(context, "")
		.addAction(toAndroidActionCompat(context))
		.build().actions.single()
	return if (Build.VERSION.SDK_INT >= 26) {
		action.withNativeOptions(this)
	}
	else {
		action
	}
}

private fun TokiAction.buildAction(context: Context, invisible: Boolean = false): NotificationCompat.Action =
	buildActionCompatBuilder(context, invisible).build()

private fun TokiAction.buildActionCompatBuilder(context: Context, invisible: Boolean): NotificationCompat.Action.Builder {
	val inputs = allInputs()
	val compatIcon = icon?.toAndroidIconCompat(context)
	require(!invisible || compatIcon == null || compatIcon.type == IconCompat.TYPE_RESOURCE) {
		"Invisible actions require a resource icon"
	}
	val pending = context.token(target, reply = inputs.isNotEmpty())
	val button = NotificationCompat.Action.Builder(compatIcon?.resolveAdaptiveUri(context), label, pending)
		.setSemanticAction(semanticAction.compatValue)
		.setAllowGeneratedReplies(allowGeneratedReplies)
		.setContextual(isContextual)
		.setAuthenticationRequired(authenticationRequired)
		.setShowsUserInterface(showsUserInterface)
	if (extras != null) {
		button.addExtras(extras)
	}
	if (wearable != null) {
		button.extend(
			NotificationCompat.Action.WearableExtender()
				.setAvailableOffline(wearable.availableOffline)
				.setHintDisplayActionInline(wearable.displayInline)
				.setHintLaunchesActivity(wearable.launchesActivity)
		)
	}
	inputs.forEach { button.addRemoteInput(it.toAndroidRemoteInputCompat()) }
	return button
}

private val TokiSemanticAction.requiresApi37: Boolean
	get() = this == TokiSemanticAction.Play || this == TokiSemanticAction.Pause || this == TokiSemanticAction.Stop

private val TokiSemanticAction.compatValue: Int
	get() = if (requiresApi37) {
		TokiSemanticAction.None.value
	}
	else {
		value
	}

private fun TokiAction.needsNativeOptions(): Boolean =
	(Build.VERSION.SDK_INT >= 26 && allInputs().any { it.isDataOnly }) ||
		(Build.VERSION.SDK_INT >= 37 && (emphasisHint != null || styleHint != null || semanticAction.requiresApi37))

private fun nativeActionKey(specs: List<TokiAction>): String? {
	return if (specs.any { it.needsNativeOptions() }) {
		generateSequence("com.elianfabian.toki.actionIndex") { "$it." }
			.first { candidate -> specs.none { it.extras?.containsKey(candidate) == true } }
	}
	else {
		null
	}
}

private fun NotificationCompat.Builder.addTokiActions(context: Context, specs: List<TokiAction>, key: String?) {
	specs.forEachIndexed { index, spec ->
		val action = spec.buildAction(context)
		if (key != null && spec.needsNativeOptions()) {
			action.extras.putInt(key, index)
		}
		addAction(action)
	}
}

@RequiresApi(26)
private fun Notification.applyNativeActionOptions(key: String, specs: List<TokiAction>) {
	val builtActions = actions ?: return
	// CallStyle can insert, reorder or drop actions. Use the marker from the action's own extras.
	builtActions.forEachIndexed { index, action ->
		val spec = specs.getOrNull(action.extras.getInt(key, -1)) ?: return@forEachIndexed
		action.extras.remove(key)
		builtActions[index] = action.withNativeOptions(spec)
	}
}

@RequiresApi(26)
private fun Notification.Action.withNativeOptions(spec: TokiAction): Notification.Action {
	// AndroidX Core 1.17 omits data-only inputs and API 37 action hints.
	if (!spec.needsNativeOptions()) {
		return this
	}
	val dataInputs = spec.allInputs().filter { it.isDataOnly }
	val existing = dataOnlyRemoteInputs.orEmpty()
	val existingKeys = existing.map { it.resultKey }.toSet()
	val missing = dataInputs.filter { it.resultKey !in existingKeys }
	val builder = toAndroidActionBuilder()
	if (Build.VERSION.SDK_INT >= 37) {
		builder.applyAndroid37Options(spec)
	}
	missing.forEach { builder.addRemoteInput(it.toAndroidRemoteInput()) }
	return builder.build()
}

@RequiresApi(37)
@SuppressLint("WrongConstant") // Each value is defined by the corresponding Android action constants.
private fun Notification.Action.Builder.applyAndroid37Options(spec: TokiAction) {
	if (spec.emphasisHint != null) {
		setEmphasisHint(spec.emphasisHint.value)
	}
	if (spec.styleHint != null) {
		setStyleHint(spec.styleHint.value)
	}
	if (spec.semanticAction.requiresApi37) {
		setSemanticAction(spec.semanticAction.value)
	}
}
