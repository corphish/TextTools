package com.corphish.quicktools.data

import android.content.Intent

/**
 * Where the text a tool was started on came from, as far as applying a result back goes. Every
 * screen reads it from its intent with [processTextOrigin] and passes it on with
 * [putProcessTextOrigin], so they all decide the same way.
 *
 * @property readonly Whether the source said its text is read-only
 * ([Intent.EXTRA_PROCESS_TEXT_READONLY]). A source that does not say is not read-only.
 * @property forceCopy Whether results may only be copied, whatever the source said.
 */
data class ProcessTextOrigin(
    val readonly: Boolean = false,
    val forceCopy: Boolean = false,
) {
    /** Whether a result may replace the selected text. */
    val canApply: Boolean get() = !readonly && !forceCopy
}

/**
 * Reads the [ProcessTextOrigin] of this intent. What the intent carries is used as is, and
 * whatever it leaves out is `false`, so a screen never has to pick a default of its own.
 */
fun Intent.processTextOrigin() = ProcessTextOrigin(
    readonly = getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false),
    forceCopy = getBooleanExtra(Constants.INTENT_FORCE_COPY, false),
)

/**
 * Writes [origin] into this intent, always as explicit values, so the screen that receives it
 * sees exactly what was decided here.
 *
 * @return This intent, for chaining.
 */
fun Intent.putProcessTextOrigin(origin: ProcessTextOrigin): Intent = apply {
    putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, origin.readonly)
    putExtra(Constants.INTENT_FORCE_COPY, origin.forceCopy)
}
