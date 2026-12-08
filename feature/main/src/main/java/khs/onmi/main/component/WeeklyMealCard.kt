package khs.onmi.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.onmi.domain.model.meal.MealMenuItem
import khs.onmi.core.designsystem.icon.AllergyBanIcon
import khs.onmi.core.designsystem.theme.ONMITheme

private val CardShape = RoundedCornerShape(16.dp)

@Composable
fun WeeklyMealCard(
    title: String,
    kcal: String,
    menus: List<MealMenuItem>,
    selectedAllergyIds: Set<Int>,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
) {
    ONMITheme { color, typography ->
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(color.CardBackgroundSecondary)
                .then(if (isFocused) Modifier.border(1.dp, color.Black, CardShape) else Modifier)
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = typography.Headline4,
                    color = if (isFocused) color.TextPrimary else color.TextSecondary
                )
                Text(
                    text = kcal,
                    style = typography.Body2,
                    color = color.UnselectedPrimary
                )
            }
            HorizontalDivider(thickness = 1.dp, color = color.UnselectedSecondary)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                menus.forEach { menu ->
                    WeeklyMealMenuRow(
                        name = menu.name,
                        isAllergyFood = menu.allergyIds.any { it in selectedAllergyIds },
                        isFocused = isFocused
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyMealMenuRow(
    name: String,
    isAllergyFood: Boolean,
    isFocused: Boolean,
) {
    ONMITheme { color, typography ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                isAllergyFood -> {
                    Text(
                        text = name,
                        style = typography.Body1.copy(fontWeight = FontWeight.Bold),
                        color = color.Point
                    )
                    AllergyBanIcon(tint = color.Point)
                }

                isFocused -> Text(
                    text = name,
                    style = typography.Body1.copy(fontWeight = FontWeight.Bold),
                    color = color.TextPrimary
                )

                else -> Text(
                    text = name,
                    style = typography.Body1,
                    color = color.TextSecondary
                )
            }
        }
    }
}

@Composable
fun WeeklyMealEmptyCard(modifier: Modifier = Modifier) {
    ONMITheme { color, typography ->
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(CardShape)
                .background(color.CardBackgroundSecondary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "급식 없음",
                style = typography.Body1,
                color = color.UnselectedPrimary
            )
        }
    }
}
