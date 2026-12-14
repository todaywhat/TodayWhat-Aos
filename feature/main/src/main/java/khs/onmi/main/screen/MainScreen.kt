package khs.onmi.main.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.onmi.domain.model.meal.MealMenuItem
import com.onmi.domain.util.DateUtils
import khs.onmi.core.common.android.EventLogger
import khs.onmi.core.common.android.SelectedType
import khs.onmi.core.designsystem.component.InfoCard
import khs.onmi.core.designsystem.component.TopNavigationBar
import khs.onmi.core.designsystem.icon.SettingIcon
import khs.onmi.core.designsystem.theme.ONMITheme
import khs.onmi.core.designsystem.utils.WrappedIconButton
import khs.onmi.main.component.MainTabRow
import khs.onmi.main.component.WeekSelector
import khs.onmi.main.component.WeekSelectorPanel
import khs.onmi.main.component.WeekType
import khs.onmi.main.component.WeeklyMealsSection
import khs.onmi.main.component.WeeklyTimeTableSection
import khs.onmi.main.model.DailyMealUiModel
import khs.onmi.main.model.FocusedMeal
import khs.onmi.main.model.MealTime
import khs.onmi.main.model.MealUiModel
import khs.onmi.main.model.WeeklyMealState
import khs.onmi.main.viewmodel.container.MainState
import khs.onmi.navigation.ONMINavRoutes

@Composable
fun MainScreen(
    uiState: MainState,
    navigate: (route: String) -> Unit,
    reloadTimeTable: () -> Unit,
    reloadMeal: () -> Unit,
    onWeekSelected: (WeekType) -> Unit,
    onContactClick: () -> Unit,
) {
    var isWeekSelectorExpanded by remember { mutableStateOf(false) }
    var weekSelectorBottomPx by remember { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(pageCount = { 2 })
    var dragStartPage by remember { mutableIntStateOf(pagerState.currentPage) }

    // 메인페이지 Pager 로깅 관련 코드
    LaunchedEffect(pagerState) {
        pagerState.interactionSource.interactions.collect { interaction ->
            when {
                interaction is DragInteraction.Start -> {
                    dragStartPage = pagerState.currentPage
                }

                (interaction is DragInteraction.Stop || interaction is DragInteraction.Cancel) && pagerState.currentPage != dragStartPage -> {
                    if (pagerState.currentPage == 0) EventLogger.selectedMealTab(SelectedType.SWIPED)
                    else EventLogger.selectTimeTableTab(SelectedType.SWIPED)
                }
            }
        }
    }

    ONMITheme { color, _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color.BackgroundMain)
                    .safeDrawingPadding()
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                TopNavigationBar(
                    leading = {
                        WeekSelector(
                            modifier = Modifier.offset(x = (-4).dp),
                            selectedWeek = uiState.selectedWeek,
                            expanded = isWeekSelectorExpanded,
                            onExpandedChange = { isWeekSelectorExpanded = it },
                            onBottomPositioned = { weekSelectorBottomPx = it }
                        )
                    },
                    trailing = {
                        WrappedIconButton(onClick = { navigate(ONMINavRoutes.SETTING) }) {
                            SettingIcon(tint = color.Black)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(21.dp))
                InfoCard(
                    modifier = Modifier
                        .height(95.dp)
                        .padding(horizontal = 16.dp),
                    isMeal = pagerState.currentPage == 0,
                    school = uiState.schoolName,
                    grade = uiState.grade,
                    `class` = uiState.`class`
                )
                Spacer(modifier = Modifier.height(25.dp))
                MainTabRow(
                    pagerState = pagerState,
                    tabs = listOf("급식", "시간표")
                )
                HorizontalPager(
                    modifier = Modifier.fillMaxSize(),
                    state = pagerState,
                ) { index ->
                    when (index) {
                        0 -> WeeklyMealsSection(
                            state = uiState.weeklyMealState,
                            today = remember { DateUtils.convertMillisToDateString(System.currentTimeMillis()) },
                            selectedAllergyIds = uiState.selectedAllergyIds,
                            onReloadClick = reloadMeal,
                            onContactClick = onContactClick
                        )

                        1 -> WeeklyTimeTableSection(
                            state = uiState.weeklyTimeTableState,
                            today = remember { DateUtils.convertMillisToDateString(System.currentTimeMillis()) },
                            onReloadClick = reloadTimeTable
                        )
                    }
                }
            }

            if (isWeekSelectorExpanded) {
                WeekSelectorPanel(
                    anchorBottomPx = weekSelectorBottomPx,
                    selectedWeek = uiState.selectedWeek,
                    onWeekSelected = onWeekSelected,
                    onDismiss = { isWeekSelectorExpanded = false }
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MainScreenPre() {
    MainScreen(
        uiState = MainState(
            schoolName = "광주소프트웨어마이스터고등학교",
            grade = 3,
            `class` = 1,
        ),
        navigate = {},
        reloadTimeTable = {},
        reloadMeal = {},
        onWeekSelected = {},
        onContactClick = {},
    )
}

@PreviewLightDark
@Composable
private fun MainScreenWithMealsPre() {
    val today = DateUtils.convertMillisToDateString(System.currentTimeMillis())
    val menus = listOf(
        MealMenuItem("쌀밥", emptyList()),
        MealMenuItem("쇠고기야채죽", emptyList()),
        MealMenuItem("어묵채볶음", listOf(1)),
        MealMenuItem("배추김치", emptyList()),
    )
    MainScreen(
        uiState = MainState(
            schoolName = "광주소프트웨어마이스터고등학교",
            grade = 3,
            `class` = 1,
            weeklyMealState = WeeklyMealState.Success(
                days = listOf(
                    DailyMealUiModel(
                        date = today,
                        meals = MealTime.entries.map { MealUiModel(it, "2,124 Kcal", menus) }
                    ),
                    DailyMealUiModel(date = DateUtils.getNextDayDate(), meals = emptyList()),
                ),
                focusedMeal = FocusedMeal(today, MealTime.LUNCH)
            ),
        ),
        navigate = {},
        reloadTimeTable = {},
        reloadMeal = {},
        onWeekSelected = {},
        onContactClick = {},
    )
}
