package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.SampleRecipes
import com.joshuahee.cookbook.ui.screens.buildRecipe
import com.joshuahee.cookbook.ui.screens.toLines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RecipeEditTest {

    @Test
    fun editing_keepsIdAndSampleImage() {
        val sample = SampleRecipes.all.first()
        val edited = buildRecipe(
            existing = sample,
            name = "  Better Pasta ",
            description = "Now with more garlic",
            cookTimeMinutes = 30,
            difficulty = Difficulty.Medium,
            category = sample.category,
            ingredientsText = "Pasta\nGarlic",
            stepsText = "1. Boil\n2. Toss",
            imageUri = null
        )
        assertEquals(sample.id, edited.id)
        assertEquals(sample.imageRes, edited.imageRes)
        assertEquals("Better Pasta", edited.name)
        assertEquals(30, edited.cookTimeMinutes)
        assertEquals(Difficulty.Medium, edited.difficulty)
        assertEquals(listOf("Pasta", "Garlic"), edited.ingredients)
        assertEquals(listOf("Boil", "Toss"), edited.steps)
    }

    @Test
    fun adding_createsNewId() {
        val a = buildRecipe(null, "Toast", "", 5, Difficulty.Easy, null, "", "", null)
        val b = buildRecipe(null, "Toast", "", 5, Difficulty.Easy, null, "", "", null)
        assertNotEquals(a.id, b.id)
    }

    @Test
    fun formPrefill_roundTripsIngredientsAndSteps() {
        val sample = SampleRecipes.all.first()
        // The edit form shows one item per line; saving unchanged must give the same lists.
        assertEquals(sample.ingredients, sample.ingredients.joinToString("\n").toLines())
        assertEquals(sample.steps, sample.steps.joinToString("\n").toLines())
    }
}
