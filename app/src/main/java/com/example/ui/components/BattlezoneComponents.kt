package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BookingStatus
import com.example.data.PaymentStatus
import com.example.data.StationCategory
import com.example.data.StationStatus
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.decodeBase64ToImageBitmap
import com.example.util.formatCountdown

fun categoryAccentColor(category: StationCategory): Color = when (category) {
    StationCategory.PS5 -> NeonCyan
    StationCategory.PC -> Color(0xFF4C8DFF)
    StationCategory.RACING_SIM -> SolarAmber
    StationCategory.VR -> ElectricViolet
    StationCategory.ARCADE -> CrimsonPulse
    StationCategory.BOARD_GAME -> CyberEmerald
}

fun categoryIcon(category: StationCategory): ImageVector = when (category) {
    StationCategory.PS5 -> Icons.Default.SportsEsports
    StationCategory.PC -> Icons.Default.Computer
    StationCategory.RACING_SIM -> Icons.Default.DirectionsCar
    StationCategory.VR -> Icons.Default.ViewInAr
    StationCategory.ARCADE -> Icons.Default.VideogameAsset
    StationCategory.BOARD_GAME -> Icons.Default.Extension
}

fun stationStatusColor(status: StationStatus): Color = when (status) {
    StationStatus.AVAILABLE -> CyberEmerald
    StationStatus.OCCUPIED -> CrimsonPulse
    StationStatus.MAINTENANCE -> SolarAmber
}

fun paymentStatusColor(status: PaymentStatus): Color = when (status) {
    PaymentStatus.PENDING_PAYMENT -> SolarAmber
    PaymentStatus.PENDING_VERIFICATION -> NeonCyan
    PaymentStatus.APPROVED -> CyberEmerald
    PaymentStatus.REJECTED -> CrimsonPulse
}

fun bookingStatusColor(status: BookingStatus): Color = when (status) {
    BookingStatus.PENDING -> SolarAmber
    BookingStatus.ACTIVE -> NeonCyan
    BookingStatus.COMPLETED -> CyberEmerald
    BookingStatus.CANCELLED -> CrimsonPulse
}

@Composable
fun NeonStatusPill(
    label: String,
    color: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(13.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(color),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color,
            )
        }
    }
}

@Composable
fun LiveCountdownBadge(
    remainingMs: Long,
    modifier: Modifier = Modifier,
) {
    val active = remainingMs > 0L
    val color = if (active) NeonCyan else SolarAmber
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = "Live session timer",
                tint = color,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = if (active) formatCountdown(remainingMs) else "TIME UP",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFont),
                color = color,
            )
        }
    }
}

@Composable
fun GoogleMapsReviewBanner(
    onRateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onRateClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_rate_google_maps_button"),
        shape = RoundedCornerShape(20.dp),
        color = CarbonSurface,
        border = BorderStroke(
            1.2.dp,
            Brush.horizontalGradient(listOf(SolarAmber, NeonCyan)),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            SolarAmber.copy(alpha = 0.14f),
                            ObsidianVoid.copy(alpha = 0.2f),
                            NeonCyan.copy(alpha = 0.10f),
                        ),
                    ),
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SolarAmber.copy(alpha = 0.2f),
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Google Maps Review",
                        tint = SolarAmber,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    repeat(5) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GOOGLE MAPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarAmber,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Rate Us on Google Maps",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Love gaming at Battlezone9t? Drop a 5-star review!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SolarAmber,
            ) {
                Text(
                    text = "RATE",
                    style = MaterialTheme.typography.labelLarge,
                    color = ObsidianVoid,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
fun GoogleMapsReviewModal(
    stationLabel: String,
    onRateNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(5) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = SolarAmber,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
        title = {
            Text(
                text = "GG! How was your session?",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Text(
                text = "Your $stationLabel session at Battlezone9t is complete! Support the cafe by leaving a quick review on Google Maps.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        },
        confirmButton = {
            Button(
                onClick = onRateNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SolarAmber,
                    contentColor = ObsidianVoid,
                ),
                modifier = Modifier.testTag("modal_rate_google_maps_button"),
            ) {
                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rate on Google Maps", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("modal_dismiss_review_button"),
            ) {
                Text("Maybe Later", color = TextSecondary)
            }
        },
    )
}

@Composable
fun UpiQrVisualCard(
    providerTitle: String,
    accentColor: Color,
    upiId: String,
    payeeName: String,
    amountInr: Long,
    customQrBase64: String,
    onCopyUpiId: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val decodedBitmap = remember(customQrBase64) {
        decodeBase64ToImageBitmap(customQrBase64)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ElevatedSlate,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "$providerTitle QR",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                }
                NeonStatusPill(
                    label = if (decodedBitmap != null) "Custom Cafe QR" else "UPI ID Ready",
                    color = accentColor,
                )
            }

            // Crisp White QR Container
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.size(196.dp),
            ) {
                if (decodedBitmap != null) {
                    Image(
                        bitmap = decodedBitmap,
                        contentDescription = "$providerTitle uploaded QR code",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                    )
                } else {
                    StylizedUpiQrPattern(
                        seed = "$upiId|$amountInr|$providerTitle",
                        accent = accentColor,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    )
                }
            }

            // UPI ID Copy Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = payeeName,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                        Text(
                            text = upiId,
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFont),
                            color = TextPrimary,
                        )
                    }
                    IconButton(
                        onClick = onCopyUpiId,
                        modifier = Modifier.testTag("copy_upi_id_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy UPI ID",
                            tint = NeonCyan,
                        )
                    }
                }
            }

            if (decodedBitmap == null) {
                Text(
                    text = "Tip: Admin can upload their real GPay/Paytm QR image in Owner Settings, or tap a Direct UPI button below to pay straight to $upiId.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun StylizedUpiQrPattern(
    seed: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val grid = 15
        val cellW = size.width / grid
        val cellH = size.height / grid
        val dark = Color(0xFF090B12)

        fun drawFinder(startCol: Int, startRow: Int) {
            for (r in 0..4) {
                for (c in 0..4) {
                    val outer = r == 0 || r == 4 || c == 0 || c == 4
                    val inner = r == 2 && c == 2
                    if (outer || inner) {
                        drawRect(
                            color = if (inner) accent else dark,
                            topLeft = Offset((startCol + c) * cellW, (startRow + r) * cellH),
                            size = Size(cellW * 0.92f, cellH * 0.92f),
                        )
                    }
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(grid - 5, 0)
        drawFinder(0, grid - 5)

        var hash = seed.hashCode()
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inTopLeft = r < 6 && c < 6
                val inTopRight = r < 6 && c >= grid - 6
                val inBottomLeft = r >= grid - 6 && c < 6
                if (inTopLeft || inTopRight || inBottomLeft) continue
                hash = (hash * 31 + r * 17 + c * 13) xor (hash ushr 7)
                if ((hash and 1) == 0) {
                    drawRect(
                        color = dark,
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW * 0.88f, cellH * 0.88f),
                    )
                }
            }
        }
    }
}

fun statusIconFor(status: StationStatus): ImageVector = when (status) {
    StationStatus.AVAILABLE -> Icons.Default.CheckCircle
    StationStatus.OCCUPIED -> Icons.Default.Schedule
    StationStatus.MAINTENANCE -> Icons.Default.Build
}
