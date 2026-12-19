package com.corphish.quicktools.data

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProcessTextOriginTest {

    @Test
    fun testMissingExtrasAreNotReadOnlyAndNotForcedToCopy() {
        val origin = Intent().processTextOrigin()

        assertFalse(origin.readonly)
        assertFalse(origin.forceCopy)
        assertTrue(origin.canApply)
    }

    @Test
    fun testGivenExtrasAreUsedAsTheyAre() {
        val readonly = Intent().putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true).processTextOrigin()
        val editable = Intent().putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false).processTextOrigin()
        val forced = Intent().putExtra(Constants.INTENT_FORCE_COPY, true).processTextOrigin()

        assertEquals(ProcessTextOrigin(readonly = true), readonly)
        assertEquals(ProcessTextOrigin(readonly = false), editable)
        assertEquals(ProcessTextOrigin(forceCopy = true), forced)
    }

    @Test
    fun testCanApplyOnlyWhenEditableAndNotForcedToCopy() {
        assertTrue(ProcessTextOrigin(readonly = false, forceCopy = false).canApply)
        assertFalse(ProcessTextOrigin(readonly = true, forceCopy = false).canApply)
        assertFalse(ProcessTextOrigin(readonly = false, forceCopy = true).canApply)
        assertFalse(ProcessTextOrigin(readonly = true, forceCopy = true).canApply)
    }

    @Test
    fun testPuttingWritesExplicitValuesEvenForDefaults() {
        val intent = Intent().putProcessTextOrigin(ProcessTextOrigin())

        assertTrue(intent.hasExtra(Intent.EXTRA_PROCESS_TEXT_READONLY))
        assertTrue(intent.hasExtra(Constants.INTENT_FORCE_COPY))
    }

    @Test
    fun testWhatIsPutIsWhatIsRead() {
        listOf(
            ProcessTextOrigin(readonly = false, forceCopy = false),
            ProcessTextOrigin(readonly = true, forceCopy = false),
            ProcessTextOrigin(readonly = false, forceCopy = true),
            ProcessTextOrigin(readonly = true, forceCopy = true),
        ).forEach { origin ->
            assertEquals(origin, Intent().putProcessTextOrigin(origin).processTextOrigin())
        }
    }
}
