package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.i18n.AppLanguage
import com.example.i18n.SoulStrings
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.GlowingRedButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoulCard
import com.example.ui.components.TrustBadgeChip
import com.example.ui.theme.SoulCrimson
import com.example.ui.theme.SoulCrimsonGlow
import com.example.ui.theme.SoulDanger
import com.example.ui.theme.SoulMuted
import com.example.ui.theme.SoulObsidian
import com.example.ui.theme.SoulSilver
import com.example.ui.theme.SoulWhite

@Composable
fun AuthScreen(
    language: AppLanguage,
    strings: SoulStrings,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoulObsidian),
    ) {
        // Dramatic top hero artwork with dark obsidian vignette fade
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SoulObsidian.copy(alpha = 0.25f),
                            SoulObsidian.copy(alpha = 0.6f),
                            SoulObsidian,
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                LanguageTogglePill(
                    currentLanguage = language,
                    onToggle = onToggleLanguage,
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            // Glowing brand emblem
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(SoulCrimson.copy(alpha = 0.35f), Color.Transparent)
                        )
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                BrandLogoMark(sizeDp = 96)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = strings.brandTitle,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                color = SoulWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = strings.brandSubtitle,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                color = SoulCrimsonGlow,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TrustBadgeChip(
                    icon = Icons.Filled.VerifiedUser,
                    label = strings.trustManualVerify,
                    modifier = Modifier.weight(1f),
                )
                TrustBadgeChip(
                    icon = Icons.Filled.Bolt,
                    label = strings.trustFastDelivery,
                    modifier = Modifier.weight(1f),
                )
                TrustBadgeChip(
                    icon = Icons.Filled.Shield,
                    label = strings.trustSecureLkr,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            SoulCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                borderColor = SoulCrimson.copy(alpha = 0.45f),
            ) {
                Text(
                    text = strings.signInTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SoulWhite,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.signInSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoulSilver,
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Package preview strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SoulObsidian.copy(alpha = 0.7f))
                        .border(1.dp, SoulCrimson.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PricePreviewChip("Weekly Lite", "LKR 130")
                    PricePreviewChip("Weekly", "LKR 570")
                    PricePreviewChip("Monthly", "LKR 2,800")
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoulDanger,
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                GlowingRedButton(
                    text = strings.signInWithGoogle,
                    loading = isLoading,
                    leadingIcon = Icons.Filled.Login,
                    testTag = "google_sign_in_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        isLoading = true
                        errorMessage = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            },
                        )
                    },
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = SoulMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = strings.signInNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoulMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PricePreviewChip(name: String, price: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = name, style = MaterialTheme.typography.labelSmall, color = SoulMuted)
        Text(
            text = price,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = SoulCrimsonGlow,
        )
    }
}
