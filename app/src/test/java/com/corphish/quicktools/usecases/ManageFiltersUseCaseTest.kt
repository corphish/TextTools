package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.FindReplaceFilter
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.functions.TextFunctions
import com.corphish.quicktools.repository.FindReplaceFilterRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ManageFiltersUseCaseTest {

    private lateinit var useCase: ManageFiltersUseCase
    private val repository: FindReplaceFilterRepository = mockk(relaxed = true)
    private val rule = FindReplaceRule("a", "b")
    private val existing = FindReplaceFilter("1", "Dates", rule)

    @Before
    fun setUp() {
        every { repository.getFilters() } returns listOf(existing)
        useCase = ManageFiltersUseCase(repository, TextFunctions())
    }

    @Test
    fun testSaveTrimsNameAndGeneratesAnId() {
        val saved = slot<FindReplaceFilter>()
        every { repository.saveFilter(capture(saved)) } returns Unit

        assertEquals(FilterResult.SAVED, useCase.save("  Swap  ", rule))

        assertEquals("Swap", saved.captured.name)
        assertEquals(rule, saved.captured.rule)
        assertTrue(saved.captured.id.isNotEmpty())
    }

    @Test
    fun testSaveRejectsBlankName() {
        assertEquals(FilterResult.BLANK_NAME, useCase.save("   ", rule))
        verify(exactly = 0) { repository.saveFilter(any()) }
    }

    @Test
    fun testSaveRejectsDuplicateNameIgnoringCase() {
        assertEquals(FilterResult.DUPLICATE_NAME, useCase.save(" dates ", rule))
        verify(exactly = 0) { repository.saveFilter(any()) }
    }

    @Test
    fun testSaveRejectsEmptyFind() {
        assertEquals(FilterResult.EMPTY_FIND, useCase.save("New", FindReplaceRule("", "b")))
        verify(exactly = 0) { repository.saveFilter(any()) }
    }

    @Test
    fun testSaveRejectsMalformedRegex() {
        val broken = FindReplaceRule("(", "b", FindOptions(useRegex = true))

        assertEquals(FilterResult.INVALID_PATTERN, useCase.save("New", broken))
        verify(exactly = 0) { repository.saveFilter(any()) }
    }

    @Test
    fun testSaveAcceptsTheSamePatternAsLiteralText() {
        assertEquals(FilterResult.SAVED, useCase.save("Paren", FindReplaceRule("(", "b")))
    }

    @Test
    fun testRename() {
        assertEquals(FilterResult.SAVED, useCase.rename("1", " Renamed "))
        verify { repository.updateFilter(existing.copy(name = "Renamed")) }
    }

    @Test
    fun testRenameToOwnNameInOtherCaseIsAllowed() {
        assertEquals(FilterResult.SAVED, useCase.rename("1", "DATES"))
        verify { repository.updateFilter(existing.copy(name = "DATES")) }
    }

    @Test
    fun testRenameRejectsNameOfAnotherFilter() {
        every { repository.getFilters() } returns listOf(existing, FindReplaceFilter("2", "Swap", rule))

        assertEquals(FilterResult.DUPLICATE_NAME, useCase.rename("1", "swap"))
        verify(exactly = 0) { repository.updateFilter(any()) }
    }

    @Test
    fun testRenameRejectsBlankAndUnknown() {
        assertEquals(FilterResult.BLANK_NAME, useCase.rename("1", " "))
        assertEquals(FilterResult.NOT_FOUND, useCase.rename("9", "Name"))
        verify(exactly = 0) { repository.updateFilter(any()) }
    }

    @Test
    fun testDeleteAndClear() {
        useCase.delete("1")
        useCase.clearAll()

        verify { repository.deleteFilter("1") }
        verify { repository.clearAllFilters() }
    }
}
