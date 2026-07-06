package com.workforce.mobile.ui.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.workforce.mobile.ui.theme.KpiManday
import com.workforce.mobile.ui.theme.StatusApproved
import com.workforce.mobile.ui.theme.StatusPublished
import com.workforce.mobile.ui.theme.StatusDraft
import com.workforce.mobile.ui.theme.StatusInProgress
import com.workforce.mobile.ui.theme.StatusPending
import com.workforce.mobile.ui.theme.StatusPublished
import com.workforce.mobile.ui.theme.StatusRejected

object WorkforceSemanticColors {
    val statusDraft: Color @Composable get() = StatusDraft
    val statusPublished: Color @Composable get() = StatusPublished
    val statusInProgress: Color @Composable get() = StatusInProgress
    val statusPending: Color @Composable get() = StatusPending
    val statusApproved: Color @Composable get() = StatusApproved
    val statusRejected: Color @Composable get() = StatusRejected
    val kpiManday: Color @Composable get() = KpiManday
    val accent: Color @Composable get() = MaterialTheme.colorScheme.primary
}

data class JobStatusColors(
    val container: Color,
    val content: Color,
)

@Composable
fun jobStatusColors(status: String): JobStatusColors {
    val scheme = MaterialTheme.colorScheme
    return when (status) {
        "Yeni iş" -> JobStatusColors(
            container = StatusPublished,
            content = scheme.onPrimary,
        )
        "Gönderildi" -> JobStatusColors(
            container = scheme.secondaryContainer,
            content = scheme.onSecondaryContainer,
        )
        "Onaylandı" -> JobStatusColors(
            container = StatusApproved,
            content = scheme.onPrimary,
        )
        else -> JobStatusColors(
            container = scheme.outline,
            content = scheme.onSurface,
        )
    }
}
