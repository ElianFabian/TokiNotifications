package com.elianfabian.toki

import android.content.ClipDescription
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.core.app.RemoteInput

public enum class TokiEditChoices(internal val value: Int) {
	Automatic(value = RemoteInput.EDIT_CHOICES_BEFORE_SENDING_AUTO),
	Disabled(value = RemoteInput.EDIT_CHOICES_BEFORE_SENDING_DISABLED),
	Enabled(value = RemoteInput.EDIT_CHOICES_BEFORE_SENDING_ENABLED),
}

/** A reply field that can collect text, a preset choice, or MIME-typed data. */
public data class TokiTextInput(
	public val resultKey: String,
	public val prompt: CharSequence,
	public val choices: List<CharSequence> = emptyList(),
	public val allowFreeFormInput: Boolean = true,
	public val allowedDataTypes: Set<String> = emptySet(),
	public val editChoicesBeforeSending: TokiEditChoices = TokiEditChoices.Automatic,
	public val extras: Bundle? = null,
) {
	public val isDataOnly: Boolean get() = !allowFreeFormInput && choices.isEmpty() && allowedDataTypes.isNotEmpty()
}

public data class TokiInputResult(
	public val text: CharSequence? = null,
	public val data: Map<String, Uri> = emptyMap(),
)

public enum class TokiInputSource { FreeForm, Choice }

public fun TokiTextInput.toAndroidRemoteInputCompat(): RemoteInput {
	validateTextInput(this)
	return RemoteInput.Builder(resultKey)
		.setLabel(prompt)
		.setAllowFreeFormInput(allowFreeFormInput)
		.setEditChoicesBeforeSending(editChoicesBeforeSending.value)
		.also { builder ->
			if (choices.isNotEmpty()) {
				builder.setChoices(choices.toTypedArray())
			}
			allowedDataTypes.forEach { builder.setAllowDataType(it, true) }
			if (extras != null) {
				builder.addExtras(extras)
			}
		}.build()
}

public fun RemoteInput.toTokiTextInput(): TokiTextInput {
	return TokiTextInput(
		resultKey = resultKey,
		prompt = label ?: "",
		choices = choices?.toList().orEmpty(),
		allowFreeFormInput = allowFreeFormInput,
		allowedDataTypes = allowedDataTypes.orEmpty().toSet(),
		editChoicesBeforeSending = editChoiceMode(editChoicesBeforeSending),
		extras = extras.takeUnless { it.isEmpty }?.let { Bundle(it) },
	)
}

/** Reads text and MIME-typed data delivered under the given result key. */
public fun Intent.getTokiInputResult(resultKey: String): TokiInputResult? =
	readTokiInputResult(resultKey, RemoteInput.getResultsFromIntent(this))

/** Reads the delivered results for the supplied keys. Absent results are omitted. */
public fun Intent.getTokiInputResults(resultKeys: Set<String>): Map<String, TokiInputResult> {
	val text = RemoteInput.getResultsFromIntent(this)
	return buildMap {
		resultKeys.forEach { key -> readTokiInputResult(key, text)?.let { put(key, it) } }
	}
}

/** Reads all text result keys Android supplied, including replies with empty text. */
public fun Intent.getTokiTextResults(): Map<String, CharSequence> {
	val text = RemoteInput.getResultsFromIntent(this) ?: return emptyMap()
	return buildMap {
		text.keySet().forEach { key -> text.getCharSequence(key)?.let { put(key, it) } }
	}
}

private fun Intent.readTokiInputResult(resultKey: String, textResults: Bundle?): TokiInputResult? {
	val text = textResults?.getCharSequence(resultKey)
	val data = RemoteInput.getDataResultsFromIntent(this, resultKey).orEmpty()
	if (text == null && data.isEmpty()) {
		return null
	}
	return TokiInputResult(text = text, data = data)
}

/** Adds a result using AndroidX's transport format. */
public fun Intent.addTokiInputResult(input: TokiTextInput, result: TokiInputResult) {
	addTokiInputResults(inputs = listOf(input), results = mapOf(input.resultKey to result))
}

/** Adds results for multiple inputs. Existing results for other keys stay in the intent. */
public fun Intent.addTokiInputResults(inputs: List<TokiTextInput>, results: Map<String, TokiInputResult>) {
	val remoteInputs = inputs.associate { it.resultKey to it.toAndroidRemoteInputCompat() }
	require(remoteInputs.size == inputs.size) { "Reply result keys must be distinct" }
	require(results.keys.all(remoteInputs::containsKey)) { "Every reply result must have a matching input" }
	val textResults = Bundle()
	val textInputs = results.mapNotNull { (key, result) ->
		val text = result.text ?: return@mapNotNull null
		textResults.putCharSequence(key, text)
		remoteInputs.getValue(key)
	}
	if (textInputs.isNotEmpty()) {
		// The legacy writer may keep only the last text field and discard MIME results for other keys.
		val previous = if (Build.VERSION.SDK_INT < 26) {
			remoteInputClipIntent()?.extras
		}
		else {
			null
		}
		val previousText = if (Build.VERSION.SDK_INT < 26) {
			RemoteInput.getResultsFromIntent(this)
		}
		else {
			null
		}
		RemoteInput.addResultsToIntent(textInputs.toTypedArray(), this, textResults)
		if (Build.VERSION.SDK_INT < 26) {
			remoteInputClipIntent()?.let { clipIntent ->
				clipIntent.replaceExtras(Bundle().apply {
					if (previous != null) {
						putAll(previous)
					}
					if (clipIntent.extras != null) {
						putAll(clipIntent.extras)
					}
					putBundle(RemoteInput.EXTRA_RESULTS_DATA, Bundle().apply {
						if (previousText != null) {
							putAll(previousText)
						}
						putAll(textResults)
					})
				})
			}
		}
	}
	results.forEach { (key, result) ->
		if (result.data.isNotEmpty()) {
			RemoteInput.addDataResultToIntent(remoteInputs.getValue(key), this, result.data)
		}
	}
}

private fun Intent.remoteInputClipIntent(): Intent? {
	val clip = clipData ?: return null
	if (clip.description.label?.toString() != RemoteInput.RESULTS_CLIP_LABEL ||
		!clip.description.hasMimeType(ClipDescription.MIMETYPE_TEXT_INTENT)
	) {
		return null
	}
	return clip.getItemAt(0).intent
}

/** The source applies to all reply results in this intent. */
public fun Intent.getTokiInputSource(): TokiInputSource {
	return if (RemoteInput.getResultsSource(this) == RemoteInput.SOURCE_CHOICE) {
		TokiInputSource.Choice
	}
	else {
		TokiInputSource.FreeForm
	}
}

public fun Intent.setTokiInputSource(source: TokiInputSource) {
	RemoteInput.setResultsSource(
		this, if (source == TokiInputSource.Choice) {
			RemoteInput.SOURCE_CHOICE
		}
		else {
			RemoteInput.SOURCE_FREE_FORM_INPUT
		}
	)
}

internal fun validateTextInput(input: TokiTextInput) {
	require(input.resultKey.isNotBlank()) { "Reply result key must not be blank" }
	require(input.editChoicesBeforeSending != TokiEditChoices.Enabled || input.allowFreeFormInput) {
		"Editing reply choices requires free-form input"
	}
}

/** Converts to a framework input. MIME data requires API 26 and choice editing requires API 29. */
public fun TokiTextInput.toAndroidRemoteInput(): android.app.RemoteInput {
	validateTextInput(this)
	return android.app.RemoteInput.Builder(resultKey)
		.setLabel(prompt)
		.setAllowFreeFormInput(allowFreeFormInput)
		.also { builder ->
			if (choices.isNotEmpty()) {
				builder.setChoices(choices.toTypedArray())
			}
			if (Build.VERSION.SDK_INT >= 26) {
				allowedDataTypes.forEach { builder.setAllowDataType(it, true) }
			}
			if (Build.VERSION.SDK_INT >= 29) {
				builder.setEditChoicesBeforeSending(editChoicesBeforeSending.value)
			}
			if (extras != null) {
				builder.addExtras(extras)
			}
		}.build()
}

public fun android.app.RemoteInput.toTokiTextInput(): TokiTextInput {
	return TokiTextInput(
		resultKey = resultKey,
		prompt = label ?: "",
		choices = choices?.toList().orEmpty(),
		allowFreeFormInput = allowFreeFormInput,
		allowedDataTypes = if (Build.VERSION.SDK_INT >= 26) {
			allowedDataTypes.orEmpty().toSet()
		}
		else {
			emptySet()
		},
		editChoicesBeforeSending = if (Build.VERSION.SDK_INT >= 29) {
			editChoiceMode(editChoicesBeforeSending)
		}
		else {
			TokiEditChoices.Automatic
		},
		extras = extras.takeUnless { it.isEmpty }?.let { Bundle(it) },
	)
}

private fun editChoiceMode(value: Int): TokiEditChoices =
	TokiEditChoices.entries.firstOrNull { it.value == value } ?: TokiEditChoices.Automatic
