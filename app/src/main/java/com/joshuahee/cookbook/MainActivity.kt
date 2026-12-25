package com.joshuahee.cookbook

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.joshuahee.cookbook.ui.RecipeViewModel
import com.joshuahee.cookbook.ui.ShoppingListViewModel
import com.joshuahee.cookbook.ui.components.CookBookBottomBar
import com.joshuahee.cookbook.ui.components.Tab
import com.joshuahee.cookbook.ui.screens.AddRecipeScreen
import com.joshuahee.cookbook.ui.screens.CookingScreen
import com.joshuahee.cookbook.ui.screens.DetailScreen
import com.joshuahee.cookbook.ui.screens.FavouritesScreen
import com.joshuahee.cookbook.ui.screens.HomeScreen
import com.joshuahee.cookbook.ui.screens.ShoppingListScreen
import com.joshuahee.cookbook.ui.theme.CookBookTheme

class MainActivity : ComponentActivity() {

    // One of each ViewModel, shared by every screen
    private val recipeViewModel: RecipeViewModel by viewModels()
    private val shoppingListViewModel: ShoppingListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CookBookTheme {
                CookBookApp(recipeViewModel, shoppingListViewModel)
            }
        }
    }
}

private object Routes {
    const val HOME = "home"
    const val FAVOURITES = "favourites"
    const val ADD_RECIPE = "addRecipe"
    const val SHOPPING_LIST = "shoppingList"
    const val RECIPE_ID = "recipeId"
    const val DETAIL = "detail/{$RECIPE_ID}"
    const val EDIT_RECIPE = "edit/{$RECIPE_ID}"
    const val COOK = "cook/{$RECIPE_ID}"
    val tabs = setOf(HOME, FAVOURITES, SHOPPING_LIST)
    fun detail(recipeId: String) = "detail/$recipeId"
    fun editRecipe(recipeId: String) = "edit/$recipeId"
    fun cook(recipeId: String) = "cook/$recipeId"
}

/** Moving between tabs swaps straight away, so the bottom bar stays still instead of fading. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch() =
    initialState.destination.route in Routes.tabs && targetState.destination.route in Routes.tabs

@Composable
fun CookBookApp(viewModel: RecipeViewModel, shoppingListViewModel: ShoppingListViewModel) {
    val navController = rememberNavController()

    // Keep the screen awake while a recipe is open, so it doesn't lock mid-cooking.
    // Set on the window, because View.keepScreenOn gets stuck on after switching apps and back.
    val window = (LocalContext.current as Activity).window
    val currentEntry by navController.currentBackStackEntryAsState()
    val keepScreenOn = currentEntry?.destination?.route in setOf(Routes.DETAIL, Routes.COOK)
    LaunchedEffect(window, keepScreenOn) {
        if (keepScreenOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    fun openTab(tab: Tab) {
        when (tab) {
            // Home is always at the bottom of the back stack.
            Tab.Recipes -> navController.popBackStack(Routes.HOME, inclusive = false)
            Tab.Favourites -> navController.navigate(Routes.FAVOURITES) { popUpTo(Routes.HOME) }
            Tab.Shopping -> navController.navigate(Routes.SHOPPING_LIST) { popUpTo(Routes.HOME) }
        }
    }

    val bottomBar: @Composable (Tab) -> Unit = { tab ->
        CookBookBottomBar(
            selected = tab,
            shoppingItemsLeft = shoppingListViewModel.remainingCount,
            onSelect = ::openTab
        )
    }

    // Each screen owns its Scaffold, so there is no outer Scaffold here.
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { if (isTabSwitch()) EnterTransition.None else fadeIn(tween(300)) },
        exitTransition = { if (isTabSwitch()) ExitTransition.None else fadeOut(tween(300)) }
    ) {

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onRecipeClick = { id -> navController.navigate(Routes.detail(id)) },
                onAddRecipeClick = { navController.navigate(Routes.ADD_RECIPE) },
                bottomBar = { bottomBar(Tab.Recipes) }
            )
        }

        composable(Routes.FAVOURITES) {
            FavouritesScreen(
                viewModel = viewModel,
                onRecipeClick = { id -> navController.navigate(Routes.detail(id)) },
                bottomBar = { bottomBar(Tab.Favourites) }
            )
        }

        composable(Routes.SHOPPING_LIST) {
            ShoppingListScreen(
                viewModel = shoppingListViewModel,
                bottomBar = { bottomBar(Tab.Shopping) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.RECIPE_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString(Routes.RECIPE_ID).orEmpty()
            // Wait for the database before deciding the recipe doesn't exist.
            if (!viewModel.isLoaded) return@composable
            DetailScreen(
                recipe = viewModel.getRecipe(recipeId),
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.editRecipe(recipeId)) },
                onStartCooking = { navController.navigate(Routes.cook(recipeId)) },
                onToggleFavourite = { viewModel.toggleFavourite(recipeId) },
                onAddToShoppingList = shoppingListViewModel::add,
                onViewShoppingList = { navController.navigate(Routes.SHOPPING_LIST) },
                onDelete = {
                    navController.popBackStack()
                    viewModel.deleteRecipe(recipeId)
                }
            )
        }

        composable(
            route = Routes.COOK,
            arguments = listOf(navArgument(Routes.RECIPE_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString(Routes.RECIPE_ID).orEmpty()
            if (!viewModel.isLoaded) return@composable
            val recipe = viewModel.getRecipe(recipeId)
            if (recipe == null || recipe.steps.isEmpty()) {
                // Nothing to cook from.
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            CookingScreen(recipe = recipe, onClose = { navController.popBackStack() })
        }

        composable(Routes.ADD_RECIPE) {
            AddRecipeScreen(
                onBack = { navController.popBackStack() },
                onSave = { recipe ->
                    viewModel.addRecipe(recipe)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.EDIT_RECIPE,
            arguments = listOf(navArgument(Routes.RECIPE_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString(Routes.RECIPE_ID).orEmpty()
            if (!viewModel.isLoaded) return@composable
            val recipe = viewModel.getRecipe(recipeId)
            if (recipe == null) {
                // Recipe is gone (e.g. deleted), so there's nothing to edit.
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            AddRecipeScreen(
                existing = recipe,
                onBack = { navController.popBackStack() },
                onSave = { updated ->
                    viewModel.updateRecipe(updated)
                    navController.popBackStack()
                }
            )
        }
    }
}
