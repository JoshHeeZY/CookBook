package com.joshuahee.cookbook.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.RecipeRepository
import com.joshuahee.cookbook.data.SampleRecipes
import kotlinx.coroutines.launch

/** The orders recipes can be listed in on Home. */
enum class RecipeSort(val label: String) {
    Newest("Newest"),
    Name("Name (A–Z)"),
    CookTime("Quickest")
}

private const val WELCOME_DISMISSED = "welcomeDismissed"

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipeRepository(application)

    private val prefs = application.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private var welcomeDismissed by mutableStateOf(prefs.getBoolean(WELCOME_DISMISSED, false))

    /** Latest recipes from the database, newest first. */
    var recipes by mutableStateOf<List<Recipe>>(emptyList())
        private set

    /** False until the first load from the database has finished. */
    var isLoaded by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            repository.recipes.collect {
                recipes = it
                isLoaded = true
            }
        }
    }

    var searchQuery by mutableStateOf("")
        private set

    var difficultyFilter by mutableStateOf<Difficulty?>(null)
        private set

    var categoryFilter by mutableStateOf<Category?>(null)
        private set

    var sort by mutableStateOf(RecipeSort.Newest)
        private set

    /** Recipes matching the current search text and filters, in the chosen order. */
    val visibleRecipes: List<Recipe>
        get() = sortRecipes(
            filterRecipes(recipes, searchQuery, difficultyFilter, favouritesOnly = false, categoryFilter),
            sort
        )

    /** Every favourite, whatever is being searched for on Home. */
    val favouriteRecipes: List<Recipe>
        get() = filterRecipes(recipes, searchQuery = "", difficulty = null, favouritesOnly = true)

    val isFiltering: Boolean
        get() = searchQuery.isNotBlank() || difficultyFilter != null || categoryFilter != null

    val showWelcomeNote: Boolean
        get() = !isFiltering && shouldShowWelcomeNote(recipes, welcomeDismissed)

    fun dismissWelcomeNote() {
        welcomeDismissed = true
        prefs.edit().putBoolean(WELCOME_DISMISSED, true).apply()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun onDifficultyFilterChange(difficulty: Difficulty?) {
        difficultyFilter = difficulty
    }

    fun onCategoryFilterChange(category: Category?) {
        categoryFilter = category
    }

    fun onSortChange(newSort: RecipeSort) {
        sort = newSort
    }

    fun toggleFavourite(id: String) {
        val recipe = getRecipe(id) ?: return
        viewModelScope.launch { repository.setFavourite(id, !recipe.isFavourite) }
    }

    fun addRecipe(recipe: Recipe) {
        viewModelScope.launch { repository.add(recipe) }
    }

    fun updateRecipe(recipe: Recipe) {
        viewModelScope.launch { repository.update(recipe) }
    }

    fun deleteRecipe(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun getRecipe(id: String): Recipe? = recipes.find { it.id == id }
}

/** The welcome note explains the sample recipes, so it goes once they do. */
internal fun shouldShowWelcomeNote(recipes: List<Recipe>, dismissed: Boolean): Boolean =
    !dismissed && recipes.any { SampleRecipes.isSample(it.id) }

/** Puts recipes in the chosen order. [recipes] must be newest first, which also settles ties. */
internal fun sortRecipes(recipes: List<Recipe>, sort: RecipeSort): List<Recipe> = when (sort) {
    RecipeSort.Newest -> recipes
    RecipeSort.Name -> recipes.sortedBy { it.name.lowercase() }
    RecipeSort.CookTime -> recipes.sortedBy { it.cookTimeMinutes }
}

/** Applies the search text, difficulty, favourites and category filters. */
internal fun filterRecipes(
    recipes: List<Recipe>,
    searchQuery: String,
    difficulty: Difficulty?,
    favouritesOnly: Boolean,
    category: Category? = null
): List<Recipe> {
    val query = searchQuery.trim()
    return recipes.filter { recipe ->
        (!favouritesOnly || recipe.isFavourite) &&
            (category == null || recipe.category == category) &&
            (difficulty == null || recipe.difficulty == difficulty) &&
            (query.isEmpty() ||
                recipe.name.contains(query, ignoreCase = true) ||
                recipe.description.contains(query, ignoreCase = true) ||
                recipe.ingredients.any { it.contains(query, ignoreCase = true) })
    }
}
