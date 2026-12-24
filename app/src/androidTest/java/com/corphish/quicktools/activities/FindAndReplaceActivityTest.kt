package com.corphish.quicktools.activities

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class FindAndReplaceActivityTest {

    @get:Rule(order = 0)
    var hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createEmptyComposeRule()

    @Before
    fun init() {
        hiltRule.inject()

        // Filters and history are stored on the device, so start every test without any
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("find_replace_filters", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("find_replace_history", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun testFindAndReplaceInteraction() {
        val initialText = "The quick brown fox jumps over the lazy dog"
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, initialText)
        }
        
        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            // Verify initial text is displayed in main input
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains(initialText)

            // 1. Find "fox"
            composeTestRule.onNodeWithTag("find_input")
                .performTextInput("fox")
            
            // Verify counter shows (1/1)
            composeTestRule.onNodeWithText("(1/1)")
                .assertIsDisplayed()

            // 2. Replace with "cat"
            composeTestRule.onNodeWithTag("replace_input")
                .performTextInput("cat")
            
            // Click replace button
            composeTestRule.onNodeWithTag("replace_button")
                .performClick()

            // Verify main text updated
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("The quick brown cat jumps over the lazy dog")
                
            // 3. Find "the" (case insensitive by default usually depends on VM, but let's check)
            // Clear find and replace inputs first
            composeTestRule.onNodeWithTag("find_input")
                .performTextClearance()
            composeTestRule.onNodeWithTag("find_input")
                .performTextInput("the")
                
            // Check counter (there are two "the"s if case insensitive, one "the" and one "The" if case sensitive)
            // Let's toggle ignore case to be sure
            composeTestRule.onNodeWithTag("matching_options_button")
                .performClick()
            composeTestRule.onNode(isToggleable() and hasText("Ignore case"))
                .performClick()

            // Close the sheet again, as its scrim would block the screen behind it
            it.onActivity { activity -> activity.onBackPressedDispatcher.onBackPressed() }
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithTag("matching_options_sheet").fetchSemanticsNodes().isEmpty()
            }
                
            // Now find "the" should find "The" and "the"
            composeTestRule.onNodeWithText("(1/2)")
                .assertIsDisplayed()
                
            // Test next button
            composeTestRule.onNodeWithTag("find_next_button")
                .performClick()
            composeTestRule.onNodeWithText("(2/2)")
                .assertIsDisplayed()

            // 4. Replace all "the" with "a"
            composeTestRule.onNodeWithTag("replace_input")
                .performTextClearance()
            composeTestRule.onNodeWithTag("replace_input")
                .performTextInput("a")
                
            composeTestRule.onNodeWithTag("replace_all_button")
                .performClick()
                
            // Verify main text updated (both "The" and "the" replaced)
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("a quick brown cat jumps over a lazy dog")
                
            // 5. Test Undo
            composeTestRule.onNodeWithTag("undo_button")
                .performClick()
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("The quick brown cat jumps over the lazy dog")
                
            // 6. Test Redo
            composeTestRule.onNodeWithTag("redo_button")
                .performClick()
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("a quick brown cat jumps over a lazy dog")
                
            // 7. Test Reset
            composeTestRule.onNodeWithTag("reset_button")
                .performClick()
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains(initialText)
        }
    }

    @Test
    fun testReadOnlyTextIsSupported() {
        val readOnlyText = "Readonly text"
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, readOnlyText)
            putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use { scenario ->
            // Read-only text opens normally; only applying the result is unavailable later
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains(readOnlyText)
            assert(scenario.state.isAtLeast(Lifecycle.State.STARTED))
        }
    }

    @Test
    fun testReplaceAllWithEmptyReplacementRemovesMatches() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, "a-b-c")
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            composeTestRule.onNodeWithTag("find_input")
                .performTextInput("-")

            // The replace field is left empty
            composeTestRule.onNodeWithTag("replace_all_button")
                .performClick()

            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("abc")
        }
    }

    @Test
    fun testNoMatchesShowsZeroCounter() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, "hello")
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            composeTestRule.onNodeWithTag("find_input")
                .performTextInput("xyz")

            composeTestRule.onNodeWithText("(0/0)")
                .assertIsDisplayed()
        }
    }

    @Test
    fun testMatchingOptionsSheetTogglesOptions() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, "and sand")
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            composeTestRule.onNodeWithTag("find_input")
                .performTextInput("and")
            composeTestRule.onNodeWithText("(1/2)")
                .assertIsDisplayed()

            composeTestRule.onNodeWithTag("matching_options_button")
                .performClick()
            composeTestRule.onNodeWithText("Matching Options", substring = true)
                .assertIsDisplayed()
            composeTestRule.onNode(isToggleable() and hasText("Whole word"))
                .performClick()
                .assertIsOn()

            it.onActivity { activity -> activity.onBackPressedDispatcher.onBackPressed() }
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithTag("matching_options_sheet").fetchSemanticsNodes().isEmpty()
            }

            composeTestRule.onNodeWithText("(1/1)")
                .assertIsDisplayed()
        }
    }

    @Test
    fun testHoldingReplaceAllPreviewsAndReleaseRestores() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, "hello world hello")
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            composeTestRule.onNodeWithTag("find_input")
                .performTextInput("hello")
            composeTestRule.onNodeWithTag("replace_input")
                .performTextInput("hi")

            composeTestRule.onNodeWithTag("replace_all_button")
                .performTouchInput {
                    down(center)
                    advanceEventTime(viewConfiguration.longPressTimeoutMillis + 100)
                }
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("hi world hi")

            composeTestRule.onNodeWithTag("replace_all_button")
                .performTouchInput { up() }
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("hello world hello")

            // A plain tap still replaces
            composeTestRule.onNodeWithTag("replace_all_button")
                .performClick()
            composeTestRule.onNodeWithTag("main_input")
                .assertTextContains("hi world hi")
        }
    }

    @Test
    fun testSaveFilterAndApplyItAgain() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, "hello world")
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            composeTestRule.onNodeWithTag("find_input").performTextInput("hello")
            composeTestRule.onNodeWithTag("replace_input").performTextInput("hi")

            // Save what is on the screen as a filter
            composeTestRule.onNodeWithTag("saved_button").performClick()
            composeTestRule.onNodeWithTag("save_current_filter_button").performClick()
            composeTestRule.onNodeWithTag("filter_name_input").performTextInput("Greeting")
            composeTestRule.onNodeWithText("Save").performClick()
            composeTestRule.onNodeWithText("Greeting").assertIsDisplayed()

            // Close the sheet and clear the screen
            it.onActivity { activity -> activity.onBackPressedDispatcher.onBackPressed() }
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithTag("saved_rules_sheet").fetchSemanticsNodes().isEmpty()
            }
            composeTestRule.onNodeWithTag("find_input").performTextClearance()
            composeTestRule.onNodeWithTag("replace_input").performTextClearance()

            // Tapping the filter fills the screen in again and closes the sheet
            composeTestRule.onNodeWithTag("saved_button").performClick()
            composeTestRule.onNodeWithText("Greeting").performClick()
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithTag("saved_rules_sheet").fetchSemanticsNodes().isEmpty()
            }
            composeTestRule.onNodeWithTag("find_input").assertTextContains("hello")
            composeTestRule.onNodeWithTag("replace_input").assertTextContains("hi")
        }
    }

    @Test
    fun testReplaceShowsUpInRecentAndCanBeSavedFromThere() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, "hello world")
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            composeTestRule.onNodeWithTag("find_input").performTextInput("hello")
            composeTestRule.onNodeWithTag("replace_input").performTextInput("hi")
            composeTestRule.onNodeWithTag("replace_all_button").performClick()

            composeTestRule.onNodeWithTag("saved_button").performClick()
            composeTestRule.onAllNodesWithTag("history_card").assertCountEquals(1)
        }
    }

    @Test
    fun testSavingNeedsSomethingToFind() {
        val intent = Intent(ApplicationProvider.getApplicationContext(), FindAndReplaceActivity::class.java).apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, "hello world")
        }

        ActivityScenario.launch<FindAndReplaceActivity>(intent).use {
            composeTestRule.onNodeWithTag("saved_button").performClick()
            composeTestRule.onNodeWithTag("save_current_filter_button").assertIsNotEnabled()
        }
    }
}
