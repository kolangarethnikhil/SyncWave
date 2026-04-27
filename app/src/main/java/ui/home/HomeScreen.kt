package com.syncwave.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncwave.app.R
import com.syncwave.app.ui.common.AppBackgroundImage
import com.syncwave.app.ui.common.GuideStep
import com.syncwave.app.ui.common.LoopingMutedVideoBackground
import com.syncwave.app.ui.common.StepChecklistCard
import com.syncwave.app.ui.common.SyncBadge
import com.syncwave.app.ui.common.SyncTopBar
import com.syncwave.app.ui.theme.SyncColors

private data class HomeCardSpec(
    val title: String,
    val description: String,
    val buttonText: String,
    val imageRes: Int,
    val videoRes: Int? = null,
    val accent: Color,
    val buttonContainer: Color,
    val buttonContent: Color,
    val iconEmoji: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit,
    onHostClick: () -> Unit,
    onJoinClick: () -> Unit,
    onDiscoClick: () -> Unit
) {
    val cards = remember(onHostClick, onJoinClick, onDiscoClick) {
        listOf(
            HomeCardSpec(
                title = "Host",
                description = "Start a private screening. You control the playhead, they feel the bass.",
                buttonText = "CREATE ROOM",
                imageRes = R.drawable.bg_home_theater,
                videoRes = R.raw.bg_home_theater_loop,
                accent = SyncColors.BrandGold,
                buttonContainer = SyncColors.BrandGold,
                buttonContent = SyncColors.OnGold,
                iconEmoji = "🎬",
                onClick = onHostClick
            ),
            HomeCardSpec(
                title = "Join",
                description = "Enter a room code, scan QR, or use Nearby to sync up and tune in.",
                buttonText = "ENTER CODE",
                imageRes = R.drawable.bg_join_devices,
                accent = SyncColors.BrandTeal,
                buttonContainer = SyncColors.BrandTeal,
                buttonContent = SyncColors.OnTeal,
                iconEmoji = "🎧",
                onClick = onJoinClick
            ),
            HomeCardSpec(
                title = "Disco",
                description = "Broadcast music to anyone nearby. Transform any space into a club.",
                buttonText = "GO LIVE",
                imageRes = R.drawable.bg_disco_party,
                accent = SyncColors.BrandPurple,
                buttonContainer = SyncColors.BrandPurple,
                buttonContent = SyncColors.OnPurple,
                iconEmoji = "✦",
                onClick = onDiscoClick
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SyncColors.Background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 0.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SyncTopBar(
                userInitial = userInitial,
                onProfileClick = onProfileClick,
                onActionClick = onActionClick
            )
        }

        item {
            SyncBadge(
                text = "NOW STREAMING",
                textColor = SyncColors.TextTertiary,
                backgroundColor = SyncColors.CardSurface,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
        }

        item {
            Text(
                text = "Watch together.",
                color = SyncColors.TextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 40.sp
            )
        }

        item {
            Text(
                text = "Hear privately.",
                color = SyncColors.BrandGold,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 40.sp
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
        }

        item {
            StepChecklistCard(
                title = stringResource(id = R.string.home_quick_start_title),
                subtitle = stringResource(id = R.string.home_quick_start_subtitle),
                accent = SyncColors.BrandGold,
                steps = listOf(
                    GuideStep(stringResource(id = R.string.home_quick_step_1)),
                    GuideStep(stringResource(id = R.string.home_quick_step_2)),
                    GuideStep(stringResource(id = R.string.home_quick_step_3))
                )
            )
        }

        items(cards, key = { it.title }) { card ->
            HomeModeCard(card)
        }

        item {
            Spacer(Modifier.height(6.dp))
        }

        item {
            Text(
                text = "Everyone hears the same thing.\nOn their own earbuds.",
                color = SyncColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun HomeModeCard(card: HomeCardSpec) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(26.dp))
    ) {
        if (card.videoRes != null) {
            LoopingMutedVideoBackground(
                videoResId = card.videoRes,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AppBackgroundImage(
                resId = card.imageRes,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Transparent,
                            SyncColors.Background.copy(alpha = 0.16f),
                            SyncColors.Background.copy(alpha = 0.42f)
                        )
                    )
                )
        )

        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .height(46.dp)
                    .aspectRatio(1f)
                    .background(card.accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = card.iconEmoji,
                    fontSize = 20.sp,
                    color = card.buttonContent
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = card.title,
                color = card.accent,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = card.description,
                color = SyncColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = card.onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = card.buttonContainer,
                    contentColor = card.buttonContent
                )
            ) {
                Text(
                    text = card.buttonText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}