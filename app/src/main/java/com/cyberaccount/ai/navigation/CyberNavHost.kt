package com.cyberaccount.ai.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cyberaccount.ai.ui.components.HackerBottomNavigation
import com.cyberaccount.ai.ui.components.HackerHeader
import com.cyberaccount.ai.ui.screens.DashboardScreen
import com.cyberaccount.ai.ui.screens.HistoryScreen
import com.cyberaccount.ai.ui.screens.LiveWorkflowScreen
import com.cyberaccount.ai.ui.screens.ManualOtpScreen
import com.cyberaccount.ai.ui.screens.SettingsScreen
import com.cyberaccount.ai.ui.screens.WebsiteRegistrationScreen
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.viewmodel.DashboardViewModel
import com.cyberaccount.ai.viewmodel.LiveWorkflowViewModel
import com.cyberaccount.ai.viewmodel.OtpViewModel
import com.cyberaccount.ai.viewmodel.SettingsViewModel
import com.cyberaccount.ai.viewmodel.WebsiteViewModel

@Composable
fun CyberNavHost(
    dashboardViewModel: DashboardViewModel,
    websiteViewModel: WebsiteViewModel,
    otpViewModel: OtpViewModel,
    liveWorkflowViewModel: LiveWorkflowViewModel,
    settingsViewModel: SettingsViewModel,
    onRequestNotificationPermission: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val dashState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val websiteState by websiteViewModel.uiState.collectAsStateWithLifecycle()
    val otpState by otpViewModel.uiState.collectAsStateWithLifecycle()
    val liveState by liveWorkflowViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    val navigateTo: (CyberRoute) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CyberColors.Background,
        topBar = {
            HackerHeader(
                connectionLabel = dashState.firebaseStatusLabel,
                isConnected = dashState.isFirebaseConnected,
                isDemoMode = dashState.isDemoMode
            )
        },
        bottomBar = {
            HackerBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = navigateTo
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CyberRoute.HOME.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(CyberRoute.HOME.route) {
                DashboardScreen(
                    uiState = dashState,
                    onNavigate = navigateTo,
                    onStartWorkflow = dashboardViewModel::triggerWorkflow,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onScrollToTopReset = { navigateTo(CyberRoute.HOME) }
                )
            }
            composable(CyberRoute.WEBSITE.route) {
                WebsiteRegistrationScreen(
                    uiState = websiteState,
                    onUrlChange = websiteViewModel::onUrlChanged,
                    onSelectHost = websiteViewModel::selectIntegration,
                    onValidateUrl = websiteViewModel::validateUrl,
                    onStartRegistration = {
                        websiteViewModel.startRegistrationWorkflow()
                        navigateTo(CyberRoute.AUTOMATION)
                    },
                    onBackToMenu = { navigateTo(CyberRoute.HOME) }
                )
            }
            composable(CyberRoute.AUTOMATION.route) {
                LiveWorkflowScreen(
                    uiState = liveState,
                    isDemoMode = dashState.isDemoMode,
                    onLaunchWorkflow = liveWorkflowViewModel::launchWorkflow,
                    onCancelWorkflow = liveWorkflowViewModel::abortWorkflow,
                    onOpenManualOtp = { navigateTo(CyberRoute.MANUAL_OTP) },
                    onBackToMenu = { navigateTo(CyberRoute.HOME) }
                )
            }
            composable(CyberRoute.MANUAL_OTP.route) {
                ManualOtpScreen(
                    uiState = otpState,
                    onOtpChange = otpViewModel::onOtpChanged,
                    onVerify = otpViewModel::submitOtp,
                    onCancel = {
                        otpViewModel.cancelOtp()
                        navigateTo(CyberRoute.HOME)
                    },
                    onBackToMenu = { navigateTo(CyberRoute.HOME) }
                )
            }
            composable(CyberRoute.HISTORY.route) {
                HistoryScreen(
                    logs = dashState.activityLogs,
                    notifications = dashState.notifications,
                    isDemoMode = dashState.isDemoMode,
                    onBackToMenu = { navigateTo(CyberRoute.HOME) }
                )
            }
            composable(CyberRoute.SETTINGS.route) {
                SettingsScreen(
                    uiState = settingsState,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onSendTestNotification = settingsViewModel::triggerTestNotification,
                    onToggleDemoMode = settingsViewModel::setDemoMode,
                    onClearHistory = settingsViewModel::clearLocalHistory,
                    onBackToMenu = { navigateTo(CyberRoute.HOME) }
                )
            }
        }
    }
}
