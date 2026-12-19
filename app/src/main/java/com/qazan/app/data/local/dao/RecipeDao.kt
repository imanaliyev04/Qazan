package com.qazan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.qazan.app.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query("SELECT * FROM recipes WHERE ownerId = :ownerId")
    fun observeAll(ownerId: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE ownerId = :ownerId AND id = :id")
    fun observeById(ownerId: String, id: String): Flow<RecipeEntity?>

    @Query("SELECT id FROM recipes WHERE ownerId = :ownerId")
    suspend fun getIds(ownerId: String): List<String>

    @Upsert
    suspend fun upsert(recipe: RecipeEntity)

    @Upsert
    suspend fun upsertAll(recipes: List<RecipeEntity>)

    @Query("DELETE FROM recipes WHERE ownerId = :ownerId AND id = :id")
    suspend fun delete(ownerId: String, id: String)

    /** Applies a cloud snapshot in one transaction, so the UI never sees a half-updated list. */
    @Transaction
    suspend fun applySnapshot(ownerId: String, recipes: List<RecipeEntity>, deleteMissing: Boolean) {
        upsertAll(recipes)
        if (deleteMissing) {
            val missingIds = getIds(ownerId) - recipes.map { it.id }.toSet()
            missingIds.forEach { delete(ownerId, it) }
        }
    }
}
