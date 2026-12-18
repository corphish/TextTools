package com.corphish.quicktools.data

/**
 * Options that control how Find and Replace matches text.
 *
 * @property ignoreCase Whether letter case is ignored while matching.
 */
data class FindOptions(
    val ignoreCase: Boolean = false,
)
