package com.cutie.sdk

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

/**
 * Main Cuti-E SDK class for managing feedback and support conversations
 */
class CutiE private constructor(
    private val context: Context
) {

    internal var configuration: Configuration? = null
    private var apiClient: CutiEAPIClient? = null

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Device ID (persistent across app launches)
     */
    private val deviceID: String by lazy {
        prefs.getString(KEY_DEVICE_ID, null) ?: run {
            val newID = "device_${UUID.randomUUID()}"
            prefs.edit().putString(KEY_DEVICE_ID, newID).apply()
            newID
        }
    }

    /**
     * Configure Cuti-E with your App ID
     *
     * @param appId Your App ID from the admin dashboard (created in Settings > Apps)
     * @param apiURL Optional custom API URL (defaults to production)
     */
    fun configure(appId: String, apiURL: String = DEFAULT_API_URL) {
        val deviceSecret = generateDeviceSecret(deviceID)
        configuration = Configuration(
            appId = appId,
            apiURL = apiURL,
            deviceID = deviceID,
            deviceSecret = deviceSecret
        )
        apiClient = CutiEAPIClient(configuration!!)
    }

    /**
     * Generate device secret for authentication
     * Uses SHA-256 hash of deviceID + salt
     */
    private fun generateDeviceSecret(deviceID: String): String {
        val salt = "cutie-device-salt-v1"
        val input = "$deviceID$salt"
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Check if Cuti-E is configured
     */
    val isConfigured: Boolean
        get() = configuration != null && apiClient != null

    /**
     * Set user ID for tracking
     *
     * @param userID Unique identifier for the current user
     */
    fun setUserID(userID: String?) {
        configuration = configuration?.copy(userID = userID)
    }

    /**
     * Set user ID for tracking (alias for setUserID)
     *
     * @param userId Unique identifier for the current user
     */
    fun setUserId(userId: String?) {
        setUserID(userId)
    }

    /**
     * Set app metadata
     *
     * @param version App version
     * @param build App build number
     */
    fun setAppMetadata(version: String, build: String) {
        configuration = configuration?.copy(
            appVersion = version,
            appBuild = build
        )
    }

    // MARK: - Conversations

    /**
     * Create a new conversation
     *
     * @param category Conversation category
     * @param message Initial message
     * @param title Optional conversation title
     * @param callback Callback with result
     */
    fun createConversation(
        category: ConversationCategory,
        message: String,
        title: String? = null,
        callback: (Result<Conversation>) -> Unit
    ) {
        val client = apiClient ?: run {
            callback(Result.failure(CutiEException.NotConfigured))
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val conversation = client.createConversation(category, message, title)
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.success(conversation))
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.failure(e))
                }
            }
        }
    }

    /**
     * List conversations for current device
     *
     * @param callback Callback with result
     */
    fun listConversations(callback: (Result<List<Conversation>>) -> Unit) {
        val client = apiClient ?: run {
            callback(Result.failure(CutiEException.NotConfigured))
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val conversations = client.listConversations()
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.success(conversations))
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.failure(e))
                }
            }
        }
    }

    /**
     * Get a specific conversation with messages
     *
     * @param conversationID The conversation ID
     * @param callback Callback with result
     */
    fun getConversation(
        conversationID: String,
        callback: (Result<Conversation>) -> Unit
    ) {
        val client = apiClient ?: run {
            callback(Result.failure(CutiEException.NotConfigured))
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val conversation = client.getConversation(conversationID)
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.success(conversation))
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.failure(e))
                }
            }
        }
    }

    /**
     * Send a message in a conversation
     *
     * @param message Message text
     * @param conversationID The conversation ID
     * @param callback Callback with result
     */
    fun sendMessage(
        message: String,
        conversationID: String,
        callback: (Result<Message>) -> Unit
    ) {
        val client = apiClient ?: run {
            callback(Result.failure(CutiEException.NotConfigured))
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val msg = client.sendMessage(message, conversationID)
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.success(msg))
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.failure(e))
                }
            }
        }
    }

    // MARK: - Push Notifications

    /**
     * Register for push notifications
     *
     * @param token FCM registration token
     * @param callback Callback with result
     */
    fun registerPushToken(
        token: String,
        callback: (Result<Unit>) -> Unit
    ) {
        val client = apiClient ?: run {
            callback(Result.failure(CutiEException.NotConfigured))
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                client.registerPushToken(token)
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.success(Unit))
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.failure(e))
                }
            }
        }
    }

    /**
     * Unregister from push notifications
     *
     * @param callback Callback with result
     */
    fun unregisterPushToken(callback: (Result<Unit>) -> Unit) {
        val client = apiClient ?: run {
            callback(Result.failure(CutiEException.NotConfigured))
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                client.unregisterPushToken()
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.success(Unit))
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback(Result.failure(e))
                }
            }
        }
    }

    /**
     * Configuration data class
     */
    data class Configuration(
        val appId: String,
        val apiURL: String,
        val deviceID: String,
        val deviceSecret: String,
        var userID: String? = null,
        var appVersion: String? = null,
        var appBuild: String? = null
    )

    companion object {
        private const val PREFS_NAME = "com.cutie.sdk"
        private const val KEY_DEVICE_ID = "device_id"
        private const val DEFAULT_API_URL = "https://api.cuti-e.com"

        @Volatile
        internal var instance: CutiE? = null

        /**
         * Get singleton instance
         *
         * @param context Application context
         */
        fun getInstance(context: Context): CutiE {
            return instance ?: synchronized(this) {
                instance ?: CutiE(context.applicationContext).also { instance = it }
            }
        }
    }
}

/**
 * Cuti-E Exception types
 */
sealed class CutiEException(message: String) : Exception(message) {
    object NotConfigured : CutiEException("Cuti-E is not configured. Call CutiE.getInstance(context).configure() first.")
    data class NetworkError(override val cause: Throwable) : CutiEException("Network error: ${cause.message}")
    data class ServerError(val code: Int, override val message: String) : CutiEException("Server error ($code): $message")
    object DecodingError : CutiEException("Failed to decode server response")
    object InvalidRequest : CutiEException("Invalid request")
}
