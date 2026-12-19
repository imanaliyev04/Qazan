package com.qazan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.qazan.app.data.local.entity.CachedMealEntity
import com.qazan.app.data.local.entity.MealDetailsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Query("SELECT * FROM cached_meals WHERE listKey = :listKey ORDER BY position")
    fun observeList(listKey: String): Flow<List<CachedMealEntity>>

    @Query("SELECT * FROM meal_details WHERE id = :id")
    fun observeDetails(id: String): Flow<MealDetailsEntity?>

    @Upsert
    suspend fun upsertMeals(meals: List<CachedMealEntity>)

    @Query("DELETE FROM cached_meals WHERE listKey = :listKey")
    suspend fun deleteList(listKey: String)

    @Upsert
    suspend fun upsertDetails(details: MealDetailsEntity)

    @Transaction
    suspend fun replaceList(listKey: String, meals: List<CachedMealEntity>) {
        deleteList(listKey)
        upsertMeals(meals)
    }
}
