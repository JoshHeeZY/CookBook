@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.joshuahee.cookbook.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.TextButton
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CategoryFilterRow(
                        selected = viewModel.categoryFilter,
                        onSelect = viewModel::onCategoryFilterChange
                    )
                    DifficultyFilterRow(
                        selected = viewModel.difficultyFilter,
                        onSelect = viewModel::onDifficultyFilterChange
                    )
                    SortMenu(selected = viewModel.sort, onSelect = viewModel::onSortChange)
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

@Composable
private fun CategoryFilterRow(
    selected: Category?,
    onSelect: (Category?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(Category.entries.toList()) { category ->
            FilterChip(
                selected = selected == category,
                // Tap the selected chip again to show every category.
                onClick = { onSelect(if (selected == category) null else category) },
                label = { Text("${category.emoji} ${category.label}") }
            )
        }
    }
}

/** Shows the current order. Tap it to pick another. */
@Composable
private fun SortMenu(selected: RecipeSort, onSelect: (RecipeSort) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.padding(horizontal = 4.dp)) {
        TextButton(onClick = { expanded = true }) {
            Text("Sort: ${selected.label}")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            RecipeSort.values().forEach { sort ->
                DropdownMenuItem(
                    text = { Text(sort.label) },
                    onClick = {
                        expanded = false
                        onSelect(sort)
                    },
                    trailingIcon = {
                        if (sort == selected) Icon(Icons.Default.Check, contentDescription = "Selected")
                    }
                )
            }
        }
    }
}

@Composable
private fun DifficultyFilterRow(selected: Difficulty?, onSelect: (Difficulty?) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        // Like the category chips: tap the selected one again to show every difficulty.
        items(Difficulty.values().toList()) { difficulty ->
            FilterChip(
                selected = selected == difficulty,
                onClick = { onSelect(if (selected == difficulty) null else difficulty) },
                label = { Text(difficulty.label) }
            )
        }
    }
}
