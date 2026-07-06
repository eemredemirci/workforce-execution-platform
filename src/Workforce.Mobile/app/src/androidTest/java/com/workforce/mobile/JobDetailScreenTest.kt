package com.workforce.mobile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.workforce.mobile.ui.theme.WorkforceTheme
import org.junit.Rule
import org.junit.Test

class JobDetailScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun jobDetailScreen_rendersSummaryAndSubmitAction() {
        composeTestRule.setContent {
            WorkforceTheme {
                JobDetailScreen(jobId = "job-1", onNavigateBack = {})
            }
        }

        composeTestRule.onNodeWithText("İş Detayı").assertIsDisplayed()
        composeTestRule.onNodeWithText("Plan Özeti").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gün Sonu Bildirimi").assertIsDisplayed()
        composeTestRule.onNodeWithText("Onaya Gönder").assertIsDisplayed()
    }
}
