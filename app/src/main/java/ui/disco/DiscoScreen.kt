package com.syncwave.app.ui.disco

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncwave.app.R
import com.syncwave.app.ui.common.SyncBadge
import com.syncwave.app.ui.common.SyncTopBar
import com.syncwave.app.ui.common.WaveformVisualizer
import com.syncwave.app.ui.theme.SyncColors

data class SocialFeedItem(
    val name: String,
    val message: String,
    val initials: String,
    val color: Color
)

@Composable
fun DiscoScreen(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit,
    trackName: String,
    artistInfo: String,
    listenerCount: Int,
    feedItems: List<SocialFeedItem>,
    onVibeCheck: () -> Unit,
    onShare: () -> Unit,
    onAddSync: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyncColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        SyncTopBar(
            userInitial = userInitial,
            onProfileClick = onProfileClick,
            onActionClick = onActionClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SyncBadge(
                    text = "DISCO MODE LIVE",
                    textColor = SyncColors.BrandPurple,
                    backgroundColor = Color(0xFF1E1729),
                    dotColor = SyncColors.PurpleVibrant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.People,
                        contentDescription = null,
                        tint = SyncColors.TextTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        "${listenerCount.toLocaleString()} LISTENERS",
                        color = SyncColors.TextTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_disco_party),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x331E1040), // ~20%
                                    Color(0x5516102E), // ~33%
                                    Color(0x770F0B20), // ~47%
                                    Color(0x990F0B20)  // ~60%
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        "NOW STREAMING",
                        color = SyncColors.TextTertiary,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        trackName,
                        color = SyncColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 26.sp
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        artistInfo,
                        color = SyncColors.TextSecondary,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x33140F2A))
                    ) {
                        WaveformVisualizer(
                            barColor = SyncColors.PurpleVibrant,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            barCount = 20,
                            glowEffect = true
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onVibeCheck,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2A1E50),
                        contentColor = SyncColors.BrandPurple
                    )
                ) {
                    Icon(
                        Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Vibe Check", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SyncColors.CardSurface)
                ) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = "Share",
                        tint = SyncColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onAddSync,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SyncColors.CardSurface)
                ) {
                    Text("⊕", fontSize = 20.sp, color = SyncColors.TextPrimary)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_disco_social_alt),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    SyncColors.Background.copy(alpha = 0.25f),
                                    SyncColors.CardSurface.copy(alpha = 0.60f),
                                    SyncColors.CardSurface.copy(alpha = 0.78f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        "LIVE SOCIAL FEED",
                        color = SyncColors.TextTertiary,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    feedItems.forEach { item ->
                        FeedItem(item)
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedItem(item: SocialFeedItem) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(item.color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                item.initials,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column {
            Text(
                item.name,
                color = SyncColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                item.message,
                color = SyncColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

private fun Int.toLocaleString(): String {
    return toString().reversed().chunked(3).joinToString(",").reversed()
}