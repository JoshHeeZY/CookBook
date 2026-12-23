package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.db.toEntity
import com.joshuahee.cookbook.data.db.toRecipe
import com.joshuahee.cookbook.ui.filterRecipes
import com.joshuahee.cookbook.ui.screens.buildRecipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FavouritesTest {

    private val toast = Recipe(
        id = "toast", name = "Toast", description = "", cookTimeMinutes = 5,
        difficulty = Difficulty.Easy, ingredients = listOf("Bread"), isFavourite = true
    )
    private val stew = Recipe(
        id = "stew", name = "Beef Stew", description = "", cookTimeMinutes = 120,
        difficulty = Difficulty.Hard, ingredients = listOf("Beef")
    )
    private val salad = Recipe(
        id = "salad", name = "Salad", description = "", cookTimeMinutes = 10,
        difficulty = Difficulty.Easy, ingredients = listOf("Bread croutons"), isFavourite = true
    )
    private val all = listOf(toast, stew, salad)

    private fun ids(list: List<Recipe>) = list.map { it.id }

    @Test
    fun favouritesOnly_showsJustFavourites() {
        assertEquals(listOf("toast", "salad"), ids(filterRecipes(all, "", null, favouritesOnly = true)))
    }

    @Test
    fun favouritesFilter_combinesWithSearchAndDifficulty() {
        assertEquals(listOf("salad"), ids(filterRecipes(all, "croutons", null, favouritesOnly = true)))
        assertEquals(emptyList<String>(), ids(filterRecipes(all, "", Difficulty.Hard, favouritesOnly = true)))
        assertEquals(listOf("stew"), ids(filterRecipes(all, "", Difficulty.Hard, favouritesOnly = false)))
    }

    @Test
    fun noFilters_showsEverything() {
        assertEquals(ids(all), ids(filterRecipes(all, "  ", null, favouritesOnly = false)))
    }

    @Test
    fun favourite_isSavedInDatabaseRow() {
        assertTrue(toast.toEntity(createdAt = 1L).toRecipe().isFavourite)
    }

    @Test
    fun editing_keepsFavourite() {
        val edited = buildRecipe(toast, "Toast 2", "", 6, Difficulty.Easy, toast.category, "Bread", "", null)
        assertTrue(edited.isFavourite)
    }
}
