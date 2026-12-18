package com.corphish.quicktools.repository

import androidx.compose.ui.text.TextRange
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.functions.TextFunctions
import com.corphish.quicktools.text.TextReplacementManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TextReplacementRepositoryImpl @Inject constructor(
    private val textFunctions: TextFunctions
) : TextReplacementRepository {
    private var manager: TextReplacementManager? = null
    private val _state = MutableStateFlow(TextReplacementState())
    override val state: StateFlow<TextReplacementState> = _state.asStateFlow()

    override fun init(text: String) {
        manager = TextReplacementManager(text)
        updateState(text)
    }

    override fun updateText(text: String) {
        manager?.updateText(text)
        updateState(text)
    }

    override fun replaceOne(range: TextRange, findText: String, replacement: String, options: FindOptions) {
        val current = manager?.currentText() ?: return
        val expanded = textFunctions.replacementFor(current, range, findText, replacement, options) ?: return
        val result = manager?.replaceOne(range, expanded)
        if (result != null) {
            updateState(result)
        }
    }

    override fun replaceAll(findText: String, replacement: String, options: FindOptions) {
        val current = manager?.currentText() ?: return
        val result = textFunctions.replaceAll(current, findText, replacement, options)
        if (result != current) {
            updateText(result)
        }
    }

    override fun undo() {
        val result = manager?.undo()
        if (result != null) {
            updateState(result)
        }
    }

    override fun redo() {
        val result = manager?.redo()
        if (result != null) {
            updateState(result)
        }
    }

    override fun reset() {
        val result = manager?.reset()
        if (result != null) {
            updateState(result)
        }
    }

    private fun updateState(currentText: String) {
        _state.value = TextReplacementState(
            currentText = currentText,
            canUndo = manager?.canUndo() ?: false,
            canRedo = manager?.canRedo() ?: false
        )
    }
}
