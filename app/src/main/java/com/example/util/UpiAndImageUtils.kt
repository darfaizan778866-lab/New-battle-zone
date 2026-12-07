package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val GPAY_PACKAGE = "com.google.android.apps.nbu.paisa.user"
const val PAYTM_PACKAGE = "net.one97.paytm"

fun buildUpiDeepLinkUri(
    upiId: String,
    payeeName: String,
    amountInr: Long,
    transactionNote: String,
): Uri {
    return Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", upiId.trim())
        .appendQueryParameter("pn", payeeName.trim())
        .appendQueryParameter("am", amountInr.toString())
        .appendQueryParameter("cu", "INR")
        .appendQueryParameter("tn", transactionNote.take(80))
        .build()
}

fun launchUpiPayment(
    context: Context,
    upiUri: Uri,
    preferredPackage: String? = null,
): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, upiUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (!preferredPackage.isNullOrBlank()) {
                setPackage(preferredPackage)
            }
        }
        val pm = context.packageManager
        if (intent.resolveActivity(pm) != null) {
            context.startActivity(intent)
            true
        } else if (!preferredPackage.isNullOrBlank()) {
            val fallback = Intent(Intent.ACTION_VIEW, upiUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (fallback.resolveActivity(pm) != null) {
                context.startActivity(fallback)
                true
            } else {
                false
            }
        } else {
            false
        }
    } catch (_: Exception) {
        false
    }
}

fun launchGoogleMapsReview(context: Context, rawUrl: String): Boolean {
    val cleanUrl = rawUrl.trim().ifBlank {
        "https://www.google.com/maps/search/?api=1&query=Battlezone9t+Gaming+Cafe"
    }
    val safeUrl = if (cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
        cleanUrl
    } else {
        "https://$cleanUrl"
    }
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

suspend fun compressUriToQrBase64(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@withContext null
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            ?: return@withContext null

        val maxSide = 360
        val scale = minOf(maxSide.toFloat() / decoded.width, maxSide.toFloat() / decoded.height, 1f)
        val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
        val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
        if (scaled != decoded) decoded.recycle()

        val output = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 78, output)
        scaled.recycle()
        val encoded = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
        if (encoded.length <= 340_000) encoded else null
    } catch (_: Exception) {
        null
    }
}

fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

fun formatCountdown(remainingMs: Long): String {
    if (remainingMs <= 0L) return "00:00:00"
    val totalSeconds = remainingMs / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

fun formatDateKey(daysFromToday: Int = 0): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysFromToday)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

fun formatDisplayDate(daysFromToday: Int = 0): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysFromToday)
    return when (daysFromToday) {
        0 -> "Today (${SimpleDateFormat("MMM d", Locale.US).format(cal.time)})"
        1 -> "Tomorrow (${SimpleDateFormat("MMM d", Locale.US).format(cal.time)})"
        else -> SimpleDateFormat("EEE, MMM d", Locale.US).format(cal.time)
    }
}

fun formatTimestampShort(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    return SimpleDateFormat("MMM d, hh:mm a", Locale.US).format(Date(epochMs))
}
