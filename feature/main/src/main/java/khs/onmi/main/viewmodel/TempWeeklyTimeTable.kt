package khs.onmi.main.viewmodel

import khs.onmi.main.component.WeekType
import khs.onmi.main.model.DailyTimeTableUiModel
import khs.onmi.main.model.WeeklyTimeTableState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

internal fun tempWeeklyTimeTableState(week: WeekType): WeeklyTimeTableState {
    val weekOffset = when (week) {
        WeekType.LAST_WEEK -> -1L
        WeekType.THIS_WEEK -> 0L
        WeekType.NEXT_WEEK -> 1L
    }
    val monday = LocalDate.now()
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .plusWeeks(weekOffset)

    val subjects = listOf(
        listOf("국어", "수학", "영어", "한국사", "체육", "정보", "동아리"),
        listOf("수학", "영어", "생활과 윤리", "음악", "국어", "과학", "과학"),
        listOf("영어", "국어", "미술", "미술", "수학", "한국사"),
        listOf("과학", "정보", "정보", "국어", "영어", "수학", "진로"),
        listOf("체육", "수학", "국어", "영어", "창체", "창체"),
        emptyList(),
        emptyList(),
    )

    return WeeklyTimeTableState.Success(
        days = subjects.mapIndexed { index, daySubjects ->
            DailyTimeTableUiModel(
                date = monday.plusDays(index.toLong()),
                subjects = daySubjects,
            )
        }
    )
}
