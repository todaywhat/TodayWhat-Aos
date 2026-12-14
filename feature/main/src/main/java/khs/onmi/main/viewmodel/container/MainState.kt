package khs.onmi.main.viewmodel.container

import com.onmi.domain.usecase.meal.MealState
import com.onmi.domain.usecase.timetable.TimeTableState
import khs.onmi.main.component.WeekType
import khs.onmi.main.model.WeeklyMealState
import khs.onmi.main.model.WeeklyTimeTableState

data class MainState(
    val schoolName: String = "",
    val grade: Int = 0,
    val `class`: Int = 0,
    val mealState: MealState = MealState.Loading,
    val timeTableState: TimeTableState = TimeTableState.Loading,
    val selectedAllergyIds: Set<Int> = emptySet(),
    val selectedWeek: WeekType = WeekType.THIS_WEEK,
    val weeklyMealState: WeeklyMealState = WeeklyMealState.Loading,
    val weeklyTimeTableState: WeeklyTimeTableState = WeeklyTimeTableState.Loading,
)