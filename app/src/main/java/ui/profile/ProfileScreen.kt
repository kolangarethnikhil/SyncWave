package com.syncwave.app.ui.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncwave.app.ui.theme.SyncColors

@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    userInitial: String,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyncColors.Background)
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SyncColors.TextPrimary)
            ) {
                Text("Back", fontWeight = FontWeight.Bold)
            }
            Text(
                text = "PROFILE",
                color = SyncColors.BrandGold,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.size(66.dp))
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(88.dp)
                .background(SyncColors.CardSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userInitial.take(2).uppercase().ifBlank { "U" },
                color = SyncColors.TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SyncColors.CardSurface, RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "NAME",
                color = SyncColors.TextTertiary,
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = userName,
                color = SyncColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = "EMAIL",
                color = SyncColors.TextTertiary,
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = userEmail,
                color = SyncColors.TextSecondary,
                fontSize = 15.sp
            )
        }

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SyncColors.ErrorRed,
                contentColor = SyncColors.Background
            )
        ) {
            Text("Sign out", fontWeight = FontWeight.ExtraBold)
        }
    }
}

