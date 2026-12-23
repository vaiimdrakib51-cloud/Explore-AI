package com.cyberaccount.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cyberaccount.ai.model.LogLevel
import com.cyberaccount.ai.model.MetricSeverity
import com.cyberaccount.ai.model.WorkflowType
import com.cyberaccount.ai.navigation.CyberRoute
import com.cyberaccount.ai.ui.components.ActivityLogPanel
import com.cyberaccount.ai.ui.components.AnimatedTerminalProgressBar
import com.cyberaccount.ai.ui.components.BlinkingTerminalCursor
import com.cyberaccount.ai.ui.components.NeonBorderCard
import com.cyberaccount.ai.ui.components.SystemStatusCard
import com.cyberaccount.ai.ui.components.TerminalButton
import com.cyberaccount.ai.ui.components.TerminalPanel
import com.cyberaccount.ai.ui.components.WorkflowCard
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.ui.theme.TerminalIcons
import com.cyberaccount.ai.viewmodel.DashboardUiState
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onNavigate: (CyberRoute) -> Unit,
    onStartWorkflow: (WorkflowType) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onScrollToTopReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!uiState.notificationsAllowed) {
            NeonBorderCard(borderColor = CyberColors.WarningYellow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ANDROID NOTIFICATIONS DISABLED",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberColors.WarningYellow
                        )
                        Text(
                            text = "Allow system notifications for workflow and OTP alerts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberColors.SecondaryGreen
                        )
                    }
                    TerminalButton(
                        label = "ALLOW",
                        onClick = onRequestNotificationPermission,
                        accentColor = CyberColors.WarningYellow,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isTabletLayout = maxWidth >= 600.dp
            if (isTabletLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActiveWorkflowsPanel(uiState, onStartWorkflow, onNavigate)
                        ActivityLogPanel(uiState.activityLogs, uiState.isDemoMode)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SystemStatusPanel(uiState)
                        QuickAccessAndNotificationsPanel(uiState, onNavigate)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActiveWorkflowsPanel(uiState, onStartWorkflow, onNavigate)
                    SystemStatusPanel(uiState)
                    ActivityLogPanel(uiState.activityLogs, uiState.isDemoMode)
                    QuickAccessAndNotificationsPanel(uiState, onNavigate)
                }
            }
        }

        BottomTerminalSection(
            lines = uiState.footerLines,
            onBackToMainMenu = onScrollToTopReset
        )
    }
}

@Composable
private fun ActiveWorkflowsPanel(
    uiState: DashboardUiState,
    onStartWorkflow: (WorkflowType) -> Unit,
    onNavigate: (CyberRoute) -> Unit
) {
    TerminalPanel(
        title = "ACTIVE WORKFLOWS",
        badge = "${uiState.workflows.size} NODES"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.workflows.forEach { wf ->
                WorkflowCard(
                    item = wf,
                    onClick = {
                        when (wf.type) {
                            WorkflowType.WEBSITE_REGISTRATION -> onNavigate(CyberRoute.WEBSITE)
                            WorkflowType.EMAIL_VERIFICATION,
                            WorkflowType.PHONE_VERIFICATION -> {
                                onStartWorkflow(wf.type)
                                onNavigate(CyberRoute.MANUAL_OTP)
                            }
                            else -> {
                                onStartWorkflow(wf.type)
                                onNavigate(CyberRoute.AUTOMATION)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SystemStatusPanel(uiState: DashboardUiState) {
    val telemetry = uiState.telemetry
    val healthRatio = telemetry?.systemHealthRatio ?: 0f
    val healthPct = (healthRatio * 100).roundToInt()

    TerminalPanel(
        title = "SYSTEM STATUS",
        badge = "REAL TELEMETRY"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SystemStatusCard(
                    label = "CPU USAGE",
                    value = telemetry?.cpuUsageLabel ?: "READING...",
                    detail = telemetry?.cpuDetail ?: "OS CHECK",
                    severity = telemetry?.cpuSeverity ?: MetricSeverity.MUTED,
                    modifier = Modifier.weight(1f)
                )
                SystemStatusCard(
                    label = "MEMORY USAGE",
                    value = telemetry?.memoryUsageLabel ?: "READING...",
                    detail = telemetry?.memoryDetail ?: "RAM CHECK",
                    severity = telemetry?.memorySeverity ?: MetricSeverity.MUTED,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SystemStatusCard(
                    label = "NETWORK STATUS",
                    value = telemetry?.networkStatus ?: "CHECKING",
                    detail = telemetry?.networkDetail ?: "INTERFACE",
                    severity = telemetry?.networkSeverity ?: MetricSeverity.MUTED,
                    modifier = Modifier.weight(1f)
                )
                SystemStatusCard(
                    label = "FIREBASE LINK",
                    value = uiState.firebaseStatusLabel,
                    detail = if (uiState.isFirebaseConnected) "REALTIME SYNC" else "SANDBOX / STANDBY",
                    severity = when {
                        uiState.isFirebaseConnected -> MetricSeverity.NORMAL
                        uiState.isDemoMode -> MetricSeverity.WARNING
                        else -> MetricSeverity.ERROR
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            SystemStatusCard(
                label = "INTEGRATION STATUS",
                value = "ALLOWLIST ENFORCED",
                detail = "AUTHORIZED PORTALS + MANUAL OTP POLICY",
                severity = MetricSeverity.NORMAL
            )

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "SYSTEM HEALTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberColors.SecondaryGreen
                    )
                    Text(
                        text = "$healthPct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyberColors.PrimaryNeonGreen,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                AnimatedTerminalProgressBar(
                    progress = healthRatio,
                    barColor = if (healthPct >= 60) CyberColors.PrimaryNeonGreen else CyberColors.WarningYellow
                )
            }
        }
    }
}

@Composable
private fun QuickAccessAndNotificationsPanel(
    uiState: DashboardUiState,
    onNavigate: (CyberRoute) -> Unit
) {
    TerminalPanel(title = "QUICK ACCESS") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = "WEBSITE",
                    icon = TerminalIcons.Website,
                    onClick = { onNavigate(CyberRoute.WEBSITE) },
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "ANDROID APP",
                    icon = TerminalIcons.AndroidDevice,
                    onClick = { onNavigate(CyberRoute.AUTOMATION) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = "VERIFICATION",
                    icon = TerminalIcons.VerifyShield,
                    onClick = { onNavigate(CyberRoute.MANUAL_OTP) },
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "HISTORY",
                    icon = TerminalIcons.History,
                    onClick = { onNavigate(CyberRoute.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "> NOTIFICATIONS",
                style = MaterialTheme.typography.titleSmall,
                color = CyberColors.PrimaryNeonGreen
            )
            if (uiState.notifications.isEmpty()) {
                NeonBorderCard {
                    Text(
                        text = "NO ACTIVE ALERTS // CHANNEL READY",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberColors.MutedGreen
                    )
                }
            } else {
                uiState.notifications.take(3).forEach { alert ->
                    val alertColor = when (alert.level) {
                        LogLevel.SUCCESS -> CyberColors.PrimaryNeonGreen
                        LogLevel.WARNING, LogLevel.DEMO -> CyberColors.WarningYellow
                        LogLevel.ERROR -> CyberColors.ErrorRed
                        LogLevel.INFO -> CyberColors.TerminalText
                    }
                    NeonBorderCard {
                        Text(
                            text = "[${alert.timestamp}] ${alert.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = alertColor
                        )
                        Text(
                            text = alert.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberColors.SecondaryGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomTerminalSection(
    lines: List<String>,
    onBackToMainMenu: () -> Unit
) {
    TerminalPanel(title = "TERMINAL CONSOLE", badge = "READY") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            lines.forEach { line ->
                Text(
                    text = "> $line",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberColors.TerminalText
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "> _",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberColors.PrimaryNeonGreen
                )
                BlinkingTerminalCursor()
            }
            Spacer(modifier = Modifier.height(8.dp))
            TerminalButton(
                label = "BACK TO MAIN MENU",
                icon = TerminalIcons.BackArrow,
                onClick = onBackToMainMenu,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
