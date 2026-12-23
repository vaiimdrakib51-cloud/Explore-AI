package com.cyberaccount.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.cyberaccount.ai.model.ActivityLogEntry
import com.cyberaccount.ai.model.NotificationEntry
import com.cyberaccount.ai.ui.components.ActivityLogPanel
import com.cyberaccount.ai.ui.components.NeonBorderCard
import com.cyberaccount.ai.ui.components.TerminalButton
import com.cyberaccount.ai.ui.components.TerminalPanel
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.ui.theme.TerminalIcons

@Composable
fun HistoryScreen(
    logs: List<ActivityLogEntry>,
    notifications: List<NotificationEntry>,
    isDemoMode: Boolean,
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
        ActivityLogPanel(
            logs = logs,
            isDemoMode = isDemoMode,
            listModifier = Modifier.height(300.dp)
        )

        TerminalPanel(title = "ALERT HISTORY", badge = "${notifications.size} ITEMS") {
            if (notifications.isEmpty()) {
                Text(
                    text = "NO RECORDED NOTIFICATIONS IN CURRENT SESSION",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberColors.MutedGreen
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    notifications.forEach { entry ->
                        NeonBorderCard {
                            Text(
                                text = "[${entry.timestamp}] ${entry.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberColors.PrimaryNeonGreen
                            )
                            Text(
                                text = entry.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberColors.SecondaryGreen
                            )
                        }
                    }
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
