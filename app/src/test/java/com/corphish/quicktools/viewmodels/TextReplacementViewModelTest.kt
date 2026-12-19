package com.corphish.quicktools.viewmodels

import com.corphish.quicktools.MainDispatcherRule
import com.corphish.quicktools.functions.TextFunctions
import com.corphish.quicktools.repository.TextReplacementRepositoryImpl
import com.corphish.quicktools.usecases.FindOccurrencesUseCase
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.repository.FindReplaceHistoryRepository
import com.corphish.quicktools.repository.SettingsRepository
import com.corphish.quicktools.usecases.ManageHistoryUseCase
import com.corphish.quicktools.usecases.PreviewReplacementUseCase
import com.corphish.quicktools.usecases.ReplaceTextUseCase
import com.corphish.quicktools.usecases.ValidatePatternUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TextReplacementViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: TextReplacementViewModel
    
    // Real implementations for testing logic
    private val textFunctions = TextFunctions()
    private val repository = TextReplacementRepositoryImpl(textFunctions)
    private val findOccurrencesUseCase = FindOccurrencesUseCase(textFunctions)
    private val replaceTextUseCase = ReplaceTextUseCase(repository)
    private val validatePatternUseCase = ValidatePatternUseCase(textFunctions)
    private val previewReplacementUseCase = PreviewReplacementUseCase(textFunctions)
    private val historyRepository: FindReplaceHistoryRepository = mockk(relaxed = true)
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)
    private val manageHistoryUseCase = ManageHistoryUseCase(historyRepository, settingsRepository)

    @Before
    fun setUp() {
        viewModel = TextReplacementViewModel(
            repository,
            findOccurrencesUseCase,
            replaceTextUseCase,
            validatePatternUseCase,
            previewReplacementUseCase,
            manageHistoryUseCase,
        )
    }

    @Test
    fun testInitializationAndFind() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.counterTotal.collect() }
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("hello world hello")
        viewModel.setFindText("hello")
        runCurrent()
        
        assertEquals(2, viewModel.counterTotal.value)
        assertEquals(0, viewModel.counterIndex.value)
        assertEquals(2, viewModel.findRanges.value.size)
    }

    @Test
    fun testReplaceFirst() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.undoState.collect() }
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("hello world hello")
        viewModel.setFindText("hello")
        viewModel.setReplaceText("hi")
        runCurrent()
        
        viewModel.replaceFirst()
        runCurrent()
        
        assertEquals("hi world hello", viewModel.mainText.value)
        assertTrue(viewModel.undoState.value)
    }

    @Test
    fun testReplaceWithEmptyTextRemovesMatches() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("hello world hello")
        viewModel.setFindText("hello ")
        runCurrent()

        viewModel.replaceFirst()
        runCurrent()
        assertEquals("world hello", viewModel.mainText.value)

        viewModel.setFindText("hello")
        runCurrent()
        viewModel.replaceAll()
        runCurrent()
        assertEquals("world ", viewModel.mainText.value)
    }

    @Test
    fun testReplaceAll() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("hello world hello")
        viewModel.setFindText("hello")
        viewModel.setReplaceText("hi")
        runCurrent()
        
        viewModel.replaceAll()
        runCurrent()
        
        assertEquals("hi world hi", viewModel.mainText.value)
    }

    @Test
    fun testRegexReplaceAllWithCaptureGroups() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("01/05/2024")
        viewModel.setUseRegex(true)
        viewModel.setFindText("(\\d+)/(\\d+)/(\\d+)")
        viewModel.setReplaceText("\$3-\$2-\$1")
        runCurrent()

        viewModel.replaceAll()
        runCurrent()

        assertEquals("2024-05-01", viewModel.mainText.value)
    }

    @Test
    fun testRegexReplaceFirstWithCaptureGroups() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("a1 b2")
        viewModel.setUseRegex(true)
        viewModel.setFindText("(\\w)(\\d)")
        viewModel.setReplaceText("\$2\$1")
        runCurrent()

        viewModel.incrementCounter()
        viewModel.replaceFirst()
        runCurrent()

        assertEquals("a1 2b", viewModel.mainText.value)
    }

    @Test
    fun testInvalidRegexIsReported() = runTest {
        backgroundScope.launch { viewModel.patternValidation.collect() }
        backgroundScope.launch { viewModel.counterTotal.collect() }

        viewModel.initializeWith("a(b")
        viewModel.setFindText("(")
        runCurrent()
        assertTrue(viewModel.patternValidation.value.isValid)

        viewModel.setUseRegex(true)
        runCurrent()

        assertNotNull(viewModel.patternValidation.value.findError)
        assertEquals(0, viewModel.counterTotal.value)
    }

    @Test
    fun testMissingGroupInReplacementIsReported() = runTest {
        backgroundScope.launch { viewModel.patternValidation.collect() }

        viewModel.initializeWith("abc")
        viewModel.setUseRegex(true)
        viewModel.setFindText("(b)")
        viewModel.setReplaceText("\$2")
        runCurrent()

        assertNotNull(viewModel.patternValidation.value.replaceError)
    }

    @Test
    fun testWholeWordToggle() = runTest {
        backgroundScope.launch { viewModel.counterTotal.collect() }
        backgroundScope.launch { viewModel.wholeWord.collect() }

        viewModel.initializeWith("and sand")
        viewModel.setFindText("and")
        runCurrent()
        assertEquals(2, viewModel.counterTotal.value)

        viewModel.setWholeWord(true)
        runCurrent()
        assertTrue(viewModel.wholeWord.value)
        assertEquals(1, viewModel.counterTotal.value)
    }

    @Test
    fun testPreviewReplaceAllDoesNotChangeText() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.findRanges.collect() }
        backgroundScope.launch { viewModel.undoState.collect() }

        viewModel.initializeWith("hello world hello")
        viewModel.setFindText("hello")
        viewModel.setReplaceText("hi")
        runCurrent()

        viewModel.previewReplaceAll()
        assertEquals("hi world hi", viewModel.previewText.value)
        assertEquals("hello world hello", viewModel.mainText.value)
        assertFalse(viewModel.undoState.value)

        viewModel.endPreview()
        assertNull(viewModel.previewText.value)
        assertEquals("hello world hello", viewModel.mainText.value)
    }

    @Test
    fun testPreviewReplaceFirstUsesCurrentMatch() = runTest {
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("hello world hello")
        viewModel.setFindText("hello")
        viewModel.setReplaceText("hi")
        runCurrent()

        viewModel.previewReplaceFirst()
        assertEquals("hi world hello", viewModel.previewText.value)

        viewModel.endPreview()
        viewModel.incrementCounter()
        viewModel.previewReplaceFirst()
        assertEquals("hello world hi", viewModel.previewText.value)
    }

    @Test
    fun testPreviewReplaceFirstWithoutMatchDoesNothing() = runTest {
        backgroundScope.launch { viewModel.findRanges.collect() }

        viewModel.initializeWith("hello")
        viewModel.setFindText("xyz")
        runCurrent()

        viewModel.previewReplaceFirst()
        assertNull(viewModel.previewText.value)
    }

    @Test
    fun testApplyRuleFillsEverythingAndResetsTheCounter() = runTest {
        backgroundScope.launch { viewModel.findRanges.collect() }
        backgroundScope.launch { viewModel.counterTotal.collect() }

        viewModel.initializeWith("a1 b2 c3")
        viewModel.setFindText("x")
        viewModel.incrementCounter()

        val rule = FindReplaceRule("(\\w)(\\d)", "$2$1", FindOptions(ignoreCase = true, useRegex = true))
        viewModel.applyRule(rule)
        runCurrent()

        assertEquals(rule, viewModel.currentRule())
        assertEquals(rule.find, viewModel.findText.value)
        assertEquals(rule.replace, viewModel.replaceText.value)
        assertEquals(rule.options, viewModel.findOptions.value)
        assertEquals(3, viewModel.counterTotal.value)
        assertEquals(0, viewModel.counterIndex.value)
    }

    @Test
    fun testReplaceRecordsTheRuleInHistory() = runTest {
        every { settingsRepository.getKeepFindReplaceHistory() } returns true
        backgroundScope.launch { viewModel.findRanges.collect() }
        backgroundScope.launch { viewModel.patternValidation.collect() }

        viewModel.initializeWith("hello world")
        viewModel.setFindText("hello")
        viewModel.setReplaceText("hi")
        runCurrent()

        viewModel.replaceAll()
        verify { historyRepository.record(FindReplaceRule("hello", "hi"), any()) }

        viewModel.replaceFirst()
        verify(exactly = 1) { historyRepository.record(any(), any()) }
    }

    @Test
    fun testReplaceFirstRecordsTheRuleInHistory() = runTest {
        every { settingsRepository.getKeepFindReplaceHistory() } returns true
        backgroundScope.launch { viewModel.findRanges.collect() }
        backgroundScope.launch { viewModel.patternValidation.collect() }

        viewModel.initializeWith("hello world")
        viewModel.setFindText("world")
        viewModel.setReplaceText("there")
        runCurrent()

        viewModel.replaceFirst()

        verify { historyRepository.record(FindReplaceRule("world", "there"), any()) }
    }

    @Test
    fun testNothingIsRecordedWithoutMatchesPreviewsOrBadPatterns() = runTest {
        every { settingsRepository.getKeepFindReplaceHistory() } returns true
        backgroundScope.launch { viewModel.findRanges.collect() }
        backgroundScope.launch { viewModel.patternValidation.collect() }

        viewModel.initializeWith("hello")
        viewModel.setFindText("xyz")
        viewModel.setReplaceText("hi")
        runCurrent()
        viewModel.replaceAll()
        viewModel.replaceFirst()

        viewModel.setFindText("hello")
        runCurrent()
        viewModel.previewReplaceAll()
        viewModel.previewReplaceFirst()
        viewModel.endPreview()

        viewModel.setUseRegex(true)
        viewModel.setFindText("(")
        runCurrent()
        viewModel.replaceAll()

        verify(exactly = 0) { historyRepository.record(any(), any()) }
    }

    @Test
    fun testUndoRedo() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.undoState.collect() }
        backgroundScope.launch { viewModel.redoState.collect() }

        viewModel.initializeWith("initial")
        viewModel.updateMainText("changed")
        runCurrent()
        
        viewModel.undo()
        runCurrent()
        assertEquals("initial", viewModel.mainText.value)
        assertTrue(viewModel.redoState.value)
        
        viewModel.redo()
        runCurrent()
        assertEquals("changed", viewModel.mainText.value)
        assertFalse(viewModel.redoState.value)
    }

    @Test
    fun testReset() = runTest {
        backgroundScope.launch { viewModel.mainText.collect() }
        backgroundScope.launch { viewModel.findText.collect() }
        backgroundScope.launch { viewModel.counterTotal.collect() }

        viewModel.initializeWith("initial")
        viewModel.updateMainText("changed")
        viewModel.setFindText("h")
        runCurrent()
        
        viewModel.reset()
        runCurrent()
        
        assertEquals("initial", viewModel.mainText.value)
        assertEquals("", viewModel.findText.value)
        assertEquals(0, viewModel.counterTotal.value)
    }

    @Test
    fun testCounterNavigation() = runTest {
        backgroundScope.launch { viewModel.counterTotal.collect() }
        backgroundScope.launch { viewModel.counterIndex.collect() }

        viewModel.initializeWith("a a a")
        viewModel.setFindText("a")
        runCurrent()
        
        assertEquals(0, viewModel.counterIndex.value)
        viewModel.incrementCounter()
        assertEquals(1, viewModel.counterIndex.value)
        viewModel.incrementCounter()
        assertEquals(2, viewModel.counterIndex.value)
        viewModel.incrementCounter()
        assertEquals(0, viewModel.counterIndex.value) // wraps around
        
        viewModel.decrementCounter()
        assertEquals(2, viewModel.counterIndex.value) // wraps around
    }
}
