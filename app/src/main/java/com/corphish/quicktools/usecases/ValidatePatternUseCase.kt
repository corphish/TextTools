package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.PatternValidation
import com.corphish.quicktools.functions.TextFunctions
import javax.inject.Inject

/**
 * Use case to validate the search pattern and replacement of a find and replace.
 */
class ValidatePatternUseCase @Inject constructor(
    private val textFunctions: TextFunctions
) {
    /**
     * @param mainInput The text being searched.
     * @param findText The text or pattern to search for.
     * @param replacement The replacement text.
     * @param options Matching options.
     * @return What, if anything, is wrong with the pattern or the replacement.
     */
    fun execute(
        mainInput: String,
        findText: String,
        replacement: String,
        options: FindOptions
    ): PatternValidation {
        return textFunctions.validatePattern(mainInput, findText, replacement, options)
    }
}
