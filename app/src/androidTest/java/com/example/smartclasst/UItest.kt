package com.example.smartclasst

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.smartclasst.ui.theme.SMARTCLASSTTheme
import org.junit.Rule
import org.junit.Test

class UITest {

    @get:Rule
    val composeTestRule = createComposeRule()


    @Test
    fun testHomeScreen_TitleIsDisplayed() {
        composeTestRule.setContent {
            SMARTCLASSTTheme {
                SmartClassApp()
            }
        }


        composeTestRule.waitForIdle()


        composeTestRule.onNodeWithText("SmartClassT", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun testNavigation_ClickAddClassButton_OpensAddScreen() {
        composeTestRule.setContent {
            SMARTCLASSTTheme {
                SmartClassApp()
            }
        }


        composeTestRule.waitForIdle()


        composeTestRule.onNodeWithText("Add Class", useUnmergedTree = true).performClick()

        composeTestRule.waitForIdle()


        composeTestRule.onNodeWithText("Add New Class", useUnmergedTree = true).assertIsDisplayed()
    }


    @Test
    fun testAddClassScreen_EmptyFields_DisablesSaveButton() {
        composeTestRule.setContent {
            SMARTCLASSTTheme {
                AddClassScreen(onBack = {})
            }
        }

        composeTestRule.onNodeWithText("SAVE CLASS", useUnmergedTree = true).assertExists()


        composeTestRule.onNodeWithText("Course Code *", useUnmergedTree = true).performTextInput("COM411")


        composeTestRule.onNodeWithText("Please fill in all fields marked with *", useUnmergedTree = true).assertIsDisplayed()
    }


    @Test
    fun testAddClassScreen_DeleteButton_ShowsDialog() {
        composeTestRule.setContent {
            SMARTCLASSTTheme {
                AddClassScreen(onBack = {})
            }
        }


        composeTestRule.onNodeWithText("DELETE CLASS", useUnmergedTree = true).performClick()


        composeTestRule.onNodeWithText("Delete Class?", useUnmergedTree = true).assertIsDisplayed()
    }
}