package com.workforce.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workforce.mobile.ui.components.WorkforceCard
import com.workforce.mobile.ui.components.WorkforceCardVariant
import com.workforce.mobile.ui.components.WorkforceScreenScaffold
import com.workforce.mobile.ui.components.WorkforceTopAppBar
import com.workforce.mobile.ui.design.WorkforceSemanticColors
import com.workforce.mobile.ui.design.WorkforceTokens

import com.workforce.mobile.model.WorkerPoolModel
import com.workforce.mobile.model.mockWorkerPool

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoolScreen() {
    WorkforceScreenScaffold(
        topBar = {
            WorkforceTopAppBar(
                title = "İşçi Havuzu",
                navigationIcon = Icons.Default.Construction,
                onNavigationClick = {},
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Surface(
                color = Color(0xFFFEF9E7),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = WorkforceTokens.Spacing.L,
                        vertical = WorkforceTokens.Spacing.S,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.S),
                ) {
                    Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color(0xFFB7950B))
                    Text(
                        text = "Bağlı değil — yeniden deneniyor…",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFB7950B),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(WorkforceTokens.Spacing.L),
                verticalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.M),
            ) {
                mockWorkerPool.forEach { worker ->
                    WorkerPoolCard(worker)
                }
            }
        }
    }
}

@Composable
fun WorkerPoolCard(worker: WorkerPoolModel) {
    WorkforceCard(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (worker.available <= 0) 0.6f else 1f),
        variant = WorkforceCardVariant.List,
        shape = RoundedCornerShape(WorkforceTokens.Radius.Medium),
    ) {
        Column(modifier = Modifier.padding(WorkforceTokens.Spacing.L)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.S),
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (worker.available <= 0) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(
                                        alpha = WorkforceTokens.Alpha.ContainerTint,
                                    )
                                },
                                RoundedCornerShape(WorkforceTokens.Radius.Small),
                            )
                            .padding(WorkforceTokens.Spacing.S),
                    ) {
                        Icon(
                            imageVector = worker.icon,
                            contentDescription = null,
                            tint = if (worker.available <= 0) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                    Text(
                        text = worker.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (worker.available <= 0) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }

                if (worker.isLive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.XS),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    WorkforceSemanticColors.statusApproved,
                                    RoundedCornerShape(WorkforceTokens.Spacing.XS),
                                ),
                        )
                        Text(
                            "Canlı",
                            style = MaterialTheme.typography.labelMedium,
                            color = WorkforceSemanticColors.statusApproved,
                        )
                    }
                } else if (worker.available <= 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(WorkforceTokens.Spacing.XS),
                    ) {
                        Text(
                            "Bu tipte müsait işçi kalmadı",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(
                                horizontal = WorkforceTokens.Spacing.S,
                                vertical = WorkforceTokens.Spacing.XS,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.L))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        RoundedCornerShape(WorkforceTokens.Radius.Small),
                    )
                    .padding(WorkforceTokens.Spacing.S),
            ) {
                StatItem(
                    label = "Toplam",
                    value = worker.total.toString(),
                    modifier = Modifier.weight(1f),
                    isDisabled = worker.available <= 0,
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(
                        alpha = WorkforceTokens.Alpha.BorderMedium,
                    ),
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp),
                )

                StatItem(
                    label = "Ayrılan",
                    value = worker.assigned.toString(),
                    modifier = Modifier.weight(1f),
                    isDisabled = worker.available <= 0,
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(
                        alpha = WorkforceTokens.Alpha.BorderMedium,
                    ),
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp),
                )

                StatItem(
                    label = "Müsait",
                    value = worker.available.toString(),
                    modifier = Modifier.weight(1f),
                    isHighlight = worker.available > 0,
                    isError = worker.available == 0,
                    isDisabled = worker.available <= 0,
                )
            }
        }
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isHighlight: Boolean = false,
    isError: Boolean = false,
    isDisabled: Boolean = false,
) {
    val valueColor = when {
        isDisabled -> MaterialTheme.colorScheme.onSurfaceVariant
        isError -> MaterialTheme.colorScheme.error
        isHighlight -> WorkforceSemanticColors.statusApproved
        else -> MaterialTheme.colorScheme.onSurface
    }

    val fontWeight = if (isHighlight || isError) FontWeight.Bold else FontWeight.SemiBold

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = fontWeight),
            color = valueColor,
        )
    }
}
