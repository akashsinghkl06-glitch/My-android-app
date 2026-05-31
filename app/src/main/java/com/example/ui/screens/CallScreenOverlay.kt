package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun CallScreenOverlay(viewModel: AppViewModel) {
    val callState by viewModel.callState.collectAsState()
    val callType by viewModel.callType.collectAsState()
    val participant by viewModel.callParticipant.collectAsState()
    val durationSec by viewModel.callDurationSec.collectAsState()
    val isMuted by viewModel.isCallMuted.collectAsState()
    val isVideoEnabled by viewModel.isCallVideoEnabled.collectAsState()
    val isScreenSharing by viewModel.isCallScreenSharing.collectAsState()

    if (callState == "NONE") return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020617)) // Pitch black backdrop
    ) {
        if (callState == "CONNECTED") {
            // Connected peer-to-peer active layouts
            if (callType == "VIDEO") {
                // Show grid system for active video call
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (isScreenSharing) {
                            // Active desktop screen share simulation projection
                            ScreenSharePresentationView()
                        } else {
                            // Render active peer video snapshot image
                            Image(
                                painter = rememberAsyncImagePainter(model = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d"),
                                contentDescription = "Active video frame feed",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Peer status tag
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.5f),
                            modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(6.dp).background(SlateSuccessGreen, CircleShape))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$participant ${if (isScreenSharing) "(Presenting Screen)" else ""}",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Bottom Pip grid for local user video preview
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(SlateBg)
                    ) {
                        if (isVideoEnabled) {
                            Image(
                                painter = rememberAsyncImagePainter(model = "https://images.unsplash.com/photo-1494790108377-be9c29b29330"),
                                contentDescription = "Your feed preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize().background(SlateSidebar),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.VideocamOff, contentDescription = "Webcam off", tint = StateMutedText, modifier = Modifier.size(36.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Your video is paused", color = StateMutedText, fontSize = 12.sp)
                                }
                            }
                        }

                        // Local status tag
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.5f),
                            modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
                        ) {
                            Text(
                                text = "Your Camera Preview",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            } else {
                // Audio call layout - Centered avatars with wave animation
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .border(4.dp, SlateBrandTeal, CircleShape)
                            .background(SlateSidebar),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(model = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d"),
                            contentDescription = "Contact avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = participant,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "🔒 Secured E2EE Vocal Connection",
                        color = SlateBrandTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Call Duration Ticker floating indicator
            Text(
                text = formatCallDuration(durationSec),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 40.dp),
                textAlign = TextAlign.Center
            )
        } else {
            // Dialing OUTGOING or INCOMING screens
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(60.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(SlateCard),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Avatar", tint = Color.White, modifier = Modifier.size(56.dp))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = participant,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (callState == "OUTGOING") "INITIATING SECURE HD ${callType} CALL..." else "INCOMING SECURE HANDSHAKE LINK...",
                        color = SlateBrandTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                if (callState == "INCOMING") {
                    // Incoming call slides/controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 60.dp, start = 32.dp, end = 32.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Accept Green Button
                        IconButton(
                            onClick = { viewModel.acceptCall() },
                            modifier = Modifier
                                .size(64.dp)
                                .background(SlateSuccessGreen, CircleShape)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = "Accept Link", tint = SlateBg)
                        }

                        // Decline Red Button
                        IconButton(
                            onClick = { viewModel.hangupCall() },
                            modifier = Modifier
                                .size(64.dp)
                                .background(SlateWarningRed, CircleShape)
                        ) {
                            Icon(Icons.Default.CallEnd, contentDescription = "Decline Link", tint = Color.White)
                        }
                    }
                } else {
                    // Outgoing call controls (Only HangUp)
                    IconButton(
                        onClick = { viewModel.hangupCall() },
                        modifier = Modifier
                            .padding(bottom = 80.dp)
                            .size(64.dp)
                            .background(SlateWarningRed, CircleShape)
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "Cancel Outbound Request", tint = Color.White)
                    }
                }
            }
        }

        // Active control tray (Only visible when connected)
        if (callState == "CONNECTED") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 32.dp, start = 24.dp, end = 24.dp)
                    .background(SlateSidebar.copy(alpha = 0.9f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mic toggle
                IconButton(
                    onClick = { viewModel.isCallMuted.value = !isMuted },
                    modifier = Modifier
                        .size(48.dp)
                        .background(if (isMuted) SlateWarningRed else SlateCard, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute Microphone",
                        tint = Color.White
                    )
                }

                // Video toggle (Webcam)
                if (callType == "VIDEO") {
                    IconButton(
                        onClick = { viewModel.isCallVideoEnabled.value = !isVideoEnabled },
                        modifier = Modifier
                            .size(48.dp)
                            .background(if (!isVideoEnabled) SlateWarningRed else SlateCard, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = "Pause Camera Stream",
                            tint = Color.White
                        )
                    }

                    // Screen share toggle
                    IconButton(
                        onClick = { viewModel.toggleScreenSharing() },
                        modifier = Modifier
                            .size(48.dp)
                            .background(if (isScreenSharing) SlateBrandTeal else SlateCard, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenShare,
                            contentDescription = "Screen Project",
                            tint = if (isScreenSharing) SlateBg else Color.White
                        )
                    }
                }

                // RED HANG UP BUTTON
                IconButton(
                    onClick = { viewModel.hangupCall() },
                    modifier = Modifier
                        .size(56.dp)
                        .background(SlateWarningRed, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "Disconnect Call Connection",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenSharePresentationView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateSidebar),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(Icons.Default.Tv, contentDescription = "Monitor Projection", tint = SlateBrandTeal, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Simulating Desktop Screen Projection Stream",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sharing engineering-specs.pdf • Resolution: 1080p Ultra HD",
                color = StateMutedText,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

fun formatCallDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "00:${String.format("%02d", mins)}:${String.format("%02d", secs)}"
}
