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
import com.onmi.domain.usecase.meal.MealException
import khs.onmi.core.designsystem.component.ONMIButton
import khs.onmi.core.designsystem.theme.ONMITheme

@Composable
fun MealsSectionErrorItem(
    mealException: MealException,
    onReloadClick: () -> Unit,
) {
    ONMITheme { color, typography ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (mealException) {
                MealException.DataEmpty -> {
                    Text(
                        text = "급식 정보가 없습니다.",
                        style = typography.Body1,
                        color = color.TextSecondary,
                    )
                }

                MealException.InternetDisconnected -> {
                    Text(
                        text = "인터넷이 연결되지 않았습니다.\n와이파이 혹은 데이터를 연결 해주세요.",
                        style = typography.Body1,
                        color = color.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                is MealException.Unknown -> {
                    Text(
                        text = "급식 정보를 불러오지 못했습니다.\n 에러코드: ${mealException.errorCode}",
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
