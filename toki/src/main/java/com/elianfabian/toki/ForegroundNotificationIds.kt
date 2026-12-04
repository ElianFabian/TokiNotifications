package com.elianfabian.toki

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Allocates app-wide untagged IDs across processes and persists them across restarts. */
internal class ForegroundNotificationIds(context: Context) : SQLiteOpenHelper(context, "toki-foreground.db", null, 1) {
	internal enum class Kind(val value: String) {
		Service(value = "service"),
		Worker(value = "work"),
	}

	override fun onCreate(db: SQLiteDatabase) {
		db.execSQL(
			"""
			CREATE TABLE foreground_ids (
				sequence INTEGER PRIMARY KEY AUTOINCREMENT,
				kind TEXT NOT NULL,
				key TEXT NOT NULL,
				UNIQUE (kind, key)
			)
			""".trimIndent(),
		)
	}

	override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
		error("Unsupported foreground ID database upgrade: $oldVersion to $newVersion")
	}

	fun getOrCreate(kind: Kind, key: String): Int = withId(kind = kind, key = key) { it }

	/** Commit a new assignment only after its notification has been prepared successfully. */
	fun <T> withId(kind: Kind, key: String, prepare: (Int) -> T): T {
		val db = writableDatabase
		db.beginTransaction()
		try {
			val sequence = db.rawQuery(
				"SELECT sequence FROM foreground_ids WHERE kind = ? AND key = ?",
				arrayOf(kind.value, key),
			).use { cursor ->
				if (cursor.moveToFirst()) {
					cursor.getLong(0)
				}
				else {
					null
				}
			} ?: db.insertOrThrow("foreground_ids", null, ContentValues().apply {
				put("kind", kind.value)
				put("key", key)
			})
			val result = prepare(toNotificationId(sequence))
			db.setTransactionSuccessful()
			return result
		}
		finally {
			db.endTransaction()
		}
	}

	fun workers(): Map<String, Int> {
		return readableDatabase.rawQuery(
			"SELECT key, sequence FROM foreground_ids WHERE kind = ?",
			arrayOf(Kind.Worker.value),
		).use { cursor ->
			buildMap {
				while (cursor.moveToNext()) {
					put(cursor.getString(0), toNotificationId(cursor.getLong(1)))
				}
			}
		}
	}

	/** A late cancellation must never affect a newer assignment. The sequence survives deletion. */
	fun forgetWorker(key: String, id: Int) {
		writableDatabase.delete(
			"foreground_ids",
			"kind = ? AND key = ? AND sequence = ?",
			arrayOf(Kind.Worker.value, key, (id.toLong() - FIRST_ID + 1).toString()),
		)
	}

	private fun toNotificationId(sequence: Long): Int {
		val id = FIRST_ID + sequence - 1
		check(id in FIRST_ID..LAST_ID) { "Toki has exhausted its reserved foreground notification IDs" }
		return id.toInt()
	}

	companion object {
		private const val FIRST_ID = 0x60000000L
		private const val LAST_ID = 0x6FFFFFFFL

		@Volatile
		private var instance: ForegroundNotificationIds? = null

		fun getInstance(context: Context): ForegroundNotificationIds {
			return instance ?: synchronized(this) {
				instance ?: ForegroundNotificationIds(context = context.applicationContext).also { instance = it }
			}
		}
	}
}
