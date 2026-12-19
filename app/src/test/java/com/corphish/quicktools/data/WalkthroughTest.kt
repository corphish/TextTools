package com.corphish.quicktools.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkthroughTest {

    private fun step(target: String) = WalkthroughStep(target, 1, 2)

    @Test
    fun testTargetIds_AreDistinct() {
        val walkthrough = Walkthrough("main", listOf(step("a"), step("b"), step("a")))
        assertEquals(setOf("a", "b"), walkthrough.targetIds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRequiresSteps() {
        Walkthrough("main", emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRequiresPositiveVersion() {
        Walkthrough("main", listOf(step("a")), version = 0)
    }

    @Test
    fun testFindReplaceWalkthrough_ExplainsPreview() {
        val targets = Walkthroughs.FIND_REPLACE.targetIds
        assertTrue(targets.contains(WalkthroughTargets.FIND_REPLACE_REPLACE_BUTTONS))
        assertTrue(targets.contains(WalkthroughTargets.FIND_REPLACE_SAVED))
        // The tour changed with the preview step, so it is shown again
        assertTrue(Walkthroughs.FIND_REPLACE.version >= 3)
    }

    @Test
    fun testFindReplaceRegexWalkthrough_IsSeparateFromTheMainTour() {
        val regex = Walkthroughs.FIND_REPLACE_REGEX
        assertTrue(Walkthroughs.ALL.contains(regex))
        assertEquals(
            setOf(WalkthroughTargets.FIND_REPLACE_REGEX_FIND, WalkthroughTargets.FIND_REPLACE_REGEX_REPLACE),
            regex.targetIds
        )
        // None of its targets may be needed by the main tour, or it would start together with it
        assertTrue(regex.targetIds.intersect(Walkthroughs.FIND_REPLACE.targetIds).isEmpty())
    }

    @Test
    fun testAppWalkthroughs_HaveUniqueKeys() {
        val keys = Walkthroughs.ALL.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        assertTrue(Walkthroughs.ALL.contains(Walkthroughs.MAIN))
        assertTrue(Walkthroughs.ALL.contains(Walkthroughs.SIMULATION))
        assertTrue(Walkthroughs.ALL.contains(Walkthroughs.TRANSFORM))
        assertTrue(Walkthroughs.ALL.contains(Walkthroughs.TEXT_ANALYSIS))
        assertTrue(Walkthroughs.ALL.contains(Walkthroughs.NUMBER_ANALYSIS))
        assertTrue(Walkthroughs.ALL.contains(Walkthroughs.FIND_REPLACE))
        assertTrue(Walkthroughs.ALL.containsAll(listOf(Walkthroughs.TEMPLATE_CREATE, Walkthroughs.TEMPLATE_EDIT, Walkthroughs.TEMPLATE_MANAGE, Walkthroughs.TEMPLATE_APPLY)))
        assertTrue(Walkthroughs.ALL.contains(Walkthroughs.TEXT_ACTIONS))
    }
}
