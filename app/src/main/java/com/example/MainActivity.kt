package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CallScreenOverlay
import com.example.ui.screens.ChatDashboardScreen
import com.example.ui.screens.EncryptionBackupScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: AppViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                Box(modifier = Modifier.fillMaxSize()) {
                    // Navigate to current active screen
                    when (currentScreen) {
                        "LOGIN" -> LoginScreen(viewModel = viewModel)
                        "CHATS" -> ChatDashboardScreen(viewModel = viewModel)
                        "ADMIN" -> AdminDashboardScreen(viewModel = viewModel)
                        "ENCRYPTION" -> EncryptionBackupScreen(viewModel = viewModel)
                        else -> LoginScreen(viewModel = viewModel)
                    }

                    // Global Calling peer overlay window (can show on top of any dashboard stream)
                    CallScreenOverlay(viewModel = viewModel)
                }
            }
        }
    }
}
