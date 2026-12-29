package com.joshuahee.cookbook.data

/** The recipe as plain text, for sending through any messaging or email app. */
fun Recipe.toShareText(): String = listOfNotNull(
    name,
    description.trim().takeIf { it.isNotEmpty() },
    listOfNotNull(
        "Time: ${formatCookTime(cookTimeMinutes)}",
        "Difficulty: ${difficulty.label}",
        servings?.let { "Serves: $it" }
    ).joinToString("\n"),
    ingredients.takeIf { it.isNotEmpty() }
        ?.joinToString("\n", prefix = "Ingredients\n") { "• $it" },
    steps.takeIf { it.isNotEmpty() }
        ?.mapIndexed { index, step -> "${index + 1}. $step" }
        ?.joinToString("\n", prefix = "Steps\n")
).joinToString("\n\n")
