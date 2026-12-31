package khs.onmi.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import khs.onmi.core.designsystem.theme.ONMITheme

private val DefaultMinFontSize = 8.sp
private val DefaultStepSize = 1.sp

/**
 * 주어진 영역에 [text]가 다 들어가도록 글자 크기를 줄여서 표시한다.
 *
 * [style]의 fontSize로 시작해 넘치면 [minFontSize]까지 [stepSize] 단위로 줄인다.
 * 부모가 너비와 높이를 모두 제한해야 동작한다. [minFontSize]에서도 넘치면 말줄임표로 자른다.
 */
@Composable
fun AutoResizeText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    minFontSize: TextUnit = DefaultMinFontSize,
    stepSize: TextUnit = DefaultStepSize,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(
            color = color,
            textAlign = textAlign,
            lineHeight = style.proportionalLineHeight(),
        ),
        overflow = TextOverflow.Ellipsis,
        maxLines = maxLines,
        autoSize = TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = style.fontSize,
            stepSize = stepSize,
        ),
    )
}

/** sp로 고정된 줄 간격은 글자가 줄어도 그대로라서, 글자 크기에 비례하는 em 값으로 바꾼다. */
private fun TextStyle.proportionalLineHeight(): TextUnit =
    if (lineHeight.isSp && fontSize.isSp) (lineHeight.value / fontSize.value).em else lineHeight

@Preview
@Composable
private fun AutoResizeTextPre() {
    ONMITheme { color, typography ->
        Row(modifier = Modifier.background(color.BackgroundMain)) {
            listOf("수학", "생활과 윤리", "웹 프로그래밍 실무", "* IT시스템 통합운영관리").forEach { subject ->
                Box(
                    modifier = Modifier.size(48.dp, 56.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AutoResizeText(
                        text = subject,
                        style = typography.Body2,
                        color = color.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
