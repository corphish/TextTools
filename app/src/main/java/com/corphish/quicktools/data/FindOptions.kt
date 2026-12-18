package com.corphish.quicktools.data

/**
 * Options that control how Find and Replace matches text.
 *
 * @property ignoreCase Whether letter case is ignored while matching.
 * @property wholeWord Whether a match must not be directly preceded or followed by a letter,
 * digit or underscore, so that "and" does not match inside "sand".
 * @property useRegex Whether the search text is a regular expression, in which case the
 * replacement may refer to capture groups (`$1`, `${name}`). Otherwise both are literal.
 */
data class FindOptions(
    val ignoreCase: Boolean = false,
    val wholeWord: Boolean = false,
    val useRegex: Boolean = false,
)
