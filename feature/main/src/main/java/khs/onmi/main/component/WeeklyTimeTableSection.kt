package khs.onmi.main.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.onmi.domain.usecase.timetable.TimeTableException
import khs.onmi.core.designsystem.component.LoadingLottie
import khs.onmi.core.designsystem.theme.ONMITheme
import khs.onmi.main.model.DailyTimeTableUiModel
import khs.onmi.main.model.WeeklyTimeTableState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val PeriodColumnWidth = 32.dp
private val DayColumnWidth = 64.dp
private val HeaderHeight = 32.dp
private val RowHeight = 56.dp
private val GridCornerRadius = 16.dp
private val SectionPadding = 16.dp
private val FirstWeekendIndex = DayOfWeek.SATURDAY.value - 1

/**
 * 주간 시간표. 교시 열, 요일 헤더, 카드 그리드가 하나의 가로 스크롤 영역 안에서 함께 움직인다.
 * 세로 스크롤은 [verticalScrollState]로 외부(InfoCard 접힘 등)에서 관찰할 수 있다.
 */
@Composable
fun WeeklyTimeTableSection(
    state: WeeklyTimeTableState,
    today: LocalDate,
    onReloadClick: () -> Unit,
    modifier: Modifier = Modifier,
    verticalScrollState: ScrollState = rememberScrollState(),
) {
    when (state) {
        is WeeklyTimeTableState.Success -> {
            val periodCount = state.days.maxOfOrNull { it.subjects.size } ?: 0
            if (periodCount == 0) {
                TimeTableSectionErrorItem(
                    timeTableException = TimeTableException.DataEmpty,
                    onReloadClick = onReloadClick
                )
            } else {
                WeeklyTimeTableGrid(
                    days = state.days,
                    periodCount = periodCount,
                    todayIndex = state.days.indexOfFirst { it.date == today },
                    modifier = modifier,
                    verticalScrollState = verticalScrollState,
                )
            }
        }

        is WeeklyTimeTableState.Failure -> {
            TimeTableSectionErrorItem(
                timeTableException = state.exception,
                onReloadClick = onReloadClick
            )
        }

        WeeklyTimeTableState.Loading -> {
            Column(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoadingLottie()
            }
        }
    }
}

@Composable
private fun WeeklyTimeTableGrid(
    days: List<DailyTimeTableUiModel>,
    periodCount: Int,
    todayIndex: Int,
    modifier: Modifier,
    verticalScrollState: ScrollState,
) {
    val horizontalScrollState = rememberScrollState(
        initial = if (todayIndex >= FirstWeekendIndex) Int.MAX_VALUE else 0
    )
    ONMITheme { color, typography ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(color.BackgroundSecondary)
                .verticalScroll(verticalScrollState)
                .horizontalScroll(horizontalScrollState)
                .padding(end = SectionPadding, top = SectionPadding, bottom = SectionPadding),
        ) {
            Row {
                Column {
                    Box(modifier = Modifier.height(HeaderHeight))
                    repeat(periodCount) { index ->
                        Box(
                            modifier = Modifier.size(PeriodColumnWidth, RowHeight),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                style = typography.Body2,
                                color = color.TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                Column {
                    Row {
                        days.forEach { day ->
                            Box(
                                modifier = Modifier.size(DayColumnWidth, HeaderHeight),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = day.date.dayOfWeek.koreanLabel(),
                                    style = typography.Body2,
                                    color = color.TextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(GridCornerRadius))
                                .background(color.CardBackgroundSecondary)
                        ) {
                            days.forEachIndexed { index, day ->
                                DayColumn(
                                    subjects = day.subjects,
                                    periodCount = periodCount,
                                    isToday = index == todayIndex,
                                    dividerColor = color.UnselectedSecondary,
                                    todayTextColor = color.Black,
                                    textColor = color.TextSecondary,
                                    textStyle = typography.Body2,
                                    todayTextStyle = typography.Body3,
                                )
                            }
                        }
                        if (todayIndex >= 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = DayColumnWidth * todayIndex)
                                    .size(DayColumnWidth, RowHeight * periodCount)
                                    .border(1.dp, color.Black, RoundedCornerShape(GridCornerRadius))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayColumn(
    subjects: List<String>,
    periodCount: Int,
    isToday: Boolean,
    dividerColor: Color,
    todayTextColor: Color,
    textColor: Color,
    textStyle: androidx.compose.ui.text.TextStyle,
    todayTextStyle: androidx.compose.ui.text.TextStyle,
) {
    Column(modifier = Modifier.width(DayColumnWidth)) {
        repeat(periodCount) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(RowHeight),
                contentAlignment = Alignment.Center,
            ) {
                if (index < periodCount - 1) {
                    Divider(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        color = dividerColor,
                        thickness = 1.dp,
                    )
                }
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    text = subjects.getOrNull(index).orEmpty(),
                    style = if (isToday) todayTextStyle else textStyle,
                    color = if (isToday) todayTextColor else textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun DayOfWeek.koreanLabel(): String = getDisplayName(TextStyle.SHORT, Locale.KOREAN)

private val PreviewWeekDates = (0L..6L).map { LocalDate.of(2026, 12, 7).plusDays(it) }

private val PreviewSubjects = listOf(
    listOf("동아리", "영어", "역사", "사회", "정보", "영어", "음악", "수학", "정보", "사회"),
    listOf("생활과 윤리", "음악", "수학", "생활과 윤리", "미술", "영어", "미술", "정보", "역사", "생활과 윤리"),
    listOf("생활과 윤리", "음악", "수학", "생활과 윤리", "음악", "생활과 윤리", "영어", "정보", "역사", "생활과 윤리"),
    listOf("생활과 윤리", "음악", "생활과 윤리", "수학", "미술", "정보", "생활과 윤리", "정보", "생활과 윤리", "음악"),
    listOf("수학", "미술", "영어", "미술", "역사", "음악", "생활과 윤리", "생활과 윤리", "수학", "생활과 윤리"),
    listOf("수학", "미술", "영어", "미술", "역사", "음악", "생활과 윤리", "생활과 윤리", "수학", "생활과 윤리"),
    listOf("수학", "미술", "영어", "미술", "역사", "음악", "생활과 윤리", "생활과 윤리", "수학", "생활과 윤리"),
)

private fun previewWeek(subjects: List<List<String>> = PreviewSubjects) = WeeklyTimeTableState.Success(
    days = PreviewWeekDates.mapIndexed { index, date ->
        DailyTimeTableUiModel(date = date, subjects = subjects[index])
    }
)

@Composable
private fun WeeklyTimeTablePreviewFrame(
    state: WeeklyTimeTableState,
    today: LocalDate,
) {
    ONMITheme { color, _ ->
        Box(modifier = Modifier.size(375.dp, 640.dp).background(color.BackgroundMain)) {
            WeeklyTimeTableSection(
                state = state,
                today = today,
                onReloadClick = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun WeeklyTimeTableSectionTuesdayPreview() {
    WeeklyTimeTablePreviewFrame(state = previewWeek(), today = LocalDate.of(2026, 12, 8))
}

@PreviewLightDark
@Composable
private fun WeeklyTimeTableSectionSundayPreview() {
    WeeklyTimeTablePreviewFrame(state = previewWeek(), today = LocalDate.of(2026, 12, 13))
}

@PreviewLightDark
@Composable
private fun WeeklyTimeTableSectionNoTodayPreview() {
    WeeklyTimeTablePreviewFrame(state = previewWeek(), today = LocalDate.of(2026, 12, 15))
}

@PreviewLightDark
@Composable
private fun WeeklyTimeTableSectionRaggedPreview() {
    WeeklyTimeTablePreviewFrame(
        state = previewWeek(
            listOf(
                PreviewSubjects[0].take(7),
                PreviewSubjects[1],
                PreviewSubjects[2].take(8),
                listOf("국어", "", "수학", "", "영어"),
                PreviewSubjects[4].take(6),
                emptyList(),
                emptyList(),
            )
        ),
        today = LocalDate.of(2026, 12, 8),
    )
}

@PreviewLightDark
@Composable
private fun WeeklyTimeTableSectionLoadingPreview() {
    WeeklyTimeTablePreviewFrame(state = WeeklyTimeTableState.Loading, today = LocalDate.of(2026, 12, 8))
}

@PreviewLightDark
@Composable
private fun WeeklyTimeTableSectionFailurePreview() {
    WeeklyTimeTablePreviewFrame(
        state = WeeklyTimeTableState.Failure(TimeTableException.Unknown(errorCode = "ERROR-500")),
        today = LocalDate.of(2026, 12, 8),
    )
}
