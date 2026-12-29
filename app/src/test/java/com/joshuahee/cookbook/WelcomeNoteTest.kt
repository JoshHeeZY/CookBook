package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.SampleRecipes
import com.joshuahee.cookbook.ui.shouldShowWelcomeNote
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WelcomeNoteTest {

    private val ownRecipe =
        Recipe(id = "own", name = "Toast", description = "", cookTimeMinutes = 5, difficulty = Difficulty.Easy)

    @Test
    fun shownWhileAnySampleIsLeft() {
        assertTrue(shouldShowWelcomeNote(SampleRecipes.all, dismissed = false))
        assertTrue(shouldShowWelcomeNote(listOf(ownRecipe, SampleRecipes.all.last()), dismissed = false))
    }

    @Test
    fun hiddenOnceDismissed() {
        assertFalse(shouldShowWelcomeNote(SampleRecipes.all, dismissed = true))
    }

    @Test
    fun hiddenWhenAllSamplesAreDeleted() {
        assertFalse(shouldShowWelcomeNote(listOf(ownRecipe), dismissed = false))
        assertFalse(shouldShowWelcomeNote(emptyList(), dismissed = false))
    }
}
