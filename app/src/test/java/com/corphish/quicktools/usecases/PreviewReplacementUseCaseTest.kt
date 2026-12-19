package com.corphish.quicktools.usecases

import androidx.compose.ui.text.TextRange
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.functions.TextFunctions
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PreviewReplacementUseCaseTest {

    private lateinit var useCase: PreviewReplacementUseCase
    private val textFunctions: TextFunctions = mockk()
    private val options = FindOptions(useRegex = true)

    @Before
    fun setUp() {
        useCase = PreviewReplacementUseCase(textFunctions)
    }

    @Test
    fun testPreviewOne() {
        val range = TextRange(0, 5)
        every { textFunctions.replaceOne("hello", range, "hello", "hi", options) } returns "hi"

        assertEquals("hi", useCase.previewOne("hello", range, "hello", "hi", options))
    }

    @Test
    fun testPreviewAll() {
        every { textFunctions.replaceAll("hello hello", "hello", "hi", options) } returns "hi hi"

        assertEquals("hi hi", useCase.previewAll("hello hello", "hello", "hi", options))
    }
}
