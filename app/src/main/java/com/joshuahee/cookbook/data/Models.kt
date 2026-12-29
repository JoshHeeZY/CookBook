package com.joshuahee.cookbook.data

import android.net.Uri
import androidx.annotation.DrawableRes
import java.util.UUID

enum class Difficulty(val label: String) {
    Easy("Easy"),
    Medium("Medium"),
    Hard("Hard")
}

enum class Category(val label: String, val emoji: String) {
    Breakfast("Breakfast", "🍳"),
    Lunch("Lunch", "🥪"),
    Dinner("Dinner", "🍽️"),
    Dessert("Dessert", "🍰"),
    Snack("Snack", "🥨")
}

data class Recipe(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val cookTimeMinutes: Int,
    val difficulty: Difficulty,
    /** Optional: recipes saved before categories existed have none. */
    val category: Category? = null,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    /** Photo picked from the gallery or taken with the camera. */
    val imageUri: Uri? = null,
    /** Bundled image used by the sample recipes. */
    @DrawableRes val imageRes: Int? = null,
    val isFavourite: Boolean = false,
    /** Optional: how many people the recipe feeds. */
    val servings: Int? = null
)

/** "1 ingredient", "3 ingredients". */
fun ingredientCount(count: Int): String = if (count == 1) "1 ingredient" else "$count ingredients"

/** Formats minutes as "25 min", "1 h" or "1 h 15 min". */
fun formatCookTime(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return when {
        hours == 0 -> "$mins min"
        mins == 0 -> "$hours h"
        else -> "$hours h $mins min"
    }
}
