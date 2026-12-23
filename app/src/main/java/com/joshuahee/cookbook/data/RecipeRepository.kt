package com.joshuahee.cookbook.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.joshuahee.cookbook.data.db.CookBookDatabase
import com.joshuahee.cookbook.data.db.toEntity
import com.joshuahee.cookbook.data.db.toRecipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/** Saves recipes in the on-device database and keeps their photos in app storage. */
class RecipeRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dao = CookBookDatabase.get(appContext).recipeDao()
    private val imageDir = File(appContext.filesDir, "recipe_images")
    private val authority = "${appContext.packageName}.fileprovider"

    /** All recipes, newest first. Emits again whenever the data changes. */
    val recipes: Flow<List<Recipe>> = dao.observeAll().map { rows -> rows.map { it.toRecipe() } }

    suspend fun add(recipe: Recipe) {
        val stored = recipe.copy(imageUri = recipe.imageUri?.let { keepImage(it) })
        dao.insert(stored.toEntity(createdAt = System.currentTimeMillis()))
    }

    /** Saves changes to an existing recipe, keeping its place in the list. */
    suspend fun update(recipe: Recipe) {
        val old = dao.getById(recipe.id)
        val newImage = recipe.imageUri?.let { keepImage(it) }
        dao.insert(recipe.copy(imageUri = newImage).toEntity(createdAt = old?.createdAt ?: System.currentTimeMillis()))
        // Clean up the old photo if it was replaced or removed.
        val oldImage = old?.imageUri
        if (oldImage != null && oldImage != newImage?.toString()) deleteOwnImage(Uri.parse(oldImage))
    }

    suspend fun setFavourite(id: String, favourite: Boolean) = dao.setFavourite(id, favourite)

    suspend fun delete(id: String) {
        val imageUri = dao.getById(id)?.imageUri
        dao.deleteById(id)
        imageUri?.let { deleteOwnImage(Uri.parse(it)) }
    }

    /**
     * Gallery picks only stay readable until the app restarts, so copy them into our
     * own storage. Camera photos are already there.
     */
    private suspend fun keepImage(uri: Uri): Uri? = withContext(Dispatchers.IO) {
        if (uri.authority == authority) return@withContext uri
        try {
            imageDir.mkdirs()
            val file = File(imageDir, "recipe_${UUID.randomUUID()}.jpg")
            val input = appContext.contentResolver.openInputStream(uri)
                ?: return@withContext null
            input.use { source -> file.outputStream().use { source.copyTo(it) } }
            FileProvider.getUriForFile(appContext, authority, file)
        } catch (e: IOException) {
            Log.w(TAG, "Could not copy recipe photo", e)
            null
        } catch (e: SecurityException) {
            Log.w(TAG, "No access to recipe photo", e)
            null
        }
    }

    private suspend fun deleteOwnImage(uri: Uri) = withContext(Dispatchers.IO) {
        if (uri.authority != authority) return@withContext
        // Our FileProvider maps recipe_images/ to content://<authority>/recipe_images/<file>
        val fileName = uri.lastPathSegment ?: return@withContext
        File(imageDir, fileName).delete()
    }

    private companion object {
        const val TAG = "RecipeRepository"
    }
}
