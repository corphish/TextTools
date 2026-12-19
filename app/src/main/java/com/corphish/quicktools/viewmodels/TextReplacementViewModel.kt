package com.corphish.quicktools.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.data.PatternValidation
import com.corphish.quicktools.repository.TextReplacementRepository
import com.corphish.quicktools.usecases.FindOccurrencesUseCase
import com.corphish.quicktools.usecases.ManageHistoryUseCase
import com.corphish.quicktools.usecases.PreviewReplacementUseCase
import com.corphish.quicktools.usecases.ReplaceTextUseCase
import com.corphish.quicktools.usecases.ValidatePatternUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class TextReplacementViewModel @Inject constructor(
    private val textReplacementRepository: TextReplacementRepository,
    private val findOccurrencesUseCase: FindOccurrencesUseCase,
    private val replaceTextUseCase: ReplaceTextUseCase,
    private val validatePatternUseCase: ValidatePatternUseCase,
    private val previewReplacementUseCase: PreviewReplacementUseCase,
    private val manageHistoryUseCase: ManageHistoryUseCase,
) : ViewModel() {

    // Main text state from repository
    val mainText = textReplacementRepository.state.map { it.currentText }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        textReplacementRepository.state.value.currentText
    )

    // Undo/Redo states
    val undoState = textReplacementRepository.state.map { it.canUndo }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        false
    )

    val redoState = textReplacementRepository.state.map { it.canRedo }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        false
    )

    // Find and replace text states
    private val _findText = MutableStateFlow("")
    private val _replaceText = MutableStateFlow("")
    private val _findOptions = MutableStateFlow(FindOptions())
    val findText = _findText.asStateFlow()
    val replaceText = _replaceText.asStateFlow()
    val findOptions = _findOptions.asStateFlow()
    val ignoreCase = findOptions.map { it.ignoreCase }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        false
    )
    val wholeWord = findOptions.map { it.wholeWord }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        false
    )
    val useRegex = findOptions.map { it.useRegex }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        false
    )

    // Text a replacement would produce while it is being previewed; null when not previewing
    private val _previewText = MutableStateFlow<String?>(null)
    val previewText = _previewText.asStateFlow()

    // Counter states
    private val _counterIndex = MutableStateFlow(0)
    val counterIndex = _counterIndex.asStateFlow()

    // Find range state and counter total derived from find results
    val findRanges = combine(
        textReplacementRepository.state,
        _findText,
        _findOptions
    ) { state, findText, options ->
        if (findText.isNotEmpty()) {
            findOccurrencesUseCase.execute(state.currentText, findText, options)
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Whether the pattern and the replacement are usable
    val patternValidation = combine(
        textReplacementRepository.state,
        _findText,
        _replaceText,
        _findOptions
    ) { state, findText, replaceText, options ->
        validatePatternUseCase.execute(state.currentText, findText, replaceText, options)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, PatternValidation())

    val counterTotal = findRanges.map { it.size }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        0
    )

    fun initializeWith(originalString: String) {
        textReplacementRepository.init(originalString)
    }

    fun undo() {
        textReplacementRepository.undo()
        resetCounter()
    }

    fun redo() {
        textReplacementRepository.redo()
        resetCounter()
    }

    fun reset() {
        textReplacementRepository.reset()
        _findText.value = ""
        _replaceText.value = ""
        resetCounter()
    }

    fun replaceFirst() {
        val ranges = findRanges.value
        val index = _counterIndex.value
        if (ranges.isNotEmpty() && index < ranges.size) {
            recordHistory()
            replaceTextUseCase.replaceOne(ranges[index], _findText.value, _replaceText.value, _findOptions.value)
            resetCounter()
        }
    }

    fun replaceAll() {
        if (findRanges.value.isNotEmpty()) recordHistory()
        replaceTextUseCase.replaceAll(_findText.value, _replaceText.value, _findOptions.value)
        resetCounter()
    }

    /**
     * Starts previewing replacing the current match, without changing the text.
     * Does nothing if there is no current match.
     */
    fun previewReplaceFirst() {
        val ranges = findRanges.value
        val index = _counterIndex.value
        if (index in ranges.indices) {
            _previewText.value = previewReplacementUseCase.previewOne(
                textReplacementRepository.state.value.currentText,
                ranges[index],
                _findText.value,
                _replaceText.value,
                _findOptions.value
            )
        }
    }

    /**
     * Starts previewing replacing all matches, without changing the text.
     */
    fun previewReplaceAll() {
        _previewText.value = previewReplacementUseCase.previewAll(
            textReplacementRepository.state.value.currentText,
            _findText.value,
            _replaceText.value,
            _findOptions.value
        )
    }

    /**
     * Ends any preview, bringing the real text back.
     */
    fun endPreview() {
        _previewText.value = null
    }

    /**
     * Fills in the find text, the replacement and the matching options from [rule] in one go.
     */
    fun applyRule(rule: FindReplaceRule) {
        _findText.value = rule.find
        _replaceText.value = rule.replace
        _findOptions.value = rule.options
        resetCounter()
    }

    /** The rule the screen currently has, which is what a replacement uses and what is saved. */
    fun currentRule() = FindReplaceRule(_findText.value, _replaceText.value, _findOptions.value)

    /** Remembers the current rule as recently used, if it is usable. */
    private fun recordHistory() {
        if (patternValidation.value.isValid) manageHistoryUseCase.record(currentRule())
    }

    fun setFindText(text: String) {
        _findText.value = text
        resetCounter()
    }

    fun setReplaceText(text: String) {
        _replaceText.value = text
    }

    fun setIgnoreCase(state: Boolean) {
        _findOptions.update { it.copy(ignoreCase = state) }
        resetCounter()
    }

    fun setWholeWord(state: Boolean) {
        _findOptions.update { it.copy(wholeWord = state) }
        resetCounter()
    }

    fun setUseRegex(state: Boolean) {
        _findOptions.update { it.copy(useRegex = state) }
        resetCounter()
    }

    fun updateMainText(text: String) {
        textReplacementRepository.updateText(text)
        resetCounter()
    }

    private fun resetCounter() {
        _counterIndex.value = 0
    }

    fun decrementCounter() {
        val total = counterTotal.value
        if (total > 0) {
            _counterIndex.value = (_counterIndex.value - 1 + total) % total
        }
    }

    fun incrementCounter() {
        val total = counterTotal.value
        if (total > 0) {
            _counterIndex.value = (_counterIndex.value + 1) % total
        }
    }
}
