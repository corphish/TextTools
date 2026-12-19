package com.corphish.quicktools.viewmodels

import com.corphish.quicktools.data.FindReplaceFilter
import com.corphish.quicktools.data.FindReplaceHistoryEntry
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.usecases.FilterResult
import com.corphish.quicktools.usecases.ManageFiltersUseCase
import com.corphish.quicktools.usecases.ManageHistoryUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FindReplaceSavedViewModelTest {

    private lateinit var viewModel: FindReplaceSavedViewModel
    private val filtersUseCase: ManageFiltersUseCase = mockk(relaxed = true)
    private val historyUseCase: ManageHistoryUseCase = mockk(relaxed = true)
    private val rule = FindReplaceRule("a", "b")
    private val filter = FindReplaceFilter("1", "Dates", rule)
    private val entry = FindReplaceHistoryEntry(rule, 5)

    @Before
    fun setUp() {
        every { filtersUseCase.getFilters() } returns listOf(filter)
        every { historyUseCase.getHistory() } returns listOf(entry)
        viewModel = FindReplaceSavedViewModel(filtersUseCase, historyUseCase)
    }

    @Test
    fun testListsAreEmptyUntilRefreshed() {
        assertTrue(viewModel.filters.value.isEmpty())
        assertTrue(viewModel.history.value.isEmpty())

        viewModel.refresh()

        assertEquals(listOf(filter), viewModel.filters.value)
        assertEquals(listOf(entry), viewModel.history.value)
    }

    @Test
    fun testSaveReturnsTheResultAndRefreshes() {
        every { filtersUseCase.save("Dates", rule) } returns FilterResult.DUPLICATE_NAME

        assertEquals(FilterResult.DUPLICATE_NAME, viewModel.saveFilter("Dates", rule))
        assertEquals(listOf(filter), viewModel.filters.value)
    }

    @Test
    fun testRenameReturnsTheResultAndRefreshes() {
        every { filtersUseCase.rename("1", "New") } returns FilterResult.SAVED

        assertEquals(FilterResult.SAVED, viewModel.renameFilter("1", "New"))
        assertEquals(listOf(filter), viewModel.filters.value)
    }

    @Test
    fun testDeleteRefreshes() {
        viewModel.deleteFilter("1")

        verify { filtersUseCase.delete("1") }
        assertEquals(listOf(filter), viewModel.filters.value)
    }
}
