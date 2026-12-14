package khs.onmi.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.onmi.domain.model.meal.MealMenuItem
import com.onmi.domain.usecase.meal.MealException
import khs.onmi.core.designsystem.component.LoadingLottie
import khs.onmi.core.designsystem.component.ONMIButton
import khs.onmi.core.designsystem.icon.ArrowUpIcon
import khs.onmi.core.designsystem.modifier.onmiClickable
import khs.onmi.core.designsystem.theme.ONMITheme
import khs.onmi.main.model.DailyMealUiModel
import khs.onmi.main.model.FocusedMeal
import khs.onmi.main.model.MealTime
import khs.onmi.main.model.MealUiModel
import khs.onmi.main.model.WeeklyMealState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToLong

private const val DATE_PATTERN = "yyyyMMdd"
private const val DATE_HEADER_PATTERN = "M월 d일 EEEE"
private const val MILLIS_PER_DAY = 86_400_000.0

@Composable
fun WeeklyMealsSection(
    state: WeeklyMealState,
    today: String,
    selectedAllergyIds: Set<Int>,
    onReloadClick: () -> Unit,
    onContactClick: () -> Unit,
) {
    when (state) {
        is WeeklyMealState.Success -> key(state) {
            WeeklyMealList(
                days = state.days,
                focusedMeal = state.focusedMeal,
                today = today,
                selectedAllergyIds = selectedAllergyIds
            )
        }

        is WeeklyMealState.Failure -> {
            if (state.exception == MealException.DataEmpty) {
                WeeklyMealEmpty(onContactClick = onContactClick)
            } else {
                MealsSectionErrorItem(
                    mealException = state.exception,
                    onReloadClick = onReloadClick
                )
            }
        }

        is WeeklyMealState.Loading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoadingLottie()
            }
        }
    }
}

@Composable
private fun WeeklyMealEmpty(onContactClick: () -> Unit) {
    ONMITheme { color, typography ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color.BackgroundSecondary),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "급식 정보가 없습니다.",
                style = typography.Body1,
                color = color.TextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            ONMIButton(
                isEnabled = true,
                text = "문의하기",
                colors = ButtonDefaults.buttonColors(
                    contentColor = color.White,
                    containerColor = color.Black,
                ),
                onClick = onContactClick
            )
        }
    }
}

@Composable
private fun WeeklyMealList(
    days: List<DailyMealUiModel>,
    focusedMeal: FocusedMeal?,
    today: String,
    selectedAllergyIds: Set<Int>,
) {
    val headerIndices = remember(days) { days.headerIndices() }
    val todayHeaderIndex = days.indexOfFirst { it.date == today }.takeIf { it >= 0 }?.let { headerIndices[it] }
    val initialIndex = focusedMeal
        ?.let { focused -> days.indexOfFirst { it.date == focused.date }.takeIf { it >= 0 } }
        ?.let { headerIndices[it] }
        ?: 0
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val scope = rememberCoroutineScope()
    val showTodayButton by remember(listState, todayHeaderIndex) {
        derivedStateOf {
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            todayHeaderIndex != null &&
                visibleItems.isNotEmpty() &&
                visibleItems.none { it.index == todayHeaderIndex }
        }
    }

    ONMITheme { color, typography ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color.BackgroundSecondary)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                days.forEachIndexed { dayIndex, day ->
                    item(key = "header-${day.date}") {
                        Text(
                            text = remember(day.date) { dateHeader(day.date) },
                            style = typography.Body3,
                            color = color.TextSecondary,
                            modifier = Modifier.padding(
                                start = 12.dp,
                                top = if (dayIndex == 0) 0.dp else 24.dp
                            )
                        )
                    }
                    if (day.meals.isEmpty()) {
                        item(key = "empty-${day.date}") { WeeklyMealEmptyCard() }
                    } else {
                        items(day.meals, key = { "meal-${day.date}-${it.time}" }) { meal ->
                            WeeklyMealCard(
                                title = mealTitle(day.date, today, meal.time),
                                kcal = meal.kcal,
                                menus = meal.menus,
                                selectedAllergyIds = selectedAllergyIds,
                                isFocused = focusedMeal?.date == day.date && focusedMeal.time == meal.time
                            )
                        }
                    }
                }
            }
            if (showTodayButton && todayHeaderIndex != null) {
                TodayButton(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 24.dp),
                    onClick = { scope.launch { listState.animateScrollToItem(todayHeaderIndex) } }
                )
            }
        }
    }
}

@Composable
private fun TodayButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ONMITheme { color, typography ->
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(32.dp))
                .background(color.Black)
                .onmiClickable(onClick = onClick)
                .padding(start = 16.dp, top = 8.dp, end = 20.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArrowUpIcon(tint = color.White)
            Text(
                text = "오늘",
                style = typography.Headline3,
                color = color.White
            )
        }
    }
}

private fun List<DailyMealUiModel>.headerIndices(): List<Int> {
    var next = 0
    return map { day ->
        next.also { next += 1 + maxOf(day.meals.size, 1) }
    }
}

private fun mealTitle(date: String, today: String, time: MealTime): String =
    when (daysBetween(today, date)) {
        0L -> "오늘 ${time.label}"
        1L -> "내일 ${time.label}"
        -1L -> "어제 ${time.label}"
        else -> time.label
    }

private fun dateHeader(date: String): String {
    val parsed = SimpleDateFormat(DATE_PATTERN, Locale.KOREAN).parse(date) ?: return date
    return SimpleDateFormat(DATE_HEADER_PATTERN, Locale.KOREAN).format(parsed)
}

private fun daysBetween(from: String, to: String): Long? {
    val formatter = SimpleDateFormat(DATE_PATTERN, Locale.KOREAN)
    val fromTime = formatter.parse(from)?.time ?: return null
    val toTime = formatter.parse(to)?.time ?: return null
    return ((toTime - fromTime) / MILLIS_PER_DAY).roundToLong()
}

private val PreviewMenus = listOf(
    MealMenuItem("쌀밥", emptyList()),
    MealMenuItem("쇠고기야채죽", emptyList()),
    MealMenuItem("무생채", emptyList()),
    MealMenuItem("어묵채볶음", listOf(1)),
    MealMenuItem("배추김치", emptyList()),
    MealMenuItem("유기농요구르트", emptyList()),
)
private const val PreviewToday = "20250823"
private const val PreviewTomorrow = "20250824"
private const val PreviewDayAfterTomorrow = "20250825"

private fun previewDay(date: String, withMeals: Boolean = true) = DailyMealUiModel(
    date = date,
    meals = if (withMeals) {
        MealTime.entries.map { MealUiModel(it, "2,124 Kcal", PreviewMenus) }
    } else {
        emptyList()
    }
)

@Composable
private fun WeeklyMealsPreviewFrame(content: @Composable () -> Unit) {
    ONMITheme { color, _ ->
        Box(
            modifier = Modifier
                .background(color.BackgroundSecondary)
                .height(700.dp)
        ) { content() }
    }
}

@PreviewLightDark
@Composable
private fun WeeklyMealsFocusedBreakfastPre() {
    WeeklyMealsPreviewFrame {
        WeeklyMealsSection(
            state = WeeklyMealState.Success(
                days = listOf(previewDay(PreviewToday), previewDay(PreviewTomorrow)),
                focusedMeal = FocusedMeal(PreviewToday, MealTime.BREAKFAST)
            ),
            today = PreviewToday,
            selectedAllergyIds = setOf(1),
            onReloadClick = {},
            onContactClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun WeeklyMealsFocusedLunchPre() {
    WeeklyMealsPreviewFrame {
        WeeklyMealsSection(
            state = WeeklyMealState.Success(
                days = listOf(previewDay(PreviewToday), previewDay(PreviewTomorrow)),
                focusedMeal = FocusedMeal(PreviewToday, MealTime.LUNCH)
            ),
            today = PreviewToday,
            selectedAllergyIds = setOf(1),
            onReloadClick = {},
            onContactClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun WeeklyMealsLongListPre() {
    WeeklyMealsPreviewFrame {
        WeeklyMealsSection(
            state = WeeklyMealState.Success(
                days = listOf(
                    previewDay(PreviewToday),
                    previewDay(PreviewTomorrow, withMeals = false),
                    previewDay(PreviewDayAfterTomorrow, withMeals = false),
                ),
                focusedMeal = FocusedMeal(PreviewToday, MealTime.BREAKFAST)
            ),
            today = PreviewToday,
            selectedAllergyIds = setOf(1),
            onReloadClick = {},
            onContactClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun WeeklyMealsEmptyWeekPre() {
    WeeklyMealsPreviewFrame {
        WeeklyMealsSection(
            state = WeeklyMealState.Failure(MealException.DataEmpty),
            today = PreviewToday,
            selectedAllergyIds = emptySet(),
            onReloadClick = {},
            onContactClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun WeeklyMealsLoadingPre() {
    WeeklyMealsPreviewFrame {
        WeeklyMealsSection(
            state = WeeklyMealState.Loading,
            today = PreviewToday,
            selectedAllergyIds = emptySet(),
            onReloadClick = {},
            onContactClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun WeeklyMealsErrorPre() {
    WeeklyMealsPreviewFrame {
        WeeklyMealsSection(
            state = WeeklyMealState.Failure(MealException.InternetDisconnected),
            today = PreviewToday,
            selectedAllergyIds = emptySet(),
            onReloadClick = {},
            onContactClick = {}
        )
    }
}
