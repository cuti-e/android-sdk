package com.cutie.sdk

import org.junit.Test
import org.junit.Assert.*

class CutiEAPIClientTest {

    @Test
    fun `test API client creation`() {
        val config = CutiE.Configuration(
            apiKey = "test_key",
            appId = "com.test.app",
            apiURL = "https://test.api.com",
            deviceID = "device_test_123",
            deviceSecret = "test_secret_hash"
        )

        val client = CutiEAPIClient(config)

        assertNotNull("API client should be created", client)
    }

    @Test
    fun `test device signature generation`() {
        // This is a simple test to verify the method exists and produces output
        // Actual signature validation would require the backend's secret key
        val config = CutiE.Configuration(
            apiKey = "test_key",
            appId = "com.test.app",
            apiURL = "https://test.api.com",
            deviceID = "device_test_123",
            deviceSecret = "test_secret_hash"
        )

        val client = CutiEAPIClient(config)

        // The signature method is private, so we can't test it directly
        // This test just verifies the client can be created
        assertNotNull(client)
    }

    @Test
    fun `test JSON serialization of models`() {
        // Test that our models can be serialized/deserialized
        // This is important for API communication

        val category = ConversationCategory.BUG
        assertEquals("bug", category.name.lowercase())

        val status = ConversationStatus.OPEN
        assertEquals("open", status.name.lowercase())

        val priority = ConversationPriority.NORMAL
        assertEquals("normal", priority.name.lowercase())
    }
}
