package com.elianfabian.toki

import android.content.Context
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.Person
import androidx.core.graphics.drawable.IconCompat

/** A person or bot represented in a notification. Use a stable key to identify the same participant. */
public data class TokiPerson(
    public val name: CharSequence? = null,
    public val icon: TokiIcon? = null,
    /** A URI that Android can use to associate this person with a contact. */
    public val uri: String? = null,
    public val key: String? = null,
    public val isBot: Boolean = false,
    public val isImportant: Boolean = false,
) {
    /** Encodes the person using the AndroidX Person bundle format. */
    public fun toBundle(context: Context): Bundle = toAndroidPersonCompat(icon = icon?.toAndroidIconCompat(context)).toBundle()

    public companion object {
        /** Reads a person encoded by [TokiPerson.toBundle] or [Person.toBundle]. */
        public fun fromBundle(bundle: Bundle): TokiPerson = Person.fromBundle(bundle).toTokiPerson()
    }
}

public fun TokiPerson.toAndroidPersonCompat(context: Context): Person =
    toAndroidPersonCompat(icon = icon?.toAndroidNotificationIconCompat(context))

private fun TokiPerson.toAndroidPersonCompat(icon: IconCompat?): Person = Person.Builder()
    .setName(name)
    .setIcon(icon)
    .setUri(uri)
    .setKey(key)
    .setBot(isBot)
    .setImportant(isImportant)
    .build()

public fun Person.toTokiPerson(): TokiPerson = TokiPerson(
    name = name,
    icon = icon?.let { TokiIcon.fromAndroidXIcon(icon = it) },
    uri = uri,
    key = key,
    isBot = isBot,
    isImportant = isImportant,
)

/** Converts this person to the framework type. The context resolves icons backed by a URI. */
@RequiresApi(28)
public fun TokiPerson.toAndroidPerson(context: Context): android.app.Person = android.app.Person.Builder()
    .setName(name)
    .setIcon(icon?.toAndroidIcon(context))
    .setUri(uri)
    .setKey(key)
    .setBot(isBot)
    .setImportant(isImportant)
    .build()
