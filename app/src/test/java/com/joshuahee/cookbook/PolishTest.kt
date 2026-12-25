package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.SampleRecipes
import com.joshuahee.cookbook.data.ingredientCount
import com.joshuahee.cookbook.ui.screens.formHasChanges
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PolishTest {

    @Test
    fun ingredientCount_usesSingularForOne() {
        assertEquals("0 ingredients", ingredientCount(0))
        assertEquals("1 ingredient", ingredientCount(1))
        assertEquals("6 ingredients", ingredientCount(6))
    }

    @Test
    fun newRecipe_emptyFormHasNoChanges() {
        assertFalse(formHasChanges(null, "", "", "", Difficulty.Easy, null, "", "", null))
        assertFalse(formHasChanges(null, "  ", "", "", Difficulty.Easy, null, "\n", "", null))
    }

    @Test
    fun newRecipe_anyInputCountsAsChange() {
        assertTrue(formHasChanges(null, "Toast", "", "", Difficulty.Easy, null, "", "", null))
        assertTrue(formHasChanges(null, "", "", "5", Difficulty.Easy, null, "", "", null))
        assertTrue(formHasChanges(null, "", "", "", Difficulty.Hard, null, "", "", null))
        assertTrue(formHasChanges(null, "", "", "", Difficulty.Easy, Category.Snack, "", "", null))
        assertTrue(formHasChanges(null, "", "", "", Difficulty.Easy, null, "", "Toast it", null))
    }

    private val sample = SampleRecipes.all.first()

    private fun editForm(
        name: String = sample.name,
        cookTime: String = sample.cookTimeMinutes.toString(),
        category: Category? = sample.category,
        ingredientsText: String = sample.ingredients.joinToString("\n")
    ) = formHasChanges(
        sample, name, sample.description, cookTime, sample.difficulty, category,
        ingredientsText, sample.steps.joinToString("\n"), sample.imageUri
    )

    @Test
    fun editing_untouchedFormHasNoChanges() {
        assertFalse(editForm())
        // Trailing spaces and blank lines don't count as real changes.
        assertFalse(editForm(name = sample.name + "  ", ingredientsText = sample.ingredients.joinToString("\n") + "\n\n"))
    }

    @Test
    fun editing_detectsRealChanges() {
        assertTrue(editForm(name = "New name"))
        assertTrue(editForm(cookTime = "99"))
        assertTrue(editForm(category = null))
        assertTrue(editForm(ingredientsText = "Just water"))
    }
}
