package khs.onmi.main.viewmodel

import com.onmi.domain.model.meal.MealMenuItem
import khs.onmi.main.component.WeekType
import khs.onmi.main.model.DailyMealUiModel
import khs.onmi.main.model.FocusedMeal
import khs.onmi.main.model.MealTime
import khs.onmi.main.model.MealUiModel
import khs.onmi.main.model.WeeklyMealState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

internal fun tempWeeklyMealState(week: WeekType): WeeklyMealState {
    val today = LocalDate.now()
    val weekOffset = when (week) {
        WeekType.LAST_WEEK -> -1L
        WeekType.THIS_WEEK -> 0L
        WeekType.NEXT_WEEK -> 1L
    }
    val monday = today
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .plusWeeks(weekOffset)

    val menus = listOf(
        listOf(
            MealMenuItem("쌀밥", emptyList()),
            MealMenuItem("쇠고기야채죽", listOf(5, 6, 16)),
            MealMenuItem("무생채", emptyList()),
            MealMenuItem("어묵채볶음", listOf(1, 5, 6)),
            MealMenuItem("배추김치", listOf(9)),
            MealMenuItem("유기농요구르트", listOf(2)),
        ),
        listOf(
            MealMenuItem("현미밥", emptyList()),
            MealMenuItem("된장찌개", listOf(5, 6)),
            MealMenuItem("제육볶음", listOf(5, 6, 10)),
            MealMenuItem("계란말이", listOf(1)),
            MealMenuItem("깍두기", listOf(9)),
        ),
        listOf(
            MealMenuItem("카레라이스", listOf(2, 5, 6, 12)),
            MealMenuItem("유부장국", listOf(5, 6)),
            MealMenuItem("새우튀김", listOf(1, 5, 6, 9)),
            MealMenuItem("단무지", emptyList()),
            MealMenuItem("우유", listOf(2)),
        ),
    )

    val days = (0L..6L).map { offset ->
        val date = monday.plusDays(offset)
        val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
        DailyMealUiModel(
            date = date,
            meals = if (isWeekend) {
                emptyList()
            } else {
                MealTime.entries.mapIndexed { index, time ->
                    MealUiModel(
                        time = time,
                        kcal = "${(820 + offset * 37 + index * 61)} Kcal",
                        menus = menus[((offset + index) % menus.size).toInt()],
                    )
                }
            }
        )
    }

    val focusedMeal = days
        .firstOrNull { it.date == today && it.meals.isNotEmpty() }
        ?.let { FocusedMeal(it.date, MealTime.LUNCH) }

    return WeeklyMealState.Success(days = days, focusedMeal = focusedMeal)
}
