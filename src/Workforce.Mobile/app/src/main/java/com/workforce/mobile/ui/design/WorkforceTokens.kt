package com.workforce.mobile.ui.design

import androidx.compose.ui.unit.dp

/**
 * Layout ve görsel ölçek tokenları.
 * Renk rolleri için [WorkforceComponentDefaults] ve [WorkforceSemanticColors] kullanılır.
 */
object WorkforceTokens {
    object Spacing {
        val XXS = 2.dp
        val XS = 4.dp
        val S = 8.dp
        val M = 12.dp
        val L = 16.dp
        val XL = 24.dp
        val XXL = 32.dp
    }

    object Radius {
        val Small = 8.dp
        val Medium = 12.dp
        val Large = 20.dp
        val Pill = 999.dp
    }

    object Elevation {
        val Low = 1.dp
        val Medium = 2.dp
        val High = 4.dp
        val Modal = 8.dp
    }

    object Alpha {
        const val BorderSubtle = 0.2f
        const val BorderMedium = 0.3f
        const val BorderStrong = 0.5f
        const val Hint = 0.6f
        const val ContainerTint = 0.1f
        const val AvatarTint = 0.2f
    }
}
