package com.cyberaccount.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberaccount.ai.navigation.CyberRoute
import com.cyberaccount.ai.ui.theme.CyberColors
import com.cyberaccount.ai.ui.theme.TerminalIcons

@Composable
fun HackerHeader(
    connectionLabel: String,
    isConnected: Boolean,
    isDemoMode: Boolean,
    modifier: Modifier = Modifier
) {
    val statusColor = when {
        isConnected -> CyberColors.PrimaryNeonGreen
        isDemoMode -> CyberColors.WarningYellow
        else -> CyberColors.ErrorRed
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CyberColors.PanelBackground)
            .statusBarsPadding()
            .border(1.dp, CyberColors.BorderGreen)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                CyberLogo3D(size = 44.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "CYBER ACCOUNT AI",
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "SEC-OPS TERMINAL // V2.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberColors.SecondaryGreen
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulseStatusDot(color = statusColor, size = 7.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "STATUS: $connectionLabel",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Text(
                    text = "SYSTEM: ONLINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberColors.TerminalText
                )
                Text(
                    text = "SECURITY: ACTIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberColors.PrimaryNeonGreen
                )
            }
        }
    }
}

@Composable
fun TerminalPanel(
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    badgeColor: Color = CyberColors.PrimaryNeonGreen,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CyberColors.PanelBackground)
            .border(1.dp, CyberColors.BorderGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberColors.ElevatedPanel)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "> $title",
                style = MaterialTheme.typography.titleSmall,
                color = CyberColors.PrimaryNeonGreen
            )
            if (badge != null) {
                Text(
                    text = "[$badge]",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = badgeColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = CyberColors.BorderGreen)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            content = content
        )
    }
}

@Composable
fun NeonBorderCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CyberColors.BorderGreen,
    backgroundColor: Color = CyberColors.Background,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .border(1.dp, borderColor)
            .padding(10.dp),
        content = content
    )
}

@Composable
fun TerminalButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = CyberColors.PrimaryNeonGreen,
    enabled: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val effectiveColor = if (enabled) accentColor else CyberColors.DisabledText
    val bgColor = when {
        !enabled -> CyberColors.Background
        pressed -> accentColor.copy(alpha = 0.18f)
        else -> CyberColors.PanelBackground
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RectangleShape,
        color = bgColor,
        border = BorderStroke(1.dp, effectiveColor),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = effectiveColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = effectiveColor,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HackerBottomNavigation(
    currentRoute: String?,
    onNavigate: (CyberRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CyberColors.Background)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = CyberColors.BorderGreen)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CyberRoute.bottomNavItems.forEach { destination ->
                val selected = currentRoute == destination.route
                val tint = if (selected) CyberColors.PrimaryNeonGreen else CyberColors.MutedGreen
                val itemIcon = when (destination) {
                    CyberRoute.HOME -> TerminalIcons.Home
                    CyberRoute.WEBSITE -> TerminalIcons.Website
                    CyberRoute.AUTOMATION -> TerminalIcons.Automation
                    CyberRoute.HISTORY -> TerminalIcons.History
                    CyberRoute.SETTINGS -> TerminalIcons.Settings
                    CyberRoute.MANUAL_OTP -> TerminalIcons.VerifyShield
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .background(if (selected) CyberColors.ElevatedPanel else CyberColors.Background)
                        .clickable { onNavigate(destination) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (selected) CyberColors.PrimaryNeonGreen else Color.Transparent)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = itemIcon,
                        contentDescription = destination.navLabel,
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = destination.navLabel,
                        fontSize = 9.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = tint,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
