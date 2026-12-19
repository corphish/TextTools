package com.corphish.quicktools.activities

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.corphish.quicktools.R
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SettingsActivityTest {

    @get:Rule(order = 0)
    var hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<SettingsActivity>()

    @Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun testSettingsTitleIsDisplayed() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.title_activity_settings))
            .assertIsDisplayed()
    }

    @Test
    fun testAppSettingsSection() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.app))
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.mode_select_title))
            .assertIsDisplayed()

        // Context menu mode is edited in a sheet; picking an option shows it as the current value
        composeTestRule.onNodeWithTag("mode_edit_button")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("mode_option_1")
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mode_value")
            .assertTextEquals(composeTestRule.activity.getString(R.string.mode_multi_title))
    }

    @Test
    fun testAppearanceSetting() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.appearance))
            .performScrollTo()
            .assertIsDisplayed()

        // Edit opens the options sheet; picking dark shows it as the current value
        composeTestRule.onNodeWithTag("appearance_edit_button")
            .performClick()
        composeTestRule.onNodeWithTag("appearance_sheet")
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("appearance_option_2")
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("appearance_value")
            .assertTextEquals(composeTestRule.activity.getString(R.string.appearance_dark))

        composeTestRule.onNodeWithTag("appearance_shuffle_button")
            .assertHasClickAction()
    }

    @Test
    fun testResultHandlingSetting() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.eval_result_handling))
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("result_handling_edit_button")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithTag("result_handling_option_1")
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("result_handling_value")
            .assertTextEquals(composeTestRule.activity.getString(R.string.eval_mode_result))
    }

    @Test
    fun testMessagingSettingsSection() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.messaging))
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.prepend_country_code_title))
            .assertIsDisplayed()
        
        // Test toggling the switch area
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.prepend_country_code_title))
            .performClick()
    }

    @Test
    fun testEvaluateSettingsSection() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.eval_title_small))
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.decimal_points_title))
            .assertIsDisplayed()
    }

    @Test
    fun testAppInfoSettingsSection() {
        // Scroll to App Info section
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.app_info))
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.version))
            .performScrollTo()
            .assertIsDisplayed()
        
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.releases))
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun testDonateSettingsSection() {
        // Scroll to the donate section which is at the bottom
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.donate_msg))
            .performScrollTo()
            .assertIsDisplayed()

        // Handle multiple "Donate" strings if present
        composeTestRule.onAllNodesWithText(composeTestRule.activity.getString(R.string.donate))
            .onFirst()
            .performScrollTo()
            .assertIsDisplayed()
    }
}
