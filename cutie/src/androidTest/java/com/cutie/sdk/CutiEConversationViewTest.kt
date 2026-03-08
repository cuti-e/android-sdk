package com.cutie.sdk

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.cutie.sdk.views.CutiEConversationView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * Compose UI tests for CutiEConversationView.
 * These tests verify the conversation detail UI elements and interactions.
 */
@RunWith(AndroidJUnit4::class)
class CutiEConversationViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createTestConversation(
        id: String = "test-conversation-123",
        title: String? = "Test Conversation",
        status: ConversationStatus = ConversationStatus.OPEN,
        messages: List<Message>? = null
    ): Conversation {
        return Conversation(
            id = id,
            customerID = "customer-123",
            userID = "user-123",
            deviceID = "device-123",
            title = title,
            category = ConversationCategory.FEEDBACK,
            status = status,
            priority = ConversationPriority.NORMAL,
            assignedAdminID = null,
            messageCount = messages?.size ?: 0,
            messages = messages,
            tags = emptyList(),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun createTestMessage(
        content: String,
        senderType: SenderType = SenderType.USER,
        senderName: String = "Test User"
    ): Message {
        return Message(
            id = "msg-${System.currentTimeMillis()}",
            conversationID = "test-conversation-123",
            senderType = senderType,
            senderID = "sender-123",
            senderName = senderName,
            message = content,
            messageType = "text",
            isInternalNote = false,
            createdAt = System.currentTimeMillis()
        )
    }

    @Test
    fun testConversationViewDisplaysCorrectly() {
        var navigatedBack = false
        val conversation = createTestConversation()

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { navigatedBack = true }
            )
        }

        // Verify title is displayed
        composeTestRule.onNodeWithText("Test Conversation").assertIsDisplayed()

        // Verify back button exists
        composeTestRule.onNodeWithContentDescription("Back").assertIsDisplayed()
    }

    @Test
    fun testBackButtonNavigatesBack() {
        var navigatedBack = false
        val conversation = createTestConversation()

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { navigatedBack = true }
            )
        }

        // Click back button
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // Verify onBack was called
        assert(navigatedBack) { "onBack should be called when Back is clicked" }
    }

    @Test
    fun testMessageInputExists() {
        val conversation = createTestConversation()

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Verify message input field exists
        composeTestRule.onNodeWithText("Type a message...").assertExists()
    }

    @Test
    fun testSendButtonExists() {
        val conversation = createTestConversation()

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Verify send button exists
        composeTestRule.onNodeWithContentDescription("Send").assertExists()
    }

    @Test
    fun testSendButtonDisabledWhenEmpty() {
        val conversation = createTestConversation()

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Send button should be disabled when message is empty
        composeTestRule.onNodeWithContentDescription("Send").assertIsNotEnabled()
    }

    @Test
    fun testClosedConversationShowsBanner() {
        val conversation = createTestConversation(status = ConversationStatus.CLOSED)

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Verify closed banner is shown
        composeTestRule.onNodeWithText("This conversation has been closed.", substring = true).assertExists()
    }

    @Test
    fun testResolvedConversationShowsBanner() {
        val conversation = createTestConversation(status = ConversationStatus.RESOLVED)

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Verify resolved banner is shown
        composeTestRule.onNodeWithText("This conversation has been resolved.", substring = true).assertExists()
    }

    @Test
    fun testConversationWithMessagesDisplaysThem() {
        val messages = listOf(
            createTestMessage("Hello, I need help!", SenderType.USER, "User"),
            createTestMessage("Hi! How can I assist you?", SenderType.ADMIN, "Support")
        )
        val conversation = createTestConversation(messages = messages)

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Verify messages are displayed
        composeTestRule.onNodeWithText("Hello, I need help!").assertExists()
        composeTestRule.onNodeWithText("Hi! How can I assist you?").assertExists()
    }

    @Test
    fun testConversationWithoutTitleShowsDefault() {
        val conversation = createTestConversation(title = null)

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Verify default title is shown
        composeTestRule.onNodeWithText("Conversation").assertIsDisplayed()
    }

    @Test
    fun testMessageInputAcceptsText() {
        val conversation = createTestConversation()

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Enter text in message field
        composeTestRule.onNodeWithText("Type a message...").performTextInput("Test message")

        // Verify text was entered
        composeTestRule.onNodeWithText("Test message").assertExists()
    }

    @Test
    fun testSendButtonEnabledWhenMessageProvided() {
        val conversation = createTestConversation()

        composeTestRule.setContent {
            CutiEConversationView(
                conversation = conversation,
                onBack = { }
            )
        }

        // Enter text in message field
        composeTestRule.onNodeWithText("Type a message...").performTextInput("Test message")

        // Send button should now be enabled
        composeTestRule.onNodeWithContentDescription("Send").assertIsEnabled()
    }
}
