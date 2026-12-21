package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import com.example.data.PaymentMethod
import com.example.data.TopUpOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

data class EncodedReceipt(
    val base64: String,
    val mimeType: String,
    val previewBitmap: Bitmap,
)

object ReceiptImageProcessor {
    private const val MAX_DIMENSION = 720
    private const val MAX_BASE64_CHARS = 320_000

    suspend fun compressUri(context: Context, uri: Uri): EncodedReceipt? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sampleSize = 1
            val longest = max(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > MAX_DIMENSION * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@withContext null

            val scale = minOf(
                1f,
                MAX_DIMENSION.toFloat() / max(decoded.width, decoded.height).toFloat(),
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                decoded
            }

            var quality = 78
            var encoded = ""
            while (quality >= 35) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (b64.length <= MAX_BASE64_CHARS) {
                    encoded = b64
                    break
                }
                quality -= 10
            }

            if (encoded.isEmpty()) return@withContext null
            EncodedReceipt(
                base64 = encoded,
                mimeType = "image/jpeg",
                previewBitmap = scaled,
            )
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64(base64: String): Bitmap? = try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

object FormatUtils {
    fun formatLkr(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return "LKR ${nf.format(amount)}"
    }

    fun formatTimestamp(date: Date?): String {
        if (date == null) return "—"
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(date)
    }

    fun generateOrderRef(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val randomSuffix = (1..6).map { alphabet.random() }.joinToString("")
        return "SOUL-$randomSuffix"
    }

    fun normalizeWhatsAppDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("94") && digits.length >= 11 -> digits
            digits.startsWith("0") && digits.length == 10 -> "94${digits.drop(1)}"
            digits.length == 9 -> "94$digits"
            else -> digits
        }
    }
}

object WhatsAppHelper {
    fun buildOrderMessage(order: TopUpOrder): String {
        val methodLabel = if (order.paymentMethodEnum == PaymentMethod.EZ_CASH) "eZ Cash" else "Bank Transfer"
        val receiptLine = if (order.hasReceipt) "Uploaded in App" else "Pending / Not attached"
        val refLine = order.paymentRef.ifBlank { order.orderRef }
        return buildString {
            appendLine("SOUL TOP UP STORE - NEW ORDER")
            appendLine("----------------------------")
            appendLine("Order Ref: ${order.orderRef}")
            appendLine("Player UID: ${order.playerUid}")
            appendLine("Player Name: ${order.playerName}")
            appendLine("Customer WhatsApp: ${order.whatsappNumber}")
            appendLine("Package: ${order.packageNameEn}")
            appendLine("Amount: ${FormatUtils.formatLkr(order.amountLkr)}")
            appendLine("Payment Method: $methodLabel")
            appendLine("Payment Ref: $refLine")
            appendLine("Receipt: $receiptLine")
            appendLine("Status: Pending Admin Verification")
        }.trim()
    }

    fun openWhatsApp(context: Context, phoneNumber: String, message: String) {
        val digits = FormatUtils.normalizeWhatsAppDigits(phoneNumber)
        val encoded = Uri.encode(message)
        val url = "https://wa.me/$digits?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard(context, "Order Details", message, "WhatsApp not found. Details copied!")
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }
}
