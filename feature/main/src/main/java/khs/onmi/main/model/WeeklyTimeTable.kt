package khs.onmi.main.model

import com.onmi.domain.usecase.timetable.TimeTableException
import java.time.LocalDate

data class DailyTimeTableUiModel(
    val date: LocalDate,
    val subjects: List<String>,
)

sealed interface WeeklyTimeTableState {
    data object Loading : WeeklyTimeTableState

    data class Success(val days: List<DailyTimeTableUiModel>) : WeeklyTimeTableState

    data class Failure(val exception: TimeTableException) : WeeklyTimeTableState
}
