package com.corphish.quicktools.repository

import com.corphish.quicktools.data.FindReplaceFilter

/**
 * Store of the find and replace filters the user saved.
 */
interface FindReplaceFilterRepository {
    /** Returns the saved filters, oldest first. */
    fun getFilters(): List<FindReplaceFilter>

    /** Adds [filter] after the existing ones. */
    fun saveFilter(filter: FindReplaceFilter)

    /** Replaces the saved filter that has the same id as [filter]; no-op if there is none. */
    fun updateFilter(filter: FindReplaceFilter)

    /** Deletes the filter with [id]. */
    fun deleteFilter(id: String)

    /** Deletes every saved filter. */
    fun clearAllFilters()
}
