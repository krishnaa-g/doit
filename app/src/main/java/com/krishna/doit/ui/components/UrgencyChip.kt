package com.krishna.doit.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.krishna.doit.domain.model.Urgency
import com.krishna.doit.ui.theme.UrgencyColors

@Composable
fun UrgencyChip(
    urgency: Urgency,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    val (containerColor, labelColor) = urgencyColorPair(urgency, dark)

    ElevatedAssistChip(
        onClick = {},
        label = {
            Text(
                text = urgency.label,
                style = MaterialTheme.typography.labelSmall,
            )
        },
        modifier = modifier,
        colors = AssistChipDefaults.elevatedAssistChipColors(
            containerColor = containerColor,
            labelColor = labelColor,
        ),
    )
}

fun urgencyColorPair(urgency: Urgency, dark: Boolean): Pair<Color, Color> = when (urgency) {
    Urgency.THIS_HOUR -> if (dark)
        UrgencyColors.thisHourContainerDark to UrgencyColors.thisHourDark
    else
        UrgencyColors.thisHourContainer to UrgencyColors.thisHour
    Urgency.THIS_EVENING -> if (dark)
        UrgencyColors.thisEveningContainerDark to UrgencyColors.thisEveningDark
    else
        UrgencyColors.thisEveningContainer to UrgencyColors.thisEvening
    Urgency.TONIGHT -> if (dark)
        UrgencyColors.tonightContainerDark to UrgencyColors.tonightDark
    else
        UrgencyColors.tonightContainer to UrgencyColors.tonight
    Urgency.COUPLE_OF_DAYS -> if (dark)
        UrgencyColors.coupleOfDaysContainerDark to UrgencyColors.coupleOfDaysDark
    else
        UrgencyColors.coupleOfDaysContainer to UrgencyColors.coupleOfDays
    Urgency.THIS_WEEK -> if (dark)
        UrgencyColors.thisWeekContainerDark to UrgencyColors.thisWeekDark
    else
        UrgencyColors.thisWeekContainer to UrgencyColors.thisWeek
    Urgency.LONG_TERM -> if (dark)
        UrgencyColors.longTermContainerDark to UrgencyColors.longTermDark
    else
        UrgencyColors.longTermContainer to UrgencyColors.longTerm
}
