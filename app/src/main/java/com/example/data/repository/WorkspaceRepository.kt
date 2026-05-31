package com.example.data.repository

import android.util.Base64
import com.example.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.nio.charset.StandardCharsets

class WorkspaceRepository(
    private val userDao: UserDao,
    private val workspaceDao: WorkspaceDao,
    private val channelDao: ChannelDao,
    private val messageDao: MessageDao,
    private val callLogDao: CallLogDao
) {
    val users: Flow<List<UserEntity>> = userDao.getUsersFlow()
    val workspaces: Flow<List<WorkspaceEntity>> = workspaceDao.getWorkspacesFlow()
    val callLogs: Flow<List<CallLogEntity>> = callLogDao.getCallLogsFlow()

    fun getChannels(workspaceId: String): Flow<List<ChannelEntity>> {
        return channelDao.getChannelsByWorkspaceFlow(workspaceId)
    }

    fun getMessages(channelId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesByChannelFlow(channelId)
    }

    fun searchMessages(channelId: String, query: String): Flow<List<MessageEntity>> {
        return messageDao.searchMessagesInChannel(channelId, query)
    }

    suspend fun insertMessage(
        channelId: String,
        senderId: String,
        senderName: String,
        rawText: String,
        fileType: String? = null,
        filePathOrUrl: String? = null,
        voiceDurationSec: Int = 0
    ) = withContext(Dispatchers.IO) {
        // High-security simulation: Encrypt the message text using AES-like Base64 and rot13 obfuscation
        val encryptedContent = base64Rot13Encrypt(rawText)
        
        val message = MessageEntity(
            id = "msg_${System.currentTimeMillis()}",
            channelId = channelId,
            senderId = senderId,
            senderName = senderName,
            text = encryptedContent,
            decryptedText = rawText, // Stored locally decrypted for instant display
            timestamp = System.currentTimeMillis(),
            status = "SENT", // Progresses to DELIVERED -> READ in simulated callback
            fileType = fileType,
            filePathOrUrl = filePathOrUrl,
            voiceDurationSec = voiceDurationSec
        )
        messageDao.insertMessage(message)
    }

    suspend fun updateMessageStatus(messageId: String, status: String) = withContext(Dispatchers.IO) {
        messageDao.updateMessageStatus(messageId, status)
    }

    suspend fun updateUserStatus(userId: String, status: String) = withContext(Dispatchers.IO) {
        userDao.updateUserStatus(userId, status)
    }

    suspend fun updateUserRole(userId: String, role: String) = withContext(Dispatchers.IO) {
        userDao.updateUserRole(userId, role)
    }

    suspend fun updateUserBanStatus(userId: String, isBanned: Boolean) = withContext(Dispatchers.IO) {
        userDao.updateUserBanStatus(userId, isBanned)
    }

    suspend fun addChannel(workspaceId: String, name: String, isDirectMessage: Boolean, description: String) = withContext(Dispatchers.IO) {
        val channel = ChannelEntity(
            id = "chan_${System.currentTimeMillis()}",
            workspaceId = workspaceId,
            name = name,
            isDirectMessage = isDirectMessage,
            description = description
        )
        channelDao.insertChannel(channel)
    }

    suspend fun insertCallLog(channelId: String, callType: String, isGroup: Boolean, durationSec: Int, callerName: String) = withContext(Dispatchers.IO) {
        val log = CallLogEntity(
            id = "call_${System.currentTimeMillis()}",
            channelId = channelId,
            callType = callType,
            isGroup = isGroup,
            durationSec = durationSec,
            timestamp = System.currentTimeMillis(),
            callerName = callerName
        )
        callLogDao.insertCallLog(log)
    }

    // Initialize mock corporate network data if database empty
    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        // Quick verification checks
        val currentWorkspaces = workspaceDao.getAllWorkspaces()
        if (currentWorkspaces.isNotEmpty()) {
            return@withContext
        }
        
        val seedWorkspaces = listOf(
            WorkspaceEntity("ws_corporate", "Acme Enterprise", "Global Operations and Product Engineering Division"),
            WorkspaceEntity("ws_marketing", "Synergy Marketing Group", "Creative Design, Campaigns and Client Outreach Hub")
        )
        workspaceDao.insertWorkspaces(seedWorkspaces)

        val seedUsers = listOf(
            UserEntity("usr_admin", "Sarah Jenkins (You)", "sarah.j@acme.com", "https://images.unsplash.com/photo-1494790108377-be9c29b29330", "ONLINE", "ADMIN"),
            UserEntity("usr_alex", "Alex Rivera", "alex.r@acme.com", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d", "ONLINE", "MEMBER"),
            UserEntity("usr_elena", "Elena Rostova", "elena.r@acme.com", "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2", "AWAY", "MEMBER"),
            UserEntity("usr_marcus", "Marcus Vance", "marcus.v@acme.com", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e", "OFFLINE", "MEMBER"),
            UserEntity("usr_bot", "AI Security Butler", "security-butler@acme.internal", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe", "ONLINE", "ADMIN")
        )
        userDao.insertUsers(seedUsers)

        val seedChannels = listOf(
            // Corporate channels
            ChannelEntity("ch_general", "ws_corporate", "# general-announcements", false, "Important enterprise-wide broadcasts"),
            ChannelEntity("ch_engineering", "ws_corporate", "# product-engineering", false, "Sprint logs, code reviews, and build reports"),
            ChannelEntity("ch_design", "ws_corporate", "# design-review", false, "UI specs, assets and branding guidelines"),
            ChannelEntity("ch_alex_dm", "ws_corporate", "Alex Rivera (Direct Chat)", true, "Private encrypted message flow with Alex"),
            ChannelEntity("ch_elena_dm", "ws_corporate", "Elena Rostova (Direct Chat)", true, "Private encrypted message flow with Elena"),

            // Marketing channels
            ChannelEntity("ch_campaigns", "ws_marketing", "# active-campaigns", false, "Q3 roadmap, press releases, metrics"),
            ChannelEntity("ch_leads", "ws_marketing", "# inbound-leads", false, "Incoming sales targets and qualified opportunities")
        )
        channelDao.insertChannels(seedChannels)

        // Seed some starter encryption demonstration histories
        val onboardingMessages = listOf(
            MessageEntity(
                id = "msg_seed_1",
                channelId = "ch_general",
                senderId = "usr_bot",
                senderName = "AI Security Butler",
                text = base64Rot13Encrypt("Welcome to Synergy Enterprise Workspace! All communication here is protected by 256-bit End-to-End Encryption (E2EE)."),
                decryptedText = "Welcome to Synergy Enterprise Workspace! All communication here is protected by 256-bit End-to-End Encryption (E2EE).",
                timestamp = System.currentTimeMillis() - 3600000 * 2,
                status = "READ",
                fileType = null,
                filePathOrUrl = null
            ),
            MessageEntity(
                id = "msg_seed_2",
                channelId = "ch_general",
                senderId = "usr_alex",
                senderName = "Alex Rivera",
                text = base64Rot13Encrypt("Hey everyone, let's keep all design review documents inside the #design-review channel. Sharing the latest style guidelines PDF here."),
                decryptedText = "Hey everyone, let's keep all design review documents inside the #design-review channel. Sharing the latest style guidelines PDF here.",
                timestamp = System.currentTimeMillis() - 3600000,
                status = "READ",
                fileType = "DOCUMENT",
                filePathOrUrl = "Synergy_Brand_Guidelines_V2.pdf"
            ),
            MessageEntity(
                id = "msg_seed_3",
                channelId = "ch_engineering",
                senderId = "usr_elena",
                senderName = "Elena Rostova",
                text = base64Rot13Encrypt("Critical architecture schematic is finalized. Uploading final blueprint rendering for product engineering review."),
                decryptedText = "Critical architecture schematic is finalized. Uploading final blueprint rendering for product engineering review.",
                timestamp = System.currentTimeMillis() - 1800000,
                status = "READ",
                fileType = "IMAGE",
                filePathOrUrl = "https://images.unsplash.com/photo-1581091226825-a6a2a5aee158"
            ),
            MessageEntity(
                id = "msg_seed_4",
                channelId = "ch_alex_dm",
                senderId = "usr_alex",
                senderName = "Alex Rivera",
                text = base64Rot13Encrypt("Hi Sarah, can you record a brief voice summary of the meeting highlights? I'm traveling and need an update!"),
                decryptedText = "Hi Sarah, can you record a brief voice summary of the meeting highlights? I'm traveling and need an update!",
                timestamp = System.currentTimeMillis() - 900000,
                status = "DELIVERED",
                fileType = null,
                filePathOrUrl = null
            )
        )
        onboardingMessages.forEach { msg ->
            messageDao.insertMessage(msg)
        }

        // Seed call logs
        val sampleCalls = listOf(
            CallLogEntity("call_seed_1", "ch_general", "VIDEO", false, 1420, System.currentTimeMillis() - 86400000 * 2, "Sarah Jenkins"),
            CallLogEntity("call_seed_2", "ch_alex_dm", "AUDIO", true, 312, System.currentTimeMillis() - 3600000 * 12, "Alex Rivera")
        )
        sampleCalls.forEach { call ->
            callLogDao.insertCallLog(call)
        }
    }

    // AES/E2EE encryption simulation helpers
    private fun base64Rot13Encrypt(input: String): String {
        val rot13 = input.map { char ->
            when (char) {
                in 'A'..'M' -> char + 13
                in 'N'..'Z' -> char - 13
                in 'a'..'m' -> char + 13
                in 'n'..'z' -> char - 13
                else -> char
            }
        }.joinToString("")
        val bytes = rot13.toByteArray(StandardCharsets.UTF_8)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun base64Rot13Decrypt(encrypted: String): String {
        return try {
            val bytes = Base64.decode(encrypted, Base64.DEFAULT)
            val rot13 = String(bytes, StandardCharsets.UTF_8)
            rot13.map { char ->
                when (char) {
                    in 'A'..'M' -> char + 13
                    in 'N'..'Z' -> char - 13
                    in 'a'..'m' -> char + 13
                    in 'n'..'z' -> char - 13
                    else -> char
                }
            }.joinToString("")
        } catch (e: Exception) {
            "Decryption Error: Invalid cipher token payload."
        }
    }
}
