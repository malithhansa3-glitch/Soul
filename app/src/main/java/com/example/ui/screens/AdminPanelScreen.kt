package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MembershipPackage
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.StoreConfig
import com.example.data.TopUpOrder
import com.example.data.UiState
import com.example.i18n.SoulStrings
import com.example.ui.components.GlowingRedButton
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoulCard
import com.example.ui.theme.SoulAmber
import com.example.ui.theme.SoulCarbon
import com.example.ui.theme.SoulCrimson
import com.example.ui.theme.SoulCrimsonGlow
import com.example.ui.theme.SoulCrimsonTint
import com.example.ui.theme.SoulCyan
import com.example.ui.theme.SoulDanger
import com.example.ui.theme.SoulDivider
import com.example.ui.theme.SoulEmerald
import com.example.ui.theme.SoulMuted
import com.example.ui.theme.SoulOutline
import com.example.ui.theme.SoulSilver
import com.example.ui.theme.SoulSurface
import com.example.ui.theme.SoulWhatsAppGreen
import com.example.ui.theme.SoulWhite
import com.example.util.FormatUtils
import com.example.util.WhatsAppHelper

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    ordersState: UiState<List<TopUpOrder>>,
    packages: List<MembershipPackage>,
    storeConfig: StoreConfig,
    isBusy: Boolean,
    strings: SoulStrings,
    onViewReceipt: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, status: OrderStatus, verified: Boolean, note: String?) -> Unit,
    onSavePackage: (MembershipPackage) -> Unit,
    onSaveConfig: (StoreConfig) -> Unit,
    onSeedDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isAdmin) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            SoulCard(borderColor = SoulCrimson.copy(alpha = 0.5f)) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = SoulCrimsonGlow, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(strings.adminRestrictedTitle, style = MaterialTheme.typography.headlineMedium, color = SoulWhite)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        strings.adminRestrictedBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoulSilver,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val allOrders = (ordersState as? UiState.Success)?.data ?: emptyList()

    val totalSalesLkr = remember(allOrders) {
        allOrders.filter { it.paymentVerified || it.statusEnum == OrderStatus.APPROVED || it.statusEnum == OrderStatus.COMPLETED }
            .sumOf { it.amountLkr }
    }
    val pendingCount = remember(allOrders) { allOrders.count { it.statusEnum == OrderStatus.PENDING_VERIFICATION } }
    val approvedCount = remember(allOrders) { allOrders.count { it.statusEnum == OrderStatus.APPROVED || it.statusEnum == OrderStatus.COMPLETED } }
    val rejectedCount = remember(allOrders) { allOrders.count { it.statusEnum == OrderStatus.REJECTED } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SoulCrimsonGlow, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(8.dp))
                SectionHeader(title = strings.adminTitle, subtitle = strings.adminSubtitle)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KpiTile(strings.kpiTotalSales, FormatUtils.formatLkr(totalSalesLkr), SoulEmerald, Modifier.weight(1.4f))
                KpiTile(strings.kpiPending, pendingCount.toString(), SoulAmber, Modifier.weight(0.8f))
                KpiTile(strings.kpiApproved, approvedCount.toString(), SoulCyan, Modifier.weight(0.8f))
                KpiTile(strings.kpiRejected, rejectedCount.toString(), SoulDanger, Modifier.weight(0.8f))
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SoulCarbon,
            contentColor = SoulWhite,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = SoulCrimsonGlow,
                )
            },
        ) {
            listOf(strings.adminTabOrders, strings.adminTabPrices, strings.adminTabSettings).forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedTab == idx) SoulCrimsonGlow else SoulMuted,
                        )
                    },
                    modifier = Modifier.testTag("admin_tab_$idx"),
                )
            }
        }

        when (selectedTab) {
            0 -> AdminOrdersTab(
                ordersState = ordersState,
                isBusy = isBusy,
                strings = strings,
                onViewReceipt = onViewReceipt,
                onUpdateOrderStatus = onUpdateOrderStatus,
            )
            1 -> AdminPricesTab(
                packages = packages,
                isBusy = isBusy,
                strings = strings,
                onSavePackage = onSavePackage,
                onSeedDefaults = onSeedDefaults,
            )
            2 -> AdminSettingsTab(
                storeConfig = storeConfig,
                isBusy = isBusy,
                strings = strings,
                onSaveConfig = onSaveConfig,
            )
        }
    }
}

@Composable
private fun KpiTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SoulSurface)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SoulMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AdminOrdersTab(
    ordersState: UiState<List<TopUpOrder>>,
    isBusy: Boolean,
    strings: SoulStrings,
    onViewReceipt: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, status: OrderStatus, verified: Boolean, note: String?) -> Unit,
) {
    var filter by remember { mutableStateOf<OrderStatus?>(null) }
    var rejectingOrder by remember { mutableStateOf<TopUpOrder?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                null to strings.filterAll,
                OrderStatus.PENDING_VERIFICATION to strings.filterPending,
                OrderStatus.APPROVED to strings.filterApproved,
                OrderStatus.COMPLETED to strings.filterCompleted,
                OrderStatus.REJECTED to strings.filterRejected,
            ).forEach { (status, label) ->
                FilterChip(
                    selected = filter == status,
                    onClick = { filter = status },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SoulCrimsonTint,
                        selectedLabelColor = SoulCrimsonGlow,
                        labelColor = SoulSilver,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        when (ordersState) {
            is UiState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SoulCrimson)
            }
            is UiState.Error -> Text(
                ordersState.message,
                color = SoulDanger,
                modifier = Modifier.padding(16.dp),
            )
            is UiState.Success -> {
                val filtered = ordersState.data.filter { filter == null || it.statusEnum == filter }
                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(strings.adminEmptyOrders, color = SoulMuted)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filtered, key = { it.id }) { order ->
                            AdminOrderCard(
                                order = order,
                                isBusy = isBusy,
                                strings = strings,
                                onViewReceipt = { onViewReceipt(order.id) },
                                onApprove = {
                                    onUpdateOrderStatus(order.id, OrderStatus.APPROVED, true, "Payment verified")
                                },
                                onProcessing = {
                                    onUpdateOrderStatus(order.id, OrderStatus.PROCESSING, order.paymentVerified, "Top-up in progress")
                                },
                                onComplete = {
                                    onUpdateOrderStatus(order.id, OrderStatus.COMPLETED, true, "Membership delivered")
                                },
                                onReject = {
                                    rejectingOrder = order
                                    rejectReason = ""
                                },
                                onMessageCustomer = {
                                    WhatsAppHelper.openWhatsApp(
                                        context,
                                        order.whatsappNumber,
                                        "Soul Top Up Store - Order ${order.orderRef} (${order.packageNameEn}) status: ${order.statusEnum.name}",
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (rejectingOrder != null) {
        val target = rejectingOrder!!
        AlertDialog(
            onDismissRequest = { rejectingOrder = null },
            containerColor = SoulSurface,
            title = { Text(strings.rejectDialogTitle, color = SoulWhite) },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it.take(250) },
                    label = { Text(strings.rejectReasonLabel) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoulCrimsonGlow,
                        unfocusedBorderColor = SoulOutline,
                        focusedTextColor = SoulWhite,
                        unfocusedTextColor = SoulWhite,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateOrderStatus(
                            target.id,
                            OrderStatus.REJECTED,
                            false,
                            rejectReason.ifBlank { "Payment could not be verified" },
                        )
                        rejectingOrder = null
                    },
                ) {
                    Text(strings.confirmRejectBtn, color = SoulDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectingOrder = null }) {
                    Text(strings.cancelBtn, color = SoulSilver)
                }
            },
        )
    }
}

@Composable
private fun AdminOrderCard(
    order: TopUpOrder,
    isBusy: Boolean,
    strings: SoulStrings,
    onViewReceipt: () -> Unit,
    onApprove: () -> Unit,
    onProcessing: () -> Unit,
    onComplete: () -> Unit,
    onReject: () -> Unit,
    onMessageCustomer: () -> Unit,
) {
    val methodName = if (order.paymentMethodEnum == PaymentMethod.EZ_CASH) strings.ezCashLabel else strings.bankTransferLabel
    SoulCard(borderColor = if (order.statusEnum == OrderStatus.PENDING_VERIFICATION) SoulAmber.copy(alpha = 0.55f) else SoulDivider) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(order.orderRef, style = MaterialTheme.typography.titleMedium, color = SoulCrimsonGlow)
                Text("${order.packageNameEn} • ${FormatUtils.formatLkr(order.amountLkr)}", style = MaterialTheme.typography.titleSmall, color = SoulWhite)
            }
            OrderStatusBadge(status = order.statusEnum, strings = strings)
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = SoulDivider)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Player: ${order.playerName} (UID: ${order.playerUid})", style = MaterialTheme.typography.bodySmall, color = SoulSilver)
        Text("WhatsApp: ${order.whatsappNumber} • $methodName", style = MaterialTheme.typography.bodySmall, color = SoulSilver)
        if (order.paymentRef.isNotBlank()) {
            Text("Ref: ${order.paymentRef}", style = MaterialTheme.typography.bodySmall, color = SoulAmber)
        }
        if (order.customerEmail.isNotBlank()) {
            Text("Email: ${order.customerEmail}", style = MaterialTheme.typography.labelSmall, color = SoulMuted)
        }
        Text(
            FormatUtils.formatTimestamp(order.createdAt?.toDate()),
            style = MaterialTheme.typography.labelSmall,
            color = SoulMuted,
        )
        if (order.adminNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("${strings.adminNoteLabel}: ${order.adminNote}", style = MaterialTheme.typography.bodySmall, color = SoulCyan)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (order.hasReceipt) {
                OutlinedButton(
                    onClick = onViewReceipt,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SoulCrimsonGlow.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = SoulCrimsonGlow, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(strings.viewReceiptBtn, color = SoulWhite, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = onMessageCustomer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SoulWhatsAppGreen.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Icon(Icons.Filled.Chat, contentDescription = null, tint = SoulWhatsAppGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(strings.msgCustomerBtn, color = SoulWhatsAppGreen, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onApprove,
                enabled = !isBusy,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SoulEmerald.copy(alpha = 0.6f)),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SoulEmerald, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(strings.approvePaymentBtn, color = SoulEmerald, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            OutlinedButton(
                onClick = onProcessing,
                enabled = !isBusy,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SoulCyan.copy(alpha = 0.6f)),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(Icons.Filled.Sync, contentDescription = null, tint = SoulCyan, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(strings.markProcessingBtn, color = SoulCyan, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            OutlinedButton(
                onClick = onComplete,
                enabled = !isBusy,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SoulWhite.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(Icons.Filled.DoneAll, contentDescription = null, tint = SoulWhite, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(strings.markCompletedBtn, color = SoulWhite, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            OutlinedButton(
                onClick = onReject,
                enabled = !isBusy,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SoulDanger.copy(alpha = 0.6f)),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(Icons.Filled.Cancel, contentDescription = null, tint = SoulDanger, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(strings.rejectBtn, color = SoulDanger, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}

@Composable
private fun AdminPricesTab(
    packages: List<MembershipPackage>,
    isBusy: Boolean,
    strings: SoulStrings,
    onSavePackage: (MembershipPackage) -> Unit,
    onSeedDefaults: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onSeedDefaults,
            enabled = !isBusy,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SoulOutline),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(strings.seedDefaultsBtn, color = SoulSilver, style = MaterialTheme.typography.labelLarge)
        }

        packages.sortedBy { it.sortOrder }.forEach { pkg ->
            var priceText by remember(pkg.id, pkg.priceLkr) { mutableStateOf(pkg.priceLkr.toString()) }
            var active by remember(pkg.id, pkg.active) { mutableStateOf(pkg.active) }
            SoulCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(pkg.nameEn, style = MaterialTheme.typography.titleLarge, color = SoulWhite)
                        Text(pkg.nameSi, style = MaterialTheme.typography.bodySmall, color = SoulMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.activePackageLabel, style = MaterialTheme.typography.labelSmall, color = SoulSilver)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = active,
                            onCheckedChange = { active = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = SoulCrimson),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() }.take(7) },
                    label = { Text(strings.priceLkrLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoulCrimsonGlow,
                        unfocusedBorderColor = SoulOutline,
                        focusedTextColor = SoulWhite,
                        unfocusedTextColor = SoulWhite,
                        focusedContainerColor = SoulCarbon,
                        unfocusedContainerColor = SoulCarbon,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlowingRedButton(
                    text = strings.saveChangesBtn,
                    leadingIcon = Icons.Filled.Save,
                    loading = isBusy,
                    enabled = (priceText.toLongOrNull() ?: 0L) > 0L,
                    onClick = {
                        val parsed = priceText.toLongOrNull() ?: pkg.priceLkr
                        onSavePackage(pkg.copy(priceLkr = parsed, active = active))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    storeConfig: StoreConfig,
    isBusy: Boolean,
    strings: SoulStrings,
    onSaveConfig: (StoreConfig) -> Unit,
) {
    var whatsapp by remember(storeConfig) { mutableStateOf(storeConfig.whatsappNumber) }
    var ezNum by remember(storeConfig) { mutableStateOf(storeConfig.ezCashNumber) }
    var ezName by remember(storeConfig) { mutableStateOf(storeConfig.ezCashName) }
    var bankName by remember(storeConfig) { mutableStateOf(storeConfig.bankName) }
    var bankBranch by remember(storeConfig) { mutableStateOf(storeConfig.bankBranch) }
    var bankAccNo by remember(storeConfig) { mutableStateOf(storeConfig.bankAccountNumber) }
    var bankHolder by remember(storeConfig) { mutableStateOf(storeConfig.bankAccountHolder) }
    var instEn by remember(storeConfig) { mutableStateOf(storeConfig.instructionsEn) }
    var instSi by remember(storeConfig) { mutableStateOf(storeConfig.instructionsSi) }

    LaunchedEffect(storeConfig) {
        whatsapp = storeConfig.whatsappNumber
        ezNum = storeConfig.ezCashNumber
        ezName = storeConfig.ezCashName
        bankName = storeConfig.bankName
        bankBranch = storeConfig.bankBranch
        bankAccNo = storeConfig.bankAccountNumber
        bankHolder = storeConfig.bankAccountHolder
        instEn = storeConfig.instructionsEn
        instSi = storeConfig.instructionsSi
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SoulCrimsonGlow,
        unfocusedBorderColor = SoulOutline,
        focusedTextColor = SoulWhite,
        unfocusedTextColor = SoulWhite,
        focusedContainerColor = SoulCarbon,
        unfocusedContainerColor = SoulCarbon,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SoulCard {
            OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text(strings.storeWhatsappField) }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = ezNum, onValueChange = { ezNum = it }, label = { Text(strings.ezCashNumberField) }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = ezName, onValueChange = { ezName = it }, label = { Text(strings.ezCashHolderField) }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text(strings.bankNameField) }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = bankBranch, onValueChange = { bankBranch = it }, label = { Text(strings.bankBranchField) }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = bankAccNo, onValueChange = { bankAccNo = it }, label = { Text(strings.bankAccNoField) }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = bankHolder, onValueChange = { bankHolder = it }, label = { Text(strings.bankAccHolderField) }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = instEn, onValueChange = { instEn = it }, label = { Text(strings.instructionsEnField) }, colors = fieldColors, minLines = 2, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = instSi, onValueChange = { instSi = it }, label = { Text(strings.instructionsSiField) }, colors = fieldColors, minLines = 2, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(14.dp))
            GlowingRedButton(
                text = strings.saveChangesBtn,
                leadingIcon = Icons.Filled.Save,
                loading = isBusy,
                onClick = {
                    onSaveConfig(
                        StoreConfig(
                            id = "store",
                            whatsappNumber = whatsapp,
                            ezCashNumber = ezNum,
                            ezCashName = ezName,
                            bankName = bankName,
                            bankBranch = bankBranch,
                            bankAccountNumber = bankAccNo,
                            bankAccountHolder = bankHolder,
                            instructionsEn = instEn,
                            instructionsSi = instSi,
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
