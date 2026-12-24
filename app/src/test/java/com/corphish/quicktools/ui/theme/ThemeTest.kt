package com.corphish.quicktools.ui.theme

import com.tabotabo.ui.color.ColorChoice
import com.tabotabo.ui.color.Hue
import com.tabotabo.ui.color.HueState
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeTest {

    @Test
    fun testShow_CustomHue() {
        val hueState = HueState()
        hueState.show(120f, isCustom = true)

        assertEquals(ColorChoice.Custom(Hue(120f)), hueState.choice)
        assertEquals(120f, hueState.hue.degrees, 0f)
    }

    @Test
    fun testShow_RandomHueKeepsItsDegrees() {
        val hueState = HueState(Hue(300f))
        hueState.show(120f, isCustom = false)

        assertEquals(ColorChoice.Random, hueState.choice)
        assertEquals(120f, hueState.hue.degrees, 0f)
    }
}
