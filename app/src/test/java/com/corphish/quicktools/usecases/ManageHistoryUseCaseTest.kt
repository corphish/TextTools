package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.FindReplaceHistoryEntry
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.repository.FindReplaceHistoryRepository
import com.corphish.quicktools.repository.SettingsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ManageHistoryUseCaseTest {

    private lateinit var useCase: ManageHistoryUseCase
    private val historyRepository: FindReplaceHistoryRepository = mockk(relaxed = true)
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)
    private val rule = FindReplaceRule("a", "b")

    @Before
    fun setUp() {
        every { settingsRepository.getKeepFindReplaceHistory() } returns true
        useCase = ManageHistoryUseCase(historyRepository, settingsRepository)
    }

    @Test
    fun testRecordStampsTheCurrentTime() {
        val usedAt = slot<Long>()
        every { historyRepository.record(rule, capture(usedAt)) } returns Unit

        val before = System.currentTimeMillis()
        useCase.record(rule)

        assertTrue(usedAt.captured in before..System.currentTimeMillis())
    }

    @Test
    fun testRecordDoesNothingWhileHistoryIsOff() {
        every { settingsRepository.getKeepFindReplaceHistory() } returns false

        useCase.record(rule)

        verify(exactly = 0) { historyRepository.record(any(), any()) }
    }

    @Test
    fun testRecordIgnoresEmptyFind() {
        useCase.record(FindReplaceRule("", "b"))

        verify(exactly = 0) { historyRepository.record(any(), any()) }
    }

    @Test
    fun testGetHistoryAndClear() {
        val entries = listOf(FindReplaceHistoryEntry(rule, 1))
        every { historyRepository.getHistory() } returns entries

        assertEquals(entries, useCase.getHistory())

        useCase.clear()
        verify { historyRepository.clearHistory() }
    }
}
