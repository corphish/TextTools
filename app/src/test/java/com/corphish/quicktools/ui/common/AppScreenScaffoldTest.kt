package com.corphish.quicktools.ui.common

import androidx.compose.ui.unit.dp
import com.tabotabo.ui.layout.SizeClass
import org.junit.Assert.assertEquals
import org.junit.Test

class AppScreenScaffoldTest {

    @Test
    fun testSizeClassFor_Phone() {
        assertEquals(SizeClass.Compact, sizeClassFor(411.dp))
    }

    @Test
    fun testSizeClassFor_JustBelowThreshold() {
        assertEquals(SizeClass.Compact, sizeClassFor(599.dp))
    }

    @Test
    fun testSizeClassFor_AtThreshold() {
        assertEquals(SizeClass.Expanded, sizeClassFor(600.dp))
    }

    @Test
    fun testSizeClassFor_Tablet() {
        assertEquals(SizeClass.Expanded, sizeClassFor(800.dp))
    }

    @Test
    fun testScaledMargin_RoundsDownToScale() {
        // 411 * 0.08 = 32.88
        assertEquals(32.dp, scaledMargin(411.dp, 0.08f))
    }

    @Test
    fun testScaledMargin_RoundsUpToScale() {
        // 360 * 0.04 = 14.4
        assertEquals(16.dp, scaledMargin(360.dp, 0.04f))
    }

    @Test
    fun testScaledMargin_Zero() {
        assertEquals(0.dp, scaledMargin(0.dp, 0.08f))
    }
}
