package com.corphish.quicktools.data

/**
 * Result of validating the search pattern and the replacement of a find and replace.
 *
 * @property findError Why the search pattern is not a valid regular expression, if so.
 * @property replaceError Why the replacement cannot be expanded (e.g. refers to a missing
 * capture group), if so.
 */
data class PatternValidation(
    val findError: String? = null,
    val replaceError: String? = null,
) {
    /** Whether the pattern and the replacement are both usable. */
    val isValid get() = findError == null && replaceError == null
}
