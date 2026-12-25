@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.joshuahee.cookbook.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joshuahee.cookbook.data.Recipe
import kotlinx.coroutines.launch

/** Shows one step at a time in large text. Swipe or use the buttons to move between steps. */
@Composable
fun CookingScreen(recipe: Recipe, onClose: () -> Unit) {
    val steps = recipe.steps
    val pagerState = rememberPagerState { steps.size }
    val scope = rememberCoroutineScope()
    var showIngredients by rememberSaveable { mutableStateOf(false) }

    // The step being moved to, so quick taps on Next each count.
    val step = pagerState.targetPage
    val isLastStep = step == steps.lastIndex

    fun goTo(page: Int) {
        scope.launch { pagerState.animateScrollToPage(page) }
    }

    // Back goes to the previous step, so a stray swipe doesn't lose your place. Close always leaves.
    BackHandler(enabled = step > 0) { goTo(step - 1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Stop cooking")
                    }
                },
                actions = {
                    if (recipe.ingredients.isNotEmpty()) {
                        TextButton(onClick = { showIngredients = true }) { Text("Ingredients") }
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { goTo(step - 1) },
                    enabled = step > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) { Text("Back") }
                Button(
                    onClick = { if (isLastStep) onClose() else goTo(step + 1) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) { Text(if (isLastStep) "Finish" else "Next") }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LinearProgressIndicator(
                progress = (step + 1f) / steps.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                StepPage(
                    number = page + 1,
                    total = steps.size,
                    text = steps[page]
                )
            }
        }
    }

    if (showIngredients) {
        IngredientsDialog(recipe.ingredients, onDismiss = { showIngredients = false })
    }
}

@Composable
private fun StepPage(number: Int, total: Int, text: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            "Step $number of $total",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Text(text, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun IngredientsDialog(ingredients: List<String>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ingredients") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ingredients.forEach {
                    Text("•  $it", style = MaterialTheme.typography.bodyLarge)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
