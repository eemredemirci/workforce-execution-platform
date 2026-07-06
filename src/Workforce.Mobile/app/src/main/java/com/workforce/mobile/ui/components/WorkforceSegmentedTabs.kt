@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.workforce.mobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.workforce.mobile.ui.design.WorkforceComponentDefaults
import com.workforce.mobile.ui.design.WorkforceTokens

@Composable
fun WorkforceSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(WorkforceTokens.Spacing.L),
        shape = RoundedCornerShape(WorkforceTokens.Radius.Large + WorkforceTokens.Spacing.XS),
        color = WorkforceComponentDefaults.segmentedContainerColor(),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            WorkforceComponentDefaults.segmentedBorderColor(),
        ),
    ) {
        Row(
            modifier = Modifier.padding(WorkforceTokens.Spacing.XS),
            horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.XS),
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(WorkforceTokens.Radius.Large))
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                Color.Transparent
                            },
                        )
                        .clickable { onTabSelected(index) }
                        .padding(vertical = WorkforceTokens.Spacing.S),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}
