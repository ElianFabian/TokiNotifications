package com.elianfabian.toki.listener

import android.service.notification.NotificationListenerService.RankingMap
import androidx.annotation.MainThread
import com.elianfabian.toki.TokiStatusBarNotification
import com.elianfabian.toki.listener.TokiNotificationListener.Status
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal val notificationListenerStore = NotificationListenerStore()

internal class NotificationListenerStore : TokiNotificationListener {
	private data class Snapshot(
		val status: Status,
		val entries: List<TokiStatusBarNotification>? = null,
		val rankedEntries: List<TokiRankedNotification>? = null,
	)

	private val current = MutableStateFlow(Snapshot(status = Status.Disconnected))
	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

	override val status: StateFlow<Status> =
		current.map { it.status }.stateIn(scope, SharingStarted.Eagerly, initialValue = current.value.status)
	override val activeNotifications: StateFlow<List<TokiStatusBarNotification>?> =
		current.map { it.entries }.stateIn(scope, SharingStarted.Eagerly, initialValue = null)
	override val rankedNotifications: StateFlow<List<TokiRankedNotification>?> =
		current.map { it.rankedEntries }.stateIn(scope, SharingStarted.Eagerly, initialValue = null)

	val canReadNotifications: Boolean
		get() = current.value.status != Status.AccessRequired

	@MainThread
	fun refreshAccess(granted: Boolean) {
		if (!granted) {
			current.value = Snapshot(status = Status.AccessRequired)
		}
		else if (!canReadNotifications) {
			current.value = Snapshot(status = Status.Disconnected)
		}
	}

	@MainThread
	fun publish(entries: List<TokiStatusBarNotification>, ranking: RankingMap?) {
		current.value = Snapshot(status = Status.Connected, entries = entries, rankedEntries = ranking.rankNotifications(entries))
	}

	@MainThread
	fun updateRanking(ranking: RankingMap?) {
		val snapshot = current.value
		val entries = snapshot.entries ?: return
		current.value = snapshot.copy(rankedEntries = ranking.rankNotifications(entries))
	}

	@MainThread
	fun disconnect(granted: Boolean) {
		current.value = Snapshot(
			status = if (granted) {
				Status.Disconnected
			}
			else {
				Status.AccessRequired
			}
		)
	}
}
