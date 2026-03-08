package com.cutie.sdk

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Instrumented tests for CutiE SDK.
 * These tests run on an Android device or emulator.
 */
@RunWith(AndroidJUnit4::class)
class CutiEInstrumentedTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        // Reset singleton for clean test state
        CutiE.instance = null
    }

    @Test
    fun testSdkInitializesCorrectly() {
        val cutiE = CutiE.getInstance(context)
        assertNotNull("SDK instance should not be null", cutiE)
    }

    @Test
    fun testSingletonPattern() {
        val instance1 = CutiE.getInstance(context)
        val instance2 = CutiE.getInstance(context)
        assertSame("getInstance should return same instance", instance1, instance2)
    }

    @Test
    fun testConfigurationWithApiKey() {
        val cutiE = CutiE.getInstance(context)
        val testApiKey = "test_api_key_12345"
        val testAppId = "com.test.app"

        cutiE.configure(apiKey = testApiKey, appId = testAppId)

        assertNotNull("Configuration should be set", cutiE.configuration)
        assertEquals("API key should match", testApiKey, cutiE.configuration?.apiKey)
    }

    @Test
    fun testDefaultApiUrl() {
        val cutiE = CutiE.getInstance(context)
        cutiE.configure(apiKey = "test_key", appId = "com.test.app")

        assertEquals(
            "Default API URL should be production",
            "https://api.cuti-e.com",
            cutiE.configuration?.apiURL
        )
    }

    @Test
    fun testCustomApiUrl() {
        val cutiE = CutiE.getInstance(context)
        val customUrl = "https://custom.api.com"

        cutiE.configure(
            apiKey = "test_key",
            appId = "com.test.app",
            apiURL = customUrl
        )

        assertEquals("Custom API URL should be set", customUrl, cutiE.configuration?.apiURL)
    }

    @Test
    fun testDeviceIdGeneration() {
        val cutiE = CutiE.getInstance(context)
        cutiE.configure(apiKey = "test_key", appId = "com.test.app")

        val deviceId = cutiE.configuration?.deviceID
        assertNotNull("Device ID should not be null", deviceId)
        assertTrue("Device ID should start with device_", deviceId?.startsWith("device_") == true)
    }

    @Test
    fun testDeviceIdPersistence() {
        // First configuration
        val cutiE1 = CutiE.getInstance(context)
        cutiE1.configure(apiKey = "test_key", appId = "com.test.app")
        val deviceId1 = cutiE1.configuration?.deviceID

        // Reset singleton and reconfigure
        CutiE.instance = null
        val cutiE2 = CutiE.getInstance(context)
        cutiE2.configure(apiKey = "test_key", appId = "com.test.app")
        val deviceId2 = cutiE2.configuration?.deviceID

        assertEquals("Device ID should persist across instances", deviceId1, deviceId2)
    }

    @Test
    fun testCreateConversationWithoutConfigurationFails() {
        val cutiE = CutiE.getInstance(context)
        var result: Result<Conversation>? = null
        val latch = CountDownLatch(1)

        cutiE.createConversation(
            category = ConversationCategory.BUG,
            message = "Test message",
            title = "Test title"
        ) {
            result = it
            latch.countDown()
        }

        // Wait for callback with timeout
        assertTrue("Callback should complete", latch.await(1, TimeUnit.SECONDS))

        assertNotNull("Result should not be null", result)
        assertTrue("Result should be failure", result?.isFailure == true)
        assertTrue(
            "Exception should be NotConfigured",
            result?.exceptionOrNull() is CutiEException.NotConfigured
        )
    }

    @Test
    fun testConversationCategoryValues() {
        val categories = ConversationCategory.values()
        assertEquals("Should have 5 categories", 5, categories.size)

        // Verify all categories have display names
        categories.forEach { category ->
            assertNotNull("Category ${category.name} should have displayName", category.displayName)
            assertTrue(
                "Category ${category.name} displayName should not be empty",
                category.displayName.isNotEmpty()
            )
        }
    }

    @Test
    fun testConversationStatusValues() {
        val statuses = ConversationStatus.values()
        assertEquals("Should have 6 statuses", 6, statuses.size)

        // Verify all statuses have display names
        statuses.forEach { status ->
            assertNotNull("Status ${status.name} should have displayName", status.displayName)
            assertTrue(
                "Status ${status.name} displayName should not be empty",
                status.displayName.isNotEmpty()
            )
        }
    }

    @Test
    fun testConversationPriorityValues() {
        val priorities = ConversationPriority.values()
        assertEquals("Should have 4 priorities", 4, priorities.size)

        // Verify all priorities have display names
        priorities.forEach { priority ->
            assertNotNull("Priority ${priority.name} should have displayName", priority.displayName)
            assertTrue(
                "Priority ${priority.name} displayName should not be empty",
                priority.displayName.isNotEmpty()
            )
        }
    }

    @Test
    fun testCategoryEmojis() {
        assertEquals("Bug emoji", "🐛", ConversationCategory.BUG.emoji)
        assertEquals("Feature emoji", "✨", ConversationCategory.FEATURE.emoji)
        assertEquals("Question emoji", "❓", ConversationCategory.QUESTION.emoji)
        assertEquals("Feedback emoji", "💬", ConversationCategory.FEEDBACK.emoji)
        assertEquals("Other emoji", "📝", ConversationCategory.OTHER.emoji)
    }
}
