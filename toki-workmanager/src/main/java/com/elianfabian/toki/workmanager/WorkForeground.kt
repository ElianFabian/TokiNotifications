// TokiForegroundWorkNotifications is hidden from apps and shared only with this module.
@file:Suppress("DEPRECATION_ERROR")

package com.elianfabian.toki.workmanager

import android.os.Build
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import com.elianfabian.toki.Toki
import com.elianfabian.toki.TokiForegroundWorkNotifications
import com.elianfabian.toki.TokiNotification
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Promotes or updates a running [worker] from CoroutineWorker.doWork using its WorkRequest ID.
 * Register the notification channel and declare [foregroundServiceType] on WorkManager's service.
 * WorkManager controls the service and visible notification. Toki retains the assigned ID through
 * retries and removes its mapping after the request finishes. IDs are never reassigned.
 * On API 23+, Toki restores a missing notification when WorkManager hands the foreground service
 * from one worker using this integration to another in the same process.
 */
public suspend fun Toki.setForeground(worker: CoroutineWorker, notification: TokiNotification, foregroundServiceType: Int) {
	val workManager = WorkManager.getInstance(worker.applicationContext)
	val store = TokiForegroundWorkNotifications.getInstance(context = worker.applicationContext)
	val prepared = withContext(Dispatchers.IO) {
		val prepared = store.prepare(workId = worker.id, notification = notification)
		FinishedWorkCleanup.observe(workManager = workManager, store = store, workId = worker.id, id = prepared.id)
		prepared
	}
	val info = ForegroundInfo(prepared.id, prepared.notification, foregroundServiceType)
	if (Build.VERSION.SDK_INT >= 23) {
		ForegroundWorkHandoff.publish(toki = this, workManager = workManager, worker = worker, info = info)
	}
	else {
		worker.setForeground(info)
	}
}

private object FinishedWorkCleanup {
	private const val TAG = "TokiWorkManager"
	private val scope = CoroutineScope(context = SupervisorJob() + Dispatchers.IO)
	private val observed = mutableSetOf<Pair<UUID, Int>>()
	private var restoring = false

	fun observe(workManager: WorkManager, store: TokiForegroundWorkNotifications, workId: UUID, id: Int) {
		watch(workManager, store, workId, id)
		synchronized(observed) {
			if (restoring) {
				return
			}
			restoring = true
		}
		scope.launch {
			try {
				store.assignments().forEach { (savedWorkId, savedId) ->
					watch(workManager, store, savedWorkId, savedId)
				}
			}
			catch (failure: RuntimeException) {
				synchronized(observed) { restoring = false }
				report(failure)
			}
		}
	}

	private fun watch(workManager: WorkManager, store: TokiForegroundWorkNotifications, workId: UUID, id: Int) {
		val assignment = workId to id
		synchronized(observed) {
			if (!observed.add(assignment)) {
				return
			}
		}
		scope.launch {
			try {
				// These IDs were obtained from running workers. Missing WorkInfo means history was pruned.
				workManager.getWorkInfoByIdFlow(workId).first { info -> info == null || info.state.isFinished }
				store.forget(workId = workId, id = id)
			}
			catch (failure: RuntimeException) {
				synchronized(observed) { restoring = false }
				report(failure)
			}
			finally {
				synchronized(observed) { observed.remove(assignment) }
			}
		}
	}

	private fun report(failure: RuntimeException) {
		if (failure is CancellationException) {
			throw failure
		}
		Log.w(TAG, "Could not clean up foreground notification IDs", failure)
	}
}
