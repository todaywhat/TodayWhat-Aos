package com.onmi.domain.usecase.meal

import com.onmi.domain.exception.NeisException
import com.onmi.domain.exception.NeisResult
import com.onmi.domain.model.meal.DailyMealsModel
import com.onmi.domain.repository.MealRepository
import com.onmi.domain.usecase.user.GetUserInfoFlowUseCase
import kotlinx.coroutines.flow.first
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException
import javax.inject.Inject

sealed interface WeeklyMealsResult {
    /** [days]는 월~일 7일. 급식 정보가 없는 날도 포함한다. */
    data class Success(val days: List<DailyMealsModel>) : WeeklyMealsResult

    data class Failure(val exception: MealException) : WeeklyMealsResult
}

class GetWeeklyMealsUseCase @Inject constructor(
    private val repository: MealRepository,
    private val getUserInfoFlowUseCase: GetUserInfoFlowUseCase,
) {
    /** [weekDates]는 조회할 주의 날짜(yyyyMMdd)를 오름차순으로 담는다. */
    suspend operator fun invoke(weekDates: List<String>): WeeklyMealsResult = runCatching {
        val userInfo = getUserInfoFlowUseCase().first()

        val mealsByDate = repository.getMealsByDate(
            educationCode = userInfo.educationCode,
            schoolCode = userInfo.schoolCode,
            fromDate = weekDates.first(),
            toDate = weekDates.last()
        )

        weekDates.map { date -> DailyMealsModel(date = date, meals = mealsByDate[date]) }
    }.fold(
        onSuccess = { days ->
            WeeklyMealsResult.Success(days)
        },
        onFailure = { exception ->
            val error = when (exception) {
                is NeisException -> {
                    when {
                        exception.result == NeisResult.DATA_NOT_FOUND -> MealException.DataEmpty

                        else -> MealException.Unknown(exception.result.code)
                    }
                }

                is UnresolvedAddressException, is UnknownHostException -> MealException.InternetDisconnected

                else -> MealException.Unknown(NeisResult.UNKNOWN_ERROR.code)
            }

            WeeklyMealsResult.Failure(error)
        }
    )
}
