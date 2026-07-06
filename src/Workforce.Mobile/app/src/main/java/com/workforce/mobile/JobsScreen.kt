package com.workforce.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.workforce.mobile.ui.components.WorkforceCard
import com.workforce.mobile.ui.components.WorkforceCardVariant
import com.workforce.mobile.ui.components.WorkforceScreenScaffold
import com.workforce.mobile.ui.components.WorkforceSegmentedTabs
import com.workforce.mobile.ui.components.WorkforceStatusBadge
import com.workforce.mobile.ui.components.WorkforceTopAppBar
import com.workforce.mobile.ui.components.workforceStatusStripeColor
import com.workforce.mobile.ui.design.WorkforceSemanticColors
import com.workforce.mobile.ui.design.WorkforceTokens

data class JobModel(
    val id: String,
    val projectId: String,
    val title: String,
    val location: String,
    val status: String,
    val isCompleted: Boolean = false,
)

val mockJobs = listOf(
    JobModel("1", "PRJ-2401", "SSTOW-03 Seramik Kaplama", "KKK-A01", "Yeni iş"),
    JobModel("2", "PRJ-2401", "STOW-08 Alçıpan Bölme Duvar", "KKK-B04", "Gönderildi"),
    JobModel("3", "PRJ-2401", "SSTOW-01 İnce Sıva İşleri", "KKK-A01", "Onaylandı", true),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    onNavigateToJobDetail: (String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Bugün", "Bu Hafta", "Bu Ay")

    WorkforceScreenScaffold(
        topBar = {
            WorkforceTopAppBar(
                title = "Saha Yönetimi",
                onNavigationClick = {},
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            WorkforceSegmentedTabs(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it },
            )

            if (selectedTab == 0 && mockJobs.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "↓ Çekip yenileyin",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = WorkforceTokens.Alpha.Hint),
                        modifier = Modifier.padding(bottom = WorkforceTokens.Spacing.S),
                    )
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        horizontal = WorkforceTokens.Spacing.L,
                        vertical = WorkforceTokens.Spacing.S,
                    ),
                    verticalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.M),
                ) {
                    items(mockJobs) { job ->
                        JobCard(job = job, onClick = { onNavigateToJobDetail(job.id) })
                    }
                }
            } else {
                EmptyState()
            }
        }
    }
}

@Composable
fun JobCard(job: JobModel, onClick: () -> Unit) {
    val statusStripeColor = workforceStatusStripeColor(job.status)

    WorkforceCard(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (job.isCompleted) 0.8f else 1f),
        variant = WorkforceCardVariant.List,
        onClick = onClick,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(statusStripeColor),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(WorkforceTokens.Spacing.L),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.XS),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = job.projectId,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    WorkforceStatusBadge(status = job.status)
                }

                Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.S))

                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (job.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                )

                Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.M))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.XS),
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = job.location,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    IconButton(
                        onClick = onClick,
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer.copy(
                                    alpha = WorkforceTokens.Alpha.ContainerTint,
                                ),
                                RoundedCornerShape(WorkforceTokens.Radius.Large),
                            ),
                    ) {
                        Icon(
                            imageVector = if (job.isCompleted) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.ChevronRight
                            },
                            contentDescription = "Detay",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WorkforceTokens.Spacing.XL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(128.dp)
                .background(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = WorkforceTokens.Alpha.ContainerTint),
                    RoundedCornerShape(64.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.AssignmentTurnedIn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp),
            )
        }

        Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XXL))

        Text(
            text = "Bugün atanmış iş yok",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.S))

        Text(
            text = "Planlanmış tüm işleri tamamladınız veya henüz yeni bir atama yapılmadı.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(280.dp),
        )

        Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XXL))

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(WorkforceTokens.Radius.Large),
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = WorkforceTokens.Spacing.M,
                    vertical = WorkforceTokens.Spacing.XS + 2.dp,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.S),
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Son senkronizasyon: 16:42",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}
