package khs.onmi.main.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import khs.onmi.core.designsystem.icon.DownIcon
import khs.onmi.core.designsystem.modifier.onmiClickable
import khs.onmi.core.designsystem.theme.ONMITheme
import kotlin.math.roundToInt

enum class WeekType(val label: String, val offset: Int) {
    LAST_WEEK(label = "저번 주", offset = -1),
    THIS_WEEK(label = "이번 주", offset = 0),
    NEXT_WEEK(label = "다음 주", offset = 1),
}

private val SelectorPanelTopGap = 8.dp
private val SelectorPanelHorizontalMargin = 16.dp
private val SelectorScrimColor = Color.Black.copy(alpha = 0.6f)

@Composable
fun WeekSelector(
    modifier: Modifier = Modifier,
    selectedWeek: WeekType,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onBottomPositioned: (Int) -> Unit,
) {
    ONMITheme { color, typography ->
        Row(
            modifier = modifier
                .onGloballyPositioned { onBottomPositioned(it.boundsInRoot().bottom.roundToInt()) }
                .clip(RoundedCornerShape(4.dp))
                .onmiClickable(onClick = { onExpandedChange(!expanded) })
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedWeek.label,
                style = typography.Headline3,
                color = color.Black
            )
            DownIcon(
                tint = color.Black,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun WeekSelectorPanel(
    modifier: Modifier = Modifier,
    anchorBottomPx: Int,
    selectedWeek: WeekType,
    onWeekSelected: (WeekType) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SelectorScrimColor)
            .onmiClickable(
                rippleEnabled = false,
                onClick = onDismiss
            )
    ) {
        WeekSegmentedControl(
            modifier = Modifier
                .offset { IntOffset(x = 0, y = anchorBottomPx + SelectorPanelTopGap.roundToPx()) }
                .fillMaxWidth()
                .padding(horizontal = SelectorPanelHorizontalMargin),
            selectedWeek = selectedWeek,
            onWeekSelected = { week ->
                onDismiss()
                onWeekSelected(week)
            },
        )
    }
}

@Composable
fun WeekSegmentedControl(
    modifier: Modifier = Modifier,
    selectedWeek: WeekType,
    onWeekSelected: (WeekType) -> Unit,
) {
    ONMITheme { color, typography ->
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color.White)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            WeekType.entries.forEach { week ->
                val isSelected = week == selectedWeek

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) color.Black else color.White)
                        .onmiClickable(onClick = { onWeekSelected(week) })
                        .padding(vertical = 17.5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = week.label,
                        style = typography.Body3,
                        color = if (isSelected) color.White else color.TextPrimary
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun WeekSelectorPre() {
    val selectedWeek = WeekType.THIS_WEEK
    var expanded by remember { mutableStateOf(false) }

    ONMITheme { color, _ ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color.BackgroundMain)
                .padding(16.dp)
        ) {
            WeekSelector(
                selectedWeek = selectedWeek,
                expanded = expanded,
                onExpandedChange = { expanded = it },
                onBottomPositioned = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun WeekSegmentedControlPre() {
    var selectedWeek by remember { mutableStateOf(WeekType.NEXT_WEEK) }

    ONMITheme { color, _ ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color.Black)
                .padding(16.dp)
        ) {
            WeekSegmentedControl(
                selectedWeek = selectedWeek,
                onWeekSelected = { selectedWeek = it },
            )
        }
    }
}
