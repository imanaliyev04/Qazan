package com.qazan.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.qazan.app.data.local.dao.MealDao
import com.qazan.app.data.local.dao.RecipeDao
import com.qazan.app.data.local.entity.CachedMealEntity
import com.qazan.app.data.local.entity.MealDetailsEntity
import com.qazan.app.data.local.entity.RecipeEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Database(
    entities = [RecipeEntity::class, CachedMealEntity::class, MealDetailsEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(StringListConverter::class)
abstract class QazanDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun mealDao(): MealDao

    companion object {
        const val NAME = "qazan.db"
    }
}

/** SQLite has no list type, so lists are stored as JSON text. */
class StringListConverter {
    @TypeConverter
    fun fromList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toList(value: String): List<String> = Json.decodeFromString(value)
}
