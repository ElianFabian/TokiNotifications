package com.elianfabian.toki.consumer

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.annotation.Keep
import androidx.core.content.IntentCompat
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiAction
import com.elianfabian.toki.TokiChannel
import com.elianfabian.toki.TokiCommandHandler
import com.elianfabian.toki.TokiNotification
import com.elianfabian.toki.TokiTarget
import com.elianfabian.toki.extensions.openAppNotificationSettings
import com.elianfabian.toki.listener.notificationListener
import kotlinx.parcelize.Parcelize

// The payload class name and parcel layout are part of this app's cross-version contract.
@Keep
@Parcelize
internal data class UpgradeCommand(val run: String) : Parcelable

internal class UpgradeHandler : TokiCommandHandler<UpgradeCommand> {
	override suspend fun onNotificationAction(context: Context, action: UpgradeCommand) {
		Toki.getInstance().post(key = "received-${action.run}-v${BuildConfig.VERSION_CODE}", notification = notice(title = "Received"))
	}
}

private fun notice(title: String): TokiNotification =
	TokiNotification(channelId = "upgrade", smallIcon = android.R.drawable.ic_dialog_info, title = title)

private const val CONSUMER = "com.elianfabian.toki.consumer"
private const val HOLDER = "$CONSUMER.holder"

public class UpgradeActivity : Activity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		val toki = Toki.getInstance()
		val run = requireNotNull(intent.getStringExtra("run"))
		val key = "posted-$run-v1"
		when (intent.action) {
			"POST" -> {
				check(BuildConfig.VERSION_CODE == 1)
				toki.registerChannel(TokiChannel(id = "upgrade", name = "Upgrade"))
				val action = TokiAction.action(label = "Confirm", target = TokiTarget.typedAction(handler = UpgradeHandler::class, action = UpgradeCommand(run = run)))
				toki.post(key = key, notification = notice(title = "Before upgrade").copy(actions = listOf(action)))
			}
			"SHARE" -> {
				check(packageName == CONSUMER && BuildConfig.VERSION_CODE == 1)
				val token = activeToken(key)
				startActivity(
					Intent("HOLD").setClassName(HOLDER, UpgradeActivity::class.java.name)
						.putExtra("run", run).putExtra("token", token)
				)
			}
			"HOLD" -> {
				check(packageName == HOLDER) { "Expected token holder, got $packageName" }
				val token = requireNotNull(IntentCompat.getParcelableExtra(intent, "token", PendingIntent::class.java))
				check(token.creatorPackage == CONSUMER) { "Unexpected token creator: ${token.creatorPackage}" }
				toki.registerChannel(TokiChannel(id = "upgrade", name = "Upgrade"))
				val action = TokiAction(id = "deliver", label = "Deliver", target = TokiTarget.pendingIntent(token = token))
				toki.post(key = "held-$run", notification = notice(title = "Held by another app").copy(actions = listOf(action)))
			}
			"DELIVER" -> {
				check(packageName == HOLDER) { "Expected token holder, got $packageName" }
				activeToken("held-$run").send()
			}
			"SETTINGS" -> toki.openAppNotificationSettings()
			"LISTENER" -> title = toki.notificationListener.status.value.name
		}
		finish()
	}

	private fun activeToken(tag: String): PendingIntent {
		val active = Toki.getInstance().getActiveNotifications() as Toki.ActiveNotifications.Available
		return active.entries.single { it.tag == tag }.notification.actions.single().actionIntent
	}
}
