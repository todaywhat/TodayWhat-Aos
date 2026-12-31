package com.onmi.domain.repository

import com.onmi.domain.model.meal.response.GetMealsResponseModel

interface MealRepository {

    suspend fun getMeals(
        educationCode: String,
        schoolCode: String,
        date: String,
    ): GetMealsResponseModel

    suspend fun getMealsByDate(
        educationCode: String,
        schoolCode: String,
        fromDate: String,
        toDate: String,
    ): Map<String, GetMealsResponseModel>
}