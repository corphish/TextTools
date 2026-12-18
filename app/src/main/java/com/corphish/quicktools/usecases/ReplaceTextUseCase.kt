package com.corphish.quicktools.usecases

import androidx.compose.ui.text.TextRange
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.repository.TextReplacementRepository
import javax.inject.Inject

/**
 * Use case to replace text.
 */
class ReplaceTextUseCase @Inject constructor(
    private val textReplacementRepository: TextReplacementRepository
) {
    fun replaceOne(range: TextRange, findText: String, replacement: String, options: FindOptions) {
        textReplacementRepository.replaceOne(range, findText, replacement, options)
    }

    fun replaceAll(findText: String, replacement: String, options: FindOptions) {
        textReplacementRepository.replaceAll(findText, replacement, options)
    }
}
