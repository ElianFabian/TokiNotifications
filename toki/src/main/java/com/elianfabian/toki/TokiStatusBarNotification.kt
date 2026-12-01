package com.elianfabian.toki

import android.app.Notification
import android.os.Build
import android.os.Parcel
import android.os.UserHandle
import android.service.notification.StatusBarNotification
import androidx.annotation.RequiresApi

/** A snapshot of an entry returned by Android's active notifications query. */
public class TokiStatusBarNotification internal constructor(
	internal val androidEntry: StatusBarNotification,
) {
	/** Package that owns this entry, including entries posted on its behalf. */
	public val packageName: String = androidEntry.packageName

	/** The package that posted this entry. On older versions this is the owning package. */
	public val postingPackageName: String = if (Build.VERSION.SDK_INT >= 29) {
		androidEntry.opPkg ?: packageName
	}
	else {
		packageName
	}
	public val user: UserHandle? = androidEntry.user

	/** UID of the owning package on API 29+. */
	public val uid: Int? = if (Build.VERSION.SDK_INT >= 29) {
		androidEntry.uid
	}
	else {
		null
	}

	/** Tag and ID within [packageName]. Toki's keyed operations address the calling app. */
	public val tag: String? = androidEntry.tag
	public val id: Int = androidEntry.id

	/** Android's opaque key for distinguishing entries across packages and users. */
	public val systemKey: String = androidEntry.key

	public val notification: Notification = androidEntry.notification
	public val postTime: Long = androidEntry.postTime
	public val groupKey: String = androidEntry.groupKey

	/** Android's grouping override, when present on API 24+. */
	public val overrideGroupKey: String? = if (Build.VERSION.SDK_INT >= 24) {
		androidEntry.overrideGroupKey
	}
	else {
		null
	}

	/** Whether Android considers this entry grouped. Null below API 24. */
	public val isGroup: Boolean? = if (Build.VERSION.SDK_INT >= 24) {
		androidEntry.isGroup
	}
	else {
		null
	}

	/** Whether the app requested grouping. Null below API 30. */
	public val isAppGroup: Boolean? = if (Build.VERSION.SDK_INT >= 30) {
		androidEntry.isAppGroup
	}
	else {
		null
	}
	public val isOngoing: Boolean = androidEntry.isOngoing
	public val isClearable: Boolean = androidEntry.isClearable
}

/** Wraps an entry supplied by Android, including entries received by a notification listener. */
public fun StatusBarNotification.toTokiStatusBarNotification(): TokiStatusBarNotification =
	TokiStatusBarNotification(androidEntry = this)

/** Returns the platform snapshot, including metadata specific to Android. */
public fun TokiStatusBarNotification.toAndroidStatusBarNotification(): StatusBarNotification = androidEntry

/** Returns a local copy with a different grouping override on API 24+. */
@RequiresApi(24)
public fun TokiStatusBarNotification.withOverrideGroupKey(groupKey: String?): TokiStatusBarNotification =
	androidEntry.clone().apply { overrideGroupKey = groupKey }.toTokiStatusBarNotification()

/** Writes the entry in Android's status bar notification parcel format. */
public fun TokiStatusBarNotification.writeToAndroidParcel(parcel: Parcel) {
	androidEntry.writeToParcel(parcel, 0)
}

/** Reads an entry from Android's status bar notification parcel format. */
public fun Parcel.readTokiStatusBarNotification(): TokiStatusBarNotification =
	StatusBarNotification.CREATOR.createFromParcel(this).toTokiStatusBarNotification()
