package com.corphish.quicktools.data

/**
 * Everything that defines one find and replace: what to look for, what to put instead and how
 * to match.
 *
 * @property find The text or pattern to search for.
 * @property replace The replacement text; may be empty to remove matches.
 * @property options How [find] is matched.
 */
data class FindReplaceRule(
    val find: String,
    val replace: String,
    val options: FindOptions = FindOptions(),
)

/**
 * A [FindReplaceRule] the user saved under a name, to apply again later.
 *
 * @property id Unique id, stable across renames.
 * @property name Name chosen by the user.
 * @property rule The saved find and replace.
 */
data class FindReplaceFilter(
    val id: String,
    val name: String,
    val rule: FindReplaceRule,
)

/**
 * A [FindReplaceRule] that was recently used to replace text.
 *
 * @property rule The find and replace that was used.
 * @property usedAt When it was last used, in epoch milliseconds.
 */
data class FindReplaceHistoryEntry(
    val rule: FindReplaceRule,
    val usedAt: Long,
)
