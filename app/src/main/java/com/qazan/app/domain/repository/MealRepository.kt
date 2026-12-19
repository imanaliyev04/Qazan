package com.qazan.app.domain.repository

import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.Meal
import com.qazan.app.domain.model.MealDetails
import com.qazan.app.domain.model.MealFilter
import kotlinx.coroutines.flow.Flow

/** Online catalogue. `observe` functions read the cache, `refresh` functions update it. */
interface MealRepository {
    fun observeMeals(filter: MealFilter): Flow<List<Meal>>
    suspend fun refreshMeals(filter: MealFilter): AppResult<Unit>

    fun observeMeal(id: String): Flow<MealDetails?>
    suspend fun refreshMeal(id: String): AppResult<Unit>
}
