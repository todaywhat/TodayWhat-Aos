package khs.onmi.main.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.onmi.domain.usecase.timetable.TimeTableException
import khs.onmi.core.designsystem.component.ONMIButton
import khs.onmi.core.designsystem.theme.ONMITheme

@Composable
fun TimeTableSectionErrorItem(
    timeTableException: TimeTableException,
    onReloadClick: () -> Unit,
) {
    ONMITheme { color, typography ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (timeTableException) {
                TimeTableException.DataEmpty -> {
                    Text(
                        text = "시간표 정보가 없습니다.",
                        style = typography.Body1,
                        color = color.TextSecondary,
                    )
                    /*TODO("문의하기 기능 추가 후 버튼 활성화")
                    Spacer(modifier = Modifier.height(16.dp))
                    ONMIButton(
                        isEnabled = true,
                        text = "문의하기",
                        colors = ButtonDefaults.buttonColors(
                            contentColor = color.Black,
                            containerColor = color.White,
                        ),
                        onClick = onReloadClick
                    )*/
                }

                TimeTableException.InternetDisconnected -> {
                    Text(
                        text = "인터넷이 연결되지 않았습니다.\n와이파이 혹은 데이터를 연결 해주세요.",
                        style = typography.Body1,
                        color = color.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                TimeTableException.TemporaryTimeTable -> {
                    Text(
                        text = "3월에는 학교의 임시 시간표 사용으로\n정보가 표시되지 않을 수 있습니다.",
                        style = typography.Body1,
                        color = color.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                is TimeTableException.Unknown -> {
                    Text(
                        text = "시간표 정보를 불러오지 못했습니다.\n에러코드: ${timeTableException.errorCode}",
                        style = typography.Body1,
                        color = color.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ONMIButton(
                        isEnabled = true,
                        text = "다시 불러오기",
                        colors = ButtonDefaults.buttonColors(
                            contentColor = color.White,
                            containerColor = color.Black,
                        ),
                        onClick = onReloadClick
                    )
                }
            }
        }
    }
}
