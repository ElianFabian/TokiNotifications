package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat

/** An action recovered from a notification. Disabled native actions may lack a target. */
public class TokiActionSnapshot internal constructor(
    private val action: NotificationCompat.Action,
    public val inputs: List<TokiTextInput>,
) {
    public val label: CharSequence? = action.title
    public val pendingIntent: PendingIntent? = action.actionIntent
    public val icon: TokiIcon? = action.iconCompat?.let { TokiIcon.fromAndroidXIcon(icon = it) }
    public val semanticAction: TokiSemanticAction? = TokiSemanticAction.entries.firstOrNull { it.value == action.semanticAction }
    public val allowGeneratedReplies: Boolean = action.allowGeneratedReplies
    public val isContextual: Boolean = action.isContextual
    public val authenticationRequired: Boolean = action.isAuthenticationRequired
    public val showsUserInterface: Boolean = action.showsUserInterface
    public val extras: Bundle get() = Bundle(action.extras)
}

/** Reads visible actions, including native data-only inputs from API 26. */
public fun Notification.getTokiActions(): List<TokiActionSnapshot> = (0 until NotificationCompat.getActionCount(this)).mapNotNull { index ->
    val action = NotificationCompat.getAction(this, index) ?: return@mapNotNull null
    val nativeData = if (Build.VERSION.SDK_INT >= 26) {
        actions?.getOrNull(index)?.dataOnlyRemoteInputs.orEmpty().map { it.toTokiDataInput() }
    } else emptyList()
    action.toSnapshot(nativeData)
}

/** Reads actions stored for surfaces such as Android Auto. */
public fun Notification.getTokiInvisibleActions(): List<TokiActionSnapshot> =
    NotificationCompat.getInvisibleActions(this).map { it.toSnapshot(emptyList()) }

private fun NotificationCompat.Action.toSnapshot(nativeData: List<TokiTextInput>): TokiActionSnapshot {
    val text = remoteInputs.orEmpty().map { it.toTokiTextInput() }
    val data = dataOnlyRemoteInputs.orEmpty().map { it.toTokiTextInput() }
    return TokiActionSnapshot(action = this, inputs = (text + nativeData + data).distinctBy { it.resultKey })
}
