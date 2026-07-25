package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AppBottomNavBar
import com.example.ui.components.TopHeaderBar
import com.example.ui.navigation.Screen
import com.example.ui.screens.AiChatAssistantScreen
import com.example.ui.screens.CallProtectionScreen
import com.example.ui.screens.CommunityDatabaseScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmergencyModeScreen
import com.example.ui.screens.KnowledgeHubScreen
import com.example.ui.screens.LinkScannerScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.QrScannerScreen
import com.example.ui.screens.ScreenshotAnalyzerScreen
import com.example.ui.screens.SmsScannerScreen
import com.example.ui.screens.UpiScannerScreen
import com.example.ui.theme.AIScamShieldTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIScamShieldTheme {
                val mainViewModel: MainViewModel = viewModel()
                val navController = rememberNavController()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

                val selectedLanguage by mainViewModel.selectedLanguage.collectAsState()
                val isSeniorMode by mainViewModel.isSeniorMode.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopHeaderBar(
                            currentLanguage = selectedLanguage,
                            onLanguageSelected = { mainViewModel.setLanguage(it) },
                            availableLanguages = mainViewModel.availableLanguages,
                            isSeniorMode = isSeniorMode,
                            onToggleSeniorMode = { mainViewModel.toggleSeniorMode() },
                            onEmergencyClick = {
                                navController.navigate(Screen.EmergencyMode.route)
                            }
                        )
                    },
                    bottomBar = {
                        AppBottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                navController.navigate(route) {
                                    popUpTo(Screen.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Dashboard.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Dashboard.route) {
                            DashboardScreen(
                                viewModel = mainViewModel,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }
                        composable(Screen.SmsScanner.route) {
                            SmsScannerScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.LinkScanner.route) {
                            LinkScannerScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.CallProtection.route) {
                            CallProtectionScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.UpiScanner.route) {
                            UpiScannerScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.QrScanner.route) {
                            QrScannerScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.ScreenshotAnalyzer.route) {
                            ScreenshotAnalyzerScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.KnowledgeHub.route) {
                            KnowledgeHubScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.EmergencyMode.route) {
                            EmergencyModeScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.AiChat.route) {
                            AiChatAssistantScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.CommunityDb.route) {
                            CommunityDatabaseScreen(viewModel = mainViewModel)
                        }
                        composable(Screen.Settings.route) {
                            ProfileSettingsScreen(viewModel = mainViewModel)
                        }
                    }
                }
            }
        }
    }
}
