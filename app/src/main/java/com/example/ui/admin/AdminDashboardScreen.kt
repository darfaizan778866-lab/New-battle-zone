package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlarm
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActivityLog
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.CafeConfig
import com.example.data.GamingStation
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.StationCategory
import com.example.data.StationStatus
import com.example.ui.components.LiveCountdownBadge
import com.example.ui.components.NeonStatusPill
import com.example.ui.components.bookingStatusColor
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.paymentStatusColor
import com.example.ui.components.stationStatusColor
import com.example.ui.components.statusIconFor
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

enum class AdminTab(val label: String, val icon: ImageVector) {
    BOOKINGS("Bookings", Icons.Default.ConfirmationNumber),
    STATIONS("Stations", Icons.Default.SportsEsports),
    LOGGER("Coins & Boards", Icons.Default.MonetizationOn),
    REVENUE("Revenue", Icons.Default.Analytics),
    SETTINGS("Settings", Icons.Default.Settings),
}

@Composable
fun AdminDashboardScreen(
    stations: List<GamingStation>,
    bookings: List<Booking>,
    activityLogs: List<ActivityLog>,
    config: CafeConfig,
    currentTimeMs: Long,
    isBusy: Boolean,
    onApproveBooking: (Booking, Boolean) -> Unit,
    onRejectBooking: (String) -> Unit,
    onCompleteBooking: (Booking) -> Unit,
    onStartWalkIn: (GamingStation, Long, String) -> Unit,
    onExtendStation: (GamingStation, Long) -> Unit,
    onSetStationStatus: (GamingStation, StationStatus) -> Unit,
    onLogQuickSale: (StationCategory, String, Long, Long, PaymentMethod, String) -> Unit,
    onDeleteLog: (String) -> Unit,
    onSaveConfig: (CafeConfig) -> Unit,
    onTestMapsUrl: (String) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(AdminTab.BOOKINGS) }
    val pendingVerificationCount = bookings.count {
        it.bookingStatusEnum() == BookingStatus.PENDING &&
            (it.paymentStatusEnum() == PaymentStatus.PENDING_VERIFICATION ||
                it.paymentStatusEnum() == PaymentStatus.PENDING_PAYMENT)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        // Horizontal Admin Sub-Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CarbonSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AdminTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val badge = if (tab == AdminTab.BOOKINGS && pendingVerificationCount > 0) {
                    " ($pendingVerificationCount)"
                } else {
                    ""
                }
                Surface(
                    onClick = { activeTab = tab },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) ElectricViolet.copy(alpha = 0.22f) else ElevatedSlate,
                    border = BorderStroke(1.dp, if (selected) ElectricViolet else BorderSlate),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("admin_tab_${tab.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) ElectricViolet else TextSecondary,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = "${tab.label}$badge",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) TextPrimary else TextSecondary,
                        )
                    }
                }
            }
        }

        when (activeTab) {
            AdminTab.BOOKINGS -> AdminLiveBookingsTab(
                bookings = bookings,
                currentTimeMs = currentTimeMs,
                onApprove = onApproveBooking,
                onReject = onRejectBooking,
                onComplete = onCompleteBooking,
            )

            AdminTab.STATIONS -> AdminStationControlTab(
                stations = stations,
                config = config,
                currentTimeMs = currentTimeMs,
                onStartWalkIn = onStartWalkIn,
                onExtendStation = onExtendStation,
                onSetStatus = onSetStationStatus,
            )

            AdminTab.LOGGER -> AdminCoinAndBoardLoggerTab(
                config = config,
                logs = activityLogs,
                onLogQuickSale = onLogQuickSale,
                onDeleteLog = onDeleteLog,
            )

            AdminTab.REVENUE -> AdminRevenueSummaryTab(
                bookings = bookings,
                logs = activityLogs,
            )

            AdminTab.SETTINGS -> AdminSettingsTab(
                config = config,
                isBusy = isBusy,
                onSaveConfig = onSaveConfig,
                onTestMapsUrl = onTestMapsUrl,
                onFeedbackMessage = onFeedbackMessage,
            )
        }
    }
}

@Composable
private fun AdminLiveBookingsTab(
    bookings: List<Booking>,
    currentTimeMs: Long,
    onApprove: (Booking, Boolean) -> Unit,
    onReject: (String) -> Unit,
    onComplete: (Booking) -> Unit,
) {
    var filterMode by remember { mutableStateOf("ACTIVE_PENDING") }
    val filtered = remember(bookings, filterMode) {
        when (filterMode) {
            "ACTIVE_PENDING" -> bookings.filter {
                it.bookingStatusEnum() == BookingStatus.PENDING || it.bookingStatusEnum() == BookingStatus.ACTIVE
            }

            "COMPLETED" -> bookings.filter { it.bookingStatusEnum() == BookingStatus.COMPLETED }
            else -> bookings
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "admin_bookings_filter") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "ACTIVE_PENDING" to "Incoming & Live",
                    "COMPLETED" to "Completed",
                    "ALL" to "All (${bookings.size})",
                ).forEach { (key, title) ->
                    val selected = filterMode == key
                    Surface(
                        onClick = { filterMode = key },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) NeonCyan.copy(alpha = 0.2f) else CarbonSurface,
                        border = BorderStroke(1.dp, if (selected) NeonCyan else BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NeonCyan else TextSecondary,
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty_admin_bookings") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CarbonSurface,
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("No bookings in this view", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "New customer slot bookings, Tekken coin orders, and board game matches appear here in real time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { booking ->
            AdminBookingCard(
                booking = booking,
                currentTimeMs = currentTimeMs,
                onApprove = onApprove,
                onReject = { onReject(booking.id) },
                onComplete = { onComplete(booking) },
            )
        }
    }
}

@Composable
private fun AdminBookingCard(
    booking: Booking,
    currentTimeMs: Long,
    onApprove: (Booking, Boolean) -> Unit,
    onReject: () -> Unit,
    onComplete: () -> Unit,
) {
    val category = booking.categoryEnum()
    val accent = categoryAccentColor(category)
    val payStatus = booking.paymentStatusEnum()
    val bookStatus = booking.bookingStatusEnum()
    val isTimedStation = category in listOf(
        StationCategory.PS5,
        StationCategory.PC,
        StationCategory.RACING_SIM,
        StationCategory.VR,
    )
    val remainingMs = (booking.sessionEndEpochMs - currentTimeMs).coerceAtLeast(0L)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CarbonSurface,
        border = BorderStroke(
            1.dp,
            if (payStatus == PaymentStatus.PENDING_VERIFICATION) SolarAmber.copy(alpha = 0.7f) else BorderSlate,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_booking_${booking.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = booking.customerEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${booking.stationLabel} • ${booking.slotDate} • ${booking.slotTimeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedSlate,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "UTR (${booking.paymentMethodEnum().label}): ${booking.utrReference}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFont),
                        color = SolarAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            if (bookStatus == BookingStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { onApprove(booking, true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberEmerald,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("admin_approve_${booking.id}"),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTimedStation) "Approve & Start" else "Approve Order",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(46.dp)
                            .testTag("admin_reject_${booking.id}"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Reject", tint = CrimsonPulse, modifier = Modifier.size(16.dp))
                    }
                }
            } else if (bookStatus == BookingStatus.ACTIVE) {
                Button(
                    onClick = onComplete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("admin_complete_${booking.id}"),
                ) {
                    Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Complete Session & Free Station", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdminStationControlTab(
    stations: List<GamingStation>,
    config: CafeConfig,
    currentTimeMs: Long,
    onStartWalkIn: (GamingStation, Long, String) -> Unit,
    onExtendStation: (GamingStation, Long) -> Unit,
    onSetStatus: (GamingStation, StationStatus) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "station_control_header") {
            Text(
                text = "HARDWARE STATION CONTROL (${stations.size} UNITS)",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Text(
                text = "Start walk-in countdown timers, extend sessions, or toggle maintenance mode.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

        items(stations, key = { it.id }) { station ->
            val category = station.categoryEnum()
            val status = station.statusEnum()
            val accent = categoryAccentColor(category)
            val statusColor = stationStatusColor(status)
            val remainingMs = (station.sessionEndEpochMs - currentTimeMs).coerceAtLeast(0L)
            val hourlyRate = config.hourlyRateFor(category)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_station_${station.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accent.copy(alpha = 0.16f),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = station.stationCode,
                                    tint = accent,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(station.stationCode, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                NeonStatusPill(
                                    label = status.label,
                                    color = statusColor,
                                    icon = statusIconFor(status),
                                )
                            }
                            Text(
                                text = "${station.name} • ₹$hourlyRate/hr",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        if (status == StationStatus.OCCUPIED) {
                            LiveCountdownBadge(remainingMs = remainingMs)
                        }
                    }

                    if (status == StationStatus.OCCUPIED && station.currentPlayerAlias.isNotBlank()) {
                        Text(
                            text = "Active Player: ${station.currentPlayerAlias}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                        )
                    }

                    // Control Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (status != StationStatus.OCCUPIED) {
                            Button(
                                onClick = { onStartWalkIn(station, 1L, "Walk-In") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("start_1h_${station.id}"),
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Start 1h", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onStartWalkIn(station, 2L, "Walk-In") },
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("start_2h_${station.id}"),
                            ) {
                                Text("2h", color = NeonCyan)
                            }
                        } else {
                            Button(
                                onClick = { onExtendStation(station, 30L) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricViolet,
                                    contentColor = TextPrimary,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("extend_30m_${station.id}"),
                            ) {
                                Icon(Icons.Default.AddAlarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+30m")
                            }
                            Button(
                                onClick = { onSetStatus(station, StationStatus.AVAILABLE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberEmerald,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("stop_station_${station.id}"),
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Free Unit", fontWeight = FontWeight.Bold)
                            }
                        }

                        val nextMaintStatus = if (status == StationStatus.MAINTENANCE) {
                            StationStatus.AVAILABLE
                        } else {
                            StationStatus.MAINTENANCE
                        }
                        OutlinedButton(
                            onClick = { onSetStatus(station, nextMaintStatus) },
                            border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("maint_station_${station.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Toggle Maintenance",
                                tint = SolarAmber,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
