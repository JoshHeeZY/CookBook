@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.joshuahee.cookbook.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.joshuahee.cookbook.ui.RecipeViewModel
import com.joshuahee.cookbook.ui.components.EmptyState
import com.joshuahee.cookbook.ui.components.RecipeCard

@Composable
fun FavouritesScreen(
    viewModel: RecipeViewModel,
    onRecipeClick: (String) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val recipes = viewModel.favouriteRecipes

    Scaffold(
        topBar = { TopAppBar(title = { Text("Favourites") }) },
        bottomBar = bottomBar
    ) { padding ->
        if (recipes.isEmpty()) {
            // Don't flash the empty message while the database is still loading.
            if (viewModel.isLoaded) {
                EmptyState(
                    emoji = "❤️",
                    title = "No favourites yet",
                    message = "Tap the heart on a recipe to save it here.",
                    modifier = Modifier.padding(padding)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(recipes, key = { it.id }) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe.id) },
                        onToggleFavourite = { viewModel.toggleFavourite(recipe.id) },
                        modifier = Modifier.animateItemPlacement()
                    )
                }
            }
        }
    }
}
