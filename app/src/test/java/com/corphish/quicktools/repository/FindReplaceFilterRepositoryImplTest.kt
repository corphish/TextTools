package com.corphish.quicktools.repository

import android.content.Context
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.FindReplaceFilter
import com.corphish.quicktools.data.FindReplaceRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class FindReplaceFilterRepositoryImplTest {
    private lateinit var context: Context
    private lateinit var repository: FindReplaceFilterRepositoryImpl

    private val basic = FindReplaceFilter("1", "Dates", FindReplaceRule("a", "b"))
    private val regex = FindReplaceFilter(
        "2",
        "Swap",
        FindReplaceRule("(\\w)(\\d)", "$2$1", FindOptions(ignoreCase = true, wholeWord = true, useRegex = true)),
    )

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("find_replace_filters", Context.MODE_PRIVATE).edit().clear().commit()
        repository = FindReplaceFilterRepositoryImpl(context)
    }

    @Test
    fun testStartsEmpty() {
        assertTrue(repository.getFilters().isEmpty())
    }

    @Test
    fun testSaveKeepsOrderAndAllFields() {
        repository.saveFilter(basic)
        repository.saveFilter(regex)

        assertEquals(listOf(basic, regex), repository.getFilters())
    }

    @Test
    fun testPersistsAcrossInstances() {
        repository.saveFilter(regex)

        assertEquals(listOf(regex), FindReplaceFilterRepositoryImpl(context).getFilters())
    }

    @Test
    fun testUpdateReplacesOnlyTheSameId() {
        repository.saveFilter(basic)
        repository.saveFilter(regex)

        val renamed = basic.copy(name = "Renamed", rule = basic.rule.copy(replace = ""))
        repository.updateFilter(renamed)

        assertEquals(listOf(renamed, regex), repository.getFilters())
    }

    @Test
    fun testUpdateUnknownIdChangesNothing() {
        repository.saveFilter(basic)
        repository.updateFilter(regex)

        assertEquals(listOf(basic), repository.getFilters())
    }

    @Test
    fun testDelete() {
        repository.saveFilter(basic)
        repository.saveFilter(regex)

        repository.deleteFilter("1")

        assertEquals(listOf(regex), repository.getFilters())
    }

    @Test
    fun testClearAll() {
        repository.saveFilter(basic)
        repository.clearAllFilters()

        assertTrue(repository.getFilters().isEmpty())
    }

    @Test
    fun testReadsFiltersSavedWithoutOptions() {
        context.getSharedPreferences("find_replace_filters", Context.MODE_PRIVATE).edit()
            .putString("filters", "[{\"id\":\"1\",\"name\":\"Old\",\"find\":\"a\",\"replace\":\"b\"}]")
            .commit()

        assertEquals(listOf(FindReplaceFilter("1", "Old", FindReplaceRule("a", "b"))), repository.getFilters())
    }
}
