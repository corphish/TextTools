package com.corphish.quicktools.activities

import android.content.Context
import android.content.Intent
import com.corphish.quicktools.data.Constants
import com.corphish.quicktools.data.ProcessTextOrigin
import com.corphish.quicktools.data.processTextOrigin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class TextActionActivityIntentTest {

    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun testHandOffIntent_ForwardsResult() {
        val intent = TextActionActivity.handOffIntent(context, "result", ProcessTextOrigin())

        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_FORWARD_RESULT != 0)
    }

    @Test
    fun testHandOffIntent_TargetsTextActions() {
        val intent = TextActionActivity.handOffIntent(context, "result", ProcessTextOrigin())

        assertEquals(TextActionActivity::class.java.name, intent.component?.className)
    }

    @Test
    fun testHandOffIntent_CarriesExtras() {
        val intent = TextActionActivity.handOffIntent(context, "result", ProcessTextOrigin(readonly = true))

        assertEquals("result", intent.getStringExtra(Intent.EXTRA_PROCESS_TEXT))
        assertTrue(intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false))
        assertFalse(intent.getBooleanExtra(Constants.INTENT_FORCE_COPY, true))
    }

    @Test
    fun testHandOffIntent_HandsTheOriginOnAsItIs() {
        listOf(
            ProcessTextOrigin(),
            ProcessTextOrigin(readonly = true),
            ProcessTextOrigin(forceCopy = true),
            ProcessTextOrigin(readonly = true, forceCopy = true),
        ).forEach { origin ->
            val intent = TextActionActivity.handOffIntent(context, "result", origin)

            assertEquals(origin, intent.processTextOrigin())
        }
    }

    @Test
    fun testHandOffIntent_CarriesHueWhenGiven() {
        val intent = TextActionActivity.handOffIntent(context, "result", ProcessTextOrigin(), hue = 120f)

        assertEquals(120f, intent.getFloatExtra(Constants.INTENT_HUE, -1f))
    }

    @Test
    fun testHandOffIntent_OmitsHueWhenNotGiven() {
        val intent = TextActionActivity.handOffIntent(context, "result", ProcessTextOrigin())

        assertFalse(intent.hasExtra(Constants.INTENT_HUE))
    }
}
