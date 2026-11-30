package com.elianfabian.toki

import android.content.ClipDescription
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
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
            if (choices.isNotEmpty()) builder.setChoices(choices.toTypedArray())
            allowedDataTypes.forEach { builder.setAllowDataType(it, true) }
            extras?.let(builder::addExtras)
        }.build()
}

public fun RemoteInput.toTokiTextInput(): TokiTextInput = TokiTextInput(
    resultKey = resultKey,
    prompt = label ?: "",
    choices = choices?.toList().orEmpty(),
    allowFreeFormInput = allowFreeFormInput,
    allowedDataTypes = allowedDataTypes.orEmpty().toSet(),
    editChoicesBeforeSending = editChoiceMode(editChoicesBeforeSending),
    extras = extras.takeUnless { it.isEmpty }?.let(::Bundle),
)

/** Reads text and MIME-typed data delivered under the given result key. */
public fun Intent.getTokiInputResult(resultKey: String): TokiInputResult? {
    val text = RemoteInput.getResultsFromIntent(this)?.getCharSequence(resultKey)
    val data = RemoteInput.getDataResultsFromIntent(this, resultKey).orEmpty()
    if (text == null && data.isEmpty()) return null
    return TokiInputResult(text = text, data = data)
}

/** Adds a result using AndroidX's transport format. */
public fun Intent.addTokiInputResult(input: TokiTextInput, result: TokiInputResult) {
    val remoteInput = input.toAndroidRemoteInputCompat()
    result.text?.let { text ->
        // The legacy platform writer may discard MIME results attached to a different input key.
        val previous = if (Build.VERSION.SDK_INT < 26) remoteInputClipIntent()?.extras else null
        val results = Bundle().apply { putCharSequence(input.resultKey, text) }
        RemoteInput.addResultsToIntent(arrayOf(remoteInput), this, results)
        if (previous != null) {
            remoteInputClipIntent()?.let { clipIntent ->
                clipIntent.replaceExtras(Bundle(previous).apply { clipIntent.extras?.let(::putAll) })
            }
        }
    }
    if (result.data.isNotEmpty()) RemoteInput.addDataResultToIntent(remoteInput, this, result.data)
}

private fun Intent.remoteInputClipIntent(): Intent? {
    val clip = clipData ?: return null
    if (clip.description.label?.toString() != RemoteInput.RESULTS_CLIP_LABEL ||
        !clip.description.hasMimeType(ClipDescription.MIMETYPE_TEXT_INTENT)
    ) return null
    return clip.getItemAt(0).intent
}

/** The source applies to all reply results in this intent. */
public fun Intent.getTokiInputSource(): TokiInputSource =
    if (RemoteInput.getResultsSource(this) == RemoteInput.SOURCE_CHOICE) TokiInputSource.Choice else TokiInputSource.FreeForm

public fun Intent.setTokiInputSource(source: TokiInputSource) {
    RemoteInput.setResultsSource(this, if (source == TokiInputSource.Choice) RemoteInput.SOURCE_CHOICE else RemoteInput.SOURCE_FREE_FORM_INPUT)
}

internal fun validateTextInput(input: TokiTextInput) {
    require(input.resultKey.isNotBlank()) { "Reply result key must not be blank" }
    require(input.editChoicesBeforeSending != TokiEditChoices.Enabled || input.allowFreeFormInput) {
        "Editing reply choices requires free-form input"
    }
}

@RequiresApi(26)
internal fun TokiTextInput.toAndroidDataInput(): android.app.RemoteInput = android.app.RemoteInput.Builder(resultKey)
    .setLabel(prompt)
    .setAllowFreeFormInput(false)
    .also { builder ->
        allowedDataTypes.forEach { builder.setAllowDataType(it, true) }
        if (Build.VERSION.SDK_INT >= 29) builder.setEditChoicesBeforeSending(editChoicesBeforeSending.value)
        extras?.let(builder::addExtras)
    }.build()

@RequiresApi(26)
internal fun android.app.RemoteInput.toTokiDataInput(): TokiTextInput = TokiTextInput(
    resultKey = resultKey,
    prompt = label ?: "",
    choices = choices?.toList().orEmpty(),
    allowFreeFormInput = allowFreeFormInput,
    allowedDataTypes = allowedDataTypes.orEmpty().toSet(),
    editChoicesBeforeSending = if (Build.VERSION.SDK_INT >= 29) editChoiceMode(editChoicesBeforeSending) else TokiEditChoices.Automatic,
    extras = extras.takeUnless { it.isEmpty }?.let(::Bundle),
)

private fun editChoiceMode(value: Int): TokiEditChoices =
    TokiEditChoices.entries.firstOrNull { it.value == value } ?: TokiEditChoices.Automatic
