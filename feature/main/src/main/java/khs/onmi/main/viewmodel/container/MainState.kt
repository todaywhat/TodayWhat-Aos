package khs.onmi.main.viewmodel.container

import khs.onmi.main.component.WeekType
import khs.onmi.main.model.WeeklyMealState
import khs.onmi.main.model.WeeklyTimeTableState

data class MainState(
    val schoolName: String = "",
    val grade: Int = 0,
    val `class`: Int = 0,
    val selectedAllergyIds: Set<Int> = emptySet(),
    val selectedWeek: WeekType = WeekType.THIS_WEEK,
    val weeklyMealState: WeeklyMealState = WeeklyMealState.Loading,
    val weeklyTimeTableState: WeeklyTimeTableState = WeeklyTimeTableState.Loading,
)