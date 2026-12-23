package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.SampleRecipes
import com.joshuahee.cookbook.data.db.Converters
import com.joshuahee.cookbook.data.db.toEntity
import com.joshuahee.cookbook.data.db.toRecipe
import com.joshuahee.cookbook.ui.filterRecipes
import com.joshuahee.cookbook.ui.screens.buildRecipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoriesTest {

    private val pancakes = Recipe(
        id = "pancakes", name = "Pancakes", description = "", cookTimeMinutes = 20,
        difficulty = Difficulty.Easy, category = Category.Breakfast, isFavourite = true
    )
    private val curry = Recipe(
        id = "curry", name = "Curry", description = "", cookTimeMinutes = 45,
        difficulty = Difficulty.Medium, category = Category.Dinner
    )
    private val oldRecipe = Recipe(
        id = "old", name = "Old Favourite", description = "", cookTimeMinutes = 30,
        difficulty = Difficulty.Easy
    )
    private val all = listOf(pancakes, curry, oldRecipe)

    private fun ids(list: List<Recipe>) = list.map { it.id }

    @Test
    fun categoryFilter_showsOnlyThatCategory() {
        assertEquals(listOf("pancakes"), ids(filterRecipes(all, "", null, false, Category.Breakfast)))
        assertEquals(listOf("curry"), ids(filterRecipes(all, "", null, false, Category.Dinner)))
        assertEquals(emptyList<String>(), ids(filterRecipes(all, "", null, false, Category.Dessert)))
    }

    @Test
    fun noCategoryFilter_includesUncategorisedRecipes() {
        assertEquals(ids(all), ids(filterRecipes(all, "", null, false, null)))
    }

    @Test
    fun categoryFilter_combinesWithOtherFilters() {
        assertEquals(listOf("pancakes"), ids(filterRecipes(all, "pan", Difficulty.Easy, true, Category.Breakfast)))
        assertEquals(emptyList<String>(), ids(filterRecipes(all, "", Difficulty.Hard, false, Category.Breakfast)))
    }

    @Test
    fun converters_categoryRoundTripsAndHandlesMissing() {
        val converters = Converters()
        Category.entries.forEach {
            assertEquals(it, converters.toCategory(converters.fromCategory(it)))
        }
        assertNull(converters.fromCategory(null))
        assertNull(converters.toCategory(null))
        assertNull(converters.toCategory("NotACategory"))
    }

    @Test
    fun category_isSavedInDatabaseRow() {
        assertEquals(Category.Breakfast, pancakes.toEntity(createdAt = 1L).toRecipe().category)
        assertNull(oldRecipe.toEntity(createdAt = 1L).toRecipe().category)
    }

    @Test
    fun editing_canChangeAndClearCategory() {
        val changed = buildRecipe(pancakes, "Pancakes", "", 20, Difficulty.Easy, Category.Dessert, "", "", null)
        assertEquals(Category.Dessert, changed.category)
        val cleared = buildRecipe(pancakes, "Pancakes", "", 20, Difficulty.Easy, null, "", "", null)
        assertNull(cleared.category)
    }

    @Test
    fun sampleRecipes_allHaveCategories() {
        assertTrue(SampleRecipes.all.all { it.category != null })
    }
}
