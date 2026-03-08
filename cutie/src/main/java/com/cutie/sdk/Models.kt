package com.cutie.sdk

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Represents a support conversation
 */
@JsonClass(generateAdapter = true)
data class Conversation(
    @Json(name = "conversation_id") val id: String,
    @Json(name = "customer_id") val customerID: String,
    @Json(name = "user_id") val userID: String?,
    @Json(name = "device_id") val deviceID: String,
    val title: String?,
    val category: ConversationCategory,
    val status: ConversationStatus,
    val priority: ConversationPriority,
    @Json(name = "assigned_admin_id") val assignedAdminID: String?,
    @Json(name = "message_count") val messageCount: Int,
    val messages: List<Message>?,
    val tags: List<Tag>?,
    @Json(name = "created_at") val createdAt: Long,
    @Json(name = "updated_at") val updatedAt: Long
)

/**
 * Represents a message in a conversation
 */
@JsonClass(generateAdapter = true)
data class Message(
    @Json(name = "message_id") val id: String,
    @Json(name = "conversation_id") val conversationID: String,
    @Json(name = "sender_type") val senderType: SenderType,
    @Json(name = "sender_id") val senderID: String?,
    @Json(name = "sender_name") val senderName: String,
    val message: String,
    @Json(name = "message_type") val messageType: String,
    @Json(name = "is_internal_note") val isInternalNote: Boolean,
    @Json(name = "created_at") val createdAt: Long
)

/**
 * Represents a conversation tag
 */
@JsonClass(generateAdapter = true)
data class Tag(
    @Json(name = "tag_id") val id: String,
    @Json(name = "conversation_id") val conversationID: String,
    @Json(name = "tag_name") val tagName: String,
    @Json(name = "tag_color") val tagColor: String?
)

/**
 * Message sender type
 */
enum class SenderType {
    @Json(name = "user") USER,
    @Json(name = "admin") ADMIN,
    @Json(name = "system") SYSTEM
}

/**
 * Conversation category
 */
enum class ConversationCategory(val displayName: String, val emoji: String) {
    @Json(name = "bug") BUG("Bug Report", "🐛"),
    @Json(name = "feature") FEATURE("Feature Request", "✨"),
    @Json(name = "question") QUESTION("Question", "❓"),
    @Json(name = "feedback") FEEDBACK("Feedback", "💬"),
    @Json(name = "other") OTHER("Other", "📝")
}

/**
 * Conversation status
 */
enum class ConversationStatus(val displayName: String) {
    @Json(name = "open") OPEN("Open"),
    @Json(name = "in_progress") IN_PROGRESS("In Progress"),
    @Json(name = "waiting_user") WAITING_USER("Waiting for User"),
    @Json(name = "waiting_admin") WAITING_ADMIN("Waiting for Admin"),
    @Json(name = "resolved") RESOLVED("Resolved"),
    @Json(name = "closed") CLOSED("Closed")
}

/**
 * Conversation priority
 */
enum class ConversationPriority(val displayName: String) {
    @Json(name = "low") LOW("Low"),
    @Json(name = "normal") NORMAL("Normal"),
    @Json(name = "high") HIGH("High"),
    @Json(name = "urgent") URGENT("Urgent")
}
