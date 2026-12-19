package com.corphish.quicktools.repository

import android.content.Context
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.FindReplaceHistoryEntry
import com.corphish.quicktools.data.FindReplaceRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class FindReplaceHistoryRepositoryImplTest {
    private lateinit var context: Context
    private lateinit var repository: FindReplaceHistoryRepositoryImpl

    private val first = FindReplaceRule("a", "b")
    private val second = FindReplaceRule("(\\d+)", "$1!", FindOptions(useRegex = true, ignoreCase = true))

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("find_replace_history", Context.MODE_PRIVATE).edit().clear().commit()
        repository = FindReplaceHistoryRepositoryImpl(context)
    }

    @Test
    fun testStartsEmpty() {
        assertTrue(repository.getHistory().isEmpty())
    }

    @Test
    fun testMostRecentComesFirst() {
        repository.record(first, usedAt = 1)
        repository.record(second, usedAt = 2)

        assertEquals(
            listOf(FindReplaceHistoryEntry(second, 2), FindReplaceHistoryEntry(first, 1)),
            repository.getHistory()
        )
    }

    @Test
    fun testRepeatMovesToTopInsteadOfDuplicating() {
        repository.record(first, usedAt = 1)
        repository.record(second, usedAt = 2)
        repository.record(first, usedAt = 3)

        assertEquals(
            listOf(FindReplaceHistoryEntry(first, 3), FindReplaceHistoryEntry(second, 2)),
            repository.getHistory()
        )
    }

    @Test
    fun testRulesDifferingOnlyInOptionsAreSeparateEntries() {
        repository.record(first, usedAt = 1)
        repository.record(first.copy(options = FindOptions(wholeWord = true)), usedAt = 2)

        assertEquals(2, repository.getHistory().size)
    }

    @Test
    fun testKeepsOnlyTheMostRecentEntries() {
        val max = FindReplaceHistoryRepository.MAX_ENTRIES
        repeat(max + 4) { repository.record(FindReplaceRule("find$it", "x"), usedAt = it.toLong()) }

        val history = repository.getHistory()
        assertEquals(max, history.size)
        assertEquals("find${max + 3}", history.first().rule.find)
        assertEquals("find4", history.last().rule.find)
    }

    @Test
    fun testPersistsAcrossInstances() {
        repository.record(second, usedAt = 5)

        assertEquals(
            listOf(FindReplaceHistoryEntry(second, 5)),
            FindReplaceHistoryRepositoryImpl(context).getHistory()
        )
    }

    @Test
    fun testClear() {
        repository.record(first, usedAt = 1)
        repository.clearHistory()

        assertTrue(repository.getHistory().isEmpty())
    }
}
