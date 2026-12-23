package com.joshuahee.cookbook.data.db

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.joshuahee.cookbook.data.SampleRecipes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [RecipeEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        // v2: favourites column
        AutoMigration(from = 1, to = 2)
    ]
)
@TypeConverters(Converters::class)
abstract class CookBookDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao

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
