package com.krishna.doit.ui.components

import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.krishna.doit.domain.model.Category

@Composable
fun CategoryChip(
    category: Category,
    modifier: Modifier = Modifier,
) {
    val chipColor = Color(category.color.toInt())
    ElevatedAssistChip(
        onClick = {},
        label = {
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelSmall,
            )
        },
        modifier = modifier,
        colors = AssistChipDefaults.elevatedAssistChipColors(
            containerColor = chipColor.copy(alpha = 0.15f),
            labelColor = chipColor,
        ),
    )
}
