@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.joshuahee.cookbook.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.formatCookTime
import com.joshuahee.cookbook.data.ingredientCount
import com.joshuahee.cookbook.data.itemCount
import com.joshuahee.cookbook.ui.RecipeViewModel
import com.joshuahee.cookbook.ui.components.DifficultyBadge
import com.joshuahee.cookbook.ui.components.FavouriteButton
import com.joshuahee.cookbook.ui.components.RecipeImage

@Composable
fun HomeScreen(
    viewModel: RecipeViewModel,
    onRecipeClick: (String) -> Unit,
    onAddRecipeClick: () -> Unit,
    shoppingItemsLeft: Int,
    onShoppingListClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val recipes = viewModel.visibleRecipes

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("CookBook") },
                actions = { ShoppingListButton(shoppingItemsLeft, onShoppingListClick) },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddRecipeClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New recipe") }
            )
        }
    ) { padding ->
        // No horizontal padding on the list itself, so the chip rows can scroll edge to edge.
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding(),
                // Leave room so the FAB never covers the last card
                bottom = padding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Box(Modifier.padding(horizontal = 16.dp)) {
                    SearchField(
                        query = viewModel.searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CategoryFilterRow(
                        selected = viewModel.categoryFilter,
                        onSelect = viewModel::onCategoryFilterChange,
                        favouritesOnly = viewModel.favouritesOnly,
                        onFavouritesOnlyChange = viewModel::onFavouritesOnlyChange
                    )
                    DifficultyFilterRow(
                        selected = viewModel.difficultyFilter,
                        onSelect = viewModel::onDifficultyFilterChange
                    )
                }
            }

            if (recipes.isEmpty()) {
                // Don't flash "no recipes" while the database is still loading.
                if (viewModel.isLoaded) {
                    item {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            EmptyState(
                                isFiltering = viewModel.isFiltering,
                                favouritesOnly = viewModel.favouritesOnly
                            )
                        }
                    }
                }
            } else {
                items(recipes, key = { it.id }) { recipe ->
                    // Cards slide into place when filters change.
                    Box(
                        Modifier
                            .animateItemPlacement()
                            .padding(horizontal = 16.dp)
                    ) {
                        RecipeCard(
                            recipe = recipe,
                            onClick = { onRecipeClick(recipe.id) },
                            onToggleFavourite = { viewModel.toggleFavourite(recipe.id) }
                        )
                    }
                }
            }
        }
    }
}

/** Opens the shopping list, with a badge showing how many items are left to buy. */
@Composable
private fun ShoppingListButton(itemsLeft: Int, onClick: () -> Unit) {
    // The badge goes around the button, not inside it, because the button clips to a circle.
    BadgedBox(
        badge = {
            if (itemsLeft > 0) Badge(Modifier.offset(x = (-16).dp, y = 10.dp)) { Text("$itemsLeft") }
        }
    ) {
        IconButton(onClick = onClick) {
            Icon(
                Icons.Default.ShoppingCart,
                contentDescription = if (itemsLeft > 0) "Shopping list, ${itemCount(itemsLeft)} left"
                else "Shopping list"
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search recipes or ingredients") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp)
    )
}

@Composable
private fun CategoryFilterRow(
    selected: Category?,
    onSelect: (Category?) -> Unit,
    favouritesOnly: Boolean,
    onFavouritesOnlyChange: (Boolean) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        item {
            FilterChip(
                selected = favouritesOnly,
                onClick = { onFavouritesOnlyChange(!favouritesOnly) },
                label = { Text("Favourites") },
                leadingIcon = {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize))
                }
            )
        }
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

@Composable
private fun RecipeCard(recipe: Recipe, onClick: () -> Unit, onToggleFavourite: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Box {
            RecipeImage(
                recipe = recipe,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
            // Light backing circle keeps the heart visible on any photo.
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                FavouriteButton(isFavourite = recipe.isFavourite, onToggle = onToggleFavourite)
            }
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                DifficultyBadge(recipe.difficulty)
            }
            if (recipe.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = recipe.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = buildString {
                    recipe.category?.let { append(it.emoji).append(' ').append(it.label).append("  ·  ") }
                    append("⏱ ").append(formatCookTime(recipe.cookTimeMinutes))
                    if (recipe.ingredients.isNotEmpty()) {
                        append("  ·  ").append(ingredientCount(recipe.ingredients.size))
                    }
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun EmptyState(isFiltering: Boolean, favouritesOnly: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🥄", style = MaterialTheme.typography.displayMedium)
        Spacer(Modifier.height(12.dp))
        Text(
            text = when {
                favouritesOnly -> "No favourites here"
                isFiltering -> "No recipes match your search"
                else -> "No recipes yet"
            },
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = when {
                favouritesOnly -> "Tap the heart on a recipe to save it here."
                isFiltering -> "Try a different word or filter."
                else -> "Tap \"New recipe\" to add your first one."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
