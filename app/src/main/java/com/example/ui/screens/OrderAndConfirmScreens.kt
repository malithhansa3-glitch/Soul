package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MembershipPackage
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.StoreConfig
import com.example.data.TopUpOrder
import com.example.i18n.SoulStrings
import com.example.ui.components.CopyableInfoRow
import com.example.ui.components.GlowingRedButton
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoulCard
import com.example.ui.components.WhatsAppButton
import com.example.ui.theme.SoulAmber
import com.example.ui.theme.SoulAmberBg
import com.example.ui.theme.SoulCarbon
import com.example.ui.theme.SoulCrimson
import com.example.ui.theme.SoulCrimsonGlow
import com.example.ui.theme.SoulCrimsonTint
import com.example.ui.theme.SoulDanger
import com.example.ui.theme.SoulDivider
import com.example.ui.theme.SoulEmerald
import com.example.ui.theme.SoulEmeraldBg
import com.example.ui.theme.SoulMuted
import com.example.ui.theme.SoulObsidian
import com.example.ui.theme.SoulOutline
import com.example.ui.theme.SoulSilver
import com.example.ui.theme.SoulSurface
import com.example.ui.theme.SoulSurfaceElevated
import com.example.ui.theme.SoulWhite
import com.example.util.EncodedReceipt
import com.example.util.FormatUtils
import com.example.util.ReceiptImageProcessor
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.launch

@Composable
fun OrderFormScreen(
    selectedPackage: MembershipPackage,
    storeConfig: StoreConfig,
    strings: SoulStrings,
    isSubmitting: Boolean,
    serverError: String?,
    onBack: () -> Unit,
    onSubmit: (
        orderRef: String,
        playerUid: String,
        playerName: String,
        whatsappNumber: String,
        paymentMethod: PaymentMethod,
        paymentRef: String,
        receiptBase64: String?,
        receiptMimeType: String?,
    ) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var playerUid by remember { mutableStateOf("") }
    var playerName by remember { mutableStateOf("") }
    var customerWhatsapp by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.EZ_CASH) }
    var paymentRef by remember { mutableStateOf("") }
    var encodedReceipt by remember { mutableStateOf<EncodedReceipt?>(null) }
    var isCompressingReceipt by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val orderRef = remember { FormatUtils.generateOrderRef() }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isCompressingReceipt = true
            localError = null
            scope.launch {
                val compressed = ReceiptImageProcessor.compressUri(context, uri)
                isCompressingReceipt = false
                if (compressed != null) {
                    encodedReceipt = compressed
                } else {
                    localError = strings.errImageTooLarge
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SoulCrimsonBrightOrGlow,
        unfocusedBorderColor = SoulOutline,
        focusedLabelColor = SoulCrimsonGlow,
        unfocusedLabelColor = SoulMuted,
        focusedTextColor = SoulWhite,
        unfocusedTextColor = SoulWhite,
        cursorColor = SoulCrimsonGlow,
        focusedContainerColor = SoulCarbon,
        unfocusedContainerColor = SoulCarbon,
    )

    val pkgName = if (strings.isSinhala) selectedPackage.nameSi else selectedPackage.nameEn
    val instructionsText = if (strings.isSinhala) storeConfig.instructionsSi else storeConfig.instructionsEn

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top back row
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("order_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backToStore,
                    tint = SoulWhite,
                )
            }
            Text(
                text = strings.orderTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = SoulWhite,
            )
        }

        // Selected Package Summary Card
        SoulCard(borderColor = SoulCrimson.copy(alpha = 0.6f), backgroundColor = SoulSurfaceElevated) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.orderSummaryLabel, style = MaterialTheme.typography.labelSmall, color = SoulCrimsonGlow)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(pkgName, style = MaterialTheme.typography.titleLarge, color = SoulWhite)
                    Text(
                        text = "${strings.orderRefLabel}: $orderRef",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoulSilver,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.formatLkr(selectedPackage.priceLkr),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoulCrimsonGlow,
                    )
                    TextButton(onClick = onBack) {
                        Text(strings.changePackage, color = SoulSilver, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Player Details Card
        SoulCard {
            OutlinedTextField(
                value = playerUid,
                onValueChange = {
                    playerUid = it.filter { ch -> ch.isDigit() }.take(15)
                    localError = null; onClearError()
                },
                label = { Text(strings.playerUidLabel) },
                placeholder = { Text(strings.playerUidPlaceholder, color = SoulMuted) },
                leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, tint = SoulCrimsonGlow) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_player_uid_input"),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = playerName,
                onValueChange = {
                    playerName = it.take(40)
                    localError = null; onClearError()
                },
                label = { Text(strings.playerNameLabel) },
                placeholder = { Text(strings.playerNamePlaceholder, color = SoulMuted) },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = SoulCrimsonGlow) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_player_name_input"),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = customerWhatsapp,
                onValueChange = {
                    customerWhatsapp = it.filter { ch -> ch.isDigit() || ch == '+' }.take(16)
                    localError = null; onClearError()
                },
                label = { Text(strings.customerWhatsappLabel) },
                placeholder = { Text(strings.customerWhatsappPlaceholder, color = SoulMuted) },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = SoulCrimsonGlow) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_whatsapp_input"),
            )
        }

        // Payment Method Selection
        SectionHeader(title = strings.paymentMethodTitle)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PaymentMethodTile(
                title = strings.ezCashLabel,
                subtitle = strings.ezCashDesc,
                icon = Icons.Filled.AccountBalanceWallet,
                selected = paymentMethod == PaymentMethod.EZ_CASH,
                onClick = { paymentMethod = PaymentMethod.EZ_CASH },
                testTag = "payment_ez_cash",
                modifier = Modifier.weight(1f),
            )
            PaymentMethodTile(
                title = strings.bankTransferLabel,
                subtitle = strings.bankTransferDesc,
                icon = Icons.Filled.AccountBalance,
                selected = paymentMethod == PaymentMethod.BANK_TRANSFER,
                onClick = { paymentMethod = PaymentMethod.BANK_TRANSFER },
                testTag = "payment_bank_transfer",
                modifier = Modifier.weight(1f),
            )
        }

        // Dynamic Payment Instructions
        SoulCard(borderColor = SoulCrimson.copy(alpha = 0.35f)) {
            Text(
                text = strings.paymentInstructionsTitle,
                style = MaterialTheme.typography.titleMedium,
                color = SoulCrimsonGlow,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = instructionsText,
                style = MaterialTheme.typography.bodySmall,
                color = SoulSilver,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (paymentMethod == PaymentMethod.EZ_CASH) {
                CopyableInfoRow(
                    label = strings.ezCashWalletLabel,
                    value = storeConfig.ezCashNumber,
                    copyContentDescription = strings.copyAction,
                    onCopy = {
                        WhatsAppHelper.copyToClipboard(context, "eZ Cash", storeConfig.ezCashNumber, strings.copiedToast)
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                CopyableInfoRow(
                    label = strings.accountNameLabel,
                    value = storeConfig.ezCashName,
                    copyContentDescription = strings.copyAction,
                    onCopy = {
                        WhatsAppHelper.copyToClipboard(context, "Name", storeConfig.ezCashName, strings.copiedToast)
                    },
                )
            } else {
                CopyableInfoRow(
                    label = strings.bankNameLabel,
                    value = "${storeConfig.bankName}${if (storeConfig.bankBranch.isNotBlank()) " • ${storeConfig.bankBranch}" else ""}",
                    copyContentDescription = strings.copyAction,
                    onCopy = {
                        WhatsAppHelper.copyToClipboard(context, "Bank", storeConfig.bankName, strings.copiedToast)
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                CopyableInfoRow(
                    label = strings.accountNumberLabel,
                    value = storeConfig.bankAccountNumber,
                    copyContentDescription = strings.copyAction,
                    onCopy = {
                        WhatsAppHelper.copyToClipboard(context, "Account", storeConfig.bankAccountNumber, strings.copiedToast)
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                CopyableInfoRow(
                    label = strings.accountNameLabel,
                    value = storeConfig.bankAccountHolder,
                    copyContentDescription = strings.copyAction,
                    onCopy = {
                        WhatsAppHelper.copyToClipboard(context, "Holder", storeConfig.bankAccountHolder, strings.copiedToast)
                    },
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = paymentRef,
                onValueChange = {
                    paymentRef = it.take(60)
                    localError = null; onClearError()
                },
                label = { Text(strings.paymentRefLabel) },
                placeholder = { Text(strings.paymentRefPlaceholder, color = SoulMuted) },
                leadingIcon = { Icon(Icons.Filled.Tag, contentDescription = null, tint = SoulCrimsonGlow) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_payment_ref_input"),
            )
        }

        // Receipt Upload Card
        SoulCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = SoulCrimsonGlow)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.receiptTitle, style = MaterialTheme.typography.titleMedium, color = SoulWhite)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(strings.receiptSubtitle, style = MaterialTheme.typography.bodySmall, color = SoulMuted)
            Spacer(modifier = Modifier.height(12.dp))

            val previewBitmap: Bitmap? = encodedReceipt?.previewBitmap
            if (isCompressingReceipt) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = SoulCrimson)
                }
            } else if (previewBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoulObsidian)
                        .border(1.dp, SoulEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = strings.receiptTitle,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 240.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoulEmeraldBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SoulEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.receiptAttachedBadge, style = MaterialTheme.typography.labelSmall, color = SoulEmerald)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SoulCrimsonGlow.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("upload_receipt_button"),
            ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = SoulCrimsonGlow, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (encodedReceipt == null) strings.uploadReceiptButton else strings.changeReceiptButton,
                    color = SoulWhite,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        // Validation / Error display
        val displayError = localError ?: serverError
        AnimatedVisibility(visible = displayError != null) {
            Surface(
                color = SoulCrimsonTint,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SoulDanger.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = displayError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoulDanger,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // Total & Submit Bar
        SoulCard(borderColor = SoulCrimson.copy(alpha = 0.55f), backgroundColor = SoulSurfaceElevated) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.totalPayableLabel, style = MaterialTheme.typography.labelLarge, color = SoulSilver)
                Text(
                    text = FormatUtils.formatLkr(selectedPackage.priceLkr),
                    style = MaterialTheme.typography.headlineLarge,
                    color = SoulCrimsonGlow,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = SoulAmber, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.manualVerifyDisclaimer,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoulAmber,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            GlowingRedButton(
                text = strings.submitOrderButton,
                loading = isSubmitting,
                enabled = !isCompressingReceipt,
                testTag = "submit_order_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val cleanUid = playerUid.trim()
                    val cleanName = playerName.trim()
                    val cleanPhoneDigits = customerWhatsapp.filter { it.isDigit() }
                    when {
                        cleanUid.length !in 5..15 -> localError = strings.errUidInvalid
                        cleanName.length !in 2..40 -> localError = strings.errNameInvalid
                        cleanPhoneDigits.length !in 9..15 -> localError = strings.errPhoneInvalid
                        encodedReceipt == null && paymentRef.trim().isEmpty() -> localError = strings.errReceiptOrRefRequired
                        else -> {
                            localError = null
                            onSubmit(
                                orderRef,
                                cleanUid,
                                cleanName,
                                customerWhatsapp.trim(),
                                paymentMethod,
                                paymentRef.trim(),
                                encodedReceipt?.base64,
                                encodedReceipt?.mimeType,
                            )
                        }
                    }
                },
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

private val SoulCrimsonBrightOrGlow = SoulCrimsonGlow

@Composable
private fun PaymentMethodTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SoulCrimsonTint else SoulSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SoulCrimsonGlow else SoulDivider,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) SoulCrimsonGlow else SoulMuted,
                    modifier = Modifier.size(22.dp),
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = SoulCrimsonGlow,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SoulWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SoulMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun OrderConfirmationScreen(
    order: TopUpOrder,
    storeConfig: StoreConfig,
    strings: SoulStrings,
    onViewMyOrders: () -> Unit,
    onBackToStore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToStore)
    val context = LocalContext.current
    val message = remember(order) { WhatsAppHelper.buildOrderMessage(order) }
    val pkgDisplay = if (strings.isSinhala) order.packageNameSi else order.packageNameEn
    val methodDisplay = if (order.paymentMethodEnum == PaymentMethod.EZ_CASH) strings.ezCashLabel else strings.bankTransferLabel

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(SoulAmberBg)
                .border(2.dp, SoulAmber, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.HourglassTop,
                contentDescription = strings.confirmTitle,
                tint = SoulAmber,
                modifier = Modifier.size(42.dp),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = strings.confirmTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = SoulWhite,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.confirmSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SoulSilver,
                textAlign = TextAlign.Center,
            )
        }

        OrderStatusBadge(status = OrderStatus.PENDING_VERIFICATION, strings = strings)

        SoulCard(modifier = Modifier.fillMaxWidth(), borderColor = SoulCrimson.copy(alpha = 0.45f)) {
            ConfirmDetailRow(strings.orderRefLabel, order.orderRef, highlight = true)
            HorizontalDivider(color = SoulDivider, modifier = Modifier.padding(vertical = 8.dp))
            ConfirmDetailRow(strings.playerUidLabel, order.playerUid)
            ConfirmDetailRow(strings.playerNameLabel, order.playerName)
            ConfirmDetailRow(strings.customerWhatsappLabel, order.whatsappNumber)
            ConfirmDetailRow(strings.orderSummaryLabel, pkgDisplay)
            ConfirmDetailRow(strings.paymentMethodTitle, methodDisplay)
            if (order.paymentRef.isNotBlank()) {
                ConfirmDetailRow(strings.paymentRefLabel, order.paymentRef)
            }
            HorizontalDivider(color = SoulDivider, modifier = Modifier.padding(vertical = 8.dp))
            ConfirmDetailRow(strings.totalPayableLabel, FormatUtils.formatLkr(order.amountLkr), highlight = true)
        }

        WhatsAppButton(
            text = strings.sendToWhatsapp,
            leadingIcon = Icons.Filled.Chat,
            testTag = "confirm_send_whatsapp_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                WhatsAppHelper.openWhatsApp(context, storeConfig.whatsappNumber, message)
            },
        )

        OutlinedButton(
            onClick = {
                WhatsAppHelper.copyToClipboard(context, "Order Details", message, strings.copiedToast)
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SoulOutline),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("copy_order_details_button"),
        ) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = SoulSilver, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.copyDetailsButton, color = SoulWhite, style = MaterialTheme.typography.labelLarge)
        }

        GlowingRedButton(
            text = strings.viewMyOrders,
            onClick = onViewMyOrders,
            testTag = "confirm_view_orders_button",
            modifier = Modifier.fillMaxWidth(),
        )

        TextButton(onClick = onBackToStore, modifier = Modifier.testTag("confirm_back_store_button")) {
            Text(strings.backToStore, color = SoulSilver)
        }
    }
}

@Composable
private fun ConfirmDetailRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = SoulMuted)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (highlight) SoulCrimsonGlow else SoulWhite,
            textAlign = TextAlign.End,
        )
    }
}
