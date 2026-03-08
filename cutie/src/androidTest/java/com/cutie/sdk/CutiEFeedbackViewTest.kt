package com.cutie.sdk

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * Compose UI tests for CutiEFeedbackView.
 * These tests verify the feedback form UI elements and interactions.
 */
@RunWith(AndroidJUnit4::class)
class CutiEFeedbackViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testFeedbackViewDisplaysCorrectly() {
        var dismissed = false

        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { dismissed = true }
            )
        }

        // Verify title is displayed
        composeTestRule.onNodeWithText("Send Feedback").assertIsDisplayed()

        // Verify Cancel button exists
        composeTestRule.onNodeWithText("Cancel").assertIsDisplayed()

        // Verify category dropdown exists
        composeTestRule.onNodeWithText("Category").assertExists()

        // Verify title field exists
        composeTestRule.onNodeWithText("Title (optional)").assertExists()

        // Verify message field exists
        composeTestRule.onNodeWithText("Describe your feedback...").assertExists()

        // Verify Submit button exists
        composeTestRule.onNodeWithText("Submit").assertExists()
    }

    @Test
    fun testCancelButtonDismissesView() {
        var dismissed = false

        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { dismissed = true }
            )
        }

        // Click cancel button
        composeTestRule.onNodeWithText("Cancel").performClick()

        // Verify onDismiss was called
        assert(dismissed) { "onDismiss should be called when Cancel is clicked" }
    }

    @Test
    fun testSubmitButtonDisabledWhenMessageEmpty() {
        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { }
            )
        }

        // Submit button should be disabled when message is empty
        composeTestRule.onNodeWithText("Submit").assertIsNotEnabled()
    }

    @Test
    fun testSubmitButtonEnabledWhenMessageProvided() {
        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { }
            )
        }

        // Find the message text field and enter text
        composeTestRule.onNodeWithText("Describe your feedback...").performTextInput("Test feedback message")

        // Submit button should now be enabled
        composeTestRule.onNodeWithText("Submit").assertIsEnabled()
    }

    @Test
    fun testDefaultCategoryIsFeedback() {
        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { }
            )
        }

        // Default category should be Feedback
        composeTestRule.onNodeWithText("💬 Feedback").assertExists()
    }

    @Test
    fun testCategoryDropdownOpens() {
        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { }
            )
        }

        // Click on the category field to open dropdown
        composeTestRule.onNodeWithText("💬 Feedback").performClick()

        // Verify dropdown menu options are visible
        composeTestRule.onNodeWithText("🐛 Bug Report").assertIsDisplayed()
        composeTestRule.onNodeWithText("✨ Feature Request").assertIsDisplayed()
        composeTestRule.onNodeWithText("❓ Question").assertIsDisplayed()
    }

    @Test
    fun testSelectDifferentCategory() {
        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { }
            )
        }

        // Open category dropdown
        composeTestRule.onNodeWithText("💬 Feedback").performClick()

        // Select Bug Report
        composeTestRule.onNodeWithText("🐛 Bug Report").performClick()

        // Verify Bug Report is now selected
        composeTestRule.onNodeWithText("🐛 Bug Report").assertExists()
    }

    @Test
    fun testTitleFieldAcceptsInput() {
        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { }
            )
        }

        // Enter text in title field
        composeTestRule.onNodeWithText("Title (optional)").performTextInput("My Test Title")

        // Verify text was entered (field should contain the text)
        composeTestRule.onNodeWithText("My Test Title").assertExists()
    }

    @Test
    fun testMessageFieldAcceptsInput() {
        composeTestRule.setContent {
            CutiEFeedbackView(
                onDismiss = { }
            )
        }

        // Enter text in message field
        composeTestRule.onNodeWithText("Describe your feedback...").performTextInput("This is my feedback message")

        // Verify text was entered
        composeTestRule.onNodeWithText("This is my feedback message").assertExists()
    }
}
