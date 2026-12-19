package com.corphish.quicktools.repository

import com.corphish.quicktools.data.FindReplaceHistoryEntry
import com.corphish.quicktools.data.FindReplaceRule

/**
 * Store of the find and replace rules that were recently used.
 */
interface FindReplaceHistoryRepository {
    /** Returns the recent entries, most recently used first. */
    fun getHistory(): List<FindReplaceHistoryEntry>

    /**
     * Records that [rule] was used at [usedAt]. A rule that is already in the history moves to
     * the top instead of being added again, and the oldest entries beyond [MAX_ENTRIES] are
     * dropped.
     */
    fun record(rule: FindReplaceRule, usedAt: Long)

    /** Deletes the whole history. */
    fun clearHistory()

    companion object {
        /** Most entries kept. */
        const val MAX_ENTRIES = 16
    }
}
