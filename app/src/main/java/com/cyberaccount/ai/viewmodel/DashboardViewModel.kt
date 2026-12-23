package com.cyberaccount.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberaccount.ai.data.CyberRepository
import com.cyberaccount.ai.data.DeviceTelemetryProvider
import com.cyberaccount.ai.model.ActivityLogEntry
import com.cyberaccount.ai.model.DeviceTelemetry
import com.cyberaccount.ai.model.NotificationEntry
import com.cyberaccount.ai.model.WorkflowItem
import com.cyberaccount.ai.model.WorkflowType
import com.cyberaccount.ai.notifications.CyberNotificationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DashboardUiState(
    val workflows: List<WorkflowItem> = emptyList(),
    val activityLogs: List<ActivityLogEntry> = emptyList(),
    val notifications: List<NotificationEntry> = emptyList(),
    val footerLines: List<String> = emptyList(),
    val telemetry: DeviceTelemetry? = null,
    val isFirebaseConnected: Boolean = false,
    val firebaseStatusLabel: String = "CHECKING",
    val isDemoMode: Boolean = false,
    val notificationsAllowed: Boolean = false
)

class DashboardViewModel(
    private val repository: CyberRepository,
    private val telemetryProvider: DeviceTelemetryProvider,
    private val notificationManager: CyberNotificationManager
) : ViewModel() {

    private val telemetryFlow = MutableStateFlow(telemetryProvider.captureTelemetry())
    private val notifAllowedFlow = MutableStateFlow(notificationManager.areSystemNotificationsEnabled())

    private val contentFlow = combine(
        repository.workflows,
        repository.activityLogs,
        repository.notifications,
        repository.footerTerminalLines
    ) { workflows, logs, notifs, footer ->
        Quad(workflows, logs, notifs, footer)
    }

    private val statusFlow = combine(
        repository.isFirebaseConnected,
        repository.firebaseStatusLabel,
        repository.isDemoMode,
        telemetryFlow,
        notifAllowedFlow
    ) { connected, fbLabel, demo, telemetry, notifAllowed ->
        StatusBundle(connected, fbLabel, demo, telemetry, notifAllowed)
    }

    val uiState: StateFlow<DashboardUiState> = combine(contentFlow, statusFlow) { c, s ->
        DashboardUiState(
            workflows = c.first,
            activityLogs = c.second,
            notifications = c.third,
            footerLines = c.fourth,
            telemetry = s.telemetry,
            isFirebaseConnected = s.connected,
            firebaseStatusLabel = s.fbLabel,
            isDemoMode = s.demo,
            notificationsAllowed = s.notifAllowed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                telemetryFlow.value = telemetryProvider.captureTelemetry()
                delay(2500)
            }
        }
    }

    fun refreshNotificationPermission() {
        notifAllowedFlow.value = notificationManager.areSystemNotificationsEnabled()
    }

    fun triggerWorkflow(type: WorkflowType) {
        repository.startWorkflow(type)
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
    private data class StatusBundle(
        val connected: Boolean,
        val fbLabel: String,
        val demo: Boolean,
        val telemetry: DeviceTelemetry,
        val notifAllowed: Boolean
    )
}
