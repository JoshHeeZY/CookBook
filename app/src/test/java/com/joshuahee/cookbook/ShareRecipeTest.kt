package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.toShareText
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareRecipeTest {

    @Test
    fun shareText_includesWholeRecipe() {
        val recipe = Recipe(
            name = "Toast",
            description = "Crispy bread.",
            cookTimeMinutes = 5,
            difficulty = Difficulty.Easy,
            ingredients = listOf("2 slices bread", "Butter"),
            steps = listOf("Toast the bread.", "Spread the butter.")
        )
        val expected = """
            Toast

            Crispy bread.

            Time: 5 min
            Difficulty: Easy

            Ingredients
            • 2 slices bread
            • Butter

            Steps
            1. Toast the bread.
            2. Spread the butter.
        """.trimIndent()
        assertEquals(expected, recipe.toShareText())
    }

    @Test
    fun shareText_leavesOutEmptySections() {
        val recipe = Recipe(name = "Toast", description = " ", cookTimeMinutes = 5, difficulty = Difficulty.Easy)
        assertEquals("Toast\n\nTime: 5 min\nDifficulty: Easy", recipe.toShareText())
    }
}
