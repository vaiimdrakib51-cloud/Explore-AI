package com.cyberaccount.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberaccount.ai.model.ActivityLogEntry
import com.cyberaccount.ai.model.LogLevel
import com.cyberaccount.ai.model.MetricSeverity
import com.cyberaccount.ai.model.WorkflowItem
import com.cyberaccount.ai.model.WorkflowStatus
import com.cyberaccount.ai.ui.theme.CyberColors

@Composable
fun WorkflowCard(
    item: WorkflowItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (item.status) {
        WorkflowStatus.PENDING -> CyberColors.SecondaryGreen
        WorkflowStatus.RUNNING -> CyberColors.WarningYellow
        WorkflowStatus.COMPLETED -> CyberColors.PrimaryNeonGreen
        WorkflowStatus.FAILED -> CyberColors.ErrorRed
    }

    NeonBorderCard(
        borderColor = if (item.status == WorkflowStatus.RUNNING) {
            CyberColors.PrimaryNeonGreen
        } else {
            CyberColors.BorderGreen
        },
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.name.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = CyberColors.PrimaryNeonGreen,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "[${item.status.label}]",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.description,
            style = MaterialTheme.typography.bodySmall,
            color = CyberColors.SecondaryGreen
        )
    }
}

@Composable
fun SystemStatusCard(
    label: String,
    value: String,
    detail: String,
    severity: MetricSeverity,
    modifier: Modifier = Modifier
) {
    val accent = when (severity) {
        MetricSeverity.NORMAL -> CyberColors.PrimaryNeonGreen
        MetricSeverity.WARNING -> CyberColors.WarningYellow
        MetricSeverity.ERROR -> CyberColors.ErrorRed
        MetricSeverity.MUTED -> CyberColors.MutedGreen
    }

    NeonBorderCard(
        borderColor = CyberColors.BorderGreen,
        modifier = modifier
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = CyberColors.SecondaryGreen
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = accent,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = CyberColors.MutedGreen
        )
    }
}

@Composable
fun ActivityLogPanel(
    logs: List<ActivityLogEntry>,
    isDemoMode: Boolean,
    modifier: Modifier = Modifier,
    listModifier: Modifier = Modifier.height(190.dp)
) {
    val listState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    TerminalPanel(
        title = "ACTIVITY LOG",
        badge = if (isDemoMode) "DEMO SAMPLE" else "LIVE AUDIT",
        badgeColor = if (isDemoMode) CyberColors.WarningYellow else CyberColors.PrimaryNeonGreen,
        modifier = modifier
    ) {
        if (logs.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "[--:--:--] Awaiting terminal events... ",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberColors.MutedGreen
                )
                BlinkingTerminalCursor()
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = listModifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(logs, key = { it.id }) { entry ->
                    val lineColor = when (entry.level) {
                        LogLevel.INFO -> CyberColors.TerminalText
                        LogLevel.SUCCESS -> CyberColors.PrimaryNeonGreen
                        LogLevel.WARNING -> CyberColors.WarningYellow
                        LogLevel.ERROR -> CyberColors.ErrorRed
                        LogLevel.DEMO -> CyberColors.WarningYellow
                    }
                    val prefix = if (entry.isDemoSample) "[DEMO] " else ""
                    Text(
                        text = "[${entry.timestamp}] $prefix${entry.message}",
                        style = MaterialTheme.typography.bodySmall.copy(color = lineColor)
                    )
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "root@cyber-ai:~$ ",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberColors.PrimaryNeonGreen
                        )
                        BlinkingTerminalCursor()
                    }
                }
            }
        }
    }
}

@Composable
fun OtpInputPanel(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    onVerify: () -> Unit,
    onCancel: () -> Unit,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isError) CyberColors.ErrorRed else CyberColors.PrimaryNeonGreen

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "ENTER VERIFICATION CODE MANUALLY:",
            style = MaterialTheme.typography.labelMedium,
            color = CyberColors.SecondaryGreen
        )
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberColors.Background)
                .border(1.dp, borderColor)
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            if (otpValue.isEmpty()) {
                Text(
                    text = "_ _ _ _ _ _ (4-8 DIGITS)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = CyberColors.MutedGreen,
                        letterSpacing = 3.sp
                    )
                )
            }
            BasicTextField(
                value = otpValue,
                onValueChange = onOtpChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                cursorBrush = SolidColor(CyberColors.PrimaryNeonGreen),
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    color = CyberColors.PrimaryNeonGreen,
                    letterSpacing = 4.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TerminalButton(
                label = "VERIFY",
                onClick = onVerify,
                accentColor = CyberColors.PrimaryNeonGreen,
                modifier = Modifier.weight(1f)
            )
            TerminalButton(
                label = "CANCEL",
                onClick = onCancel,
                accentColor = CyberColors.ErrorRed,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
