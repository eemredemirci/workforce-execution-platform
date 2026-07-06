package com.workforce.mobile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.workforce.mobile.ui.theme.WorkforceTheme
import org.junit.Rule
import org.junit.Test

class JobsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun jobsScreen_rendersTodayTabAndSampleJob() {
        composeTestRule.setContent {
            WorkforceTheme {
                JobsScreen(onNavigateToJobDetail = {})
            }
        }

        composeTestRule.onNodeWithText("Bugün").assertIsDisplayed()
        composeTestRule.onNodeWithText("SSTOW-03 Seramik Kaplama").assertIsDisplayed()
        composeTestRule.onNodeWithText("Yeni iş").assertIsDisplayed()
    }
}
