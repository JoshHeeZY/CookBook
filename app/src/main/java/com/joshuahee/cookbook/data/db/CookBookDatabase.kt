package com.joshuahee.cookbook.data.db

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase
import com.joshuahee.cookbook.data.SampleRecipes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [RecipeEntity::class, ShoppingItemEntity::class],
    version = 5,
    exportSchema = true,
    autoMigrations = [
        // v2: favourites column
        AutoMigration(from = 1, to = 2),
        // v3: category column
        AutoMigration(from = 2, to = 3, spec = CookBookDatabase.CategoriesMigration::class),
        // v4: shopping list table
        AutoMigration(from = 3, to = 4),
        // v5: servings column
        AutoMigration(from = 4, to = 5)
    ]
)
@TypeConverters(Converters::class)
abstract class CookBookDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao

    abstract fun shoppingItemDao(): ShoppingItemDao

    /** Gives sample recipes from older installs the same categories as new installs. */
    class CategoriesMigration : AutoMigrationSpec {
        override fun onPostMigrate(db: SupportSQLiteDatabase) {
            SampleRecipes.all.forEach { sample ->
                val category = sample.category ?: return@forEach
                db.execSQL(
                    "UPDATE recipes SET category = ? WHERE id = ?",
                    arrayOf(category.name, sample.id)
                )
            }
        }
    }

    companion object {
        @Volatile
        private var instance: CookBookDatabase? = null

        fun get(context: Context): CookBookDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        private fun build(context: Context): CookBookDatabase =
            Room.databaseBuilder(context, CookBookDatabase::class.java, "cookbook.db")
                .addCallback(object : Callback() {
                    // Runs once, when the database file is first created:
                    // fill it with the sample recipes so the app isn't empty.
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            get(context).recipeDao().insertAll(SampleRecipes.asEntities())
                        }
                    }
                })
                .build()
    }
}
