@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.workforce.mobile.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.workforce.mobile.ui.design.WorkforceComponentDefaults
import com.workforce.mobile.ui.design.WorkforceTokens

enum class WorkforceCardVariant {
    List,
    Elevated,
    Section,
}

@Composable
fun WorkforceCard(
    modifier: Modifier = Modifier,
    variant: WorkforceCardVariant = WorkforceCardVariant.List,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(WorkforceTokens.Radius.Small),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = when (variant) {
        WorkforceCardVariant.List -> WorkforceComponentDefaults.listCardColors()
        WorkforceCardVariant.Elevated -> WorkforceComponentDefaults.elevatedCardColors()
        WorkforceCardVariant.Section -> WorkforceComponentDefaults.sectionCardColors()
    }
    val borderColor = when (variant) {
        WorkforceCardVariant.Elevated -> WorkforceComponentDefaults.elevatedCardBorderColor()
        else -> WorkforceComponentDefaults.listCardBorderColor()
    }

    if (onClick != null) {
        Card(
            modifier = modifier,
            onClick = onClick,
            colors = colors,
            shape = shape,
            border = BorderStroke(1.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = WorkforceTokens.Elevation.Low),
            content = content,
        )
    } else {
        Card(
            modifier = modifier,
            colors = colors,
            shape = shape,
            border = BorderStroke(1.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = WorkforceTokens.Elevation.Low),
            content = content,
        )
    }
}
