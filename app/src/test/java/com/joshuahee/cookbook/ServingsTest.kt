package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.db.toEntity
import com.joshuahee.cookbook.data.db.toRecipe
import com.joshuahee.cookbook.data.toShareText
import com.joshuahee.cookbook.ui.screens.buildRecipe
import com.joshuahee.cookbook.ui.screens.formHasChanges
import com.joshuahee.cookbook.ui.screens.parseServings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServingsTest {

    private val soup = Recipe(
        name = "Soup", description = "", cookTimeMinutes = 30, difficulty = Difficulty.Easy, servings = 3
    )

    @Test
    fun parseServings_isOptional() {
        assertEquals(7, parseServings("7"))
        assertNull(parseServings(""))
        assertNull(parseServings("0"))
    }

    @Test
    fun servings_isSavedInDatabaseRow() {
        assertEquals(3, soup.toEntity(createdAt = 1L).toRecipe().servings)
        assertNull(soup.copy(servings = null).toEntity(createdAt = 1L).toRecipe().servings)
    }

    @Test
    fun editing_canChangeAndClearServings() {
        fun edit(servings: Int?) =
            buildRecipe(soup, "Soup", "", 30, Difficulty.Easy, null, "", "", null, servings).servings
        assertEquals(7, edit(7))
        assertNull(edit(null))
    }

    @Test
    fun formHasChanges_noticesServings() {
        fun changed(servings: String) =
            formHasChanges(soup, "Soup", "", "30", Difficulty.Easy, null, "", "", null, servings)
        assertFalse(changed("3"))
        assertTrue(changed("4"))
        assertTrue(changed(""))
        assertTrue(formHasChanges(null, "", "", "", Difficulty.Easy, null, "", "", null, "4"))
    }

    @Test
    fun shareText_includesServingsWhenSet() {
        assertEquals("Soup\n\nTime: 30 min\nDifficulty: Easy\nServes: 3", soup.toShareText())
    }
}
