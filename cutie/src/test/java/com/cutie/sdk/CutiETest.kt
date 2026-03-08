package com.cutie.sdk

import android.content.Context
import android.content.SharedPreferences
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.junit.Assert.*

@RunWith(RobolectricTestRunner::class)
class CutiETest {

    private lateinit var context: Context
    private lateinit var cutiE: CutiE

    @Before
    fun setup() {
        context = RuntimeEnvironment.getApplication()
        // Clear singleton instance for each test
        CutiE.instance = null
        cutiE = CutiE.getInstance(context)
    }

    @Test
    fun `test singleton instance`() {
        val instance1 = CutiE.getInstance(context)
        val instance2 = CutiE.getInstance(context)

        assertSame("getInstance should return same instance", instance1, instance2)
    }

    @Test
    fun `test configuration`() {
        val apiKey = "test_api_key_123"
        val appId = "com.test.app"
        val apiURL = "https://test.api.com"

        cutiE.configure(apiKey = apiKey, appId = appId, apiURL = apiURL)

        assertNotNull("Configuration should be set", cutiE.configuration)
        assertEquals("API key should match", apiKey, cutiE.configuration?.apiKey)
        assertEquals("API URL should match", apiURL, cutiE.configuration?.apiURL)
    }

    @Test
    fun `test default API URL`() {
        val apiKey = "test_api_key_123"
        val appId = "com.test.app"

        cutiE.configure(apiKey = apiKey, appId = appId)

        assertEquals(
            "Default API URL should be production",
            "https://api.cuti-e.com",
            cutiE.configuration?.apiURL
        )
    }

    @Test
    fun `test device ID generation and persistence`() {
        cutiE.configure(apiKey = "test_key", appId = "com.test.app")
        val deviceID1 = cutiE.configuration?.deviceID

        // Create new instance (should reuse same device ID)
        CutiE.instance = null
        val cutiE2 = CutiE.getInstance(context)
        cutiE2.configure(apiKey = "test_key", appId = "com.test.app")
        val deviceID2 = cutiE2.configuration?.deviceID

        assertNotNull("Device ID should not be null", deviceID1)
        assertTrue("Device ID should start with device_", deviceID1?.startsWith("device_") == true)
        assertEquals("Device ID should persist", deviceID1, deviceID2)
    }

    @Test
    fun `test operations without configuration returns error`() {
        var result: Result<Conversation>? = null

        cutiE.createConversation(
            category = ConversationCategory.BUG,
            message = "Test",
            title = "Test"
        ) { result = it }

        // Give callback time to execute
        Thread.sleep(100)

        assertNotNull("Result should not be null", result)
        assertTrue("Result should be failure", result?.isFailure == true)
        assertTrue(
            "Exception should be NotConfigured",
            result?.exceptionOrNull() is CutiEException.NotConfigured
        )
    }

    @Test
    fun `test conversation category display names`() {
        assertEquals("Bug Report", ConversationCategory.BUG.displayName)
        assertEquals("Feature Request", ConversationCategory.FEATURE.displayName)
        assertEquals("Question", ConversationCategory.QUESTION.displayName)
        assertEquals("Feedback", ConversationCategory.FEEDBACK.displayName)
        assertEquals("Other", ConversationCategory.OTHER.displayName)
    }

    @Test
    fun `test conversation category emojis`() {
        assertEquals("🐛", ConversationCategory.BUG.emoji)
        assertEquals("✨", ConversationCategory.FEATURE.emoji)
        assertEquals("❓", ConversationCategory.QUESTION.emoji)
        assertEquals("💬", ConversationCategory.FEEDBACK.emoji)
        assertEquals("📝", ConversationCategory.OTHER.emoji)
    }

    @Test
    fun `test conversation status display names`() {
        assertEquals("Open", ConversationStatus.OPEN.displayName)
        assertEquals("In Progress", ConversationStatus.IN_PROGRESS.displayName)
        assertEquals("Waiting for User", ConversationStatus.WAITING_USER.displayName)
        assertEquals("Waiting for Admin", ConversationStatus.WAITING_ADMIN.displayName)
        assertEquals("Resolved", ConversationStatus.RESOLVED.displayName)
        assertEquals("Closed", ConversationStatus.CLOSED.displayName)
    }

    @Test
    fun `test conversation priority display names`() {
        assertEquals("Low", ConversationPriority.LOW.displayName)
        assertEquals("Normal", ConversationPriority.NORMAL.displayName)
        assertEquals("High", ConversationPriority.HIGH.displayName)
        assertEquals("Urgent", ConversationPriority.URGENT.displayName)
    }
}
