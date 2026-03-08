package com.cutie.sdk.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cutie.sdk.Conversation
import com.cutie.sdk.ConversationStatus
import com.cutie.sdk.CutiE
import com.cutie.sdk.Message
import com.cutie.sdk.SenderType
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Detail view for a single conversation.
 * Shows message history and allows sending new messages.
 *
 * @param conversation The conversation to display
 * @param onBack Called when user navigates back
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CutiEConversationView(
    conversation: Conversation,
    onBack: () -> Unit
) {
    var messages by remember { mutableStateOf<List<Message>>(conversation.messages ?: emptyList()) }
    var messageText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Load messages on first composition
    LaunchedEffect(conversation.id) {
        loadMessages(
            conversationId = conversation.id,
            onSuccess = { messages = it; isLoading = false },
            onError = { errorMessage = it; isLoading = false }
        )
    }

    // Scroll to bottom when messages change
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val isClosed = conversation.status == ConversationStatus.CLOSED ||
            conversation.status == ConversationStatus.RESOLVED

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = conversation.title ?: "Conversation",
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (isClosed) {
                ClosedBanner(status = conversation.status)
            } else {
                MessageInput(
                    text = messageText,
                    onTextChange = { messageText = it },
                    onSend = {
                        val text = messageText.trim()
                        if (text.isNotEmpty() && !isSending) {
                            isSending = true
                            val originalText = messageText
                            messageText = ""
                            scope.launch {
                                sendMessage(
                                    conversationId = conversation.id,
                                    message = text,
                                    onSuccess = { newMessage ->
                                        messages = messages + newMessage
                                        isSending = false
                                    },
                                    onError = {
                                        messageText = originalText
                                        errorMessage = it
                                        isSending = false
                                    }
                                )
                            }
                        }
                    },
                    isSending = isSending
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading && messages.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        MessageBubble(message = message)
                    }
                }
            }

            // Error dialog
            errorMessage?.let { message ->
                AlertDialog(
                    onDismissRequest = { errorMessage = null },
                    title = { Text("Error") },
                    text = { Text(message) },
                    confirmButton = {
                        TextButton(onClick = { errorMessage = null }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(message: Message) {
    val isUser = message.senderType == SenderType.USER
    val pinkColor = Color(0xFFFF69B4)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            // Avatar for admin/support
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(pinkColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (message.senderName.firstOrNull() ?: 'S').toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = pinkColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            // Sender name for admin messages
            if (!isUser) {
                Text(
                    text = message.senderName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = pinkColor,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Message bubble
            Surface(
                color = if (isUser)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isUser) 18.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 18.dp
                )
            ) {
                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            // Timestamp
            Text(
                text = formatTime(message.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(60.dp))
        }
    }
}

@Composable
private fun MessageInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                maxLines = 4
            )

            FilledIconButton(
                onClick = onSend,
                enabled = text.trim().isNotEmpty() && !isSending,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
private fun ClosedBanner(status: ConversationStatus) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "This conversation has been ${if (status == ConversationStatus.RESOLVED) "resolved" else "closed"}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

private fun loadMessages(
    conversationId: String,
    onSuccess: (List<Message>) -> Unit,
    onError: (String) -> Unit
) {
    CutiE.instance?.getConversation(conversationId) { result ->
        result.fold(
            onSuccess = { conversation ->
                onSuccess(conversation.messages ?: emptyList())
            },
            onFailure = { onError(it.message ?: "Failed to load messages") }
        )
    } ?: onError("CutiE SDK is not initialized")
}

private fun sendMessage(
    conversationId: String,
    message: String,
    onSuccess: (Message) -> Unit,
    onError: (String) -> Unit
) {
    CutiE.instance?.sendMessage(message, conversationId) { result ->
        result.fold(
            onSuccess = { onSuccess(it) },
            onFailure = { onError(it.message ?: "Failed to send message") }
        )
    } ?: onError("CutiE SDK is not initialized")
}
