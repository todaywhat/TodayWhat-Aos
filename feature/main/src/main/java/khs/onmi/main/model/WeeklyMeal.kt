package khs.onmi.main.model

import com.onmi.domain.model.meal.MealMenuItem
import com.onmi.domain.usecase.meal.MealException
import java.time.LocalDate

enum class MealTime(val label: String) {
    BREAKFAST("아침"),
    LUNCH("점심"),
    DINNER("저녁"),
}

data class MealUiModel(
    val time: MealTime,
    val kcal: String,
    val menus: List<MealMenuItem>,
)

data class DailyMealUiModel(
    val date: LocalDate,
    val meals: List<MealUiModel>,
)

data class FocusedMeal(
    val date: LocalDate,
    val time: MealTime,
)

sealed interface WeeklyMealState {
    data object Loading : WeeklyMealState

    data class Success(
        val days: List<DailyMealUiModel>,
        val focusedMeal: FocusedMeal?,
    ) : WeeklyMealState

    data class Failure(val exception: MealException) : WeeklyMealState
}
