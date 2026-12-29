@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.joshuahee.cookbook.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.ui.RecipeSort
import com.joshuahee.cookbook.ui.RecipeViewModel
import com.joshuahee.cookbook.ui.components.EmptyState
import com.joshuahee.cookbook.ui.components.HomeHeader
import com.joshuahee.cookbook.ui.components.RecipeCard
import com.joshuahee.cookbook.ui.components.WelcomeNote

@Composable
fun HomeScreen(
    viewModel: RecipeViewModel,
    onRecipeClick: (String) -> Unit,
    onAddRecipeClick: () -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val recipes = viewModel.visibleRecipes

    Scaffold(
        bottomBar = bottomBar,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddRecipeClick,
                // The button hides its text from screen readers, so the icon carries the label.
                icon = { Icon(Icons.Default.Add, contentDescription = "New recipe") },
                text = { Text("New recipe") }
            )
        }
    ) { padding ->
        // No horizontal padding on the list itself, so the chip rows can scroll edge to edge.
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                // Leave room so the FAB never covers the last card
                bottom = padding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HomeHeader(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange
                )
            }
            item {
                FilterBar(viewModel)
            }
            if (viewModel.showWelcomeNote) {
                item {
                    WelcomeNote(
                        onDismiss = viewModel::dismissWelcomeNote,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (recipes.isEmpty()) {
                // Don't flash "no recipes" while the database is still loading.
                if (viewModel.isLoaded) {
                    item {
                        if (viewModel.isFiltering) {
                            EmptyState("🥄", "No recipes match your search", "Try a different word or filter.")
                        } else {
                            EmptyState("🥄", "No recipes yet", "Tap \"New recipe\" to add your first one.")
                        }
                    }
                }
            } else {
                items(recipes, key = { it.id }) { recipe ->
                    // Cards slide into place when filters change.
                    RecipeCard(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe.id) },
                        onToggleFavourite = { viewModel.toggleFavourite(recipe.id) },
                        modifier = Modifier
                            .animateItemPlacement()
                            .padding(horizontal = 16.dp)
                    )
                }
            }
        }

        // Keeps the clock and battery readable once the header has scrolled away.
        Spacer(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(MaterialTheme.colorScheme.primaryContainer)
        )
    }
}

/** Category, difficulty and sort order, each as a dropdown so they fit on one row. */
@Composable
private fun FilterBar(viewModel: RecipeViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val category = viewModel.categoryFilter
        MenuChip(
            text = category?.let { "${it.emoji} ${it.label}" } ?: "Category",
            highlighted = category != null,
            options = listOf<Category?>(null) + Category.entries,
            selected = category,
            optionLabel = { option -> option?.let { "${it.emoji} ${it.label}" } ?: "All categories" },
            onSelect = viewModel::onCategoryFilterChange
        )
        val difficulty = viewModel.difficultyFilter
        MenuChip(
            text = difficulty?.label ?: "Difficulty",
            highlighted = difficulty != null,
            options = listOf<Difficulty?>(null) + Difficulty.entries,
            selected = difficulty,
            optionLabel = { it?.label ?: "Any difficulty" },
            onSelect = viewModel::onDifficultyFilterChange
        )
        MenuChip(
            text = "Sort: ${viewModel.sort.label}",
            // Sorting hides nothing, so it never needs to stand out like an active filter.
            highlighted = false,
            options = RecipeSort.entries,
            selected = viewModel.sort,
            optionLabel = { it.label },
            onSelect = viewModel::onSortChange
        )
    }
}

/** A chip that opens a menu to pick one of [options]. */
@Composable
private fun <T> MenuChip(
    text: String,
    highlighted: Boolean,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = highlighted,
            onClick = { expanded = true },
            label = { Text(text) },
            trailingIcon = {
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                    trailingIcon = {
                        if (option == selected) Icon(Icons.Default.Check, contentDescription = "Selected")
                    }
                )
            }
        }
    }
}
