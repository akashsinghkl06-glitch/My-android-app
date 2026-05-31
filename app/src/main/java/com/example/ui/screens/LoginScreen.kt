package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun LoginScreen(viewModel: AppViewModel) {
    val email by viewModel.formEmail.collectAsState()
    val password by viewModel.formPassword.collectAsState()
    val username by viewModel.formUsername.collectAsState()
    val isSignup by viewModel.isSignupMode.collectAsState()
    val error by viewModel.authError.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BentoBg),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
                .border(1.dp, Color(0xFF49454F).copy(alpha = 0.6f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Brand Branding
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Synergy Emblem",
                        tint = BentoSuccessGreen,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SYNERGY",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    text = "Secure Business Chat & Meetings",
                    color = StateMutedText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Subtitle indicator
                Text(
                    text = if (isSignup) "Initialize Operator Profile" else "Access Secure Workspace",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Input fields
                if (isSignup) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { viewModel.formUsername.value = it },
                        label = { Text("Display Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User", tint = SlateBrandTeal) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SlateBrandTeal,
                            unfocusedBorderColor = Color(0xFF49454F).copy(alpha = 0.8f),
                            focusedLabelColor = SlateBrandTeal,
                            unfocusedLabelColor = StateMutedText,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                            .padding(bottom = 12.dp)
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { viewModel.formEmail.value = it },
                    label = { Text("Business Email") },
                    leadingIcon = { Icon(Icons.Default.MailOutline, contentDescription = "Email", tint = SlateBrandTeal) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SlateBrandTeal,
                        unfocusedBorderColor = Color(0xFF49454F).copy(alpha = 0.8f),
                        focusedLabelColor = SlateBrandTeal,
                        unfocusedLabelColor = StateMutedText,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_input")
                        .padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { viewModel.formPassword.value = it },
                    label = { Text("Access Keyphrase") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Access", tint = SlateBrandTeal) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SlateBrandTeal,
                        unfocusedBorderColor = Color(0xFF49454F).copy(alpha = 0.8f),
                        focusedLabelColor = SlateBrandTeal,
                        unfocusedLabelColor = StateMutedText,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input")
                        .padding(bottom = 16.dp)
                )

                // Error Feedback Frame
                AnimatedVisibility(visible = error != null) {
                    error?.let { errMsg ->
                        Text(
                            text = errMsg,
                            color = SlateWarningRed,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                }

                // Auth submission action
                Button(
                    onClick = { viewModel.submitAuth() },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateBrandTeal),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_auth_button")
                ) {
                    Text(
                        text = if (isSignup) "Initialize & Sync" else "Login to Network",
                        color = Color(0xFF381E72),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Alt authentication trigger
                TextButton(
                    onClick = { viewModel.isSignupMode.value = !isSignup },
                    modifier = Modifier.testTag("auth_toggle_mode")
                ) {
                    Text(
                        text = if (isSignup) "Already initialized? Enter Access Key" else "Need enterprise registration? Join now",
                        color = SlateAccentBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Visual security label
                Text(
                    text = "🔒 Cryptographic AES-256 Symmetric Exchange Protocol Active",
                    color = StateMutedText.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
