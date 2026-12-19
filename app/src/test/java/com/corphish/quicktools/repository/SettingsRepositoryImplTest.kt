package com.corphish.quicktools.repository

import android.content.Context
import android.content.SharedPreferences
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingsRepositoryImplTest {

    private lateinit var repository: SettingsRepositoryImpl
    private val context: Context = mockk()
    private val sharedPreferences: SharedPreferences = mockk()
    private val editor: SharedPreferences.Editor = mockk(relaxed = true)

    @Before
    fun setUp() {
        every { context.packageName } returns "com.corphish.quicktools"
        every { context.getSharedPreferences("com.corphish.quicktools_preferences", Context.MODE_PRIVATE) } returns sharedPreferences
        every { sharedPreferences.edit() } returns editor

        repository = SettingsRepositoryImpl(context)
    }

    @Test
    fun testPrependCountryCodeEnabled() {
        every { sharedPreferences.getBoolean("prepend_country_code_enabled", false) } returns true
        assertEquals(true, repository.getPrependCountryCodeEnabled())

        repository.setPrependCountryCodeEnabled(true)
        verify { editor.putBoolean("prepend_country_code_enabled", true) }
    }

    @Test
    fun testPrependCountryCode() {
        every { sharedPreferences.getString("prepend_country_code", "") } returns "+91"
        assertEquals("+91", repository.getPrependCountryCode())

        repository.setPrependCountryCode("+1")
        verify { editor.putString("prepend_country_code", "+1") }
    }

    @Test
    fun testDecimalPoints() {
        every { sharedPreferences.getInt("decimal_points", 2) } returns 3
        assertEquals(3, repository.getDecimalPoints())

        repository.setDecimalPoints(4)
        verify { editor.putInt("decimal_points", 4) }
    }

    @Test
    fun testEvaluateResultMode() {
        every { sharedPreferences.getInt("eval_result_mode", 0) } returns 1
        assertEquals(1, repository.getEvaluateResultMode())

        repository.setEvaluateResultMode(2)
        verify { editor.putInt("eval_result_mode", 2) }
    }

    @Test
    fun testEvaluateResultMode_LegacyCopyModeFallsBackToAsk() {
        // 3 was the removed "copy to clipboard" mode
        every { sharedPreferences.getInt("eval_result_mode", 0) } returns 3
        assertEquals(0, repository.getEvaluateResultMode())
    }

    @Test
    fun testKeepFindReplaceHistoryIsOnByDefault() {
        every { sharedPreferences.getBoolean("keep_find_replace_history", true) } returns true
        assertEquals(true, repository.getKeepFindReplaceHistory())

        repository.setKeepFindReplaceHistory(false)
        verify { editor.putBoolean("keep_find_replace_history", false) }
    }

    @Test
    fun testOnboardingDone() {
        every { sharedPreferences.getBoolean("onboarding_done", false) } returns true
        assertEquals(true, repository.getOnboardingDone())

        repository.setOnboardingDone(true)
        verify { editor.putBoolean("onboarding_done", true) }
    }
}
