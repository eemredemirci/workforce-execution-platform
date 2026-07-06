package com.workforce.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workforce.mobile.ui.components.WorkforceCard
import com.workforce.mobile.ui.components.WorkforceCardVariant
import com.workforce.mobile.ui.components.WorkforceScreenScaffold
import com.workforce.mobile.ui.components.WorkforceTopAppBar
import com.workforce.mobile.ui.design.WorkforceComponentDefaults
import com.workforce.mobile.ui.design.WorkforceSemanticColors
import com.workforce.mobile.ui.design.WorkforceTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit = {},
) {
    WorkforceScreenScaffold(
        topBar = {
            WorkforceTopAppBar(
                title = "Profil",
                navigationIcon = null,
                onNavigationClick = null,
                showSyncAction = false,
                leadingContent = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(WorkforceTokens.Spacing.L),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WorkforceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = WorkforceTokens.Spacing.L),
                variant = WorkforceCardVariant.Elevated,
                shape = RoundedCornerShape(WorkforceTokens.Radius.Large),
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer.copy(
                                    alpha = WorkforceTokens.Alpha.AvatarTint,
                                ),
                            ),
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(WorkforceTokens.Spacing.L),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XXL))

                        Box(
                            modifier = Modifier.size(100.dp),
                            contentAlignment = Alignment.BottomEnd,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(WorkforceSemanticColors.statusApproved)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            )
                        }

                        Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.L))

                        Text(
                            text = "Mehmet Yılmaz",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Text(
                            text = "Usta Başı",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XL))

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(WorkforceTokens.Radius.Small),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.surfaceVariant,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(WorkforceTokens.Spacing.M),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.M),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer.copy(
                                                alpha = WorkforceTokens.Alpha.ContainerTint,
                                            ),
                                            CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                Column {
                                    Text(
                                        "Bağlı Lokasyon",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        "KKK-A01 Ana Bina",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.M))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.M),
                        ) {
                            ProfileStatCard(
                                label = "Tamamlanan İş",
                                value = "142",
                                valueColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            ProfileStatCard(
                                label = "Aktif Görev",
                                value = "3",
                                valueColor = WorkforceSemanticColors.statusInProgress,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XXL))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(WorkforceTokens.Radius.Small),
                border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.error),
                colors = WorkforceComponentDefaults.destructiveOutlinedButtonColors(),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(WorkforceTokens.Spacing.S))
                Text("Çıkış", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    WorkforceCard(
        modifier = modifier,
        variant = WorkforceCardVariant.Elevated,
        shape = RoundedCornerShape(WorkforceTokens.Radius.Small),
    ) {
        Column(modifier = Modifier.padding(WorkforceTokens.Spacing.M)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor)
        }
    }
}
