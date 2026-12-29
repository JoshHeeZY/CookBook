package com.joshuahee.cookbook.data.db

import android.net.Uri
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import com.joshuahee.cookbook.data.SampleRecipes

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    @ColumnInfo(name = "cook_time_minutes") val cookTimeMinutes: Int,
    val difficulty: Difficulty,
    val ingredients: List<String>,
    val steps: List<String>,
    /** Photo stored in the app's own files, as a URI string. */
    @ColumnInfo(name = "image_uri") val imageUri: String?,
    /** Used to sort newest first. */
    @ColumnInfo(name = "created_at") val createdAt: Long,
    /** Added in database version 2. */
    @ColumnInfo(name = "is_favourite", defaultValue = "0") val isFavourite: Boolean = false,
    /** Added in database version 3. */
    val category: Category? = null,
    /** Added in database version 5. */
    val servings: Int? = null
)

fun RecipeEntity.toRecipe() = Recipe(
    id = id,
    name = name,
    description = description,
    cookTimeMinutes = cookTimeMinutes,
    difficulty = difficulty,
    category = category,
    ingredients = ingredients,
    steps = steps,
    imageUri = imageUri?.let(Uri::parse),
    // Drawable IDs change between builds, so sample images are looked up, not stored.
    imageRes = SampleRecipes.imageFor(id),
    isFavourite = isFavourite,
    servings = servings
)

fun Recipe.toEntity(createdAt: Long) = RecipeEntity(
    id = id,
    name = name,
    description = description,
    cookTimeMinutes = cookTimeMinutes,
    difficulty = difficulty,
    ingredients = ingredients,
    steps = steps,
    imageUri = imageUri?.toString(),
    category = category,
    createdAt = createdAt,
    isFavourite = isFavourite,
    servings = servings
)
