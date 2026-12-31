package com.onmi.domain.usecase.timetable

import com.onmi.domain.exception.NeisException
import com.onmi.domain.exception.NeisResult
import com.onmi.domain.model.school.SchoolType
import com.onmi.domain.model.timetable.DailyTimeTableModel
import com.onmi.domain.model.user.UserInfoModel
import com.onmi.domain.repository.TimeTableRepository
import com.onmi.domain.usecase.user.GetUserInfoFlowUseCase
import kotlinx.coroutines.flow.first
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException
import javax.inject.Inject

sealed interface WeeklyTimeTableResult {
    /** [days]는 조회한 주의 모든 날짜. 수업이 없는 날도 포함한다. */
    data class Success(val days: List<DailyTimeTableModel>) : WeeklyTimeTableResult

    data class Failure(val exception: TimeTableException) : WeeklyTimeTableResult
}

class GetWeeklyTimeTableUseCase @Inject constructor(
    private val repository: TimeTableRepository,
    private val getUserInfoFlowUseCase: GetUserInfoFlowUseCase,
) {
    /** [weekDates]는 조회할 주의 날짜(yyyyMMdd)를 오름차순으로 담는다. */
    suspend operator fun invoke(weekDates: List<String>): WeeklyTimeTableResult = runCatching {
        val userInfo = getUserInfoFlowUseCase().first()
        val department = userInfo.department.takeIf { it.isNotBlank() }
        val schoolType = SchoolType.convertSchoolTypeToKey(userInfo.schoolType)

        val subjectsByDate = try {
            request(userInfo = userInfo, schoolType = schoolType, weekDates = weekDates, department = department)
        } catch (e: NeisException) {
            // 학과 정보가 있고, DATA_NOT_FOUND 에러인 경우에만 학과 정보 제외하고 재시도
            if (department != null && e.result == NeisResult.DATA_NOT_FOUND) {
                request(userInfo = userInfo, schoolType = schoolType, weekDates = weekDates, department = null)
            } else throw e
        }

        weekDates.map { date ->
            DailyTimeTableModel(date = date, subjects = subjectsByDate[date].orEmpty())
        }
    }.fold(
        onSuccess = { days ->
            WeeklyTimeTableResult.Success(days)
        },
        onFailure = { exception ->
            val error = when (exception) {
                is NeisException -> {
                    when {
                        exception.result == NeisResult.DATA_NOT_FOUND && weekDates.any { it.isInMarch() } ->
                            TimeTableException.TemporaryTimeTable

                        exception.result == NeisResult.DATA_NOT_FOUND -> TimeTableException.DataEmpty

                        else -> TimeTableException.Unknown(exception.result.code)
                    }
                }

                is UnresolvedAddressException, is UnknownHostException -> TimeTableException.InternetDisconnected

                else -> TimeTableException.Unknown(NeisResult.UNKNOWN_ERROR.code)
            }

            WeeklyTimeTableResult.Failure(error)
        }
    )

    private suspend fun request(
        userInfo: UserInfoModel,
        schoolType: SchoolType,
        weekDates: List<String>,
        department: String?,
    ): Map<String, List<String>> {
        return repository.getTimeTableByDate(
            schoolCode = userInfo.schoolCode,
            schoolType = schoolType,
            educationCode = userInfo.educationCode,
            grade = userInfo.grade,
            `class` = userInfo.classroom,
            department = department,
            fromDate = weekDates.first(),
            toDate = weekDates.last()
        ) ?: throw NeisException(NeisResult.DATA_NOT_FOUND)
    }

    private fun String.isInMarch(): Boolean = substring(MONTH_START, MONTH_END) == MARCH

    private companion object {
        const val MONTH_START = 4
        const val MONTH_END = 6
        const val MARCH = "03"
    }
}
