package com.elianfabian.toki

import android.os.Bundle
import android.util.SparseArray
import androidx.core.app.NotificationCompatExtras.EXTRA_ACTION_EXTRAS
import androidx.core.app.NotificationCompatExtras.EXTRA_GROUP_KEY
import androidx.core.app.NotificationCompatExtras.EXTRA_GROUP_SUMMARY
import androidx.core.app.NotificationCompatExtras.EXTRA_LOCAL_ONLY
import androidx.core.app.NotificationCompatExtras.EXTRA_SORT_KEY
import androidx.core.os.BundleCompat

/** Metadata read from a notification archived in AndroidX's legacy extras format. */
public data class TokiLegacyNotificationMetadata(
	public val localOnly: Boolean? = null,
	public val groupKey: String? = null,
	public val groupSummary: Boolean? = null,
	public val sortKey: String? = null,
	/** The original extras for each action, indexed by its position in the notification. */
	public val actionExtras: Map<Int, Bundle> = emptyMap(),
)

/** Reads legacy grouping and action extras. Returns null when the bundle has none of those fields. */
public fun Bundle.getTokiLegacyNotificationMetadata(): TokiLegacyNotificationMetadata? {
	if (!containsKey(EXTRA_LOCAL_ONLY) && !containsKey(EXTRA_GROUP_KEY) && !containsKey(EXTRA_GROUP_SUMMARY) &&
		!containsKey(EXTRA_SORT_KEY) && !containsKey(EXTRA_ACTION_EXTRAS)
	) {
		return null
	}

	val indexedExtras: SparseArray<*>? = BundleCompat.getSparseParcelableArray(this, EXTRA_ACTION_EXTRAS, Bundle::class.java)
	return TokiLegacyNotificationMetadata(
		localOnly = getBoolean(EXTRA_LOCAL_ONLY).takeIf { containsKey(EXTRA_LOCAL_ONLY) },
		groupKey = getString(EXTRA_GROUP_KEY),
		groupSummary = getBoolean(EXTRA_GROUP_SUMMARY).takeIf { containsKey(EXTRA_GROUP_SUMMARY) },
		sortKey = getString(EXTRA_SORT_KEY),
		actionExtras = buildMap {
			if (indexedExtras != null) {
				for (index in 0 until indexedExtras.size()) {
					val entry = indexedExtras.valueAt(index) as? Bundle ?: continue
					put(indexedExtras.keyAt(index), Bundle(entry))
				}
			}
		},
	)
}
