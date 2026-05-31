package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: AppViewModel) {
    val users by viewModel.users.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val callLogs by viewModel.callLogs.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enterprise Management Engine", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.setScreen("CHATS") },
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Chats", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSidebar)
            )
        }
    ) { paddingVal ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVal)
                .background(SlateBg)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Metrics summary banner grid
            item {
                Text(
                    text = "VITAL HARDWARE & DATABASE TELEMETRY",
                    color = StateMutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricWidget(
                        icon = Icons.Default.VerifiedUser,
                        color = SlateBrandTeal,
                        title = "Users Active",
                        value = "${users.size}"
                    )
                    MetricWidget(
                        icon = Icons.Default.Lock,
                        color = SlateAccentBlue,
                        title = "Encrypted DB",
                        value = "AES-256"
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricWidget(
                        icon = Icons.Default.ContactPhone,
                        color = SlateSuccessGreen,
                        title = "Call Connections",
                        value = "${callLogs.size}"
                    )
                    MetricWidget(
                        icon = Icons.Default.Storage,
                        color = SlateWarningRed,
                        title = "Storage",
                        value = "1.2 MB"
                    )
                }
            }

            // User Management Table Listing
            item {
                Text(
                    text = "ORG USER MATRIX & SECURITY RULES",
                    color = StateMutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            items(users, key = { it.id }) { member ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF49454F).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = SlateSidebar),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = member.username,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (member.isBanned) {
                                    Box(
                                        modifier = Modifier
                                            .background(SlateWarningRed, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("BANNED", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(text = member.email, color = StateMutedText, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Action buttons group
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.changeMemberRole(member.id, member.role) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (member.role == "ADMIN") SlateBrandTeal else SlateCard
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = "Role: ${member.role}",
                                        color = if (member.role == "ADMIN") Color(0xFF381E72) else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (member.id != viewModel.currentUserId.collectAsState().value) {
                                    Button(
                                        onClick = { viewModel.toggleMemberBan(member.id, member.isBanned) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (member.isBanned) SlateSuccessGreen else SlateWarningRed
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(
                                            text = if (member.isBanned) "Revoke Ban" else "Settle Ban",
                                            color = if (member.isBanned) Color(0xFF381E72) else Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Connected status symbol
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (member.isBanned) SlateWarningRed else if (member.status == "ONLINE") SlateSuccessGreen else StateMutedText)
                        )
                    }
                }
            }

            // Historical Audit call logs tracking
            item {
                Text(
                    text = "RECENT SECURE CHANNELS CALL REGISTER",
                    color = StateMutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
                )
            }

            if (callLogs.isEmpty()) {
                item {
                    Text(
                        text = "No unified voice/video linkages stored locally.",
                        color = StateMutedText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            } else {
                items(callLogs) { log ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF49454F).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = SlateSidebar),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(SlateBrandTeal.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (log.callType == "VIDEO") Icons.Default.Videocam else Icons.Default.Call,
                                        contentDescription = "Logging indicator",
                                        tint = SlateBrandTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Peer: ${log.callerName}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("E2EE ${log.callType} connection", color = StateMutedText, fontSize = 11.sp)
                                }
                            }
                            Text(
                                text = "${log.durationSec}s",
                                color = SlateAccentBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.MetricWidget(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, title: String, value: String) {
    Card(
        modifier = Modifier
            .weight(1f)
            .border(1.dp, Color(0xFF49454F).copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = SlateSidebar),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, color = StateMutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
