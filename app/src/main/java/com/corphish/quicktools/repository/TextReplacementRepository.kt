package com.corphish.quicktools.repository

import androidx.compose.ui.text.TextRange
import com.corphish.quicktools.data.FindOptions
import kotlinx.coroutines.flow.StateFlow

data class TextReplacementState(
    val currentText: String = "",
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
)

interface TextReplacementRepository {
    val state: StateFlow<TextReplacementState>
    fun init(text: String)
    fun updateText(text: String)
    fun replaceOne(range: TextRange, findText: String, replacement: String, options: FindOptions)
    fun replaceAll(findText: String, replacement: String, options: FindOptions)
    fun undo()
    fun redo()
    fun reset()
}
