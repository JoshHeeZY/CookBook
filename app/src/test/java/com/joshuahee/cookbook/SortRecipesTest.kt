package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.ui.RecipeSort
import com.joshuahee.cookbook.ui.sortRecipes
import org.junit.Assert.assertEquals
import org.junit.Test

class SortRecipesTest {

    private fun recipe(name: String, minutes: Int) =
        Recipe(id = name, name = name, description = "", cookTimeMinutes = minutes, difficulty = Difficulty.Easy)

    // Newest first, as the database returns them.
    private val recipes = listOf(recipe("ramen", 45), recipe("Burger", 20), recipe("apple pie", 45), recipe("Curry", 30))

    private fun sorted(sort: RecipeSort) = sortRecipes(recipes, sort).map { it.name }

    @Test
    fun newest_keepsDatabaseOrder() {
        assertEquals(listOf("ramen", "Burger", "apple pie", "Curry"), sorted(RecipeSort.Newest))
    }

    @Test
    fun name_ignoresUpperAndLowerCase() {
        assertEquals(listOf("apple pie", "Burger", "Curry", "ramen"), sorted(RecipeSort.Name))
    }

    @Test
    fun cookTime_quickestFirstAndTiesStayNewestFirst() {
        assertEquals(listOf("Burger", "Curry", "ramen", "apple pie"), sorted(RecipeSort.CookTime))
    }
}
