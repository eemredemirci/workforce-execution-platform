package com.workforce.mobile.ui.design

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Çakışma çözüm kuralı:
 * 1. Aynı UI rolü için tüm ekranları tara (ör. TopAppBar)
 * 2. En sık kullanılan değer = kanon
 * 3. Tekil aykırı ekranı kanona çek (Havuz → surface header)
 * 4. Bilinçli farklılık varsa variant ile belgelenir (Login surface, Profile elevated card)
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object WorkforceComponentDefaults {

    @Composable
    fun topAppBarColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.primary,
        navigationIconContentColor = MaterialTheme.colorScheme.primary,
        actionIconContentColor = MaterialTheme.colorScheme.primary,
    )

    @Composable
    fun screenBackgroundColor(): Color = MaterialTheme.colorScheme.background

    @Composable
    fun loginBackgroundColor(): Color = MaterialTheme.colorScheme.surface

    @Composable
    fun listCardColors(): CardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
    )

    @Composable
    fun elevatedCardColors(): CardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    )

    @Composable
    fun sectionCardColors(): CardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    )

    @Composable
    fun primaryActionButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )

    @Composable
    fun navigationBarItemColors(): NavigationBarItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    @Composable
    fun outlinedTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    )

    @Composable
    fun destructiveOutlinedButtonColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.error,
    )

    @Composable
    fun listCardBorderColor(): Color =
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = WorkforceTokens.Alpha.BorderSubtle)

    @Composable
    fun elevatedCardBorderColor(): Color =
        MaterialTheme.colorScheme.surfaceVariant

    @Composable
    fun segmentedContainerColor(): Color = MaterialTheme.colorScheme.surfaceContainerLow

    @Composable
    fun segmentedBorderColor(): Color =
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = WorkforceTokens.Alpha.BorderMedium)
}
