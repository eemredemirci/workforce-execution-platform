package com.workforce.mobile.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import com.workforce.mobile.ui.design.WorkforceTokens

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(WorkforceTokens.Radius.Small),
    small = RoundedCornerShape(WorkforceTokens.Radius.Small),
    medium = RoundedCornerShape(WorkforceTokens.Radius.Medium),
    large = RoundedCornerShape(WorkforceTokens.Radius.Large),
    extraLarge = RoundedCornerShape(WorkforceTokens.Radius.Large),
)
