package com.onmi.domain.model.meal

import com.onmi.domain.model.meal.response.GetMealsResponseModel

/** [meals]가 null이면 해당 날짜의 급식 정보가 없음 */
data class DailyMealsModel(
    val date: String,
    val meals: GetMealsResponseModel?,
)
