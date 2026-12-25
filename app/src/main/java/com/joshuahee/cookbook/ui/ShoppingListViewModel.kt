package com.joshuahee.cookbook.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.joshuahee.cookbook.data.ShoppingItem
import com.joshuahee.cookbook.data.ShoppingListRepository
import com.joshuahee.cookbook.data.shoppingItemsOf
import kotlinx.coroutines.launch

class ShoppingListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShoppingListRepository(application)

    /** Items still to buy first, then ticked ones. */
    var items by mutableStateOf<List<ShoppingItem>>(emptyList())
        private set

    /** False until the first load from the database has finished. */
    var isLoaded by mutableStateOf(false)
        private set

    val remainingCount: Int
        get() = items.count { !it.isChecked }

    init {
        viewModelScope.launch {
            repository.items.collect {
                items = it
                isLoaded = true
            }
        }
    }

    fun add(ingredients: List<String>, recipeName: String? = null) {
        val newItems = shoppingItemsOf(ingredients, recipeName)
        if (newItems.isEmpty()) return
        viewModelScope.launch { repository.add(newItems) }
    }

    fun setChecked(id: Long, checked: Boolean) {
        viewModelScope.launch { repository.setChecked(id, checked) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun clearChecked() {
        viewModelScope.launch { repository.clearChecked() }
    }
}
