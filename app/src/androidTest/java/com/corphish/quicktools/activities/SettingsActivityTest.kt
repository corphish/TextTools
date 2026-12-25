package com.corphish.quicktools.activities

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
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

    /** The node matching [matcher] inside the setting tagged [settingTag]. */
    private fun onSetting(settingTag: String, matcher: SemanticsMatcher) =
        composeTestRule.onNode(matcher and hasAnyAncestor(hasTestTag(settingTag)))

    /**
     * Opens the options sheet of the setting tagged [settingTag] with the button described by
     * [edit], picks [option] and closes the sheet.
     */
    private fun pickOption(settingTag: String, @StringRes option: Int, @StringRes edit: Int = R.string.edit) {
        val activity = composeTestRule.activity
        onSetting(settingTag, hasContentDescription(activity.getString(edit)))
            .performScrollTo()
            .performClick()
        composeTestRule.onNode(isSelectable() and hasText(activity.getString(option)))
            .performClick()
            .assertIsSelected()
        composeTestRule.onNodeWithText(activity.getString(R.string.done))
            .performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodes(isSelectable()).fetchSemanticsNodes().isEmpty()
        }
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
        pickOption("mode_setting", R.string.mode_multi_title)
        onSetting("mode_setting", hasText(composeTestRule.activity.getString(R.string.mode_multi_title)))
            .assertIsDisplayed()
    }

    @Test
    fun testAppearanceSetting() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.appearance))
            .performScrollTo()
            .assertIsDisplayed()

        // Edit opens the options sheet; picking dark shows it as the current value
        pickOption("appearance_setting", R.string.appearance_dark)
        onSetting("appearance_setting", hasText(composeTestRule.activity.getString(R.string.appearance_dark)))
            .assertIsDisplayed()
    }

    @Test
    fun testColorSetting() {
        val activity = composeTestRule.activity

        // Touching the hue slider makes the color the user's own
        onSetting("appearance_setting", hasContentDescription(activity.getString(R.string.color_hue)))
            .performScrollTo()
            .performTouchInput { click(center) }
        onSetting("appearance_setting", hasText(activity.getString(R.string.color_custom)))
            .assertIsDisplayed()

        // Shuffling makes it random again
        onSetting("appearance_setting", hasContentDescription(activity.getString(R.string.shuffle_colors)))
            .performClick()
        onSetting("appearance_setting", hasText(activity.getString(R.string.color_random)))
            .assertIsDisplayed()
    }

    @Test
    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.S)
    fun testMaterialYouColor() {
        val activity = composeTestRule.activity
        pickOption("appearance_setting", R.string.color_material_you, edit = R.string.edit_color)
        onSetting("appearance_setting", hasText(activity.getString(R.string.color_material_you)))
            .assertIsDisplayed()

        // Shuffling leaves Material You for a random color
        onSetting("appearance_setting", hasContentDescription(activity.getString(R.string.shuffle_colors)))
            .performClick()
        onSetting("appearance_setting", hasText(activity.getString(R.string.color_random)))
            .assertIsDisplayed()
    }

    @Test
    fun testResultHandlingSetting() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.eval_result_handling))
            .performScrollTo()
            .assertIsDisplayed()

        pickOption("result_handling_setting", R.string.eval_mode_result)
        onSetting("result_handling_setting", hasText(composeTestRule.activity.getString(R.string.eval_mode_result)))
            .assertIsDisplayed()
    }

    @Test
    fun testMessagingSettingsSection() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.messaging))
            .performScrollTo()
            .assertIsDisplayed()

        val title = composeTestRule.activity.getString(R.string.prepend_country_code_title)
        composeTestRule.onNodeWithText(title)
            .assertIsDisplayed()

        // The switch is described by its title; tapping it twice turns it one way and back
        val switch = composeTestRule.onNode(isToggleable() and hasContentDescription(title))
            .performScrollTo()
        val initial = switch.fetchSemanticsNode().config[SemanticsProperties.ToggleableState]
        switch.performClick()
        switch.assert(!SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, initial))
        switch.performClick()
        switch.assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, initial))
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

        // Both donation options are offered
        listOf(R.string.github_sponsors, R.string.paypal).forEach { option ->
            composeTestRule.onNodeWithText(composeTestRule.activity.getString(option))
                .performScrollTo()
                .assertIsDisplayed()
                .assertHasClickAction()
        }
    }
}
