package com.cutie.sdk

import android.os.Build
import android.util.Log
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.CertificatePinner
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Internal API client for CutiE
 */
internal class CutiEAPIClient(
    private val configuration: CutiE.Configuration
) {

    companion object {
        private const val TAG = "CutiEAPIClient"

        // MARK: - Expiry Monitoring

        /**
         * Certificate pin expiry date: June 22, 2036 00:00:00 UTC
         * This is when the Google Trust Services root CAs expire
         */
        private val PIN_EXPIRY_DATE: Long by lazy {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(2036, Calendar.JUNE, 22, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        /** Number of days before expiry to start warning (1 year) */
        private const val EXPIRY_WARNING_THRESHOLD_DAYS = 365

        /**
         * Check if certificate pins are approaching expiry and log a warning.
         * Called automatically on initialization.
         */
        fun checkPinExpiry() {
            val now = System.currentTimeMillis()
            val daysUntilExpiry = ((PIN_EXPIRY_DATE - now) / (1000 * 60 * 60 * 24)).toInt()

            when {
                daysUntilExpiry < 0 -> {
                    Log.e(TAG, "CRITICAL: Certificate pins have EXPIRED! Update the SDK immediately.")
                }
                daysUntilExpiry < EXPIRY_WARNING_THRESHOLD_DAYS -> {
                    Log.w(TAG, "WARNING: Certificate pins expire in $daysUntilExpiry days (June 22, 2036). Plan SDK update.")
                }
            }
        }

        /**
         * Returns the number of days until certificate pins expire.
         * Useful for monitoring and alerting.
         */
        fun daysUntilPinExpiry(): Int {
            val now = System.currentTimeMillis()
            return ((PIN_EXPIRY_DATE - now) / (1000 * 60 * 60 * 24)).toInt()
        }

        // MARK: - Certificate Pins

        /**
         * SPKI SHA-256 hashes for Google Trust Services Root CAs
         * These are stable root certificates that won't rotate with Cloudflare's leaf certs
         * All expire: June 22, 2036
         *
         * Same pins as iOS SDK (CutiECertificatePinning.swift)
         */
        private val PINNED_HASHES = listOf(
            // GTS Root R1 (RSA 4096-bit)
            "sha256/hxqRlPTu1bMS/0DITB1SSu0vd4u/8l8TjPgfaAp63Gc=",
            // GTS Root R2 (RSA 4096-bit)
            "sha256/Vfd95BwDeSQo+NUYxVEEIlvkOlWY2SalKK1lPhzOx78=",
            // GTS Root R3 (ECC 384-bit)
            "sha256/QXnt2YHvdHR3tJYmQIr0Paosp6t/nggsEGD4QJZ3Q0g=",
            // GTS Root R4 (ECC 384-bit) - Currently used by Cloudflare
            "sha256/mEflZT5enoR1FuXLgYYGqnVEoZvmf9c2bVBpiOjYQ0c=",
            // WE1 Intermediate (current Cloudflare intermediate)
            "sha256/kIdp6NNEd8wsugYyyIYFsi1ylMCED3hZbSR8ZFsa/A4="
        )

        /**
         * Domains that require certificate pinning
         * Must match iOS SDK (CutiECertificatePinning.swift)
         */
        private val PINNED_DOMAINS = listOf(
            "api.cuti-e.com",
            "cutie-worker-sandbox.invotekas.workers.dev",
            "invotekas.workers.dev"
        )
    }

    private val client: OkHttpClient = createPinnedClient()
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    init {
        // Check certificate pin expiry on initialization
        checkPinExpiry()
    }

    /**
     * Create an OkHttpClient with certificate pinning enabled
     *
     * Uses the same SPKI SHA-256 pins as the iOS SDK for consistency.
     * Pins to Google Trust Services root CAs which Cloudflare uses.
     */
    private fun createPinnedClient(): OkHttpClient {
        val certificatePinner = CertificatePinner.Builder().apply {
            // Add all pinned domains with all hash options
            PINNED_DOMAINS.forEach { domain ->
                PINNED_HASHES.forEach { hash ->
                    add(domain, hash)
                }
            }
        }.build()

        return OkHttpClient.Builder()
            .certificatePinner(certificatePinner)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // MARK: - Conversations

    fun createConversation(
        category: ConversationCategory,
        message: String,
        title: String?
    ): Conversation {
        val json = JSONObject().apply {
            put("category", category.name.lowercase())
            put("initial_message", message)
            put("app_id", configuration.appId)
            title?.let { put("title", it) }
            configuration.userID?.let { put("user_id", it) }
            configuration.appVersion?.let { put("app_version", it) }
            put("os_version", "Android ${Build.VERSION.RELEASE}")
            put("device_model", "${Build.MANUFACTURER} ${Build.MODEL}")
        }

        return request("/v1/conversations", "POST", json.toString())
    }

    fun listConversations(): List<Conversation> {
        val response: ConversationsListResponse = request("/v1/conversations", "GET")
        return response.conversations
    }

    fun getConversation(conversationID: String): Conversation {
        return request("/v1/conversations/$conversationID", "GET")
    }

    fun sendMessage(message: String, conversationID: String): Message {
        val json = JSONObject().apply {
            put("message", message)
        }

        return request("/v1/conversations/$conversationID/messages", "POST", json.toString())
    }

    // MARK: - Push Notifications

    fun registerPushToken(token: String) {
        val json = JSONObject().apply {
            put("platform", "android")
            put("push_token", token)
            configuration.userID?.let { put("user_id", it) }
            configuration.appVersion?.let { put("app_version", it) }
            put("os_version", "Android ${Build.VERSION.RELEASE}")
            put("device_model", "${Build.MANUFACTURER} ${Build.MODEL}")
        }

        request<Unit>("/v1/notifications/register", "POST", json.toString())
    }

    fun unregisterPushToken() {
        val json = JSONObject().apply {
            put("platform", "android")
        }

        request<Unit>("/v1/notifications/unregister", "DELETE", json.toString())
    }

    // MARK: - Generic Request

    private inline fun <reified T> request(
        endpoint: String,
        method: String,
        body: String? = null
    ): T {
        val url = "${configuration.apiURL}$endpoint"

        val requestBuilder = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .header("X-App-ID", configuration.appId)
            .header("X-Device-ID", configuration.deviceID)
            .header("X-Device-Secret", configuration.deviceSecret)

        when (method) {
            "GET" -> requestBuilder.get()
            "POST" -> requestBuilder.post(body?.toRequestBody(jsonMediaType) ?: "{}".toRequestBody(jsonMediaType))
            "PATCH" -> requestBuilder.patch(body?.toRequestBody(jsonMediaType) ?: "{}".toRequestBody(jsonMediaType))
            "DELETE" -> requestBuilder.delete(body?.toRequestBody(jsonMediaType))
        }

        val response = client.newCall(requestBuilder.build()).execute()

        if (!response.isSuccessful) {
            val errorBody = response.body?.string()
            val errorMessage = errorBody?.let {
                try {
                    JSONObject(it).getString("error")
                } catch (e: Exception) {
                    "Unknown error"
                }
            } ?: "Unknown error"

            throw CutiEException.ServerError(response.code, errorMessage)
        }

        val responseBody = response.body?.string() ?: return Unit as T

        return if (T::class == Unit::class) {
            Unit as T
        } else {
            moshi.adapter(T::class.java).fromJson(responseBody)
                ?: throw CutiEException.DecodingError
        }
    }
}

// MARK: - Response Types

@JsonClass(generateAdapter = true)
internal data class ConversationsListResponse(
    val conversations: List<Conversation>
)
