package com.onmi.domain.usecase.timetable

import com.onmi.domain.exception.NeisException
import com.onmi.domain.exception.NeisResult
import com.onmi.domain.model.school.SchoolType
import com.onmi.domain.model.user.UserInfoModel
import com.onmi.domain.repository.LocalUserRepository
import com.onmi.domain.repository.TimeTableRepository
import com.onmi.domain.usecase.user.GetUserInfoFlowUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.net.UnknownHostException

class GetWeeklyTimeTableUseCaseTest {

    private val novemberWeek = listOf(
        "20261116", "20261117", "20261118", "20261119", "20261120", "20261121", "20261122"
    )
    private val marchWeek = listOf(
        "20260223", "20260224", "20260225", "20260226", "20260227", "20260228", "20260301"
    )

    private class FakeUserRepository(private val department: String) : LocalUserRepository {
        override fun getUserInfo(): Flow<UserInfoModel> = flowOf(
            UserInfoModel(
                schoolCode = "7010059",
                educationCode = "B10",
                schoolName = "학교",
                schoolType = "고등학교",
                grade = 1,
                classroom = 1,
                department = department,
            )
        )

        override suspend fun clearUserInfo() = Unit

        override suspend fun updateUserInfo(userInfo: UserInfoModel) = Unit
    }

    private class FakeTimeTableRepository(
        private val answer: (department: String?) -> Map<String, List<String>>?,
    ) : TimeTableRepository {
        val requestedDepartments = mutableListOf<String?>()
        var requestedRange: Pair<String, String>? = null

        override suspend fun getTimeTable(
            schoolCode: String,
            schoolType: SchoolType,
            educationCode: String,
            grade: Int,
            `class`: Int,
            department: String?,
            date: String,
        ): List<String>? = error("주간 조회에서는 호출되지 않는다")

        override suspend fun getTimeTableByDate(
            schoolCode: String,
            schoolType: SchoolType,
            educationCode: String,
            grade: Int,
            `class`: Int,
            department: String?,
            fromDate: String,
            toDate: String,
        ): Map<String, List<String>>? {
            requestedDepartments += department
            requestedRange = fromDate to toDate
            return answer(department)
        }
    }

    private fun invoke(
        repository: FakeTimeTableRepository,
        weekDates: List<String> = novemberWeek,
        department: String = "",
    ): WeeklyTimeTableResult = runBlocking {
        GetWeeklyTimeTableUseCase(repository, GetUserInfoFlowUseCase(FakeUserRepository(department)))(weekDates)
    }

    @Test
    fun `수업이 없는 날도 포함해 7일을 날짜순으로 반환한다`() {
        val repository = FakeTimeTableRepository {
            mapOf("20261117" to listOf("수학", "영어"), "20261116" to listOf("국어"))
        }

        val result = invoke(repository) as WeeklyTimeTableResult.Success

        assertEquals("20261116" to "20261122", repository.requestedRange)
        assertEquals(novemberWeek, result.days.map { it.date })
        assertEquals(listOf("국어"), result.days[0].subjects)
        assertEquals(listOf("수학", "영어"), result.days[1].subjects)
        assertEquals(emptyList<String>(), result.days[5].subjects)
    }

    @Test
    fun `학과로 조회한 결과가 없으면 학과를 빼고 다시 조회한다`() {
        val repository = FakeTimeTableRepository { department ->
            if (department != null) throw NeisException(NeisResult.DATA_NOT_FOUND)
            mapOf("20261116" to listOf("국어"))
        }

        val result = invoke(repository, department = "소프트웨어과") as WeeklyTimeTableResult.Success

        assertEquals(listOf("소프트웨어과", null), repository.requestedDepartments)
        assertEquals(listOf("국어"), result.days[0].subjects)
    }

    @Test
    fun `학과 정보가 없으면 재조회하지 않고 DataEmpty로 실패한다`() {
        val repository = FakeTimeTableRepository { throw NeisException(NeisResult.DATA_NOT_FOUND) }

        assertEquals(WeeklyTimeTableResult.Failure(TimeTableException.DataEmpty), invoke(repository))
        assertEquals(listOf<String?>(null), repository.requestedDepartments)
    }

    @Test
    fun `응답에 시간표가 없으면 DataEmpty로 실패한다`() {
        val repository = FakeTimeTableRepository { null }

        assertEquals(WeeklyTimeTableResult.Failure(TimeTableException.DataEmpty), invoke(repository))
    }

    @Test
    fun `3월이 포함된 주에 데이터가 없으면 임시 시간표로 실패한다`() {
        val repository = FakeTimeTableRepository { throw NeisException(NeisResult.DATA_NOT_FOUND) }

        assertEquals(
            WeeklyTimeTableResult.Failure(TimeTableException.TemporaryTimeTable),
            invoke(repository, weekDates = marchWeek)
        )
    }

    @Test
    fun `네트워크가 끊기면 InternetDisconnected로 실패한다`() {
        val repository = FakeTimeTableRepository { throw UnknownHostException() }

        assertEquals(WeeklyTimeTableResult.Failure(TimeTableException.InternetDisconnected), invoke(repository))
    }
}
