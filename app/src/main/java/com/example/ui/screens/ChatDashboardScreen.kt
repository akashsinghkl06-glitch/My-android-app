package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.local.ChannelEntity
import com.example.data.local.MessageEntity
import com.example.data.local.WorkspaceEntity
import com.example.ui.AppViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDashboardScreen(viewModel: AppViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val username by viewModel.currentUsername.collectAsState()
    val workspaces by viewModel.workspaces.collectAsState()
    val currentWorkspaceId by viewModel.selectedWorkspaceId.collectAsState()
    val selectedChannelId by viewModel.selectedChannelId.collectAsState()
    val channels by viewModel.channels.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val inputMsg by viewModel.messageInputText.collectAsState()
    val searchInp by viewModel.searchQuery.collectAsState()

    // Dialog state
    val showAddChan by viewModel.showAddChannelDialog.collectAsState()
    val newChanName by viewModel.newChannelName.collectAsState()
    val newChanDesc by viewModel.newChannelDesc.collectAsState()
    val newChanIsDirect by viewModel.newChannelIsDirect.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Auto scroll down check
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SlateBg,
                modifier = Modifier.width(300.dp)
            ) {
                WorkspaceDrawerContent(viewModel = viewModel, onCloseDrawer = {
                    scope.launch { drawerState.close() }
                })
            }
        }
    ) {
        Scaffold(
            topBar = {
                // Dashboard Header
                val activeChan = channels.find { it.id == selectedChannelId }
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = activeChan?.name ?: "Conversations",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (activeChan != null && activeChan.description.isNotEmpty()) {
                                Text(
                                    text = activeChan.description,
                                    color = StateMutedText,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                        }
                    },
                    actions = {
                        // Call launcher
                        IconButton(onClick = { viewModel.initiateCall(isWithVideo = false) }) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = SlateBrandTeal)
                        }
                        IconButton(onClick = { viewModel.initiateCall(isWithVideo = true) }) {
                            Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = SlateBrandTeal)
                        }
                        IconButton(onClick = { viewModel.setScreen("ENCRYPTION") }) {
                            Icon(Icons.Default.Lock, contentDescription = "Security Status", tint = SlateAccentBlue)
                        }
                        IconButton(onClick = { viewModel.setScreen("ADMIN") }) {
                            Icon(Icons.Default.Dashboard, contentDescription = "Admin Area", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSidebar)
                )
            },
            bottomBar = {
                ChatInputToolbar(viewModel = viewModel)
            }
        ) { paddingVal ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingVal)
                    .background(SlateBg)
            ) {
                // Search field bar
                OutlinedTextField(
                    value = searchInp,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Search channel chats...", color = StateMutedText, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = StateMutedText) },
                    trailingIcon = {
                        if (searchInp.isNotEmpty()) {
                            IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = StateMutedText)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SlateCard,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = SlateSidebar,
                        unfocusedContainerColor = SlateSidebar
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                // Message Stream list
                if (messages.isEmpty() && searchInp.isEmpty()) {
                    val activeChan = channels.find { it.id == selectedChannelId }
                    WorkspaceBentoDashboard(
                        viewModel = viewModel,
                        activeChanName = activeChan?.name ?: "Operational Feed",
                        activeChanDesc = activeChan?.description ?: "Choose an organization room from the sidebar navigation sheet to establish an active encrypted connection link.",
                        onJoinMeetingsClick = { viewModel.initiateCall(isWithVideo = false) }
                    )
                } else if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.ChatBubbleOutline,
                                contentDescription = "Empty Logo",
                                tint = StateMutedText.copy(alpha = 0.4f),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No historical records matched target value.",
                                color = StateMutedText,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 32.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            ChatMessageCard(msg = msg, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    // Modal creation dialog
    if (showAddChan) {
        AlertDialog(
            onDismissRequest = { viewModel.showAddChannelDialog.value = false },
            containerColor = SlateSidebar,
            title = { Text("Create Workspace Entity", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newChanName,
                        onValueChange = { viewModel.newChannelName.value = it },
                        label = { Text("Room/Channel Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SlateBrandTeal,
                            unfocusedBorderColor = SlateCard
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = newChanDesc,
                        onValueChange = { viewModel.newChannelDesc.value = it },
                        label = { Text("Purpose & Description") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SlateBrandTeal,
                            unfocusedBorderColor = SlateCard
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = newChanIsDirect,
                            onCheckedChange = { viewModel.newChannelIsDirect.value = it },
                            colors = CheckboxDefaults.colors(checkedColor = SlateBrandTeal)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Direct Chat Session", color = Color.White, fontSize = 14.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.createChannel() },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateBrandTeal)
                ) {
                    Text("Initialize", color = SlateBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showAddChannelDialog.value = false }) {
                    Text("Discard", color = StateMutedText)
                }
            }
        )
    }
}

@Composable
fun WorkspaceDrawerContent(viewModel: AppViewModel, onCloseDrawer: () -> Unit) {
    val workspaces by viewModel.workspaces.collectAsState()
    val activeWorkspaceId by viewModel.selectedWorkspaceId.collectAsState()
    val channels by viewModel.channels.collectAsState()
    val activeChannelId by viewModel.selectedChannelId.collectAsState()
    val currentUserName by viewModel.currentUsername.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSidebar)
            .padding(16.dp)
    ) {
        // App identifier title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Icon(Icons.Default.Security, contentDescription = "Synergy Code", tint = SlateBrandTeal, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("SYNERGY NET", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
        }

        // Active Workspace selection
        Text(
            text = "WORKSPACES",
            color = StateMutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        workspaces.forEach { ws ->
            val isActive = ws.id == activeWorkspaceId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isActive) SlateBg else Color.Transparent)
                    .clickable {
                        viewModel.selectWorkspace(ws.id)
                        onCloseDrawer()
                    }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isActive) SlateBrandTeal else SlateCard),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ws.name.take(2).uppercase(),
                        color = if (isActive) SlateBg else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(ws.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(ws.description, color = StateMutedText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp), color = SlateCard)

        // Channels & Sessions list header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "COMMUNICATION CHANNELS",
                color = StateMutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = { viewModel.showAddChannelDialog.value = true },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Channel", tint = SlateBrandTeal, modifier = Modifier.size(18.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val (directs, groups) = channels.partition { it.isDirectMessage }

            item {
                Text("Channels", color = SlateAccentBlue, fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))
            }
            items(groups) { ch ->
                val isSel = ch.id == activeChannelId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) SlateBg.copy(alpha = 0.5f) else Color.Transparent)
                        .clickable {
                            viewModel.selectChannel(ch.id)
                            onCloseDrawer()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tag,
                        contentDescription = "Chan icon",
                        tint = if (isSel) SlateBrandTeal else StateMutedText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = ch.name.replace("# ", ""),
                        color = if (isSel) Color.White else StateMutedText,
                        fontSize = 13.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            item {
                Text("Secure Direct Chats", color = SlateAccentBlue, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
            }
            items(directs) { dm ->
                val isSel = dm.id == activeChannelId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) SlateBg.copy(alpha = 0.5f) else Color.Transparent)
                        .clickable {
                            viewModel.selectChannel(dm.id)
                            onCloseDrawer()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SlateSuccessGreen)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = dm.name.replace(" (Direct Chat)", ""),
                        color = if (isSel) Color.White else StateMutedText,
                        fontSize = 13.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // Foot profile card
        Divider(color = SlateCard, modifier = Modifier.padding(vertical = 12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SlateCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = "User Avatar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(currentUserName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("Role: Administrator", color = SlateBrandTeal, fontSize = 11.sp)
            }
            IconButton(onClick = { viewModel.logout() }) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Exit App", tint = SlateWarningRed)
            }
        }
    }
}

@Composable
fun ChatMessageCard(msg: MessageEntity, viewModel: AppViewModel) {
    val context = LocalContext.current
    val isMyMsg = msg.senderId == viewModel.currentUserId.collectAsState().value
    val textFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timestampFormatted = textFormatter.format(Date(msg.timestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isMyMsg) Arrangement.End else Arrangement.Start
    ) {
        if (!isMyMsg) {
            // User Avatar image placeholder
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SlateCard)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        model = if (msg.senderId == "usr_bot") "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe" else "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d"
                    ),
                    contentDescription = "User Headshot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        // Message content shell
        Column(
            horizontalAlignment = if (isMyMsg) Alignment.End else Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            if (!isMyMsg) {
                Text(
                    text = msg.senderName,
                    color = SlateAccentBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 2.dp, start = 4.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMyMsg) 16.dp else 4.dp,
                    bottomEnd = if (isMyMsg) 4.dp else 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isMyMsg) SlateCard else SlateSidebar
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Display files if any
                    if (msg.fileType != null) {
                        when (msg.fileType) {
                            "IMAGE" -> {
                                Image(
                                    painter = rememberAsyncImagePainter(model = msg.filePathOrUrl),
                                    contentDescription = "Shared visual snapshot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .padding(bottom = 8.dp)
                                )
                                Text(
                                    text = msg.decryptedText,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                            "AUDIO" -> {
                                VoicePlayableCard(msg = msg, viewModel = viewModel)
                            }
                            else -> {
                                // PDF / Document File block
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SlateBg)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { }
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.InsertDriveFile,
                                        contentDescription = "Document symbol",
                                        tint = SlateBrandTeal,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = msg.filePathOrUrl ?: "Specification_Log.pdf",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text("1.4 MB • Complete Decoupled Sync", color = StateMutedText, fontSize = 10.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = msg.decryptedText,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        // Plain Text message display
                        Text(
                            text = msg.decryptedText,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Message metadata & encryption tag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🔒 E2EE",
                            color = SlateBrandTeal.copy(alpha = 0.5f),
                            fontSize = 9.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = timestampFormatted,
                            color = StateMutedText,
                            fontSize = 10.sp
                        )
                        if (isMyMsg) {
                            Spacer(modifier = Modifier.width(4.dp))
                            val tickIcon = when (msg.status) {
                                "SENT" -> Icons.Default.Check
                                "DELIVERED" -> Icons.Default.DoneAll
                                else -> Icons.Default.DoneAll // READ
                            }
                            val tickColor = if (msg.status == "READ") SlateSuccessGreen else StateMutedText
                            Icon(
                                imageVector = tickIcon,
                                contentDescription = "Receipt Status",
                                tint = tickColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoicePlayableCard(msg: MessageEntity, viewModel: AppViewModel) {
    val activeVoiceId by viewModel.activeVoicePlaybackId.collectAsState()
    val progressMap by viewModel.voicePlaybackProgress.collectAsState()

    val isPlaying = activeVoiceId == msg.id
    val progress = progressMap[msg.id] ?: 0.0f
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateBg.copy(alpha = 0.6f))
            .padding(10.dp)
            .clip(RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Play button
        IconButton(
            onClick = { viewModel.toggleVoicePlayback(msg.id) },
            modifier = Modifier.background(SlateBrandTeal, CircleShape).size(36.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Voice player control",
                tint = SlateBg
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Audios wave timeline depiction
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Generate simulated visual wave lines
                val waveHeights = listOf(12, 18, 6, 22, 10, 16, 24, 14, 8, 20, 12, 18, 6, 4, 10, 22, 14)
                waveHeights.forEachIndexed { idx, heightVal ->
                    val waveProgress = idx.toFloat() / waveHeights.size
                    val colorFill = if (waveProgress < progress) SlateBrandTeal else StateMutedText
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(heightVal.dp)
                            .background(colorFill, RoundedCornerShape(2.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val remSeconds = if (progress > 0.0f) (msg.voiceDurationSec * (1.0f - progress)).toInt() else msg.voiceDurationSec
                Text("Voice clip • 0:${String.format("%02d", remSeconds)}", color = StateMutedText, fontSize = 10.sp)
                Text("Ready to decrypt", color = SlateBrandTeal, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun ChatInputToolbar(viewModel: AppViewModel) {
    val inputVal by viewModel.messageInputText.collectAsState()
    val isRecording by viewModel.isRecordingVoice.collectAsState()
    val recordDuration by viewModel.voiceRecordingDuration.collectAsState()

    var showMenu by remember { mutableStateOf(false) }

    Surface(
        color = SlateSidebar,
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column {
            // Files dynamic popup picker
            AnimatedVisibility(visible = showMenu) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    FileShareOptionItem(
                        icon = Icons.Default.Image,
                        label = "Render",
                        color = SlateBrandTeal,
                        onClick = {
                            viewModel.shareFile("IMAGE", "Product_Technical_Render_V3.png", "https://images.unsplash.com/photo-1581091226825-a6a2a5aee158")
                            showMenu = false
                        }
                    )
                    FileShareOptionItem(
                        icon = Icons.Default.InsertDriveFile,
                        label = "Proposal",
                        color = SlateAccentBlue,
                        onClick = {
                            viewModel.shareFile("DOCUMENT", "Sales_Acme_Integration_Specs.pdf", "Sales_Acme_Integration_Specs.pdf")
                            showMenu = false
                        }
                    )
                    FileShareOptionItem(
                        icon = Icons.Default.PlayCircle,
                        label = "Recording",
                        color = SlateSuccessGreen,
                        onClick = {
                            viewModel.shareFile("VIDEO", "Engineering_System_Live_Check.mp4", "Engineering_System_Live_Check.mp4")
                            showMenu = false
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showMenu = !showMenu }) {
                    Icon(
                        imageVector = if (showMenu) Icons.Default.Close else Icons.Default.AttachFile,
                        contentDescription = "Upload Panel Toggle",
                        tint = SlateBrandTeal
                    )
                }

                if (isRecording) {
                    // Recording live audio status bar replace input text
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(SlateBg, RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SlateWarningRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recording Voice: 0:${String.format("%02d", recordDuration)}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.cancelVoiceRecording() }) {
                            Text("Discard", color = SlateWarningRed, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { viewModel.stopAndSendVoiceRecording() },
                        modifier = Modifier.background(SlateBrandTeal, CircleShape)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Send recorded clip", tint = SlateBg)
                    }
                } else {
                    // Regular text typing mode
                    OutlinedTextField(
                        value = inputVal,
                        onValueChange = { viewModel.messageInputText.value = it },
                        placeholder = { Text("E2EE Encrypted messaging...", color = StateMutedText, fontSize = 13.sp) },
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SlateCard,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = SlateBg,
                            unfocusedContainerColor = SlateBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .testTag("chat_text_input")
                    )

                    if (inputVal.isBlank()) {
                        // Click to record audio
                        IconButton(
                            onClick = { viewModel.startVoiceRecording() },
                            modifier = Modifier.background(SlateCard, CircleShape)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Dictate note", tint = SlateBrandTeal)
                        }
                    } else {
                        // Click to submit text message
                        IconButton(
                            onClick = { viewModel.sendMessage() },
                            modifier = Modifier
                                .background(SlateBrandTeal, CircleShape)
                                .testTag("send_msg_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Transmit", tint = SlateBg)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileShareOptionItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .background(color.copy(alpha = 0.15f), CircleShape)
                .size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun WorkspaceBentoDashboard(
    viewModel: AppViewModel, 
    activeChanName: String, 
    activeChanDesc: String,
    onJoinMeetingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Channel Card (Large Bento Unit)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF49454F).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = BentoCard),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(BentoSuccessGreen, CircleShape)
                    )
                    Text(
                        text = "ACTIVE SECURE CHANNEL", 
                        color = BentoSuccessGreen, 
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Text(
                    text = activeChanName,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = if (activeChanDesc.isNotEmpty()) activeChanDesc else "Encrypted peer-to-peer workspace chat stream",
                    color = BentoLightText,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Avatar Row badge
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-8).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val colors = listOf(Color(0xFFD0BCFF), Color(0xFFCCC2DC), Color(0xFFEFB8C8))
                    val initials = listOf("JD", "AM", "RK")
                    initials.forEachIndexed { idx, initial ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(colors[idx % colors.size], CircleShape)
                                .border(2.dp, BentoCard, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial, 
                                color = Color(0xFF381E72), 
                                fontSize = 10.sp, 
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "+4 interactive peers connected",
                        color = BentoMutedText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Row containing Call (Join Meeting) and Security Status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick Call (Pill Lavender Card)
            Card(
                onClick = onJoinMeetingsClick,
                modifier = Modifier
                    .weight(1.2f)
                    .height(130.dp),
                colors = CardDefaults.cardColors(containerColor = BentoAccent),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam, 
                        contentDescription = "Join call", 
                        tint = Color(0xFF381E72),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Join Meeting", 
                        color = Color(0xFF381E72), 
                        fontSize = 12.sp, 
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Security Status (Dark subtle frame with mint green highlights)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
                    .border(1.dp, BentoSuccessGreen.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = BentoBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Security, 
                        contentDescription = "Secure status", 
                        tint = BentoSuccessGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "E2E Encrypted", 
                        color = BentoSuccessGreen, 
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Bottom row with File widget and Search workspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Recent file small block
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF332D41)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(BentoAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.InsertDriveFile, contentDescription = "Asset file", tint = BentoAccent, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = "Assets.pdf", 
                        color = Color.White, 
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Search pill small block
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF49454F).copy(alpha = 0.3f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = BentoLightText, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Search...", 
                        color = BentoLightText, 
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
