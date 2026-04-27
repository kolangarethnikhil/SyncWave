package com.syncwave.app.ui.host

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncwave.app.R
import com.syncwave.app.ui.common.AppBackgroundImage
import com.syncwave.app.ui.common.GuideStep
import com.syncwave.app.ui.common.StepChecklistCard
import com.syncwave.app.ui.common.SyncWordmark
import com.syncwave.app.ui.common.SyncBadge
import com.syncwave.app.ui.common.WaveformVisualizer
import com.syncwave.app.ui.theme.SyncColors

@Composable
fun HostScreen(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit,
    uiState: HostUiState,
    onStartCapture: () -> Unit,
    onStopCapture: () -> Unit,
    onShowQr: () -> Unit,
    onCopyIp: () -> Unit,
    onToggleNearby: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SyncColors.Background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 0.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            HostTopStrip(
                userInitial = userInitial,
                onProfileClick = onProfileClick,
                onActionClick = onActionClick
            )
        }

        item {
            HostHeroCard(
                sessionCode = uiState.sessionCode,
                hostIp = uiState.hostIp
            )
        }

        item {
            StepChecklistCard(
                title = stringResource(id = R.string.host_checklist_title),
                subtitle = stringResource(id = R.string.host_checklist_subtitle),
                accent = SyncColors.BrandGold,
                steps = listOf(
                    GuideStep(
                        text = stringResource(id = R.string.host_checklist_step_1),
                        done = uiState.hostIp.isNotBlank() && uiState.hostIp != "Getting IP..."
                    ),
                    GuideStep(
                        text = stringResource(id = R.string.host_checklist_step_2),
                        done = uiState.nearbyActive || uiState.qrJson != null
                    ),
                    GuideStep(
                        text = stringResource(id = R.string.host_checklist_step_3),
                        done = uiState.listenerCount > 0
                    ),
                    GuideStep(
                        text = stringResource(id = R.string.host_checklist_step_4),
                        done = uiState.isStreaming
                    )
                )
            )
        }

        item {
            HostDeviceCard(
                deviceName = uiState.deviceName,
                statusText = uiState.statusText,
                isStreaming = uiState.isStreaming,
                onStartCapture = onStartCapture,
                onStopCapture = onStopCapture
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "TOTAL LISTENERS",
                    value = if (uiState.listenerCount == 0) "0" else uiState.listenerCount.toString(),
                    status = if (uiState.listenerCount == 0) "READY" else "ACTIVE",
                    valueColor = SyncColors.BrandGold,
                    statusColor = SyncColors.BrandGold
                )

                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "CURRENT LATENCY",
                    value = "${uiState.currentLatencyMs}ms",
                    status = "LOW LATENCY",
                    valueColor = SyncColors.TextPrimary,
                    statusColor = SyncColors.StatusGreen
                )
            }
        }

        item {
            ListenerRosterCard(
                listeners = uiState.listeners,
                total = uiState.listenerCount,
                onShowQr = onShowQr
            )
        }

        item {
            ProjectionCard(
                title = uiState.projectionTitle,
                subtitle = uiState.projectionSubtitle
            )
        }

        item {
            MasterControlsCard(
                nearbyActive = uiState.nearbyActive,
                isStreaming = uiState.isStreaming,
                onShowQr = onShowQr,
                onCopyIp = onCopyIp,
                onToggleNearby = onToggleNearby
            )
        }

        item {
            Button(
                onClick = onStopCapture,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF2B5AB),
                    contentColor = Color(0xFF2F0F0B)
                )
            ) {
                Text(
                    text = "TERMINATE SESSION",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun HostTopStrip(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 6.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFF262626), CircleShape)
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userInitial.take(2).uppercase().ifBlank { "U" },
                    color = SyncColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            SyncWordmark(
                textSize = 12.sp,
                letterSpacing = 1.8.sp
            )
        }

        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color(0xFF202020), CircleShape)
                .clickable(onClick = onActionClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = "Logout",
                tint = SyncColors.BrandGold,
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent)
            )
        }
    }
}

@Composable
private fun HostHeroCard(
    sessionCode: String,
    hostIp: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        AppBackgroundImage(
            resId = R.drawable.bg_host_command_center,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0x55000000),
                            Color(0xAA000000)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            SyncBadge(
                text = "NOW STREAMING",
                textColor = SyncColors.BrandGold,
                backgroundColor = Color(0x332F2400)
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "SESSION\nCOMMAND",
                color = SyncColors.TextPrimary,
                fontSize = 38.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.8).sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF262016))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(SyncColors.BrandGold, CircleShape)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = sessionCode,
                        color = SyncColors.BrandGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(
                        text = "HOST IP",
                        color = SyncColors.TextTertiary,
                        fontSize = 7.sp,
                        letterSpacing = 0.7.sp
                    )
                    Text(
                        text = hostIp,
                        color = SyncColors.TextPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .width(170.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x332F2400))
            ) {
                WaveformVisualizer(
                    barColor = SyncColors.BrandGold,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    barCount = 14,
                    glowEffect = true
                )
            }
        }
    }
}

@Composable
private fun HostDeviceCard(
    deviceName: String,
    statusText: String,
    isStreaming: Boolean,
    onStartCapture: () -> Unit,
    onStopCapture: () -> Unit
) {
    val isError = statusText.contains("failed", ignoreCase = true) ||
        statusText.contains("error", ignoreCase = true) ||
        statusText.contains("missing_permission", ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SyncColors.CardSurface)
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = "DEVICE NAME",
                color = SyncColors.TextTertiary,
                fontSize = 7.sp,
                letterSpacing = 0.8.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = deviceName,
                color = SyncColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            when {
                                isStreaming -> SyncColors.StatusGreen
                                isError -> SyncColors.ErrorRed
                                else -> SyncColors.StatusGreen
                            },
                            CircleShape
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isStreaming) "SYSTEM OPTIMAL" else statusText,
                    color = when {
                        isStreaming -> SyncColors.StatusGreen
                        isError -> SyncColors.ErrorRed
                        else -> SyncColors.TextSecondary
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = if (isStreaming) onStopCapture else onStartCapture,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isStreaming) Color(0xFFF2B5AB) else SyncColors.BrandGold,
                    contentColor = if (isStreaming) Color(0xFF2F0F0B) else SyncColors.OnGold
                )
            ) {
                Text(
                    text = if (isStreaming) "STOP LIVE SHARING" else "START LIVE SHARING",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    status: String,
    valueColor: Color,
    statusColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SyncColors.CardSurface)
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = label,
                color = SyncColors.TextTertiary,
                fontSize = 7.sp,
                letterSpacing = 0.7.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                color = valueColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = status,
                color = statusColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun ListenerRosterCard(
    listeners: List<HostListenerRosterItem>,
    total: Int,
    onShowQr: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SyncColors.CardSurface)
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LISTENER ROSTER",
                        color = SyncColors.BrandGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Showing active listeners only",
                        color = SyncColors.TextSecondary,
                        fontSize = 8.sp
                    )
                }

                Button(
                    onClick = onShowQr,
                    modifier = Modifier.height(28.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SyncColors.BrandGold,
                        contentColor = SyncColors.OnGold
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = if (total == 0) "INVITE ALL" else "SEE ALL",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (listeners.isEmpty()) {
                Text(
                    text = "No listeners connected yet.",
                    color = SyncColors.TextSecondary,
                    fontSize = 11.sp
                )
            } else {
                listeners.take(4).forEach { item ->
                    ListenerRow(item)
                }
            }
        }
    }
}

@Composable
private fun ListenerRow(item: HostListenerRosterItem) {
    val initials = item.displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    val latencyColor = when {
        item.latencyMs <= 25 -> SyncColors.BrandTeal
        item.latencyMs <= 60 -> SyncColors.BrandGold
        else -> Color(0xFFF2B5AB)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF151515))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(Color(0xFF262626), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials.ifBlank { "U" },
                color = SyncColors.BrandGold,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.displayName,
                color = SyncColors.TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${item.latencyMs}ms",
                color = SyncColors.TextSecondary,
                fontSize = 8.sp
            )
        }

        Box(
            modifier = Modifier
                .widthIn(min = 24.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(latencyColor)
        )
    }
}

@Composable
private fun ProjectionCard(
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SyncColors.CardSurface)
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = SyncColors.BrandGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp
                )
                Text(
                    text = "▢",
                    color = SyncColors.BrandGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = subtitle,
                color = SyncColors.TextSecondary,
                fontSize = 8.sp
            )

            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(370.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                AppBackgroundImage(
                    resId = R.drawable.bg_projection_poster,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    SyncColors.Background.copy(alpha = 0.25f)
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(38.dp)
                        .background(SyncColors.BrandGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "▶",
                        color = SyncColors.OnGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MasterControlsCard(
    nearbyActive: Boolean,
    isStreaming: Boolean,
    onShowQr: () -> Unit,
    onCopyIp: () -> Unit,
    onToggleNearby: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SyncColors.CardSurface)
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "MASTER CONTROLS",
                color = SyncColors.BrandGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp
            )

            ControlRow(
                label = "SYNC LINK QR",
                actionLabel = "OPEN",
                actionColor = SyncColors.BrandGold,
                actionTextColor = SyncColors.OnGold,
                onClick = onShowQr
            )

            ControlRow(
                label = if (nearbyActive) "NEARBY HOST LIVE" else "NEARBY HOST OFF",
                actionLabel = if (nearbyActive) "STOP" else "START",
                actionColor = if (nearbyActive) Color(0xFFF2B5AB) else SyncColors.BrandTeal,
                actionTextColor = if (nearbyActive) Color(0xFF2F0F0B) else SyncColors.OnTeal,
                onClick = onToggleNearby
            )

            ControlRow(
                label = "COPY HOST IP",
                actionLabel = "COPY",
                actionColor = Color(0xFF2B2B2B),
                actionTextColor = SyncColors.TextPrimary,
                onClick = onCopyIp
            )

            ProgressControl(
                label = "OUTPUT STRENGTH",
                progress = if (isStreaming) 0.88f else 0.22f,
                progressColor = SyncColors.BrandGold
            )

            ProgressControl(
                label = "SYNC BALANCER",
                progress = if (nearbyActive) 0.72f else 0.32f,
                progressColor = SyncColors.BrandTeal
            )
        }
    }
}

@Composable
private fun ProgressControl(
    label: String,
    progress: Float,
    progressColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            color = SyncColors.TextSecondary,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF181818))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(progressColor)
            )
        }
    }
}

@Composable
private fun ControlRow(
    label: String,
    actionLabel: String,
    actionColor: Color,
    actionTextColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF151515))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = SyncColors.TextPrimary,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        Button(
            onClick = onClick,
            modifier = Modifier.height(24.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = actionColor,
                contentColor = actionTextColor
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
        ) {
            Text(
                text = actionLabel,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp
            )
        }
    }
}
