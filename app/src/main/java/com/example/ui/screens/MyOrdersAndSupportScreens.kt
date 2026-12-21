package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PaymentMethod
import com.example.data.StoreConfig
import com.example.data.TopUpOrder
import com.example.data.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.SoulStrings
import com.example.ui.components.GlowingRedButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoulCard
import com.example.ui.components.WhatsAppButton
import com.example.ui.theme.SoulCarbon
import com.example.ui.theme.SoulCrimson
import com.example.ui.theme.SoulCrimsonGlow
import com.example.ui.theme.SoulDanger
import com.example.ui.theme.SoulDivider
import com.example.ui.theme.SoulEmerald
import com.example.ui.theme.SoulMuted
import com.example.ui.theme.SoulOutline
import com.example.ui.theme.SoulSilver
import com.example.ui.theme.SoulWhatsAppGreen
import com.example.ui.theme.SoulWhite
import com.example.util.FormatUtils
import com.example.util.WhatsAppHelper

@Composable
fun MyOrdersScreen(
    ordersState: UiState<List<TopUpOrder>>,
    storeConfig: StoreConfig,
    strings: SoulStrings,
    onBrowsePackages: () -> Unit,
    onViewReceipt: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        SectionHeader(title = strings.myOrdersTitle)
        Spacer(modifier = Modifier.height(14.dp))

        when (ordersState) {
            is UiState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = SoulCrimson)
            }

            is UiState.Error -> SoulCard(borderColor = SoulDanger.copy(alpha = 0.5f)) {
                Text(ordersState.message, color = SoulDanger, style = MaterialTheme.typography.bodyMedium)
            }

            is UiState.Success -> {
                val orders = ordersState.data
                if (orders.isEmpty()) {
                    SoulCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = SoulDivider,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SoulCarbon)
                                    .border(1.dp, SoulCrimson.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = null,
                                    tint = SoulCrimsonGlow,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(strings.myOrdersEmptyTitle, style = MaterialTheme.typography.titleLarge, color = SoulWhite)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.myOrdersEmptyBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoulMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            GlowingRedButton(
                                text = strings.browsePackagesBtn,
                                onClick = onBrowsePackages,
                                testTag = "empty_browse_packages_btn",
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items(orders, key = { it.id }) { order ->
                            CustomerOrderCard(
                                order = order,
                                strings = strings,
                                onViewReceipt = { onViewReceipt(order.id) },
                                onMessageStore = {
                                    WhatsAppHelper.openWhatsApp(
                                        context,
                                        storeConfig.whatsappNumber,
                                        WhatsAppHelper.buildOrderMessage(order),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: TopUpOrder,
    strings: SoulStrings,
    onViewReceipt: () -> Unit,
    onMessageStore: () -> Unit,
) {
    val pkgName = if (strings.isSinhala) order.packageNameSi else order.packageNameEn
    val methodName = if (order.paymentMethodEnum == PaymentMethod.EZ_CASH) strings.ezCashLabel else strings.bankTransferLabel

    SoulCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(order.orderRef, style = MaterialTheme.typography.labelMedium, color = SoulCrimsonGlow, fontWeight = FontWeight.Bold)
                Text(pkgName, style = MaterialTheme.typography.titleLarge, color = SoulWhite)
            }
            OrderStatusBadge(status = order.statusEnum, strings = strings)
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = SoulDivider)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${strings.playerUidLabel}: ${order.playerUid}", style = MaterialTheme.typography.bodySmall, color = SoulSilver)
            Text(
                FormatUtils.formatLkr(order.amountLkr),
                style = MaterialTheme.typography.titleMedium,
                color = SoulWhite,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(methodName, style = MaterialTheme.typography.bodySmall, color = SoulMuted)
            Text(
                text = if (order.paymentVerified) strings.verifiedBadge else strings.awaitingVerifyBadge,
                style = MaterialTheme.typography.labelSmall,
                color = if (order.paymentVerified) SoulEmerald else SoulMuted,
            )
        }
        Text(
            text = FormatUtils.formatTimestamp(order.createdAt?.toDate()),
            style = MaterialTheme.typography.labelSmall,
            color = SoulMuted,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (order.adminNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = SoulCarbon,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SoulDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${strings.adminNoteLabel}: ${order.adminNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoulSilver,
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (order.hasReceipt) {
                OutlinedButton(
                    onClick = onViewReceipt,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SoulOutline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = SoulCrimsonGlow, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.viewReceiptBtn, color = SoulWhite, style = MaterialTheme.typography.labelMedium)
                }
            }
            OutlinedButton(
                onClick = onMessageStore,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SoulWhatsAppGreen.copy(alpha = 0.55f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Filled.Chat, contentDescription = null, tint = SoulWhatsAppGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.messageStoreBtn, color = SoulWhatsAppGreen, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun SupportProfileScreen(
    userEmail: String,
    isAdmin: Boolean,
    storeConfig: StoreConfig,
    language: AppLanguage,
    strings: SoulStrings,
    onToggleLanguage: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(title = strings.navSupport)

        // Account Card
        SoulCard(borderColor = SoulCrimson.copy(alpha = 0.4f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoulCarbon)
                        .border(1.dp, SoulCrimson.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = SoulCrimsonGlow)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.signedInAs, style = MaterialTheme.typography.labelSmall, color = SoulMuted)
                    Text(
                        text = userEmail.ifBlank { "Google Account" },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SoulWhite,
                    )
                }
                LanguageTogglePill(currentLanguage = language, onToggle = onToggleLanguage)
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(14.dp))
                GlowingRedButton(
                    text = strings.adminTitle,
                    leadingIcon = Icons.Filled.AdminPanelSettings,
                    onClick = onOpenAdmin,
                    testTag = "support_open_admin_button",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // How it works
        SoulCard {
            Text(strings.howItWorksTitle, style = MaterialTheme.typography.titleMedium, color = SoulCrimsonGlow)
            Spacer(modifier = Modifier.height(10.dp))
            listOf(strings.step1Text, strings.step2Text, strings.step3Text, strings.step4Text).forEach { step ->
                Text(
                    text = step,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoulSilver,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }

        // WhatsApp Support CTA
        WhatsAppButton(
            text = strings.contactWhatsAppBtn,
            leadingIcon = Icons.Filled.Chat,
            testTag = "support_whatsapp_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                WhatsAppHelper.openWhatsApp(
                    context,
                    storeConfig.whatsappNumber,
                    "Hello Soul Top Up Store! I need help with a Free Fire membership top-up.",
                )
            },
        )

        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SoulDanger.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("sign_out_button"),
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = SoulDanger, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.signOutBtn, color = SoulDanger, style = MaterialTheme.typography.labelLarge)
        }
    }
}
