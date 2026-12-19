package com.corphish.quicktools.usecases

import androidx.compose.ui.text.TextRange
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.functions.TextFunctions
import javax.inject.Inject

/**
 * Use case to preview what a replacement would produce, without applying it.
 */
class PreviewReplacementUseCase @Inject constructor(
    private val textFunctions: TextFunctions
) {
    /**
     * Previews replacing only the occurrence at [range].
     *
     * @param text The current text.
     * @param range Range of the occurrence to replace.
     * @param findText The text or pattern to search for.
     * @param replacement The replacement text.
     * @param options Matching options.
     * @return The resulting text, or null if the occurrence cannot be replaced.
     */
    fun previewOne(
        text: String,
        range: TextRange,
        findText: String,
        replacement: String,
        options: FindOptions
    ): String? = textFunctions.replaceOne(text, range, findText, replacement, options)

    /**
     * Previews replacing every occurrence.
     *
     * @param text The current text.
     * @param findText The text or pattern to search for.
     * @param replacement The replacement text.
     * @param options Matching options.
     * @return The resulting text, which is [text] itself if nothing would change.
     */
    fun previewAll(
        text: String,
        findText: String,
        replacement: String,
        options: FindOptions
    ): String = textFunctions.replaceAll(text, findText, replacement, options)
}
