package com.example.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.CafeConfig
import com.example.data.PaymentStatus
import com.example.ui.components.LiveCountdownBadge
import com.example.ui.components.NeonStatusPill
import com.example.ui.components.bookingStatusColor
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.paymentStatusColor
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

@Composable
fun MyBookingsScreen(
    bookings: List<Booking>,
    currentTimeMs: Long,
    onOpenCheckout: (Booking) -> Unit,
    onCancelBooking: (String) -> Unit,
    onRateGoogleMaps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (bookings.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = "No Bookings Yet",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Head to the Arena tab to book a PS5, RTX PC, G29 Racing Sim, Meta Quest 3 VR, Tekken 3 coins, or Carrom/Ludo match!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "my_bookings_header") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "MY SESSIONS & PASSES",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Track live payment approval, session timers, and booking history",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        items(bookings, key = { it.id }) { booking ->
            CustomerBookingCard(
                booking = booking,
                currentTimeMs = currentTimeMs,
                onOpenCheckout = { onOpenCheckout(booking) },
                onCancel = { onCancelBooking(booking.id) },
                onRate = onRateGoogleMaps,
            )
        }
    }
}

@Composable
private fun CustomerBookingCard(
    booking: Booking,
    currentTimeMs: Long,
    onOpenCheckout: () -> Unit,
    onCancel: () -> Unit,
    onRate: () -> Unit,
) {
    val category = booking.categoryEnum()
    val accent = categoryAccentColor(category)
    val payStatus = booking.paymentStatusEnum()
    val bookStatus = booking.bookingStatusEnum()
    val remainingMs = (booking.sessionEndEpochMs - currentTimeMs).coerceAtLeast(0L)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("customer_booking_${booking.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.16f),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = categoryIcon(category),
                                contentDescription = category.displayName,
                                tint = accent,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = booking.stationLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${booking.slotDate} • ${booking.slotTimeLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                Text(
                    text = "₹${booking.totalAmountInr}",
                    style = MaterialTheme.typography.titleLarge,
                    color = CyberEmerald,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NeonStatusPill(label = bookStatus.label, color = bookingStatusColor(bookStatus))
                NeonStatusPill(label = payStatus.label, color = paymentStatusColor(payStatus))
                if (bookStatus == BookingStatus.ACTIVE && booking.sessionEndEpochMs > 0L) {
                    Spacer(modifier = Modifier.weight(1f))
                    LiveCountdownBadge(remainingMs = remainingMs)
                }
            }

            if (booking.utrReference.isNotBlank()) {
                Text(
                    text = "UTR Ref: ${booking.utrReference} (${booking.paymentMethodEnum().label})",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFont),
                    color = TextSecondary,
                )
            }

            if (booking.notes.isNotBlank()) {
                Text(
                    text = booking.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            // Contextual Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (bookStatus == BookingStatus.PENDING &&
                    (payStatus == PaymentStatus.PENDING_PAYMENT || payStatus == PaymentStatus.PENDING_VERIFICATION)
                ) {
                    Button(
                        onClick = onOpenCheckout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pay_booking_${booking.id}"),
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (booking.utrReference.isBlank()) "Pay / Enter UTR" else "Update UTR",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("cancel_booking_${booking.id}"),
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = "Cancel", tint = CrimsonPulse, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancel", color = CrimsonPulse)
                    }
                } else if (bookStatus == BookingStatus.COMPLETED) {
                    Button(
                        onClick = onRate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolarAmber,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rate_completed_${booking.id}"),
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rate Your Session on Google Maps", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CafeMenuFutureScreen(
    config: CafeConfig,
    modifier: Modifier = Modifier,
) {
    val previewItems = listOf(
        Triple("Nitro Cold Brew", "Chilled gamer fuel espresso", "₹90"),
        Triple("Cyber Loaded Fries", "Peri-peri cheese & jalapeno drizzle", "₹110"),
        Triple("Arena Smash Sliders", "2x crispy spiced grilled sliders", "₹160"),
        Triple("Electric Berry Fizz", "Zero-sugar sparkling energy cooler", "₹80"),
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "cafe_hero") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.height(210.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cafe_lounge_1796635663541),
                        contentDescription = "Battlezone9t Cafe Lounge Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianVoid.copy(alpha = 0.2f),
                                        ObsidianVoid.copy(alpha = 0.78f),
                                        ObsidianVoid.copy(alpha = 0.96f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        NeonStatusPill(
                            label = if (config.cafeMenuEnabled) "CAFE MENU PREVIEW LIVE" else "COMING SOON • PHASE 2",
                            color = if (config.cafeMenuEnabled) CyberEmerald else SolarAmber,
                            icon = Icons.Default.RocketLaunch,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "BATTLEZONE9T FUEL BAR",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = if (config.cafeMenuEnabled) {
                                    "In-seat snack & beverage ordering is enabled in preview mode. Order at the counter!"
                                } else {
                                    "Modular Cafe & Food Menu architecture ready — admins can toggle this section live from Owner Settings when the kitchen launches."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }

        item(key = "cafe_preview_heading") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.Fastfood, contentDescription = null, tint = SolarAmber)
                Text(
                    text = "UPCOMING SNACKS & DRINKS MENU",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            }
        }

        items(previewItems) { (title, desc, price) ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ElevatedSlate,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (title.contains("Brew") || title.contains("Fizz")) {
                                    Icons.Default.LocalCafe
                                } else {
                                    Icons.Default.Coffee
                                },
                                contentDescription = title,
                                tint = SolarAmber,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Text(price, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                }
            }
        }
    }
}
