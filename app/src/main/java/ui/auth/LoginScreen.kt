package com.syncwave.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncwave.app.R
import com.syncwave.app.model.UserProfile
import com.syncwave.app.ui.common.SyncWordmark
import com.syncwave.app.ui.theme.SyncColors

@Composable
fun LoginScreen(
    onLogin: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyncColors.Background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        SyncWordmark(textSize = 28.sp, letterSpacing = 1.8.sp)

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Sign in to start or join sessions.",
            color = SyncColors.TextSecondary,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = stringResource(id = R.string.login_flow_hint),
            color = SyncColors.TextTertiary,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SyncColors.BrandGold,
                unfocusedBorderColor = SyncColors.DividerLine,
                focusedTextColor = SyncColors.TextPrimary,
                unfocusedTextColor = SyncColors.TextPrimary
            )
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SyncColors.BrandTeal,
                unfocusedBorderColor = SyncColors.DividerLine,
                focusedTextColor = SyncColors.TextPrimary,
                unfocusedTextColor = SyncColors.TextPrimary
            )
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                onLogin(
                    UserProfile(
                        displayName = name.trim(),
                        email = email.trim()
                    )
                )
            },
            enabled = name.isNotBlank() && email.contains("@") && email.contains("."),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SyncColors.BrandGold,
                contentColor = SyncColors.OnGold
            )
        ) {
            Text("Continue", fontWeight = FontWeight.ExtraBold)
        }
    }
}

