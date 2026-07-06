package com.workforce.mobile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.workforce.mobile.ui.theme.WorkforceTheme
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_rendersPrimaryFields() {
        composeTestRule.setContent {
            WorkforceTheme {
                LoginScreen(onLoginSuccess = {})
            }
        }

        composeTestRule.onNodeWithText("Saha Yönetimi").assertIsDisplayed()
        composeTestRule.onNodeWithText("Kullanıcı Adı").assertIsDisplayed()
        composeTestRule.onNodeWithText("Şifre").assertIsDisplayed()
        composeTestRule.onNodeWithText("Giriş").assertIsDisplayed()
    }
}
