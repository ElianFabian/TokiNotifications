package com.elianfabian.toki

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi

/** Options for notifications shown on a projected device on API 37+. */
public data class TokiProjectedOptions(
	/** Target used when the notification is tapped on the projected device. */
	public val open: TokiTarget? = null,
)

/** Converts these options for use with a framework notification builder. */
@RequiresApi(37)
public fun TokiProjectedOptions.toAndroidProjectedExtender(context: Context): Notification.ProjectedExtender {
	validateTarget(open)
	return Notification.ProjectedExtender().setContentIntent(open?.let { context.token(it) })
}

/** Returns the projected device's tap target, or null if absent or below API 37. */
public fun Notification.getTokiProjectedOpen(): PendingIntent? {
	return if (Build.VERSION.SDK_INT >= 37) {
		Notification.ProjectedExtender(this).contentIntent
	}
	else {
		null
	}
}
