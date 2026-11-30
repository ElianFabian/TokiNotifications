package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat

/** Returns the Android notification represented by this value. Register the channel separately before posting on API 26+. */
public fun TokiNotification.toAndroidNotification(): Notification {
    validateForBuild()
    return buildValidatedNotification()
}

internal fun TokiNotification.validateForBuild() {
    require(channelId.isNotBlank()) { "Channel ID must not be blank" }
    require(smallIcon != 0) { "A small icon resource is required" }

    open?.validate()
    onDismiss?.validate()
    validateActions(actions)
    validateActions(invisibleActions)
    publicVersion?.validateForBuild()
}

private fun validateActions(actions: List<TokiAction>) {
    val actionIds = mutableSetOf<String>()
    for (action in actions) {
        require(action.id.isNotBlank()) { "Action ID must not be blank" }
        require(actionIds.add(action.id)) { "Duplicate action ID: ${action.id}" }
        require(!action.isContextual || action.icon != null) { "Contextual actions require an icon" }
        val inputs = action.allInputs()
        val resultKeys = mutableSetOf<String>()
        for (input in inputs) {
            validateTextInput(input)
            require(resultKeys.add(input.resultKey)) { "Duplicate reply result key: ${input.resultKey}" }
        }
        action.target.validate(reply = inputs.isNotEmpty())
    }
}

internal fun TokiNotification.buildValidatedNotification(): Notification {
    val app = TokiInitializer.appContext
    val builder = NotificationCompat.Builder(app, channelId)
        .setSmallIcon(smallIcon, smallIconLevel ?: 0)
        .setContentTitle(title)
        .setContentText(text)
        .setOngoing(ongoing)
        .setLocalOnly(localOnly)
    sortKey?.let(builder::setSortKey)
    extras?.let { builder.setExtras(Bundle(it)) }
    if (Build.VERSION.SDK_INT >= 23) {
        smallIconOverride?.let { builder.setSmallIcon(it.toAndroidIconCompat(app)) }
    }
    category?.let(builder::setCategory)
    color?.let(builder::setColor)
    subtext?.let(builder::setSubText)
    contentInfo?.let(builder::setContentInfo)
    number?.let(builder::setNumber)
    time?.let { time ->
        val countsDown = time.display == TokiTimeDisplay.CountDown && Build.VERSION.SDK_INT >= 24
        builder.setWhen(time.epochMillis)
            .setShowWhen(time.display != TokiTimeDisplay.Hidden)
            .setUsesChronometer(time.display == TokiTimeDisplay.CountUp || countsDown)
        if (Build.VERSION.SDK_INT >= 24 && countsDown) builder.setChronometerCountDown(true)
    }
    largeIcon?.let { icon ->
        if (Build.VERSION.SDK_INT >= 23) builder.setLargeIcon(icon.toAndroidIcon(app))
        else icon.loadBitmap(app)?.let(builder::setLargeIcon)
    }
    if (Build.VERSION.SDK_INT >= 26) {
        expiresAfter?.let { builder.setTimeoutAfter(it.inWholeMilliseconds) }
        colorized?.let(builder::setColorized)
        settingsText?.let(builder::setSettingsText)
        badgeIconType?.let {
            builder.setBadgeIconType(when (it) {
                TokiBadgeIconType.None -> NotificationCompat.BADGE_ICON_NONE
                TokiBadgeIconType.Small -> NotificationCompat.BADGE_ICON_SMALL
                TokiBadgeIconType.Large -> NotificationCompat.BADGE_ICON_LARGE
            })
        }
    }
    if (Build.VERSION.SDK_INT < 26) {
        builder.setPriority(when (priority) {
            TokiPriority.Min -> NotificationCompat.PRIORITY_MIN
            TokiPriority.Low -> NotificationCompat.PRIORITY_LOW
            TokiPriority.Default -> NotificationCompat.PRIORITY_DEFAULT
            TokiPriority.High -> NotificationCompat.PRIORITY_HIGH
            TokiPriority.Max -> NotificationCompat.PRIORITY_MAX
        })
    }
    open?.let { builder.setContentIntent(app.token(it)) }
    onDismiss?.let { builder.setDeleteIntent(app.token(it)) }
    actions.forEach { builder.addAction(it.buildAction(app)) }
    invisibleActions.forEach { builder.addInvisibleAction(it.buildAction(app, invisible = true)) }
    if (Build.VERSION.SDK_INT >= 29) {
        allowSystemGeneratedContextualActions?.let(builder::setAllowSystemGeneratedContextualActions)
    }
    if (Build.VERSION.SDK_INT >= 24 && remoteInputHistory.isNotEmpty()) {
        builder.setRemoteInputHistory(remoteInputHistory.toTypedArray())
    }
    style?.let { builder.setStyle(it.toAndroidStyleCompat(app)) }
    bubble?.let {
        if (Build.VERSION.SDK_INT >= 29) {
            // System UI supplies launch information when opening the bubble.
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
            val intent = Intent(it.activityIntent).setIdentifier("toki.bubble/${it.shortcutId}")
            val activity = PendingIntent.getActivity(app, 0, intent, flags)
            builder.setShortcutId(it.shortcutId)
            builder.setBubbleMetadata(
                NotificationCompat.BubbleMetadata.Builder(activity, it.icon.toAndroidNotificationIconCompat(app))
                    .setDesiredHeight(it.desiredHeightDp)
                    .setAutoExpandBubble(it.autoExpand)
                    .setSuppressNotification(it.suppressNotification)
                    .build(),
            )
        }
    }
    builder.setAutoCancel(autoCancel)
    builder.setVisibility(when (visibility) {
        TokiVisibility.Public -> NotificationCompat.VISIBILITY_PUBLIC
        TokiVisibility.Private -> NotificationCompat.VISIBILITY_PRIVATE
        TokiVisibility.Secret -> NotificationCompat.VISIBILITY_SECRET
    })
    publicVersion?.let { builder.setPublicVersion(it.buildValidatedNotification()) }
    groupKey?.let { builder.setGroup(it) }
    builder.setGroupSummary(groupSummary)
    builder.setGroupAlertBehavior(when (groupAlertBehavior) {
        TokiGroupAlertBehavior.All -> NotificationCompat.GROUP_ALERT_ALL
        TokiGroupAlertBehavior.Summary -> NotificationCompat.GROUP_ALERT_SUMMARY
        TokiGroupAlertBehavior.Children -> NotificationCompat.GROUP_ALERT_CHILDREN
    })
    builder.setSilent(silent)
    builder.setOnlyAlertOnce(onlyAlertOnce)
    when (val indicator = progress) {
        is TokiProgress.Determinate -> builder.setProgress(indicator.max, indicator.value, false)
        TokiProgress.Indeterminate -> builder.setProgress(0, 0, true)
        null -> Unit
    }
    return builder.build().also { notification ->
        if (Build.VERSION.SDK_INT >= 26) notification.restoreDataOnlyInputs(actions)
    }
}

private fun TokiAction.allInputs(): List<TokiTextInput> = input?.let { listOf(it) + inputs } ?: inputs

private fun TokiAction.buildAction(context: Context, invisible: Boolean = false): NotificationCompat.Action {
    val inputs = allInputs()
    val compatIcon = icon?.toAndroidIconCompat(context)
    require(!invisible || compatIcon == null || compatIcon.type == IconCompat.TYPE_RESOURCE) {
        "Invisible actions require a resource icon"
    }
    val pending = context.token(target, reply = inputs.isNotEmpty())
    val button = NotificationCompat.Action.Builder(compatIcon?.resolveAdaptiveUri(context), label, pending)
        .setSemanticAction(semanticAction.value)
        .setAllowGeneratedReplies(allowGeneratedReplies)
        .setContextual(isContextual)
        .setAuthenticationRequired(authenticationRequired)
        .setShowsUserInterface(showsUserInterface)
    extras?.let(button::addExtras)
    inputs.forEach { button.addRemoteInput(it.toAndroidRemoteInputCompat()) }
    return button.build()
}

@RequiresApi(26)
private fun Notification.restoreDataOnlyInputs(specs: List<TokiAction>) {
    val builtActions = actions ?: return
    // AndroidX Core 1.17 forwards text inputs to the native builder and omits data-only inputs.
    specs.forEachIndexed { index, spec ->
        val dataInputs = spec.allInputs().filter { it.isDataOnly }
        if (dataInputs.isEmpty()) return@forEachIndexed
        val action = builtActions[index]
        val existing = action.dataOnlyRemoteInputs.orEmpty().map { it.resultKey }.toSet()
        val missing = dataInputs.filter { it.resultKey !in existing }
        if (missing.isNotEmpty()) {
            val builder = Notification.Action.Builder(action)
            missing.forEach { builder.addRemoteInput(it.toAndroidDataInput()) }
            builtActions[index] = builder.build()
        }
    }
}

private fun TokiTarget.validate(reply: Boolean = false) {
    if (this is TokiTarget.Service && foreground) {
        require(Build.VERSION.SDK_INT >= 26) { "Foreground service targets require API 26" }
    }
    if (reply) {
        when (this) {
            is TokiTarget.Native -> require(Build.VERSION.SDK_INT < 31 || !token.isImmutable) {
                "Direct reply requires a mutable PendingIntent"
            }
            else -> require(this is TokiTarget.Broadcast && intent.component != null) {
                "Direct reply requires an explicit broadcast receiver"
            }
        }
    }
}

private fun Context.token(target: TokiTarget, reply: Boolean = false): PendingIntent {
    val mutability = when {
        reply && Build.VERSION.SDK_INT >= 31 -> PendingIntent.FLAG_MUTABLE
        !reply && Build.VERSION.SDK_INT >= 23 -> PendingIntent.FLAG_IMMUTABLE
        else -> 0
    }
    val flags = PendingIntent.FLAG_UPDATE_CURRENT or mutability
    return when (target) {
        is TokiTarget.Activity -> if (target.intents.size == 1) {
            PendingIntent.getActivity(this, target.requestCode, target.intents.single(), flags, target.options)
        } else {
            PendingIntent.getActivities(this, target.requestCode, target.intents.toTypedArray(), flags, target.options)
        }
        is TokiTarget.Broadcast -> PendingIntent.getBroadcast(this, target.requestCode, target.intent, flags)
        is TokiTarget.Service -> if (target.foreground && Build.VERSION.SDK_INT >= 26) {
            PendingIntent.getForegroundService(this, target.requestCode, target.intent, flags)
        } else {
            PendingIntent.getService(this, target.requestCode, target.intent, flags)
        }
        is TokiTarget.Native -> target.token
    }
}
