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
import com.cyberaccount.ai.model.WorkflowStatus
import com.cyberaccount.ai.model.WorkflowType
import com.cyberaccount.ai.ui.components.ActivityLogPanel
import com.cyberaccount.ai.ui.components.AnimatedTerminalProgressBar
import com.cyberaccount.ai.ui.components.NeonBorderCard
import com.cyberaccount.ai.ui.components.TerminalButton
import com.cyberaccount.ai.ui.components.TerminalPanel
import com.cyberaccount.ai.ui.components.TypingTerminalText
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.ui.theme.TerminalIcons
import com.cyberaccount.ai.viewmodel.LiveWorkflowUiState
import kotlin.math.roundToInt

@Composable
fun LiveWorkflowScreen(
    uiState: LiveWorkflowUiState,
    isDemoMode: Boolean,
    onLaunchWorkflow: (WorkflowType) -> Unit,
    onCancelWorkflow: () -> Unit,
    onOpenManualOtp: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val live = uiState.liveState
    val statusColor = when (live.status) {
        WorkflowStatus.PENDING -> CyberColors.SecondaryGreen
        WorkflowStatus.RUNNING -> CyberColors.WarningYellow
        WorkflowStatus.COMPLETED -> CyberColors.PrimaryNeonGreen
        WorkflowStatus.FAILED -> CyberColors.ErrorRed
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TerminalPanel(
            title = "LIVE WORKFLOW MONITOR",
            badge = live.status.label,
            badgeColor = statusColor
        ) {
            NeonBorderCard {
                Text(
                    text = "CURRENT WORKFLOW",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberColors.SecondaryGreen
                )
                Text(
                    text = live.workflowName,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberColors.PrimaryNeonGreen
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "WORKFLOW STATUS: ${live.status.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "CURRENT STEP:",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberColors.SecondaryGreen
                )
                TypingTerminalText(
                    text = "> ${live.currentStep}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = CyberColors.TerminalText)
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "EXECUTION PROGRESS",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberColors.SecondaryGreen
                    )
                    Text(
                        text = "${(live.progress * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberColors.PrimaryNeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                AnimatedTerminalProgressBar(
                    progress = live.progress,
                    barColor = statusColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (live.requiresManualOtp) {
                TerminalButton(
                    label = "ENTER MANUAL OTP NOW",
                    icon = TerminalIcons.VerifyShield,
                    accentColor = CyberColors.WarningYellow,
                    onClick = onOpenManualOtp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = "RUN ANDROID NODE",
                    icon = TerminalIcons.AndroidDevice,
                    onClick = { onLaunchWorkflow(WorkflowType.ANDROID_APP_INTEGRATION) },
                    enabled = !live.isRunning,
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "CANCEL WORKFLOW",
                    onClick = onCancelWorkflow,
                    accentColor = CyberColors.ErrorRed,
                    enabled = live.canCancel,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        ActivityLogPanel(
            logs = uiState.logs,
            isDemoMode = isDemoMode,
            listModifier = Modifier.height(220.dp)
        )

        TerminalButton(
            label = "BACK TO MAIN MENU",
            icon = TerminalIcons.BackArrow,
            onClick = onBackToMenu,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
