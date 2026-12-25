package com.joshuahee.cookbook.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.joshuahee.cookbook.R
import com.joshuahee.cookbook.data.itemCount

/** The main places in the app, in bottom bar order. */
enum class Tab(val label: String) {
    Recipes("Recipes"),
    Favourites("Favourites"),
    Shopping("Shopping")
}

/** Bottom bar for the main screens. The Shopping tab shows how many items are left to buy. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookBookBottomBar(selected: Tab, shoppingItemsLeft: Int, onSelect: (Tab) -> Unit) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { if (tab != selected) onSelect(tab) },
                label = { Text(tab.label) },
                icon = {
                    when (tab) {
                        Tab.Recipes -> Icon(painterResource(R.drawable.ic_recipes), contentDescription = null)
                        Tab.Favourites -> Icon(Icons.Default.Favorite, contentDescription = null)
                        Tab.Shopping -> BadgedBox(
                            badge = {
                                if (shoppingItemsLeft > 0) {
                                    val description = "${itemCount(shoppingItemsLeft)} left"
                                    Badge(Modifier.semantics { contentDescription = description }) {
                                        Text("$shoppingItemsLeft")
                                    }
                                }
                            }
                        ) { Icon(Icons.Default.ShoppingCart, contentDescription = null) }
                    }
                }
            )
        }
    }
}
