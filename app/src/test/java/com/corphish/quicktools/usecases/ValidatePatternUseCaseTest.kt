package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.PatternValidation
import com.corphish.quicktools.functions.TextFunctions
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ValidatePatternUseCaseTest {

    private lateinit var useCase: ValidatePatternUseCase
    private val textFunctions: TextFunctions = mockk()

    @Before
    fun setUp() {
        useCase = ValidatePatternUseCase(textFunctions)
    }

    @Test
    fun testExecute() {
        val options = FindOptions(useRegex = true)
        val expected = PatternValidation(findError = "Unclosed group")

        every { textFunctions.validatePattern("text", "(", "x", options) } returns expected

        assertEquals(expected, useCase.execute("text", "(", "x", options))
    }
}
