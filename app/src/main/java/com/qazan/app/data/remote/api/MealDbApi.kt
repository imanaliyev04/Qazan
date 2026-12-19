package com.qazan.app.data.remote.api

import com.qazan.app.data.remote.dto.MealDetailsResponse
import com.qazan.app.data.remote.dto.MealListResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** TheMealDB REST API: https://www.themealdb.com/api.php */
interface MealDbApi {

    @GET("filter.php")
    suspend fun getMealsByCategory(@Query("c") category: String): MealListResponse

    @GET("search.php")
    suspend fun searchMeals(@Query("s") name: String): MealListResponse

    @GET("lookup.php")
    suspend fun getMealDetails(@Query("i") id: String): MealDetailsResponse
}
