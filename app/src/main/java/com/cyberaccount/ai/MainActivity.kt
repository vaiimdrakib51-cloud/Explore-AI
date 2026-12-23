package com.cyberaccount.ai

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.cyberaccount.ai.navigation.CyberNavHost
import com.cyberaccount.ai.ui.theme.CyberAccountAiTheme
import com.cyberaccount.ai.viewmodel.DashboardViewModel
import com.cyberaccount.ai.viewmodel.LiveWorkflowViewModel
import com.cyberaccount.ai.viewmodel.OtpViewModel
import com.cyberaccount.ai.viewmodel.SettingsViewModel
import com.cyberaccount.ai.viewmodel.WebsiteViewModel

class MainActivity : ComponentActivity() {

    private val app by lazy { application as CyberAccountApp }

    private val dashboardViewModel: DashboardViewModel by viewModels { app.viewModelFactory }
    private val websiteViewModel: WebsiteViewModel by viewModels { app.viewModelFactory }
    private val otpViewModel: OtpViewModel by viewModels { app.viewModelFactory }
    private val liveWorkflowViewModel: LiveWorkflowViewModel by viewModels { app.viewModelFactory }
    private val settingsViewModel: SettingsViewModel by viewModels { app.viewModelFactory }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        dashboardViewModel.refreshNotificationPermission()
        settingsViewModel.refreshNotificationStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF050805.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF050805.toInt())
        )

        requestNotificationPermissionIfNeeded()

        setContent {
            CyberAccountAiTheme {
                CyberNavHost(
                    dashboardViewModel = dashboardViewModel,
                    websiteViewModel = websiteViewModel,
                    otpViewModel = otpViewModel,
                    liveWorkflowViewModel = liveWorkflowViewModel,
                    settingsViewModel = settingsViewModel,
                    onRequestNotificationPermission = ::requestOrOpenNotificationSettings
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        dashboardViewModel.refreshNotificationPermission()
        settingsViewModel.refreshNotificationStatus()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !app.notificationManager.hasNotificationPermission()
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun requestOrOpenNotificationSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !app.notificationManager.hasNotificationPermission()
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!app.notificationManager.areSystemNotificationsEnabled()) {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            }
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", packageName, null)
                    }
                )
            }
        }
    }
}
