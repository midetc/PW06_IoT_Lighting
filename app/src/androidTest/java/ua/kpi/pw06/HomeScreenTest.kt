package ua.kpi.pw06

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeMenu_showsCoreLessons() {
        composeRule.onNodeWithText("IoT Lighting").assertIsDisplayed()
        composeRule.onNodeWithText("21 · Animation dashboard", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("24 · PDF reports", substring = true).assertIsDisplayed()
    }
}
