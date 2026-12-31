package com.onmi.domain.usecase.meal

import com.onmi.domain.exception.NeisException
import com.onmi.domain.exception.NeisResult
import com.onmi.domain.model.meal.MealMenuItem
import com.onmi.domain.model.meal.response.GetMealsResponseModel
import com.onmi.domain.model.user.UserInfoModel
import com.onmi.domain.repository.LocalUserRepository
import com.onmi.domain.repository.MealRepository
import com.onmi.domain.usecase.user.GetUserInfoFlowUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.net.UnknownHostException

class GetWeeklyMealsUseCaseTest {

    private val weekDates = listOf(
        "20261116", "20261117", "20261118", "20261119", "20261120", "20261121", "20261122"
    )

    private val lunchOnly = GetMealsResponseModel(
        breakfast = emptyList<MealMenuItem>() to "",
        lunch = listOf(MealMenuItem("쌀밥", emptyList())) to "850 Kcal",
        dinner = emptyList<MealMenuItem>() to "",
    )

    private class FakeUserRepository : LocalUserRepository {
        override fun getUserInfo(): Flow<UserInfoModel> = flowOf(
            UserInfoModel(
                schoolCode = "7010059",
                educationCode = "B10",
                schoolName = "학교",
                schoolType = "고등학교",
                grade = 1,
                classroom = 1,
                department = "",
            )
        )

        override suspend fun clearUserInfo() = Unit

        override suspend fun updateUserInfo(userInfo: UserInfoModel) = Unit
    }

    private class FakeMealRepository(
        private val answer: () -> Map<String, GetMealsResponseModel>,
    ) : MealRepository {
        var requestedRange: Pair<String, String>? = null

        override suspend fun getMeals(
            educationCode: String,
            schoolCode: String,
            date: String,
        ): GetMealsResponseModel = error("주간 조회에서는 호출되지 않는다")

        override suspend fun getMealsByDate(
            educationCode: String,
            schoolCode: String,
            fromDate: String,
            toDate: String,
        ): Map<String, GetMealsResponseModel> {
            requestedRange = fromDate to toDate
            return answer()
        }
    }

    private fun invoke(repository: FakeMealRepository): WeeklyMealsResult = runBlocking {
        GetWeeklyMealsUseCase(repository, GetUserInfoFlowUseCase(FakeUserRepository()))(weekDates)
    }

    @Test
    fun `주의 첫 날과 마지막 날로 기간을 조회한다`() {
        val repository = FakeMealRepository { emptyMap() }

        invoke(repository)

        assertEquals("20261116" to "20261122", repository.requestedRange)
    }

    @Test
    fun `급식이 없는 날도 포함해 7일을 날짜순으로 반환한다`() {
        val repository = FakeMealRepository { mapOf("20261119" to lunchOnly, "20261116" to lunchOnly) }

        val result = invoke(repository) as WeeklyMealsResult.Success

        assertEquals(weekDates, result.days.map { it.date })
        assertEquals(lunchOnly, result.days[0].meals)
        assertEquals(lunchOnly, result.days[3].meals)
        assertNull(result.days[1].meals)
        assertNull(result.days[6].meals)
    }

    @Test
    fun `주 전체에 데이터가 없으면 DataEmpty로 실패한다`() {
        val repository = FakeMealRepository { throw NeisException(NeisResult.DATA_NOT_FOUND) }

        assertEquals(WeeklyMealsResult.Failure(MealException.DataEmpty), invoke(repository))
    }

    @Test
    fun `네트워크가 끊기면 InternetDisconnected로 실패한다`() {
        val repository = FakeMealRepository { throw UnknownHostException() }

        assertEquals(WeeklyMealsResult.Failure(MealException.InternetDisconnected), invoke(repository))
    }
}
