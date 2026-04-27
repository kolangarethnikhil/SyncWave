package com.syncwave.app.ui.join

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncwave.app.R
import com.syncwave.app.model.NearbyDiscoveredSession
import com.syncwave.app.ui.common.GuideStep
import com.syncwave.app.ui.common.StepChecklistCard
import com.syncwave.app.ui.common.SyncBadge
import com.syncwave.app.ui.common.SyncTopBar
import com.syncwave.app.ui.common.WaveformVisualizer
import com.syncwave.app.ui.theme.SyncColors

@Composable
fun JoinScreen(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit,
    uiState: JoinUiState,
    onHostIpChange: (String) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onScanQr: () -> Unit,
    onToggleNearby: () -> Unit,
    onNearbySessionClick: (NearbyDiscoveredSession) -> Unit,
    onVolumeChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyncColors.Background)
    ) {
        SyncTopBar(
            userInitial = userInitial,
            onProfileClick = onProfileClick,
            onActionClick = onActionClick
        )

        if (uiState.isConnected) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                SyncBadge(
                    text = "● LIVE SESSION",
                    textColor = SyncColors.StatusGreen,
                    backgroundColor = Color(0xFF162218),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = uiState.sessionName,
                    color = SyncColors.TextPrimary,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 50.sp,
                    letterSpacing = (-1).sp
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = SyncColors.TextSecondary, fontSize = 15.sp)) {
                            append("Hosted by ")
                        }
                        withStyle(
                            SpanStyle(
                                color = SyncColors.BrandTeal,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(uiState.hostName)
                        }
                    }
                )

                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bg_join_devices),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        SyncColors.Background.copy(alpha = 0.28f),
                                        SyncColors.Background.copy(alpha = 0.52f),
                                        SyncColors.CardSurface.copy(alpha = 0.78f),
                                        SyncColors.CardSurface
                                    )
                                )
                            )
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.75f)
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        WaveformVisualizer(
                            barColor = SyncColors.BrandTeal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .padding(horizontal = 16.dp),
                            barCount = 22,
                            glowEffect = true
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SyncColors.CardSurface)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "CONNECTION",
                            color = SyncColors.TextTertiary,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            uiState.connectionQuality,
                            color = SyncColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SyncColors.CardSurface)
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            "PERSONAL VOLUME",
                            color = SyncColors.TextTertiary,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Slider(
                            value = uiState.volumePercent.toFloat(),
                            onValueChange = { onVolumeChange(it.toInt()) },
                            valueRange = 0f..100f
                        )
                        Text(
                            "${uiState.volumePercent}%",
                            color = SyncColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onDisconnect,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SyncColors.ErrorRed),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SyncColors.ErrorRed)
                ) {
                    Text("Disconnect", fontWeight = FontWeight.Bold)
                }
            }

        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    uiState.statusText,
                    color = SyncColors.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                StepChecklistCard(
                    title = stringResource(id = R.string.join_checklist_title),
                    subtitle = stringResource(id = R.string.join_checklist_subtitle),
                    accent = SyncColors.BrandTeal,
                    steps = listOf(
                        GuideStep(
                            text = stringResource(id = R.string.join_checklist_step_1),
                            done = uiState.hostIpInput.isNotBlank() || uiState.nearbyRunning || uiState.nearbySessions.isNotEmpty()
                        ),
                        GuideStep(
                            text = stringResource(id = R.string.join_checklist_step_2),
                            done = uiState.hostIpInput.isNotBlank()
                        ),
                        GuideStep(
                            text = stringResource(id = R.string.join_checklist_step_3),
                            done = uiState.isConnecting || uiState.isConnected
                        )
                    )
                )

                Text(
                    text = stringResource(id = R.string.need_help_hint),
                    color = SyncColors.TextTertiary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SyncColors.CardSurface)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = uiState.hostIpInput,
                            onValueChange = onHostIpChange,
                            label = { Text("Host IP address", color = SyncColors.TextTertiary) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SyncColors.BrandTeal,
                                unfocusedBorderColor = SyncColors.DividerLine,
                                focusedTextColor = SyncColors.TextPrimary,
                                unfocusedTextColor = SyncColors.TextPrimary,
                                cursorColor = SyncColors.BrandTeal
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )

                        Button(
                            onClick = onConnect,
                            enabled = uiState.hostIpInput.isNotBlank() && !uiState.isConnecting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SyncColors.BrandTeal,
                                contentColor = SyncColors.OnTeal
                            )
                        ) {
                            Text(
                                if (uiState.isConnecting) "Connecting..." else "Connect",
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SyncColors.CardSurface)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            "FAST JOIN TOOLS",
                            color = SyncColors.TextTertiary,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        )

                        Text(
                            uiState.nearbyStatusText,
                            color = SyncColors.TextSecondary,
                            fontSize = 13.sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onScanQr,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SyncColors.BrandGold),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SyncColors.BrandGold)
                            ) {
                                Text("Scan QR", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onToggleNearby,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SyncColors.BrandTeal,
                                    contentColor = SyncColors.OnTeal
                                )
                            ) {
                                Text(
                                    if (uiState.nearbyRunning) "Stop Nearby" else "Nearby",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (uiState.nearbyRunning || uiState.nearbySessions.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(SyncColors.CardSurface)
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                "NEARBY SESSIONS",
                                color = SyncColors.TextTertiary,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            )

                            if (uiState.nearbySessions.isEmpty()) {
                                Text(
                                    "Searching for nearby SyncWave hosts…",
                                    color = SyncColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            } else {
                                uiState.nearbySessions.forEach { item ->
                                    OutlinedButton(
                                        onClick = { onNearbySessionClick(item) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = SyncColors.TextPrimary
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            SyncColors.DividerLine
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.Start
                                        ) {
                                            Text(
                                                item.endpointName,
                                                color = SyncColors.TextPrimary,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "Tap to connect",
                                                color = SyncColors.BrandTeal,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}