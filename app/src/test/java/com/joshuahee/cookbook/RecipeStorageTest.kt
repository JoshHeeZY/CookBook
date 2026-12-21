package com.joshuahee.cookbook

import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.SampleRecipes
import com.joshuahee.cookbook.data.db.Converters
import com.joshuahee.cookbook.data.db.StringListCodec
import com.joshuahee.cookbook.data.db.toEntity
import com.joshuahee.cookbook.data.db.toRecipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeStorageTest {

    @Test
    fun stringListCodec_roundTripsTrickyText() {
        val items = listOf(
            "2 eggs",
            "Line one\nline two",
            """C:\path\to\nothing""",
            "ends with backslash \\",
            "literal \\n not a newline"
        )
        assertEquals(items, StringListCodec.decode(StringListCodec.encode(items)))
    }

    @Test
    fun stringListCodec_emptyListRoundTrips() {
        assertEquals(emptyList<String>(), StringListCodec.decode(StringListCodec.encode(emptyList())))
    }

    @Test
    fun converters_difficultyRoundTripsAndFallsBack() {
        val converters = Converters()
        Difficulty.entries.forEach {
            assertEquals(it, converters.toDifficulty(converters.fromDifficulty(it)))
        }
        assertEquals(Difficulty.Medium, converters.toDifficulty("Unknown"))
    }

    @Test
    fun recipe_roundTripsThroughEntity() {
        val recipe = Recipe(
            id = "my-recipe",
            name = "Toast",
            description = "Crunchy",
            cookTimeMinutes = 5,
            difficulty = Difficulty.Easy,
            ingredients = listOf("Bread", "Butter"),
            steps = listOf("Toast the bread.", "Butter it.")
        )
        val entity = recipe.toEntity(createdAt = 42L)
        assertEquals(42L, entity.createdAt)
        assertEquals(recipe, entity.toRecipe())
    }

    @Test
    fun sampleImages_comeFromLookupNotStorage() {
        val sample = SampleRecipes.all.first()
        val restored = sample.toEntity(createdAt = 1L).toRecipe()
        assertEquals(sample.imageRes, restored.imageRes)
        assertNull(SampleRecipes.imageFor("someone-elses-recipe"))
    }

    @Test
    fun sampleEntities_keepOrderAndSortBelowNewRecipes() {
        val entities = SampleRecipes.asEntities()
        assertEquals(SampleRecipes.all.map { it.id }, entities.sortedByDescending { it.createdAt }.map { it.id })
        assertTrue(entities.all { it.createdAt < System.currentTimeMillis() })
    }
}
