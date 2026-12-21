package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MembershipPackage
import com.example.i18n.SoulStrings
import com.example.ui.components.GlowingRedButton
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoulCard
import com.example.ui.components.TrustBadgeChip
import com.example.ui.theme.SoulAmber
import com.example.ui.theme.SoulCarbon
import com.example.ui.theme.SoulCrimson
import com.example.ui.theme.SoulCrimsonBright
import com.example.ui.theme.SoulCrimsonDeep
import com.example.ui.theme.SoulCrimsonGlow
import com.example.ui.theme.SoulDivider
import com.example.ui.theme.SoulMuted
import com.example.ui.theme.SoulObsidian
import com.example.ui.theme.SoulSilver
import com.example.ui.theme.SoulSurface
import com.example.ui.theme.SoulWhatsAppDark
import com.example.ui.theme.SoulWhatsAppGreen
import com.example.ui.theme.SoulWhite
import com.example.util.FormatUtils

@Composable
fun StoreHomeScreen(
    packages: List<MembershipPackage>,
    strings: SoulStrings,
    onSelectPackage: (MembershipPackage) -> Unit,
    onContactWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePackages = remember(packages) { packages.filter { it.active }.sortedBy { it.sortOrder } }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Welcome Hero Banner
        item(key = "hero_banner") {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically { it / 6 },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, SoulCrimson.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = strings.welcomeHeadline,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        SoulObsidian.copy(alpha = 0.94f),
                                        SoulObsidian.copy(alpha = 0.72f),
                                        Color.Transparent,
                                    )
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(SoulCrimsonDeep.copy(alpha = 0.85f))
                                .border(1.dp, SoulCrimsonGlow.copy(alpha = 0.6f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PulsingLiveDot(color = SoulCrimsonGlow, modifier = Modifier.size(7.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.welcomeBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoulWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }

                        Column {
                            Text(
                                text = strings.welcomeHeadline,
                                style = MaterialTheme.typography.headlineLarge.copy(lineHeight = 32.sp),
                                color = SoulWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.welcomeBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoulSilver,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(0.76f),
                            )
                        }
                    }
                }
            }
        }

        // Trust Badges
        item(key = "trust_strip") {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
        }

        // Section Header
        item(key = "packages_header") {
            SectionHeader(
                title = strings.packagesTitle,
                subtitle = strings.packagesSubtitle,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        // Membership Cards
        itemsIndexed(activePackages, key = { _, pkg -> pkg.id }) { index, pkg ->
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically { (index + 1) * 40 },
            ) {
                MembershipPackageCard(
                    pkg = pkg,
                    strings = strings,
                    onClick = { onSelectPackage(pkg) },
                )
            }
        }

        // WhatsApp Support Banner
        item(key = "whatsapp_support_banner") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onContactWhatsApp)
                    .testTag("home_whatsapp_card"),
                shape = RoundedCornerShape(16.dp),
                color = SoulWhatsAppDark,
                border = BorderStroke(1.dp, SoulWhatsAppGreen.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoulWhatsAppGreen.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = strings.whatsappSupport,
                            tint = SoulWhatsAppGreen,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.whatsappSupport,
                            style = MaterialTheme.typography.titleMedium,
                            color = SoulWhite,
                        )
                        Text(
                            text = strings.whatsappSupportDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = SoulSilver,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = SoulWhatsAppGreen,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MembershipPackageCard(
    pkg: MembershipPackage,
    strings: SoulStrings,
    onClick: () -> Unit,
) {
    val isWeekly = pkg.id == "weekly"
    val isMonthly = pkg.id == "monthly"
    val artworkRes = when (pkg.id) {
        "weekly_lite" -> R.drawable.img_pkg_lite
        "weekly" -> R.drawable.img_pkg_weekly
        "monthly" -> R.drawable.img_pkg_monthly
        else -> R.drawable.img_pkg_weekly
    }
    val borderAccent = when {
        isMonthly -> SoulAmber.copy(alpha = 0.65f)
        isWeekly -> SoulCrimsonBright.copy(alpha = 0.8f)
        else -> SoulDivider
    }
    val badgeColor = when {
        isMonthly -> SoulAmber
        isWeekly -> SoulCrimsonBright
        else -> SoulCrimsonGlow
    }
    val title = if (strings.isSinhala) pkg.nameSi else pkg.nameEn
    val desc = if (strings.isSinhala) pkg.descriptionSi else pkg.descriptionEn
    val badge = if (strings.isSinhala) pkg.badgeSi else pkg.badgeEn

    SoulCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("package_card_${pkg.id}"),
        borderColor = borderAccent,
        backgroundColor = SoulSurface,
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            SoulCarbon,
                            if (isWeekly) SoulCrimsonDeep.copy(alpha = 0.22f)
                            else if (isMonthly) SoulAmber.copy(alpha = 0.08f)
                            else SoulSurface,
                        )
                    )
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoulObsidian)
                    .border(1.dp, borderAccent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            ) {
                Image(
                    painter = painterResource(id = artworkRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (badge.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColor.copy(alpha = 0.16f))
                            .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isWeekly) Icons.Filled.LocalFireDepartment else Icons.Filled.Diamond,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = SoulWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (desc.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoulSilver,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = FormatUtils.formatLkr(pkg.priceLkr),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = SoulCrimsonGlow,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        ) {
            GlowingRedButton(
                text = strings.selectPackage,
                leadingIcon = Icons.Filled.Diamond,
                onClick = onClick,
                testTag = "select_pkg_${pkg.id}",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
