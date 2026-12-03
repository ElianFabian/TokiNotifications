package com.elianfabian.toki.sample

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

internal const val EVENTS = "events"

internal fun Context.history(): SharedPreferences =
	getSharedPreferences("sample", Context.MODE_PRIVATE)

internal class SampleHistory(private val preferences: SharedPreferences) {
	fun observeEvents(): Flow<String> {
		return callbackFlow {
			fun publish() {
				trySend(preferences.getString(EVENTS, "").orEmpty())
			}

			val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
				if (key == EVENTS || key == null) {
					publish()
				}
			}
			preferences.registerOnSharedPreferenceChangeListener(listener)
			publish()
			awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
		}.distinctUntilChanged()
	}

	fun record(message: String) {
		synchronized(preferences) {
			val previous = preferences.getString(EVENTS, "").orEmpty()
			val lines = sequenceOf(message) + previous.lineSequence().filter { it.isNotEmpty() }
			preferences.edit { putString(EVENTS, lines.take(12).joinToString("\n")) }
		}
	}

	fun clear() {
		synchronized(preferences) {
			preferences.edit { remove(EVENTS) }
		}
	}
}
