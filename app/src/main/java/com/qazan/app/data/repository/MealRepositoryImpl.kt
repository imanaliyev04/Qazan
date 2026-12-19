package com.qazan.app.data.repository

import com.qazan.app.data.common.mapErrors
import com.qazan.app.data.common.safeCall
import com.qazan.app.data.local.dao.MealDao
import com.qazan.app.data.mapper.apiName
import com.qazan.app.data.mapper.cacheKey
import com.qazan.app.data.mapper.toDomain
import com.qazan.app.data.mapper.toEntity
import com.qazan.app.data.mapper.toMealDetailsEntity
import com.qazan.app.data.remote.api.MealDbApi
import com.qazan.app.domain.common.AppError
import com.qazan.app.domain.common.AppException
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.Meal
import com.qazan.app.domain.model.MealDetails
import com.qazan.app.domain.model.MealFilter
import com.qazan.app.domain.repository.MealRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** API responses are written to Room and the UI reads only Room, so they are visible offline. */
class MealRepositoryImpl(
    private val api: MealDbApi,
    private val mealDao: MealDao,
    private val ioDispatcher: CoroutineDispatcher,
) : MealRepository {

    override fun observeMeals(filter: MealFilter): Flow<List<Meal>> =
        mealDao.observeList(filter.cacheKey)
            .map { entities -> entities.map { it.toDomain() } }
            .mapErrors()
            .flowOn(ioDispatcher)

    override suspend fun refreshMeals(filter: MealFilter): AppResult<Unit> =
        withContext(ioDispatcher) {
            safeCall {
                val response = when (filter) {
                    is MealFilter.ByCategory -> api.getMealsByCategory(filter.category.apiName)
                    is MealFilter.ByName -> api.searchMeals(filter.query)
                }
                val key = filter.cacheKey
                val entities = response.meals.orEmpty()
                    .mapIndexed { index, meal -> meal.toEntity(listKey = key, position = index) }
                mealDao.replaceList(key, entities)
            }
        }

    override fun observeMeal(id: String): Flow<MealDetails?> =
        mealDao.observeDetails(id)
            .map { it?.toDomain() }
            .mapErrors()
            .flowOn(ioDispatcher)

    override suspend fun refreshMeal(id: String): AppResult<Unit> = withContext(ioDispatcher) {
        safeCall {
            val details = api.getMealDetails(id).meals?.firstOrNull()?.toMealDetailsEntity()
                ?: throw AppException(AppError.NOT_FOUND)
            mealDao.upsertDetails(details)
        }
    }
}
