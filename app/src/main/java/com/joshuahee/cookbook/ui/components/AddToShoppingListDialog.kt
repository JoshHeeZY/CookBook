package com.joshuahee.cookbook.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Lets the user untick ingredients they already have before adding the rest. */
@Composable
fun AddToShoppingListDialog(
    ingredients: List<String>,
    onAdd: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    // One flag per ingredient, by position, so repeated ingredients stay separate.
    var selected by rememberSaveable { mutableStateOf(BooleanArray(ingredients.size) { true }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to shopping list") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Untick anything you already have.")
                ingredients.forEachIndexed { index, ingredient ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = selected[index],
                                role = Role.Checkbox,
                                onValueChange = { checked ->
                                    selected = selected.copyOf().also { it[index] = checked }
                                }
                            )
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = selected[index], onCheckedChange = null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            ingredient,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected.any { it },
                onClick = { onAdd(ingredients.filterIndexed { index, _ -> selected[index] }) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
