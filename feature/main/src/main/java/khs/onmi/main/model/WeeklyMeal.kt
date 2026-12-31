package khs.onmi.main.model

import com.onmi.domain.model.meal.DailyMealsModel
import com.onmi.domain.model.meal.MealMenuItem
import com.onmi.domain.usecase.meal.MealException
import com.onmi.domain.usecase.meal.WeeklyMealsResult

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
    val date: String,
    val meals: List<MealUiModel>,
)

data class FocusedMeal(
    val date: String,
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

internal fun WeeklyMealsResult.toWeeklyMealState(today: String): WeeklyMealState = when (this) {
    is WeeklyMealsResult.Success -> {
        val days = days.map { it.toUiModel() }
        val focusedMeal = days
            .firstOrNull { it.date == today && it.meals.isNotEmpty() }
            ?.let { FocusedMeal(date = it.date, time = MealTime.BREAKFAST) }

        WeeklyMealState.Success(days = days, focusedMeal = focusedMeal)
    }

    is WeeklyMealsResult.Failure -> WeeklyMealState.Failure(exception)
}

private fun DailyMealsModel.toUiModel(): DailyMealUiModel {
    val mealsByTime = meals?.let {
        listOf(
            MealTime.BREAKFAST to it.breakfast,
            MealTime.LUNCH to it.lunch,
            MealTime.DINNER to it.dinner,
        )
    }.orEmpty()

    return DailyMealUiModel(
        date = date,
        meals = mealsByTime
            .filter { (_, meal) -> meal.first.isNotEmpty() }
            .map { (time, meal) -> MealUiModel(time = time, kcal = meal.second, menus = meal.first) }
    )
}
