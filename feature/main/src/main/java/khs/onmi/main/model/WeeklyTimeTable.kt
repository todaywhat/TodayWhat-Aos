package khs.onmi.main.model

import com.onmi.domain.usecase.timetable.TimeTableException
import com.onmi.domain.usecase.timetable.WeeklyTimeTableResult

data class DailyTimeTableUiModel(
    val date: String,
    val subjects: List<String>,
)

sealed interface WeeklyTimeTableState {
    data object Loading : WeeklyTimeTableState

    data class Success(val days: List<DailyTimeTableUiModel>) : WeeklyTimeTableState

    data class Failure(val exception: TimeTableException) : WeeklyTimeTableState
}

internal fun WeeklyTimeTableResult.toWeeklyTimeTableState(): WeeklyTimeTableState = when (this) {
    is WeeklyTimeTableResult.Success -> WeeklyTimeTableState.Success(
        days = days.map { DailyTimeTableUiModel(date = it.date, subjects = it.subjects) }
    )

    is WeeklyTimeTableResult.Failure -> WeeklyTimeTableState.Failure(exception)
}
