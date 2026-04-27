package com.syncwave.app.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncwave.app.ui.theme.SyncColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun SyncTopBar(
    modifier: Modifier = Modifier,
    userInitial: String = "",
    onProfileClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color(0xFF2C2C2C), CircleShape)
                .then(
                    if (onProfileClick != null) {
                        Modifier.clickable { onProfileClick() }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (userInitial.isNotBlank()) {
                Text(
                    text = userInitial.take(2).uppercase(),
                    color = SyncColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        SyncWordmark()

        Box(
            modifier = Modifier
                .size(36.dp)
                .background(SyncColors.CardSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (onActionClick != null) Icons.AutoMirrored.Outlined.Logout else Icons.Outlined.Settings,
                contentDescription = if (onActionClick != null) "Logout" else "Settings",
                tint = SyncColors.TextTertiary,
                modifier = Modifier
                    .size(18.dp)
                    .then(
                        if (onActionClick != null) {
                            Modifier.clickable { onActionClick() }
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}

@Composable
fun SyncWordmark(
    modifier: Modifier = Modifier,
    textSize: TextUnit = 15.sp,
    letterSpacing: TextUnit = 2.5.sp
) {
    Text(
        text = "SYNCWAVE",
        color = SyncColors.BrandGold,
        fontSize = textSize,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = letterSpacing,
        modifier = modifier
    )
}

@Composable
fun WaveformVisualizer(
    barColor: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 20,
    glowEffect: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val barOffsets = remember {
        List(barCount) { i -> (i.toFloat() / barCount) * 2f * PI.toFloat() }
    }

    Canvas(modifier = modifier.clipToBounds()) {
        val barW = size.width / (barCount * 1.7f)
        val gap = (size.width - barW * barCount) / (barCount - 1)

        for (i in 0 until barCount) {
            val offset = barOffsets[i]
            val sinVal = sin(phase.value + offset)
            val profile = 0.35f + 0.55f * abs(sin(offset * 0.9f))
            val normalizedHeight = (profile * 0.45f + ((sinVal + 1f) / 2f) * profile * 0.55f)
                .coerceIn(0.08f, 1f)
            val height = size.height * normalizedHeight

            val x = i * (barW + gap)
            val top = size.height - height

            if (glowEffect) {
                drawRoundRect(
                    color = barColor.copy(alpha = 0.18f),
                    topLeft = Offset(x - barW * 0.6f, top - barW),
                    size = Size(barW * 2.2f, height + barW * 2f),
                    cornerRadius = CornerRadius(barW)
                )
            }

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, top),
                size = Size(barW, height),
                cornerRadius = CornerRadius(barW / 2f)
            )
        }
    }
}

@Composable
fun SyncBadge(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    dotColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (dotColor != null) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(dotColor, CircleShape)
            )
        }
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
    }
}
