package com.cyberaccount.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.cyberaccount.ai.ui.components.NeonBorderCard
import com.cyberaccount.ai.ui.components.TerminalButton
import com.cyberaccount.ai.ui.components.TerminalPanel
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.ui.theme.TerminalIcons
import com.cyberaccount.ai.viewmodel.WebsiteUiState

@Composable
fun WebsiteRegistrationScreen(
    uiState: WebsiteUiState,
    onUrlChange: (String) -> Unit,
    onSelectHost: (String) -> Unit,
    onValidateUrl: () -> Unit,
    onStartRegistration: () -> Unit,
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
            title = "WEBSITE REGISTRATION",
            badge = if (uiState.isApproved) "AUTHORIZED" else "UNVERIFIED",
            badgeColor = if (uiState.isApproved) CyberColors.PrimaryNeonGreen else CyberColors.WarningYellow
        ) {
            Text(
                text = "TARGET WEBSITE URL (HTTPS ONLY):",
                style = MaterialTheme.typography.labelMedium,
                color = CyberColors.SecondaryGreen
            )
            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberColors.Background)
                    .border(1.dp, if (uiState.isApproved) CyberColors.PrimaryNeonGreen else CyberColors.BorderGreen)
                    .padding(12.dp)
            ) {
                BasicTextField(
                    value = uiState.urlInput,
                    onValueChange = onUrlChange,
                    singleLine = true,
                    cursorBrush = SolidColor(CyberColors.PrimaryNeonGreen),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = CyberColors.PrimaryNeonGreen),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TerminalButton(
                    label = "VALIDATE URL",
                    icon = TerminalIcons.VerifyShield,
                    onClick = onValidateUrl,
                    modifier = Modifier.weight(1f)
                )
                TerminalButton(
                    label = "RUN WORKFLOW",
                    icon = TerminalIcons.Automation,
                    onClick = onStartRegistration,
                    enabled = uiState.isApproved,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            NeonBorderCard(
                borderColor = if (uiState.isApproved) CyberColors.PrimaryNeonGreen else CyberColors.WarningYellow
            ) {
                Text(
                    text = "INTEGRATION STATUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberColors.SecondaryGreen
                )
                Text(
                    text = uiState.validationStatus,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (uiState.isApproved) CyberColors.PrimaryNeonGreen else CyberColors.WarningYellow
                )
            }
        }

        TerminalPanel(title = "APPROVED INTEGRATIONS ALLOWLIST") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                uiState.approvedIntegrations.forEach { item ->
                    NeonBorderCard(
                        modifier = Modifier.clickable { onSelectHost(item.host) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.displayName.uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberColors.PrimaryNeonGreen
                            )
                            Text(
                                text = "[${item.protocol}]",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberColors.SecondaryGreen
                            )
                        }
                        Text(
                            text = item.host,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberColors.TerminalText
                        )
                    }
                }
            }
        }

        TerminalPanel(title = "ACTIVITY OUTPUT CONSOLE") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                uiState.consoleOutput.forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberColors.TerminalText
                    )
                }
            }
        }

        TerminalButton(
            label = "BACK TO MAIN MENU",
            icon = TerminalIcons.BackArrow,
            onClick = onBackToMenu,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
