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
import com.cyberaccount.ai.ui.components.OtpInputPanel
import com.cyberaccount.ai.ui.components.TerminalButton
import com.cyberaccount.ai.ui.components.TerminalPanel
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.ui.theme.TerminalIcons
import com.cyberaccount.ai.viewmodel.OtpUiState

@Composable
fun ManualOtpScreen(
    uiState: OtpUiState,
    onOtpChange: (String) -> Unit,
    onVerify: () -> Unit,
    onCancel: () -> Unit,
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
            title = "OTP VERIFICATION REQUIRED",
            badge = "MANUAL ONLY",
            badgeColor = CyberColors.WarningYellow
        ) {
            NeonBorderCard {
                OtpMetaRow("SERVICE", uiState.challenge.serviceName)
                Spacer(modifier = Modifier.height(6.dp))
                OtpMetaRow("EMAIL", uiState.challenge.userEmail)
                Spacer(modifier = Modifier.height(6.dp))
                OtpMetaRow("PHONE", uiState.challenge.maskedPhone)
                Spacer(modifier = Modifier.height(6.dp))
                OtpMetaRow("STATUS", uiState.challenge.statusText, highlight = CyberColors.WarningYellow)
            }

            Spacer(modifier = Modifier.height(12.dp))
            OtpInputPanel(
                otpValue = uiState.otpInput,
                onOtpChange = onOtpChange,
                onVerify = onVerify,
                onCancel = onCancel,
                isError = uiState.isError
            )

            Spacer(modifier = Modifier.height(12.dp))
            NeonBorderCard(
                borderColor = when {
                    uiState.isError -> CyberColors.ErrorRed
                    uiState.isCompleted -> CyberColors.PrimaryNeonGreen
                    else -> CyberColors.BorderGreen
                }
            ) {
                Text(
                    text = "VERIFICATION STATUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberColors.SecondaryGreen
                )
                Text(
                    text = uiState.feedback,
                    style = MaterialTheme.typography.titleSmall,
                    color = when {
                        uiState.isError -> CyberColors.ErrorRed
                        uiState.isCompleted -> CyberColors.PrimaryNeonGreen
                        else -> CyberColors.TerminalText
                    }
                )
            }
        }

        NeonBorderCard(borderColor = CyberColors.MutedGreen) {
            Text(
                text = "SECURITY PROTOCOL",
                style = MaterialTheme.typography.labelMedium,
                color = CyberColors.PrimaryNeonGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• User must enter OTP manually.\n• Zero private SMS or Gmail message access.\n• OTP values are never saved in history or Firebase.",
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

@Composable
private fun OtpMetaRow(
    key: String,
    value: String,
    highlight: androidx.compose.ui.graphics.Color = CyberColors.TerminalText
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$key:",
            style = MaterialTheme.typography.labelMedium,
            color = CyberColors.SecondaryGreen
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = highlight
        )
    }
}
