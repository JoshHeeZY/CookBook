package com.joshuahee.cookbook.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.joshuahee.cookbook.data.ShoppingItem

/** Added in database version 4. */
@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    /** Counts up, so it also keeps items in the order they were added. */
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    /** Copied, not linked, so the item stays if the recipe is renamed or deleted. */
    @ColumnInfo(name = "recipe_name") val recipeName: String?,
    @ColumnInfo(name = "is_checked") val isChecked: Boolean
)

fun ShoppingItemEntity.toShoppingItem() =
    ShoppingItem(id = id, text = text, recipeName = recipeName, isChecked = isChecked)

fun ShoppingItem.toEntity() =
    ShoppingItemEntity(id = id, text = text, recipeName = recipeName, isChecked = isChecked)
