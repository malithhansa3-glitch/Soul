package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.OrderReceipt
import com.example.data.OrderStatus
import com.example.data.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.SoulStrings
import com.example.ui.theme.SoulAmber
import com.example.ui.theme.SoulAmberBg
import com.example.ui.theme.SoulCarbon
import com.example.ui.theme.SoulCrimson
import com.example.ui.theme.SoulCrimsonBright
import com.example.ui.theme.SoulCrimsonDeep
import com.example.ui.theme.SoulCrimsonGlow
import com.example.ui.theme.SoulCyan
import com.example.ui.theme.SoulCyanBg
import com.example.ui.theme.SoulDanger
import com.example.ui.theme.SoulDangerBg
import com.example.ui.theme.SoulDivider
import com.example.ui.theme.SoulEmerald
import com.example.ui.theme.SoulEmeraldBg
import com.example.ui.theme.SoulMuted
import com.example.ui.theme.SoulObsidian
import com.example.ui.theme.SoulSilver
import com.example.ui.theme.SoulSurface
import com.example.ui.theme.SoulSurfaceElevated
import com.example.ui.theme.SoulWhatsAppDark
import com.example.ui.theme.SoulWhatsAppGreen
import com.example.ui.theme.SoulWhite
import com.example.util.ReceiptImageProcessor

@Composable
fun GlowingRedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    testTag: String = "glowing_red_button",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) 0.97f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "btnScale",
    )

    val infinite = rememberInfiniteTransition(label = "btnGlow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )

    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(SoulCrimsonDeep, SoulCrimson, SoulCrimsonBright))
    } else {
        Brush.horizontalGradient(listOf(SoulDivider, SoulDivider))
    }

    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 52.dp)
            .then(
                if (enabled && !loading) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = SoulCrimsonBright.copy(alpha = glowAlpha * 0.4f),
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                        )
                    }
                } else Modifier
            )
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = SoulCrimson,
                spotColor = SoulCrimsonBright,
            )
            .clip(RoundedCornerShape(14.dp))
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (enabled) SoulCrimsonGlow.copy(alpha = 0.6f) else SoulDivider,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !loading,
                onClick = onClick,
            )
            .testTag(testTag)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = SoulWhite,
                strokeWidth = 2.4.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (enabled) SoulWhite else SoulMuted,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) SoulWhite else SoulMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun WhatsAppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    testTag: String = "whatsapp_button",
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SoulWhatsAppGreen,
            contentColor = SoulObsidian,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = SoulObsidian,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SoulCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SoulDivider,
    backgroundColor: Color = SoulSurface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun BrandLogoMark(
    sizeDp: Int = 38,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SoulCarbon)
            .border(1.dp, SoulCrimson.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_soul_logo),
            contentDescription = "Soul Top Up Store logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size((sizeDp - 2).dp)
                .clip(RoundedCornerShape(9.dp)),
        )
    }
}

@Composable
fun LanguageTogglePill(
    currentLanguage: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = SoulSurfaceElevated,
        border = BorderStroke(1.dp, SoulCrimson.copy(alpha = 0.4f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("language_toggle_button"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = "Switch language",
                tint = SoulCrimsonGlow,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (currentLanguage == AppLanguage.EN) "සිං" else "EN",
                style = MaterialTheme.typography.labelMedium,
                color = SoulWhite,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun OrderStatusBadge(
    status: OrderStatus,
    strings: SoulStrings,
    modifier: Modifier = Modifier,
) {
    val (label, fg, bg, icon) = when (status) {
        OrderStatus.PENDING_VERIFICATION -> Quad(strings.statusPending, SoulAmber, SoulAmberBg, Icons.Filled.HourglassTop)
        OrderStatus.PROCESSING -> Quad(strings.statusProcessing, SoulCyan, SoulCyanBg, Icons.Filled.Sync)
        OrderStatus.APPROVED -> Quad(strings.statusApproved, SoulEmerald, SoulEmeraldBg, Icons.Filled.Verified)
        OrderStatus.COMPLETED -> Quad(strings.statusCompleted, SoulEmerald, SoulEmeraldBg, Icons.Filled.CheckCircle)
        OrderStatus.REJECTED -> Quad(strings.statusRejected, SoulDanger, SoulDangerBg, Icons.Filled.Cancel)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CopyableInfoRow(
    label: String,
    value: String,
    copyContentDescription: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SoulCarbon)
            .border(1.dp, SoulDivider, RoundedCornerShape(10.dp))
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SoulMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = SoulWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = copyContentDescription,
                tint = SoulCrimsonGlow,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun ReceiptViewerDialog(
    state: UiState<OrderReceipt?>,
    strings: SoulStrings,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = SoulSurface,
            border = BorderStroke(1.dp, SoulCrimson.copy(alpha = 0.45f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = SoulCrimsonGlow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.receiptDialogTitle, style = MaterialTheme.typography.titleLarge, color = SoulWhite)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeBtn, tint = SoulSilver)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                when (state) {
                    is UiState.Loading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = SoulCrimson)
                    }
                    is UiState.Error -> Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoulDanger,
                    )
                    is UiState.Success -> {
                        val bitmap: Bitmap? = remember(state.data?.imageBase64) {
                            state.data?.imageBase64?.let { ReceiptImageProcessor.decodeBase64(it) }
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = strings.receiptDialogTitle,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 220.dp, max = 460.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SoulObsidian),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(strings.receiptNotFound, color = SoulMuted, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(strings.closeBtn, color = SoulCrimsonGlow)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(SoulCrimsonBright, SoulCrimsonDeep))),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = SoulWhite,
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SoulMuted,
                modifier = Modifier.padding(start = 14.dp),
            )
        }
    }
}

@Composable
fun TrustBadgeChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = SoulCrimsonGlow,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SoulCarbon)
            .border(1.dp, SoulDivider, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SoulSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PulsingLiveDot(
    color: Color = SoulWhatsAppGreen,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "liveDot")
    val alpha by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dotAlpha",
    )
    Box(
        modifier = modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}

@Composable
fun SubtleWhatsAppBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SoulWhatsAppDark)
            .border(1.dp, SoulWhatsAppGreen.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        PulsingLiveDot(color = SoulWhatsAppGreen)
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
