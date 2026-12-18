package com.corphish.quicktools.usecases

import androidx.compose.ui.text.TextRange
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.repository.TextReplacementRepository
import io.mockk.mockk
import io.mockk.verify
import org.junit.Before
import org.junit.Test

class ReplaceTextUseCaseTest {

    private lateinit var useCase: ReplaceTextUseCase
    private val repository: TextReplacementRepository = mockk(relaxed = true)

    @Before
    fun setUp() {
        useCase = ReplaceTextUseCase(repository)
    }

    @Test
    fun testReplaceOne() {
        val range = TextRange(0, 5)
        val newText = "hi"
        
        val options = FindOptions(useRegex = true)

        useCase.replaceOne(range, "hello", newText, options)

        verify { repository.replaceOne(range, "hello", newText, options) }
    }

    @Test
    fun testReplaceAll() {
        val oldText = "hello"
        val newText = "hi"
        val options = FindOptions(ignoreCase = true)
        
        useCase.replaceAll(oldText, newText, options)
        
        verify { repository.replaceAll(oldText, newText, options) }
    }
}
