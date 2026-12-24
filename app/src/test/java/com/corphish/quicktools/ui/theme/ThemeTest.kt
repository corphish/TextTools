package com.corphish.quicktools.ui.theme

import com.corphish.quicktools.data.ThemeColor
import com.tabotabo.ui.color.ColorChoice
import com.tabotabo.ui.color.Hue
import com.tabotabo.ui.color.HueState
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeTest {

    private val materialYou = ColorChoice.Fixed("material_you", Hue(200f), "Material You")

    @Test
    fun testColorChoiceFor_Random() {
        assertEquals(ColorChoice.Random, colorChoiceFor(ThemeColor.Random, 120f, materialYou))
    }

    @Test
    fun testColorChoiceFor_Custom() {
        assertEquals(ColorChoice.Custom(Hue(120f)), colorChoiceFor(ThemeColor.Custom(120f), 120f, materialYou))
    }

    @Test
    fun testColorChoiceFor_ScreenKeepsHueOtherThanTheCustomOne() {
        assertEquals(ColorChoice.Random, colorChoiceFor(ThemeColor.Custom(120f), 42f, materialYou))
    }

    @Test
    fun testColorChoiceFor_MaterialYou() {
        assertEquals(materialYou, colorChoiceFor(ThemeColor.MaterialYou, 120f, materialYou))
    }

    @Test
    fun testColorChoiceFor_MaterialYouFallsBackToRandomWhenUnavailable() {
        assertEquals(ColorChoice.Random, colorChoiceFor(ThemeColor.MaterialYou, 120f, null))
    }

    @Test
    fun testToThemeColor() {
        assertEquals(ThemeColor.Random, ColorChoice.Random.toThemeColor())
        assertEquals(ThemeColor.Custom(120f), ColorChoice.Custom(Hue(120f)).toThemeColor())
        assertEquals(ThemeColor.MaterialYou, materialYou.toThemeColor())
    }

    @Test
    fun testShow_ChoiceWithItsOwnHue() {
        val hueState = HueState()
        hueState.show(materialYou, 120f)

        assertEquals(materialYou, hueState.choice)
        assertEquals(200f, hueState.hue.degrees, 0f)
    }

    @Test
    fun testShow_RandomUsesGivenHue() {
        val hueState = HueState(Hue(300f))
        hueState.show(ColorChoice.Random, 120f)

        assertEquals(ColorChoice.Random, hueState.choice)
        assertEquals(120f, hueState.hue.degrees, 0f)
    }
}
