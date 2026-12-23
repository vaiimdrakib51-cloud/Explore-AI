package com.cyberaccount.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cyberaccount.ai.ui.components.NeonBorderCard
import com.cyberaccount.ai.ui.components.TerminalButton
import com.cyberaccount.ai.ui.components.TerminalPanel
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.ui.theme.TerminalIcons
import com.cyberaccount.ai.viewmodel.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onRequestNotificationPermission: () -> Unit,
    onSendTestNotification: () -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TerminalPanel(
            title = "ANDROID NOTIFICATIONS",
            badge = if (uiState.notificationsEnabled) "ALLOWED" else "BLOCKED",
            badgeColor = if (uiState.notificationsEnabled) CyberColors.PrimaryNeonGreen else CyberColors.WarningYellow
        ) {
            Text(
                text = if (uiState.notificationsEnabled) {
                    "System push alerts are active for workflow milestones and manual OTP prompts."
                } else {
                    "Android notification permission is not granted yet. Enable to receive terminal alerts."
                },
                style = MaterialTheme.typography.bodySmall,
                color = CyberColors.SecondaryGreen
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = if (uiState.notificationsEnabled) "PERMISSION OK" else "ALLOW NOTIFS",
                    onClick = onRequestNotificationPermission,
                    accentColor = if (uiState.notificationsEnabled) CyberColors.SecondaryGreen else CyberColors.WarningYellow,
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "TEST ALERT",
                    onClick = onSendTestNotification,
                    enabled = uiState.notificationsEnabled,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TerminalPanel(title = "SYSTEM & FIREBASE CONFIGURATION") {
            NeonBorderCard {
                Text(
                    text = "FIREBASE CONNECTION: ${uiState.firebaseStatusLabel}",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (uiState.isFirebaseConnected) CyberColors.PrimaryNeonGreen else CyberColors.WarningYellow
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "DEMO MODE: ${if (uiState.isDemoMode) "ENABLED [LABELED]" else "DISABLED"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberColors.TerminalText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = if (uiState.isDemoMode) "DISABLE DEMO" else "ENABLE DEMO",
                    onClick = { onToggleDemoMode(!uiState.isDemoMode) },
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "CLEAR LOGS",
                    accentColor = CyberColors.ErrorRed,
                    onClick = onClearHistory,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        NeonBorderCard {
            Text(
                text = "CYBER ACCOUNT AI SECURITY GUARANTEES",
                style = MaterialTheme.typography.titleSmall,
                color = CyberColors.PrimaryNeonGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• Real OS memory/network telemetry only.\n• No automated SMS or Gmail reading.\n• OTP codes never persisted locally or to Firebase.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberColors.SecondaryGreen
            )
        }

        TerminalButton(
            label = "BACK TO MAIN MENU",
            icon = TerminalIcons.BackArrow,
            onClick = onBackToMenu,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
