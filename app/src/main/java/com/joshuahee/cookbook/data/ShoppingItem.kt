package com.joshuahee.cookbook.data

data class ShoppingItem(
    /** 0 until the database gives it a real id. */
    val id: Long = 0,
    val text: String,
    /** The recipe it was added from, or null if typed in by hand. */
    val recipeName: String? = null,
    val isChecked: Boolean = false
)

/** Turns ingredients into shopping list items, skipping blank ones. */
fun shoppingItemsOf(ingredients: List<String>, recipeName: String? = null): List<ShoppingItem> =
    ingredients.map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { ShoppingItem(text = it, recipeName = recipeName) }

/** "1 item", "3 items". */
fun itemCount(count: Int): String = if (count == 1) "1 item" else "$count items"
