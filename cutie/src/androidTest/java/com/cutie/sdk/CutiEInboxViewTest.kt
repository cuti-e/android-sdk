package com.cutie.sdk

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.cutie.sdk.views.CutiEInboxView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * Compose UI tests for CutiEInboxView.
 * These tests verify the inbox UI elements and interactions.
 */
@RunWith(AndroidJUnit4::class)
class CutiEInboxViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testInboxViewDisplaysCorrectly() {
        var dismissed = false
        var selectedConversation: Conversation? = null

        composeTestRule.setContent {
            CutiEInboxView(
                onDismiss = { dismissed = true },
                onConversationSelected = { selectedConversation = it }
            )
        }

        // Verify title is displayed
        composeTestRule.onNodeWithText("My Feedback").assertIsDisplayed()

        // Verify close button exists
        composeTestRule.onNodeWithContentDescription("Close").assertIsDisplayed()

        // Verify refresh button exists
        composeTestRule.onNodeWithContentDescription("Refresh").assertExists()
    }

    @Test
    fun testCloseButtonDismissesView() {
        var dismissed = false

        composeTestRule.setContent {
            CutiEInboxView(
                onDismiss = { dismissed = true },
                onConversationSelected = { }
            )
        }

        // Click close button
        composeTestRule.onNodeWithContentDescription("Close").performClick()

        // Verify onDismiss was called
        assert(dismissed) { "onDismiss should be called when Close is clicked" }
    }

}
