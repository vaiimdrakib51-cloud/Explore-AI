package com.cyberaccount.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cyberaccount.ai.data.CyberRepository
import com.cyberaccount.ai.data.DeviceTelemetryProvider
import com.cyberaccount.ai.notifications.CyberNotificationManager

class CyberViewModelFactory(
    private val repository: CyberRepository,
    private val telemetryProvider: DeviceTelemetryProvider,
    private val notificationManager: CyberNotificationManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(repository, telemetryProvider, notificationManager) as T
            modelClass.isAssignableFrom(WebsiteViewModel::class.java) ->
                WebsiteViewModel(repository) as T
            modelClass.isAssignableFrom(OtpViewModel::class.java) ->
                OtpViewModel(repository) as T
            modelClass.isAssignableFrom(LiveWorkflowViewModel::class.java) ->
                LiveWorkflowViewModel(repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(repository, notificationManager) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
