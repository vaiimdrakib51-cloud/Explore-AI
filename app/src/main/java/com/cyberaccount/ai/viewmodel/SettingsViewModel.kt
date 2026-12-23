package com.cyberaccount.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberaccount.ai.data.CyberRepository
import com.cyberaccount.ai.notifications.CyberNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val isFirebaseConnected: Boolean = false,
    val firebaseStatusLabel: String = "CHECKING",
    val isDemoMode: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val hasNotificationPermission: Boolean = false
)

class SettingsViewModel(
    private val repository: CyberRepository,
    private val notificationManager: CyberNotificationManager
) : ViewModel() {

    private val notifPermissionsFlow = MutableStateFlow(readNotifPair())

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.isFirebaseConnected,
        repository.firebaseStatusLabel,
        repository.isDemoMode,
        notifPermissionsFlow
    ) { connected, fbLabel, demo, notifPair ->
        SettingsUiState(
            isFirebaseConnected = connected,
            firebaseStatusLabel = fbLabel,
            isDemoMode = demo,
            notificationsEnabled = notifPair.first,
            hasNotificationPermission = notifPair.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun refreshNotificationStatus() {
        notifPermissionsFlow.value = readNotifPair()
    }

    fun setDemoMode(enabled: Boolean) {
        repository.setDemoMode(enabled)
    }

    fun clearLocalHistory() {
        repository.clearAuditLogs()
    }

    fun triggerTestNotification() {
        notificationManager.notifySystemAlert(
            title = "CYBER ACCOUNT AI // SYSTEM TEST",
            message = "Android terminal notification channel is operational."
        )
    }

    private fun readNotifPair(): Pair<Boolean, Boolean> =
        notificationManager.areSystemNotificationsEnabled() to
            notificationManager.hasNotificationPermission()
}
