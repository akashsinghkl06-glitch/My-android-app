package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val email: String,
    val avatarUrl: String,
    val status: String, // "ONLINE", "OFFLINE", "AWAY"
    val role: String,   // "ADMIN", "MEMBER"
    val isBanned: Boolean = false
)

@Entity(tableName = "workspaces")
data class WorkspaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String
)

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val workspaceId: String,
    val name: String,
    val isDirectMessage: Boolean,
    val description: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val channelId: String,
    val senderId: String,
    val senderName: String,
    val text: String,             // Encrypted string saved in DB
    val decryptedText: String,    // Cached decrypted string for E2EE display
    val timestamp: Long,
    val status: String,           // "SENT", "DELIVERED", "READ"
    val fileType: String?,        // null, "IMAGE", "VIDEO", "DOCUMENT", "AUDIO"
    val filePathOrUrl: String?,   // Simulated file sharing path
    val voiceDurationSec: Int = 0 // For voice messages
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey val id: String,
    val channelId: String,
    val callType: String,         // "AUDIO", "VIDEO"
    val isGroup: Boolean,
    val durationSec: Int,
    val timestamp: Long,
    val callerName: String
)
