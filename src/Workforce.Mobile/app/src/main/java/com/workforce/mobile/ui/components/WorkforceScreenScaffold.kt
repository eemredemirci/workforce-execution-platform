@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.workforce.mobile.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.workforce.mobile.ui.design.WorkforceComponentDefaults

enum class WorkforceScaffoldBackground {
    Screen,
    Login,
}

@Composable
fun WorkforceScreenScaffold(
    modifier: Modifier = Modifier,
    background: WorkforceScaffoldBackground = WorkforceScaffoldBackground.Screen,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val containerColor: Color = when (background) {
        WorkforceScaffoldBackground.Screen -> WorkforceComponentDefaults.screenBackgroundColor()
        WorkforceScaffoldBackground.Login -> WorkforceComponentDefaults.loginBackgroundColor()
    }

    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        containerColor = containerColor,
        content = content,
    )
}
