@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.workforce.mobile.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.workforce.mobile.ui.design.jobStatusColors
import com.workforce.mobile.ui.design.WorkforceTokens

@Composable
fun WorkforceStatusBadge(
    status: String,
    modifier: Modifier = Modifier,
) {
    val colors = jobStatusColors(status)
    Surface(
        modifier = modifier,
        color = colors.container,
        shape = RoundedCornerShape(WorkforceTokens.Radius.Large),
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            color = colors.content,
            modifier = Modifier.padding(
                horizontal = WorkforceTokens.Spacing.S,
                vertical = WorkforceTokens.Spacing.XS,
            ),
        )
    }
}

@Composable
fun workforceStatusStripeColor(status: String): Color = jobStatusColors(status).container
