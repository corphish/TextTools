package com.corphish.quicktools.repository

import android.content.Context
import android.content.SharedPreferences
import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.data.ThemeColor
import com.corphish.quicktools.functions.ThemeFunctions
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ThemeRepositoryImplTest {

    private val context: Context = mockk()
    private val sharedPreferences: SharedPreferences = mockk()
    private val editor: SharedPreferences.Editor = mockk(relaxed = true)
    private val themeFunctions: ThemeFunctions = mockk()

    @Before
    fun setUp() {
        every { context.packageName } returns "com.corphish.quicktools"
        every { context.getSharedPreferences("com.corphish.quicktools_preferences", Context.MODE_PRIVATE) } returns sharedPreferences
        every { sharedPreferences.edit() } returns editor
        every { themeFunctions.randomHue(any()) } returnsMany listOf(120f, 300f)
    }

    private fun createRepository(
        storedAppearance: String?,
        storedHue: Float? = null,
        storedMaterialYou: Boolean = false,
    ): ThemeRepositoryImpl {
        every { sharedPreferences.getString("appearance", null) } returns storedAppearance
        every { sharedPreferences.getBoolean("material_you", false) } returns storedMaterialYou
        every { sharedPreferences.contains("custom_hue") } returns (storedHue != null)
        every { sharedPreferences.getFloat("custom_hue", any()) } returns (storedHue ?: 0f)
        return ThemeRepositoryImpl(context, themeFunctions)
    }

    @Test
    fun testAppearance_DefaultsToSystemWhenUnset() {
        assertEquals(Appearance.SYSTEM, createRepository(null).appearance.value)
    }

    @Test
    fun testAppearance_ReadsStoredValue() {
        assertEquals(Appearance.DARK, createRepository("DARK").appearance.value)
    }

    @Test
    fun testAppearance_FallsBackOnUnknownValue() {
        assertEquals(Appearance.SYSTEM, createRepository("SEPIA").appearance.value)
    }

    @Test
    fun testSetAppearance_PersistsAndPublishes() {
        val repository = createRepository(null)
        repository.setAppearance(Appearance.LIGHT)

        verify { editor.putString("appearance", "LIGHT") }
        assertEquals(Appearance.LIGHT, repository.appearance.value)
    }

    @Test
    fun testSessionHue_StartsRandom() {
        assertEquals(120f, createRepository(null).sessionHue.value, 0f)
    }

    @Test
    fun testThemeColor_DefaultsToRandomWhenUnset() {
        assertEquals(ThemeColor.Random, createRepository(null).themeColor.value)
    }

    @Test
    fun testThemeColor_ReadsStoredHueAndStartsSessionWithIt() {
        val repository = createRepository(null, storedHue = 210f)

        assertEquals(ThemeColor.Custom(210f), repository.themeColor.value)
        assertEquals(210f, repository.sessionHue.value, 0f)
    }

    @Test
    fun testThemeColor_ReadsStoredMaterialYou() {
        assertEquals(ThemeColor.MaterialYou, createRepository(null, storedMaterialYou = true).themeColor.value)
    }

    @Test
    fun testSetThemeColor_Custom() {
        val repository = createRepository(null)
        repository.setThemeColor(ThemeColor.Custom(75f))

        verify { editor.putFloat("custom_hue", 75f) }
        verify { editor.putBoolean("material_you", false) }
        assertEquals(ThemeColor.Custom(75f), repository.themeColor.value)
    }

    @Test
    fun testSetThemeColor_MaterialYou() {
        val repository = createRepository(null, storedHue = 210f)
        repository.setThemeColor(ThemeColor.MaterialYou)

        verify { editor.putBoolean("material_you", true) }
        verify { editor.remove("custom_hue") }
        assertEquals(ThemeColor.MaterialYou, repository.themeColor.value)
    }

    @Test
    fun testSetThemeColor_RandomForgetsStoredValues() {
        val repository = createRepository(null, storedHue = 210f)
        repository.setThemeColor(ThemeColor.Random)

        verify { editor.putBoolean("material_you", false) }
        verify { editor.remove("custom_hue") }
        assertEquals(ThemeColor.Random, repository.themeColor.value)
    }

    @Test
    fun testSetSessionHue() {
        val repository = createRepository(null)
        repository.setSessionHue(45f)
        assertEquals(45f, repository.sessionHue.value, 0f)
    }

    @Test
    fun testRandomHue_DoesNotChangeSessionHue() {
        val repository = createRepository(null)
        assertEquals(300f, repository.randomHue(), 0f)
        assertEquals(120f, repository.sessionHue.value, 0f)
    }
}
