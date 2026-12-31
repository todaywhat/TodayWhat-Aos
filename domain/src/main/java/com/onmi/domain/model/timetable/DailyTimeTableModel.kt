package com.onmi.domain.model.timetable

/** [subjects]의 index는 교시 - 1이고, 수업이 없는 날은 빈 목록이다. */
data class DailyTimeTableModel(
    val date: String,
    val subjects: List<String>,
)
