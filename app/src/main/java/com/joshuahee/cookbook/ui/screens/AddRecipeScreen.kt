@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.joshuahee.cookbook.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.joshuahee.cookbook.data.Category
import com.joshuahee.cookbook.data.Difficulty
import com.joshuahee.cookbook.data.Recipe
import java.io.File

/**
 * Form for adding a new recipe, or editing [existing] when one is given.
 */
@Composable
fun AddRecipeScreen(
    onBack: () -> Unit,
    onSave: (Recipe) -> Unit,
    existing: Recipe? = null
) {
    val context = LocalContext.current

    var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(existing?.description.orEmpty()) }
    var cookTime by rememberSaveable { mutableStateOf(existing?.cookTimeMinutes?.toString().orEmpty()) }
    var servings by rememberSaveable { mutableStateOf(existing?.servings?.toString().orEmpty()) }
    var difficulty by rememberSaveable { mutableStateOf(existing?.difficulty ?: Difficulty.Easy) }
    var category by rememberSaveable { mutableStateOf(existing?.category) }
    var ingredientsText by rememberSaveable {
        mutableStateOf(existing?.ingredients?.joinToString("\n").orEmpty())
    }
    var stepsText by rememberSaveable { mutableStateOf(existing?.steps?.joinToString("\n").orEmpty()) }
    var imageUri by rememberSaveable { mutableStateOf(existing?.imageUri) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    val cookTimeMinutes = cookTime.toIntOrNull()
    val nameError = showErrors && name.isBlank()
    val timeError = showErrors && (cookTimeMinutes == null || cookTimeMinutes <= 0)

    val hasChanges = formHasChanges(
        existing, name, description, cookTime, difficulty, category, ingredientsText, stepsText, imageUri,
        servings
    )

    /** Deletes a camera photo taken on this screen, unless it's the one already saved with the recipe. */
    fun deleteUnsavedPhoto(uri: Uri?) {
        if (uri != null && uri != existing?.imageUri && isOwnPhoto(context, uri)) {
            runCatching { context.contentResolver.delete(uri, null, null) }
        }
    }

    fun replacePhoto(newUri: Uri) {
        deleteUnsavedPhoto(imageUri)
        imageUri = newUri
    }

    fun close() {
        deleteUnsavedPhoto(imageUri)
        onBack()
    }

    fun requestClose() {
        if (hasChanges) showDiscardDialog = true else close()
    }

    // Ask before throwing away changes, for the system back gesture too.
    BackHandler { requestClose() }

    // System photo picker: no storage permission needed.
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) replacePhoto(uri) }

    // Full-resolution camera photo saved through our FileProvider.
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val taken = pendingCameraUri
        pendingCameraUri = null
        if (taken != null) {
            // A cancelled camera still leaves an empty file behind, so remove it.
            if (success) replacePhoto(taken) else deleteUnsavedPhoto(taken)
        }
    }

    fun pickPhoto() = photoPicker.launch(
        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )

    fun takePhoto() {
        val uri = createImageUri(context)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    fun save() {
        if (name.isBlank() || cookTimeMinutes == null || cookTimeMinutes <= 0) {
            showErrors = true
            return
        }
        onSave(
            buildRecipe(
                existing = existing,
                name = name,
                description = description,
                cookTimeMinutes = cookTimeMinutes,
                difficulty = difficulty,
                category = category,
                ingredientsText = ingredientsText,
                stepsText = stepsText,
                imageUri = imageUri,
                servings = parseServings(servings)
            )
        )
    }

    if (showDiscardDialog) {
        DiscardChangesDialog(
            isEditing = existing != null,
            onKeepEditing = { showDiscardDialog = false },
            onDiscard = {
                showDiscardDialog = false
                close()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing == null) "New recipe" else "Edit recipe") },
                navigationIcon = {
                    IconButton(onClick = { requestClose() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    TextButton(onClick = { save() }) { Text("Save") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { pickPhoto() },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Recipe photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (existing?.imageRes != null) {
                    // Sample recipe keeps its bundled photo until a new one is picked.
                    Image(
                        painter = painterResource(existing.imageRes),
                        contentDescription = "Recipe photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Add a photo",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { pickPhoto() }, modifier = Modifier.weight(1f)) {
                    Text("📁  Gallery")
                }
                OutlinedButton(onClick = { takePhoto() }, modifier = Modifier.weight(1f)) {
                    Text("📷  Camera")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Recipe name *") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Please give your recipe a name") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short description") },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = cookTime,
                    onValueChange = { input -> cookTime = input.filter(Char::isDigit).take(4) },
                    label = { Text("Cooking time *") },
                    trailingIcon = { Text("min", modifier = Modifier.padding(end = 12.dp)) },
                    isError = timeError,
                    supportingText = if (timeError) {
                        { Text("Enter the time in minutes") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = servings,
                    onValueChange = { input -> servings = input.filter(Char::isDigit).take(3) },
                    label = { Text("Serves") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Column {
                Text("Difficulty", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.values().forEach { option ->
                        FilterChip(
                            selected = difficulty == option,
                            onClick = { difficulty = option },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            Column {
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                // Wraps onto a second line instead of running off the screen.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Category.entries.forEach { option ->
                        FilterChip(
                            selected = category == option,
                            // Tap the selected chip again to clear the category.
                            onClick = { category = if (category == option) null else option },
                            label = { Text("${option.emoji} ${option.label}") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = ingredientsText,
                onValueChange = { ingredientsText = it },
                label = { Text("Ingredients") },
                placeholder = { Text("One per line, e.g.\n2 eggs\n1 cup flour") },
                minLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = stepsText,
                onValueChange = { stepsText = it },
                label = { Text("Steps") },
                placeholder = { Text("One step per line") },
                minLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) {
                Text(if (existing == null) "Save recipe" else "Save changes")
            }
        }
    }
}

@Composable
private fun DiscardChangesDialog(isEditing: Boolean, onKeepEditing: () -> Unit, onDiscard: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        title = { Text(if (isEditing) "Discard changes?" else "Discard this recipe?") },
        text = {
            Text(
                if (isEditing) "Your changes to this recipe won't be saved."
                else "The recipe you started won't be saved."
            )
        },
        confirmButton = { TextButton(onClick = onDiscard) { Text("Discard") } },
        dismissButton = { TextButton(onClick = onKeepEditing) { Text("Keep editing") } }
    )
}

/** True when the form differs from what it started with, so leaving would lose work. */
internal fun formHasChanges(
    existing: Recipe?,
    name: String,
    description: String,
    cookTime: String,
    difficulty: Difficulty,
    category: Category?,
    ingredientsText: String,
    stepsText: String,
    imageUri: Uri?,
    servings: String = ""
): Boolean {
    if (existing == null) {
        return name.isNotBlank() || description.isNotBlank() || cookTime.isNotBlank() ||
            ingredientsText.isNotBlank() || stepsText.isNotBlank() || imageUri != null ||
            category != null || difficulty != Difficulty.Easy || servings.isNotBlank()
    }
    return name.trim() != existing.name ||
        description.trim() != existing.description ||
        cookTime != existing.cookTimeMinutes.toString() ||
        difficulty != existing.difficulty ||
        category != existing.category ||
        ingredientsText.toLines() != existing.ingredients ||
        stepsText.toLines() != existing.steps ||
        imageUri != existing.imageUri ||
        servings != existing.servings?.toString().orEmpty()
}

/**
 * Turns the form fields into a recipe. When editing, the recipe keeps its id,
 * so saving replaces it instead of adding a copy.
 */
internal fun buildRecipe(
    existing: Recipe?,
    name: String,
    description: String,
    cookTimeMinutes: Int,
    difficulty: Difficulty,
    category: Category?,
    ingredientsText: String,
    stepsText: String,
    imageUri: Uri?,
    servings: Int? = null
): Recipe {
    val base = existing ?: Recipe(name = "", description = "", cookTimeMinutes = 0, difficulty = difficulty)
    return base.copy(
        name = name.trim(),
        description = description.trim(),
        cookTimeMinutes = cookTimeMinutes,
        difficulty = difficulty,
        category = category,
        ingredients = ingredientsText.toLines(),
        steps = stepsText.toLines(),
        imageUri = imageUri,
        servings = servings
    )
}

/** Reads the "Serves" field. Empty or zero means not set. */
internal fun parseServings(text: String): Int? = text.toIntOrNull()?.takeIf { it > 0 }

/** Splits multi-line input into clean list items, dropping bullets and numbering. */
internal fun String.toLines(): List<String> =
    lines()
        .map { it.trim().trimStart('-', '•', '*', ' ').replace(Regex("^\\d+[.)]\\s*"), "").trim() }
        .filter { it.isNotEmpty() }

private fun isOwnPhoto(context: Context, uri: Uri) =
    uri.authority == "${context.packageName}.fileprovider"

private fun createImageUri(context: Context): Uri {
    val dir = File(context.filesDir, "recipe_images").apply { mkdirs() }
    val file = File(dir, "recipe_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
