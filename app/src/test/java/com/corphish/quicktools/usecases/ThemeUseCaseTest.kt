package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.repository.ThemeRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class ThemeUseCaseTest {

    private val themeRepository: ThemeRepository = mockk(relaxed = true)
    private val appearance = MutableStateFlow(Appearance.DARK)
    private val sessionHue = MutableStateFlow(90f)
    private val customHue = MutableStateFlow<Float?>(null)
    private lateinit var themeUseCase: ThemeUseCase

    @Before
    fun setUp() {
        every { themeRepository.appearance } returns appearance
        every { themeRepository.sessionHue } returns sessionHue
        every { themeRepository.customHue } returns customHue
        themeUseCase = ThemeUseCase(themeRepository)
    }

    @Test
    fun testAppearance() {
        assertSame(appearance, themeUseCase.appearance)
    }

    @Test
    fun testSetAppearance() {
        themeUseCase.setAppearance(Appearance.LIGHT)
        verify { themeRepository.setAppearance(Appearance.LIGHT) }
    }

    @Test
    fun testSessionHue() {
        assertSame(sessionHue, themeUseCase.sessionHue)
    }

    @Test
    fun testCustomHue() {
        assertSame(customHue, themeUseCase.customHue)
    }

    @Test
    fun testSetHue_CustomIsKept() {
        themeUseCase.setHue(200f, isCustom = true)
        verify { themeRepository.setCustomHue(200f) }
        verify { themeRepository.setSessionHue(200f) }
    }

    @Test
    fun testSetHue_RandomLastsForTheSessionOnly() {
        themeUseCase.setHue(200f, isCustom = false)
        verify { themeRepository.setCustomHue(null) }
        verify { themeRepository.setSessionHue(200f) }
    }

    @Test
    fun testNewToolHue() {
        every { themeRepository.randomHue() } returns 15f
        assertEquals(15f, themeUseCase.newToolHue(), 0f)
    }

    @Test
    fun testNewToolHue_UsesCustomHue() {
        customHue.value = 45f
        assertEquals(45f, themeUseCase.newToolHue(), 0f)
        verify(exactly = 0) { themeRepository.randomHue() }
    }
}
