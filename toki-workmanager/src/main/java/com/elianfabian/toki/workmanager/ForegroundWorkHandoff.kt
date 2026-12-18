package com.elianfabian.toki.workmanager

import android.app.Notification
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.elianfabian.toki.Toki
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

/** Tracks the same promotion order as WorkManager's SystemForegroundDispatcher in this process. */
@RequiresApi(23)
internal object ForegroundWorkHandoff {
	private class Run(val toki: Toki, val worker: CoroutineWorker, var info: ForegroundInfo)

	private val scope = CoroutineScope(context = SupervisorJob() + Dispatchers.IO)
	private val mutex = Mutex()
	private val active = linkedMapOf<UUID, Run>()
	private var owner: Run? = null

	suspend fun publish(toki: Toki, workManager: WorkManager, worker: CoroutineWorker, info: ForegroundInfo) {
		mutex.withLock {
			worker.setForeground(info)
			val existing = active[worker.id]
			if (existing?.worker === worker) {
				existing.info = info
				return
			}
			if (existing != null) retire(workManager, existing)
			val run = Run(toki = toki, worker = worker, info = info)
			active[worker.id] = run
			if (owner == null) owner = run
			scope.launch {
				try {
					workManager.getWorkInfoByIdFlow(worker.id).first { it?.state != WorkInfo.State.RUNNING || worker.isStopped }
				}
				catch (failure: CancellationException) {
					throw failure
				}
				catch (failure: RuntimeException) {
					Log.w("TokiWorkManager", "Could not observe foreground work", failure)
				}
				finally {
					mutex.withLock { retire(workManager, run) }
				}
			}
		}
	}

	// Called with the mutex held. WorkManager promotes the last remaining entry when the owner leaves.
	private fun retire(workManager: WorkManager, run: Run) {
		if (active[run.worker.id] !== run) return
		active.remove(run.worker.id)
		if (owner !== run) return
		val next = active.values.lastOrNull()
		owner = next
		if (next != null) scope.launch {
			try {
				restoreAfterHandoff(workManager, run.info.notificationId, next)
			}
			catch (failure: CancellationException) {
				throw failure
			}
			catch (failure: RuntimeException) {
				Log.w("TokiWorkManager", "Could not restore a foreground work notification", failure)
			}
		}
	}

	private suspend fun restoreAfterHandoff(workManager: WorkManager, previousId: Int, next: Run) {
		// The database transition precedes the dispatcher. Wait for Android to retire the old ID.
		// A posted foreground entry can briefly appear while WorkManager's cancel is still queued.
		var foregroundSeen = false
		withTimeoutOrNull(5_000L) {
			while (true) {
				delay(100L)
				mutex.withLock {
					if (owner !== next || next.worker.isStopped) return@withTimeoutOrNull
					val snapshot = next.toki.getActiveNotifications() as? Toki.ActiveNotifications.Available ?: return@withLock
					val visible = snapshot.entries.filter { it.tag == null }
					if (visible.any { it.id == previousId }) return@withLock
					val survivor = visible.firstOrNull { it.id == next.info.notificationId }
					if (survivor == null) {
						if (workManager.getWorkInfoByIdFlow(next.worker.id).first()?.state == WorkInfo.State.RUNNING) {
							next.worker.setForeground(next.info)
						}
						return@withTimeoutOrNull
					}
					val isForeground = survivor.notification.flags and Notification.FLAG_FOREGROUND_SERVICE != 0
					if (isForeground && foregroundSeen) return@withTimeoutOrNull
					foregroundSeen = isForeground
				}
			}
		}
	}
}
