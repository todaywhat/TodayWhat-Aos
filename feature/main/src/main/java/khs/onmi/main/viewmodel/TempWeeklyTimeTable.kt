package khs.onmi.main.viewmodel

import khs.onmi.main.component.WeekType
import khs.onmi.main.model.DailyTimeTableUiModel
import khs.onmi.main.model.WeeklyTimeTableState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal fun tempWeeklyTimeTableState(week: WeekType): WeeklyTimeTableState {
    val weekOffset = when (week) {
        WeekType.LAST_WEEK -> -1
        WeekType.THIS_WEEK -> 0
        WeekType.NEXT_WEEK -> 1
    }
    val formatter = SimpleDateFormat("yyyyMMdd", Locale.KOREAN)
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        add(Calendar.WEEK_OF_YEAR, weekOffset)
    }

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
        days = subjects.map { daySubjects ->
            val date = formatter.format(calendar.time)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            DailyTimeTableUiModel(date = date, subjects = daySubjects)
        }
    )
}
