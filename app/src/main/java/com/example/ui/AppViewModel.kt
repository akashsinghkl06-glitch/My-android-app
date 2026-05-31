package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CallLogEntity
import com.example.data.local.ChannelEntity
import com.example.data.local.MessageEntity
import com.example.data.local.UserEntity
import com.example.data.local.WorkspaceEntity
import com.example.data.repository.WorkspaceRepository
import kotlinx.coroutines.Delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = WorkspaceRepository(
        database.userDao(),
        database.workspaceDao(),
        database.channelDao(),
        database.messageDao(),
        database.callLogDao()
    )

    // Navigation and Authentication State
    private val _currentScreen = MutableStateFlow("LOGIN") // "LOGIN", "CHATS", "ADMIN", "ENCRYPTION"
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _currentUserId = MutableStateFlow("usr_admin")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val _currentUsername = MutableStateFlow("Sarah Jenkins (You)")
    val currentUsername: StateFlow<String> = _currentUsername.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Login/Signup Form States
    val formEmail = MutableStateFlow("")
    val formPassword = MutableStateFlow("")
    val formUsername = MutableStateFlow("")
    val isSignupMode = MutableStateFlow(false)
    val authError = MutableStateFlow<String?>(null)

    // Workspace & Channel Selection
    private val _selectedWorkspaceId = MutableStateFlow("ws_corporate")
    val selectedWorkspaceId: StateFlow<String> = _selectedWorkspaceId.asStateFlow()

    private val _selectedChannelId = MutableStateFlow("ch_general")
    val selectedChannelId: StateFlow<String> = _selectedChannelId.asStateFlow()

    // Dialog & Flow States
    val showAddChannelDialog = MutableStateFlow(false)
    val newChannelName = MutableStateFlow("")
    val newChannelDesc = MutableStateFlow("")
    val newChannelIsDirect = MutableStateFlow(false)

    // Message input & Voice capture
    val messageInputText = MutableStateFlow("")
    val searchQuery = MutableStateFlow("")

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _voiceRecordingDuration = MutableStateFlow(0)
    val voiceRecordingDuration: StateFlow<Int> = _voiceRecordingDuration.asStateFlow()

    private var voiceTimerJob: Job? = null

    // Audio Playback representation
    private val _activeVoicePlaybackId = MutableStateFlow<String?>(null)
    val activeVoicePlaybackId: StateFlow<String?> = _activeVoicePlaybackId.asStateFlow()

    private val _voicePlaybackProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val voicePlaybackProgress: StateFlow<Map<String, Float>> = _voicePlaybackProgress.asStateFlow()

    // Calling status state machine
    private val _callState = MutableStateFlow("NONE") // "NONE", "OUTGOING", "INCOMING", "ACTIVE"
    val callState: StateFlow<String> = _callState.asStateFlow()

    private val _callType = MutableStateFlow("AUDIO") // "AUDIO", "VIDEO"
    val callType: StateFlow<String> = _callType.asStateFlow()

    private val _callParticipant = MutableStateFlow("Alex Rivera")
    val callParticipant: StateFlow<String> = _callParticipant.asStateFlow()

    private val _callDurationSec = MutableStateFlow(0)
    val callDurationSec: StateFlow<Int> = _callDurationSec.asStateFlow()

    val isCallMuted = MutableStateFlow(false)
    val isCallVideoEnabled = MutableStateFlow(true)
    val isCallScreenSharing = MutableStateFlow(false)

    private var callTimerJob: Job? = null

    // Cloud backup / Synchronization simulator state
    private val _syncState = MutableStateFlow("IDLE") // "IDLE", "SYNCING", "COMPLETED"
    val syncState: StateFlow<String> = _syncState.asStateFlow()

    private val _syncLogs = MutableStateFlow<List<String>>(emptyList())
    val syncLogs: StateFlow<List<String>> = _syncLogs.asStateFlow()

    // Room Database backed flow states
    val users: StateFlow<List<UserEntity>> = repository.users
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workspaces: StateFlow<List<WorkspaceEntity>> = repository.workspaces
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callLogs: StateFlow<List<CallLogEntity>> = repository.callLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live channel list based on selected workspace
    val channels: StateFlow<List<ChannelEntity>> = _selectedWorkspaceId
        .flatMapLatest { wsId -> repository.getChannels(wsId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active message stream sorted chronologically
    val messages: StateFlow<List<MessageEntity>> = combine(
        _selectedChannelId,
        searchQuery
    ) { chanId, query ->
        Pair(chanId, query)
    }.flatMapLatest { (chanId, query) ->
        if (query.isBlank()) {
            repository.getMessages(chanId)
        } else {
            repository.searchMessages(chanId, query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Seed the DB with gorgeous mock workspace data, channels and chats
            repository.seedDatabaseIfEmpty()
        }
    }

    // Screens navigation API
    fun setScreen(screen: String) {
        _currentScreen.value = screen
    }

    // Authentication Logic Simulation
    fun submitAuth() {
        viewModelScope.launch {
            val email = formEmail.value.trim()
            val password = formPassword.value.trim()
            val name = formUsername.value.trim()

            if (email.isBlank() || password.length < 4) {
                authError.value = "Please enter a valid business email and password (min 4 characters)"
                return@launch
            }

            if (isSignupMode.value) {
                if (name.isBlank()) {
                    authError.value = "Display Name cannot be empty"
                    return@launch
                }
                val newId = "usr_${System.currentTimeMillis()}"
                val avatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb"
                val user = UserEntity(newId, name, email, avatar, "ONLINE", "MEMBER")
                database.userDao().insertUser(user)
                _currentUserId.value = newId
                _currentUsername.value = "$name (You)"
            } else {
                // If log in, check if existing user matching username or create default Jenkins
                val matchUser = users.value.find { it.email.equals(email, ignoreCase = true) }
                if (matchUser != null) {
                    _currentUserId.value = matchUser.id
                    _currentUsername.value = "${matchUser.username} (You)"
                } else {
                    // Create beautiful Admin SARAH JENKINS default session to easily view admin options
                    val defaultAdmin = UserEntity(
                        "usr_admin", "Sarah Jenkins", "sarah.j@acme.com",
                        "https://images.unsplash.com/photo-1494790108377-be9c29b29330", "ONLINE", "ADMIN"
                    )
                    database.userDao().insertUser(defaultAdmin)
                    _currentUserId.value = "usr_admin"
                    _currentUsername.value = "Sarah Jenkins (You)"
                }
            }

            authError.value = null
            _isLoggedIn.value = true
            _currentScreen.value = "CHATS"
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        formEmail.value = ""
        formPassword.value = ""
        _currentScreen.value = "LOGIN"
    }

    // Workspace & Channel management
    fun selectWorkspace(workspaceId: String) {
        _selectedWorkspaceId.value = workspaceId
        viewModelScope.launch {
            // Pick the first available channel in this workspace
            repository.getChannels(workspaceId).firstOrNull()?.firstOrNull()?.let { firstChan ->
                _selectedChannelId.value = firstChan.id
            }
        }
    }

    fun selectChannel(channelId: String) {
        _selectedChannelId.value = channelId
    }

    fun createChannel() {
        val name = newChannelName.value.trim()
        val desc = newChannelDesc.value.trim()
        if (name.isNotBlank()) {
            viewModelScope.launch {
                val prefix = if (newChannelIsDirect.value) "" else "# "
                val formattedName = if (newChannelIsDirect.value) name else "$prefix${name.lowercase().replace(" ", "-")}"
                repository.addChannel(
                    _selectedWorkspaceId.value,
                    formattedName,
                    newChannelIsDirect.value,
                    desc.ifBlank { "Corporate coordination room" }
                )
                showAddChannelDialog.value = false
                newChannelName.value = ""
                newChannelDesc.value = ""
                newChannelIsDirect.value = false
            }
        }
    }

    // Send Message Operations (E2EE encryption layer handles insertion)
    fun sendMessage() {
        val text = messageInputText.value.trim()
        if (text.isNotBlank()) {
            viewModelScope.launch {
                messageInputText.value = ""
                val activeChanId = _selectedChannelId.value
                val senderId = _currentUserId.value
                val senderName = _currentUsername.value.replace(" (You)", "")
                
                // Save E2EE Encrypted Message via Repository
                repository.insertMessage(
                    channelId = activeChanId,
                    senderId = senderId,
                    senderName = senderName,
                    rawText = text
                )

                // Simulate delivery tracking statuses
                delay(800)
                messages.value.lastOrNull()?.let { last ->
                    repository.updateMessageStatus(last.id, "DELIVERED")
                    delay(1200)
                    repository.updateMessageStatus(last.id, "READ")
                }

                // AI Response simulation triggers if message is sent in General/Bot chat
                if (text.startsWith("@ai", ignoreCase = true) || activeChanId == "ch_general") {
                    simulateBotResponse(text)
                }
            }
        }
    }

    // Voice Message Recorder Simulator
    fun startVoiceRecording() {
        _isRecordingVoice.value = true
        _voiceRecordingDuration.value = 0
        voiceTimerJob = viewModelScope.launch {
            while (_isRecordingVoice.value) {
                delay(1000)
                _voiceRecordingDuration.value += 1
            }
        }
    }

    fun cancelVoiceRecording() {
        _isRecordingVoice.value = false
        voiceTimerJob?.cancel()
        _voiceRecordingDuration.value = 0
    }

    fun stopAndSendVoiceRecording() {
        _isRecordingVoice.value = false
        voiceTimerJob?.cancel()
        val duration = _voiceRecordingDuration.value
        if (duration > 0) {
            viewModelScope.launch {
                repository.insertMessage(
                    channelId = _selectedChannelId.value,
                    senderId = _currentUserId.value,
                    senderName = _currentUsername.value.replace(" (You)", ""),
                    rawText = "✦ Simulated Voice Message (${duration}s)",
                    fileType = "AUDIO",
                    filePathOrUrl = "synergy_voice_clip_${System.currentTimeMillis()}.amr",
                    voiceDurationSec = duration
                )
            }
        }
        _voiceRecordingDuration.value = 0
    }

    // Simulated Voice Playback Timeline
    fun toggleVoicePlayback(messageId: String) {
        if (_activeVoicePlaybackId.value == messageId) {
            _activeVoicePlaybackId.value = null
        } else {
            _activeVoicePlaybackId.value = messageId
            viewModelScope.launch {
                var progress = 0.0f
                while (_activeVoicePlaybackId.value == messageId && progress < 1.0f) {
                    delay(150)
                    progress += 0.05f
                    val currentProgressMap = _voicePlaybackProgress.value.toMutableMap()
                    currentProgressMap[messageId] = progress.coerceAtMost(1.0f)
                    _voicePlaybackProgress.value = currentProgressMap
                }
                if (_activeVoicePlaybackId.value == messageId) {
                    _activeVoicePlaybackId.value = null
                }
            }
        }
    }

    // Shared File Sharing Dispatcher
    fun shareFile(type: String, fileName: String, url: String) {
        viewModelScope.launch {
            val textSim = when (type) {
                "IMAGE" -> "Shared high-fidelity render capture: $fileName"
                "VIDEO" -> "Uploaded product walkthrough compilation: $fileName"
                else -> "Dispatched technical specifications log: $fileName"
            }
            repository.insertMessage(
                channelId = _selectedChannelId.value,
                senderId = _currentUserId.value,
                senderName = _currentUsername.value.replace(" (You)", ""),
                rawText = textSim,
                fileType = type,
                filePathOrUrl = url
            )
        }
    }

    // HD Voice & Video Peer Calling
    fun initiateCall(isWithVideo: Boolean) {
        // Pick an active workspace member (not you) to dial
        val participant = users.value.firstOrNull { it.id != _currentUserId.value }?.username ?: "Alex Rivera"
        _callParticipant.value = participant
        _callType.value = if (isWithVideo) "VIDEO" else "AUDIO"
        _callState.value = "OUTGOING"
        _callDurationSec.value = 0
        isCallScreenSharing.value = false

        viewModelScope.launch {
            // Outbound Ringing simulator (3s) before connection
            delay(3000)
            if (_callState.value == "OUTGOING") {
                _callState.value = "CONNECTED"
                startCallTimer()
            }
        }
    }

    fun receiveIncomingCall(caller: String, isVideo: Boolean) {
        _callParticipant.value = caller
        _callType.value = if (isVideo) "VIDEO" else "AUDIO"
        _callState.value = "INCOMING"
        _callDurationSec.value = 0
    }

    fun acceptCall() {
        _callState.value = "CONNECTED"
        startCallTimer()
    }

    fun hangupCall() {
        if (_callState.value == "CONNECTED") {
            val finalDuration = _callDurationSec.value
            val isVid = _callType.value == "VIDEO"
            viewModelScope.launch {
                repository.insertCallLog(
                    channelId = _selectedChannelId.value,
                    callType = _callType.value,
                    isGroup = false,
                    durationSec = finalDuration,
                    callerName = _callParticipant.value
                )
            }
        }
        _callState.value = "NONE"
        callTimerJob?.cancel()
        _callDurationSec.value = 0
    }

    private fun startCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (_callState.value == "CONNECTED") {
                delay(1000)
                _callDurationSec.value += 1
            }
        }
    }

    fun toggleScreenSharing() {
        isCallScreenSharing.value = !isCallScreenSharing.value
    }

    // Administrative User Rules Controller
    fun changeMemberRole(userId: String, currentRole: String) {
        viewModelScope.launch {
            val nextRole = if (currentRole == "ADMIN") "MEMBER" else "ADMIN"
            repository.updateUserRole(userId, nextRole)
        }
    }

    fun toggleMemberBan(userId: String, isBanned: Boolean) {
        viewModelScope.launch {
            repository.updateUserBanStatus(userId, !isBanned)
        }
    }

    // Cryptographic Cloud Sync Simulation
    fun triggerCloudSynchronization() {
        _syncState.value = "SYNCING"
        _syncLogs.value = emptyList()

        viewModelScope.launch {
            val simulatedSteps = listOf(
                "Establishing secure TLS workspace link...",
                "Pinging local state database logs (Room persistence size: ~1.2MB)...",
                "Assembling cryptographic message handshake chains...",
                "Uploading verified hash proofs to Acme Enterprise Cloud Backup...",
                "Decryption schema checked: 256-bit AES symmetric keys matched.",
                "E2EE Workspace synchronization completed successfully."
            )

            for (log in simulatedSteps) {
                delay(600)
                _syncLogs.value = _syncLogs.value + log
            }
            _syncState.value = "COMPLETED"
            delay(1500)
            _syncState.value = "IDLE"
        }
    }

    // Simulated Automated Responses
    private fun simulateBotResponse(userMsg: String) {
        viewModelScope.launch {
            delay(1500)
            val answer = when {
                userMsg.contains("hello", ignoreCase = true) || userMsg.contains("hi", ignoreCase = true) -> {
                    "Hello! I am the Acme Cybersecurity system robot. Your channel feed is fully encrypted."
                }
                userMsg.contains("status", ignoreCase = true) -> {
                    "System Status: ONLINE. Cryptographic handshakes: verified. Workspace database backup up-to-date."
                }
                userMsg.contains("call", ignoreCase = true) -> {
                    "HD Call metrics: 0% packet loss. Encrypted voice and video frames initialized."
                }
                else -> {
                    "Workspace Security Daemon verified message hash. Cryptographic token is secure and fully local."
                }
            }
            repository.insertMessage(
                channelId = _selectedChannelId.value,
                senderId = "usr_bot",
                senderName = "AI Security Butler",
                rawText = answer
            )
        }
    }
}
