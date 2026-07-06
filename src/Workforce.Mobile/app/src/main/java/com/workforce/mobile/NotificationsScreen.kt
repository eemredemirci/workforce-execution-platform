package com.workforce.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workforce.mobile.ui.components.WorkforceCard
import com.workforce.mobile.ui.components.WorkforceCardVariant
import com.workforce.mobile.ui.components.WorkforceScreenScaffold
import com.workforce.mobile.ui.components.WorkforceTopAppBar
import com.workforce.mobile.ui.design.WorkforceSemanticColors
import com.workforce.mobile.ui.design.WorkforceTokens
import com.workforce.mobile.ui.theme.StatusApproved
import com.workforce.mobile.ui.theme.StatusPublished

data class NotificationModel(
    val id: String,
    val planLineId: String?,
    val title: String,
    val message: String,
    val time: String,
    val icon: ImageVector,
    val isUnread: Boolean,
    val iconTint: androidx.compose.ui.graphics.Color,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onNavigateToJobDetail: (String) -> Unit = {},
) {
    val mockNotifications = listOf(
        NotificationModel(
            id = "n1",
            planLineId = "1",
            title = "Yeni iş atandı — SSTOW-03 Seramik",
            message = "Şantiye Şefi tarafından yeni bir iş ataması yapıldı. Detayları görmek için dokunun.",
            time = "2 saat önce",
            icon = Icons.AutoMirrored.Filled.Assignment,
            isUnread = true,
            iconTint = WorkforceSemanticColors.accent,
        ),
        NotificationModel(
            id = "n2",
            planLineId = "3",
            title = "Onay sonucu: Onaylandı",
            message = "Gönderdiğiniz günlük rapor onaylandı.",
            time = "Dün",
            icon = Icons.Default.CheckCircle,
            isUnread = false,
            iconTint = StatusApproved,
        ),
        NotificationModel(
            id = "n3",
            planLineId = null,
            title = "Fazla mesai onaylandı",
            message = "Geçen haftaki fazla mesai talebiniz onaylanmıştır.",
            time = "2 gün önce",
            icon = Icons.Default.ThumbUp,
            isUnread = false,
            iconTint = StatusApproved,
        ),
    )

    WorkforceScreenScaffold(
        topBar = {
            WorkforceTopAppBar(
                title = "Bildirimler",
                navigationIcon = null,
                onNavigationClick = null,
                showSyncAction = false,
                leadingContent = {
                    Icon(
                        Icons.Default.Engineering,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                actions = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(WorkforceTokens.Spacing.L),
            verticalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.S),
        ) {
            mockNotifications.forEach { notification ->
                NotificationItem(
                    notification = notification,
                    onClick = {
                        notification.planLineId?.let(onNavigateToJobDetail)
                    },
                )
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: NotificationModel,
    onClick: () -> Unit = {},
) {
    WorkforceCard(
        modifier = Modifier.fillMaxWidth(),
        variant = WorkforceCardVariant.List,
        onClick = onClick,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            if (notification.isUnread) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(WorkforceSemanticColors.accent),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(WorkforceTokens.Spacing.L),
                horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.L),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            notification.iconTint.copy(alpha = WorkforceTokens.Alpha.ContainerTint),
                            RoundedCornerShape(WorkforceTokens.Radius.Large),
                        )
                        .padding(WorkforceTokens.Spacing.S)
                        .alpha(if (notification.isUnread) 1f else 0.6f),
                ) {
                    Icon(
                        imageVector = notification.icon,
                        contentDescription = null,
                        tint = notification.iconTint,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (notification.isUnread) 1f else 0.8f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = notification.title,
                            style = if (notification.isUnread) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (notification.isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(StatusPublished, RoundedCornerShape(4.dp))
                                    .padding(top = 4.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XS))

                    Text(
                        text = notification.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.S))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.XS),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = notification.time,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }
        }
    }
}
