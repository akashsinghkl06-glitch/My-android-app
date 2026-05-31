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
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncryptionBackupScreen(viewModel: AppViewModel) {
    val syncState by viewModel.syncState.collectAsState()
    val logs by viewModel.syncLogs.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("E2EE & Cloud Synchronizer", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.setScreen("CHATS") },
                        modifier = Modifier.testTag("encryption_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSidebar)
            )
        }
    ) { paddingVal ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateBg)
                .padding(paddingVal)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Security Badges Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF49454F).copy(alpha = 0.5f), RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateSidebar),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Active lock", tint = SlateBrandTeal, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Acme Crypto Engine Active", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "All workspace database parameters and vocal peer packages are ciphered with a SHA-256 local certificate. Backups are decentralized and zero-knowledge.",
                        color = StateMutedText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Symmetric keys configuration
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF49454F).copy(alpha = 0.5f), RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateSidebar),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("ACTIVE ENCRYPTION PARAMETERS", color = SlateBrandTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    KeyParameterRow(label = "Protocol Scheme", value = "Symmetric Galois/Counter Mode (AES-GCM)")
                    KeyParameterRow(label = "Master Key length", value = "256-bit entropy blocks")
                    KeyParameterRow(label = "Database Cipher", value = "SQLCipher Room Engine")
                    KeyParameterRow(label = "Handshake Signature", value = "RSA-4096 / Curve25519 DH")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sync controls
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF49454F).copy(alpha = 0.5f), RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateSidebar),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cloud Synchronization", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Last backup: Just now (Secure)", color = StateMutedText, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.CloudQueue, contentDescription = "Cloud logo", tint = SlateBrandTeal)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (syncState == "SYNCING") {
                        CircularProgressIndicator(color = SlateBrandTeal)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Synchronizing files...", color = Color.White, fontSize = 13.sp)
                    } else {
                        Button(
                            onClick = { viewModel.triggerCloudSynchronization() },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateBrandTeal),
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = "Sync", tint = Color(0xFF381E72))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Synchronize Local Cache Now", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                        }
                    }

                    // Progress logs display
                    AnimatedVisibility(visible = logs.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                                .background(SlateBg, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text("TRANSMISSION SECURITY LOGS", color = StateMutedText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier.height(120.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(logs) { log ->
                                    Text(
                                        text = "⚡ $log",
                                        color = SlateSuccessGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyParameterRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.VpnKey, contentDescription = "Key parameter", tint = StateMutedText, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = StateMutedText, fontSize = 12.sp)
        }
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
