package com.workforce.mobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workforce.mobile.model.WorkerPoolModel
import com.workforce.mobile.model.mockWorkerPool
import com.workforce.mobile.ui.design.WorkforceTokens

/**
 * M-03 işçi atama sheet'i (UX §4.2).
 * Ayrı rota değil; iş detayından açılır.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerAssignmentSheet(
    pool: List<WorkerPoolModel> = mockWorkerPool,
    onDismiss: () -> Unit,
    onSave: (Map<String, Int>) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val quantities = remember { mutableStateMapOf<String, Int>() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WorkforceTokens.Spacing.L)
                .padding(bottom = WorkforceTokens.Spacing.XXL),
        ) {
            Text(
                text = "İşçi Ataması",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Müsait adedi aşmayın. Müsait 0 olan tipler seçilemez.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = WorkforceTokens.Spacing.XS),
            )

            Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.L))

            pool.forEachIndexed { index, worker ->
                val disabled = worker.available <= 0
                val qty = quantities.getOrDefault(worker.title, 0)
                WorkerAssignmentRow(
                    worker = worker,
                    quantity = qty,
                    enabled = !disabled,
                    onDecrease = {
                        if (qty > 0) quantities[worker.title] = qty - 1
                    },
                    onIncrease = {
                        if (qty < worker.available) quantities[worker.title] = qty + 1
                    },
                )
                if (index < pool.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.padding(vertical = WorkforceTokens.Spacing.S),
                    )
                }
            }

            Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.XL))

            WorkforcePrimaryButton(
                onClick = {
                    onSave(quantities.filterValues { it > 0 })
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = quantities.any { it.value > 0 },
            ) {
                Text("Kaydet", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun WorkerAssignmentRow(
    worker: WorkerPoolModel,
    quantity: Int,
    enabled: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.S),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = worker.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Column {
                    Text(
                        text = worker.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Toplam: ${worker.total}  Ayrılan: ${worker.assigned}  Müsait: ${worker.available}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!enabled) {
                        Text(
                            text = "Bu tipte müsait işçi kalmadı",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        if (enabled) {
            Spacer(modifier = Modifier.height(WorkforceTokens.Spacing.S))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        RoundedCornerShape(WorkforceTokens.Radius.Small),
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        RoundedCornerShape(WorkforceTokens.Radius.Small),
                    )
                    .padding(WorkforceTokens.Spacing.S),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Atanacak adet", style = MaterialTheme.typography.labelLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WorkforceTokens.Spacing.S),
                ) {
                    IconButton(
                        onClick = onDecrease,
                        enabled = quantity > 0,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Azalt")
                    }
                    Text(
                        text = "$quantity",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                        onClick = onIncrease,
                        enabled = quantity < worker.available,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Artır")
                    }
                }
            }
        }
    }
}
