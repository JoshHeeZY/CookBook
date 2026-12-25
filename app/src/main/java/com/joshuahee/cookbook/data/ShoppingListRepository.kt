package com.joshuahee.cookbook.data

import android.content.Context
import com.joshuahee.cookbook.data.db.CookBookDatabase
import com.joshuahee.cookbook.data.db.toEntity
import com.joshuahee.cookbook.data.db.toShoppingItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Saves the shopping list in the on-device database. */
class ShoppingListRepository(context: Context) {

    private val dao = CookBookDatabase.get(context).shoppingItemDao()

    /** Items still to buy first, then ticked ones, each in the order they were added. */
    val items: Flow<List<ShoppingItem>> =
        dao.observeAll().map { rows -> rows.map { it.toShoppingItem() } }

    suspend fun add(items: List<ShoppingItem>) = dao.insertAll(items.map { it.toEntity() })

    suspend fun setChecked(id: Long, checked: Boolean) = dao.setChecked(id, checked)

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun clearChecked() = dao.deleteChecked()
}
