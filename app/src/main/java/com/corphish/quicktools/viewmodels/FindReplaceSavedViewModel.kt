package com.corphish.quicktools.viewmodels

import androidx.lifecycle.ViewModel
import com.corphish.quicktools.data.FindReplaceFilter
import com.corphish.quicktools.data.FindReplaceHistoryEntry
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.usecases.FilterResult
import com.corphish.quicktools.usecases.ManageFiltersUseCase
import com.corphish.quicktools.usecases.ManageHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * Lists, saves, renames and deletes the saved find and replace filters, and lists the recent
 * history. The lists are read when [refresh] is called, as the history also changes while a
 * replacement is made elsewhere on the screen.
 */
@HiltViewModel
class FindReplaceSavedViewModel @Inject constructor(
    private val manageFiltersUseCase: ManageFiltersUseCase,
    private val manageHistoryUseCase: ManageHistoryUseCase,
) : ViewModel() {
    private val _filters = MutableStateFlow<List<FindReplaceFilter>>(emptyList())
    private val _history = MutableStateFlow<List<FindReplaceHistoryEntry>>(emptyList())

    /** Saved filters, oldest first. */
    val filters: StateFlow<List<FindReplaceFilter>> = _filters.asStateFlow()

    /** Recent entries, most recently used first. */
    val history: StateFlow<List<FindReplaceHistoryEntry>> = _history.asStateFlow()

    /** Reads the filters and the history again. */
    fun refresh() {
        _filters.value = manageFiltersUseCase.getFilters()
        _history.value = manageHistoryUseCase.getHistory()
    }

    /** Saves [rule] as a filter called [name]; returns whether that worked, and if not, why. */
    fun saveFilter(name: String, rule: FindReplaceRule): FilterResult =
        manageFiltersUseCase.save(name, rule).also { refresh() }

    /** Renames the filter with [id]; returns whether that worked, and if not, why. */
    fun renameFilter(id: String, name: String): FilterResult =
        manageFiltersUseCase.rename(id, name).also { refresh() }

    /** Deletes the filter with [id]. */
    fun deleteFilter(id: String) {
        manageFiltersUseCase.delete(id)
        refresh()
    }
}
