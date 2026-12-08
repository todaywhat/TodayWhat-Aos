package khs.onmi.main.model

import com.onmi.domain.usecase.timetable.TimeTableException
import java.time.LocalDate

/**
 * 하루 시간표. [subjects]의 index 는 교시 - 1 이며, 빈 리스트나 빈 문자열은 수업 없음을 뜻한다.
 */
data class DailyTimeTableUiModel(
    val date: LocalDate,
    val subjects: List<String>,
)

sealed interface WeeklyTimeTableState {
    data object Loading : WeeklyTimeTableState

    data class Success(val days: List<DailyTimeTableUiModel>) : WeeklyTimeTableState

    data class Failure(val exception: TimeTableException) : WeeklyTimeTableState
}
