package com.corphish.quicktools.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MaterialYouTest {

    @Test
    fun testMaterialYouChoice_UsesHueOfColor() {
        val choice = materialYouChoice(Color(0xFF0000FF), "Material You")

        assertEquals("Material You", choice?.label)
        assertEquals(240f, choice?.hue?.degrees ?: -1f, 0.5f)
    }

    @Test
    fun testMaterialYouChoice_NullForGray() {
        assertNull(materialYouChoice(Color(0xFF777777), "Material You"))
    }
}
