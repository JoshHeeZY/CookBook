package com.joshuahee.cookbook.data

/** The recipe as plain text, for sending through any messaging or email app. */
fun Recipe.toShareText(): String = listOfNotNull(
    name,
    description.trim().takeIf { it.isNotEmpty() },
    "Time: ${formatCookTime(cookTimeMinutes)}\nDifficulty: ${difficulty.label}",
    ingredients.takeIf { it.isNotEmpty() }
        ?.joinToString("\n", prefix = "Ingredients\n") { "• $it" },
    steps.takeIf { it.isNotEmpty() }
        ?.mapIndexed { index, step -> "${index + 1}. $step" }
        ?.joinToString("\n", prefix = "Steps\n")
).joinToString("\n\n")
