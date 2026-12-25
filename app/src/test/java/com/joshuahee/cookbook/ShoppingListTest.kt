package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.ShoppingItem
import com.joshuahee.cookbook.data.db.toEntity
import com.joshuahee.cookbook.data.db.toShoppingItem
import com.joshuahee.cookbook.data.itemCount
import com.joshuahee.cookbook.data.shoppingItemsOf
import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingListTest {

    @Test
    fun ingredients_becomeUntickedItemsNamedAfterTheRecipe() {
        assertEquals(
            listOf(
                ShoppingItem(text = "2 eggs", recipeName = "Ramen"),
                ShoppingItem(text = "Nori", recipeName = "Ramen")
            ),
            shoppingItemsOf(listOf("2 eggs", "Nori"), "Ramen")
        )
    }

    @Test
    fun blankItemsAreSkippedAndTextIsTrimmed() {
        assertEquals(listOf(ShoppingItem(text = "Milk")), shoppingItemsOf(listOf("  Milk ", "", "   ")))
    }

    @Test
    fun repeatedIngredientsAreKept() {
        assertEquals(2, shoppingItemsOf(listOf("Salt", "Salt")).size)
    }

    @Test
    fun item_roundTripsThroughEntity() {
        val item = ShoppingItem(id = 7, text = "Butter", recipeName = "Toast", isChecked = true)
        assertEquals(item, item.toEntity().toShoppingItem())
    }

    @Test
    fun itemCount_handlesPlurals() {
        assertEquals("1 item", itemCount(1))
        assertEquals("3 items", itemCount(3))
    }
}
