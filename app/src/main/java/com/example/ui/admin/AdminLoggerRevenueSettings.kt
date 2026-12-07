package com.example.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ActivityLog
import com.example.data.Booking
import com.example.data.CafeConfig
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.StationCategory
import com.example.ui.components.NeonStatusPill
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.compressUriToQrBase64
import com.example.util.decodeBase64ToImageBitmap
import com.example.util.formatTimestampShort
import kotlinx.coroutines.launch

@Composable
fun AdminCoinAndBoardLoggerTab(
    config: CafeConfig,
    logs: List<ActivityLog>,
    onLogQuickSale: (StationCategory, String, Long, Long, PaymentMethod, String) -> Unit,
    onDeleteLog: (String) -> Unit,
) {
    var payMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    val todayCutoff = remember { System.currentTimeMillis() - 86_400_000L }

    val todayCoins = logs
        .filter { it.categoryEnum() == StationCategory.ARCADE && (it.createdAt?.toDate()?.time ?: 0L) >= todayCutoff }
        .sumOf { it.units }
    val todayBoardMatches = logs
        .filter { it.categoryEnum() == StationCategory.BOARD_GAME && (it.createdAt?.toDate()?.time ?: 0L) >= todayCutoff }
        .sumOf { it.units }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "logger_payment_mode") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "QUICK WALK-IN LOGGER",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(PaymentMethod.CASH, PaymentMethod.GPAY, PaymentMethod.PAYTM).forEach { method ->
                        val selected = payMethod == method
                        Surface(
                            onClick = { payMethod = method },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) NeonCyan.copy(alpha = 0.2f) else CarbonSurface,
                            border = BorderStroke(1.dp, if (selected) NeonCyan else BorderSlate),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = method.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) NeonCyan else TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tekken 3 Coin Quick Logger
        item(key = "tekken_logger_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = SolarAmber)
                            Column {
                                Text("Tekken 3 Coins", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "₹${config.tekkenPackPrice} = ${config.tekkenCoinsPerPack} Coins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        NeonStatusPill(label = "24h: $todayCoins coins", color = SolarAmber)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(1L, 2L, 5L).forEach { packs ->
                            val coins = packs * config.tekkenCoinsPerPack
                            val inr = packs * config.tekkenPackPrice
                            Button(
                                onClick = {
                                    onLogQuickSale(
                                        StationCategory.ARCADE,
                                        "Tekken 3 ($coins Coins)",
                                        coins,
                                        inr,
                                        payMethod,
                                        "$packs pack(s) sold at counter",
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarAmber,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("log_tekken_${coins}_coins"),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("+$coins Coins", style = MaterialTheme.typography.labelLarge)
                                    Text("₹$inr", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Board Games Lose-to-Pay Logger
        item(key = "board_logger_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                            Icon(Icons.Default.Casino, contentDescription = null, tint = CyberEmerald)
                            Column {
                                Text("Carrom & Ludo (Lose to Pay)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("₹${config.boardGamePrice} per completed match", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        NeonStatusPill(label = "24h: $todayBoardMatches games", color = CyberEmerald)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                onLogQuickSale(
                                    StationCategory.BOARD_GAME,
                                    "Carrom Board (Lose to Pay)",
                                    1L,
                                    config.boardGamePrice,
                                    payMethod,
                                    "Lose to Pay match",
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberEmerald,
                                contentColor = ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("log_carrom_match"),
                        ) {
                            Text("+1 Carrom (₹${config.boardGamePrice})", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onLogQuickSale(
                                    StationCategory.BOARD_GAME,
                                    "Ludo Match (Lose to Pay)",
                                    1L,
                                    config.boardGamePrice,
                                    payMethod,
                                    "Lose to Pay match",
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("log_ludo_match"),
                        ) {
                            Text("+1 Ludo (₹${config.boardGamePrice})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item(key = "recent_logs_heading") {
            Text(
                text = "RECENT COUNTER LOGS (${logs.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
            )
        }

        items(logs.take(30), key = { it.id }) { log ->
            val accent = categoryAccentColor(log.categoryEnum())
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(categoryIcon(log.categoryEnum()), contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.itemTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        val timeText = formatTimestampShort(log.createdAt?.toDate()?.time ?: 0L)
                        Text(
                            text = "${log.paymentMethodEnum().label} • $timeText",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Text("₹${log.amountInr}", style = MaterialTheme.typography.titleMedium, color = CyberEmerald)
                    IconButton(onClick = { onDeleteLog(log.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete log", tint = CrimsonPulse, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRevenueSummaryTab(
    bookings: List<Booking>,
    logs: List<ActivityLog>,
) {
    var rangeDays by remember { mutableStateOf(1) } // 1 = Daily (24h), 7 = Weekly (7d)
    val cutoffMs = remember(rangeDays) {
        System.currentTimeMillis() - (rangeDays * 86_400_000L)
    }

    val approvedBookings = remember(bookings, cutoffMs) {
        bookings.filter {
            it.paymentStatusEnum() == PaymentStatus.APPROVED &&
                (it.createdAt?.toDate()?.time ?: System.currentTimeMillis()) >= cutoffMs
        }
    }
    val filteredLogs = remember(logs, cutoffMs) {
        logs.filter {
            (it.createdAt?.toDate()?.time ?: System.currentTimeMillis()) >= cutoffMs
        }
    }

    val categoryTotals = remember(approvedBookings, filteredLogs) {
        StationCategory.entries.associateWith { cat ->
            val bookingSum = approvedBookings.filter { it.categoryEnum() == cat }.sumOf { it.totalAmountInr }
            val logSum = filteredLogs.filter { it.categoryEnum() == cat }.sumOf { it.amountInr }
            bookingSum + logSum
        }
    }

    val grandTotal = categoryTotals.values.sum()
    val maxCategoryValue = (categoryTotals.values.maxOrNull() ?: 1L).coerceAtLeast(1L)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "revenue_range_toggle") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(1 to "Daily (24h)", 7 to "Weekly (7 Days)").forEach { (days, label) ->
                    val selected = rangeDays == days
                    Surface(
                        onClick = { rangeDays = days },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) CyberEmerald.copy(alpha = 0.2f) else CarbonSurface,
                        border = BorderStroke(1.dp, if (selected) CyberEmerald else BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("revenue_range_${days}d"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) CyberEmerald else TextSecondary,
                            )
                        }
                    }
                }
            }
        }

        item(key = "revenue_kpi_card") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = if (rangeDays == 1) "TODAY'S EARNINGS" else "LAST 7 DAYS EARNINGS",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                    Text(
                        text = "₹$grandTotal",
                        style = MaterialTheme.typography.displayLarge,
                        color = CyberEmerald,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSlate,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Approved Bookings", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(
                                    "${approvedBookings.size} orders",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonCyan,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSlate,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Counter Logs", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(
                                    "${filteredLogs.size} entries",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SolarAmber,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "revenue_breakdown_header") {
            Text(
                text = "CATEGORY BREAKDOWN",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        }

        items(StationCategory.entries, key = { it.name }) { category ->
            val total = categoryTotals[category] ?: 0L
            val fraction = (total.toFloat() / maxCategoryValue.toFloat()).coerceIn(0f, 1f)
            val accent = categoryAccentColor(category)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
                            Icon(categoryIcon(category), contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Text(category.displayName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        }
                        Text("₹$total", style = MaterialTheme.typography.titleMedium, color = accent)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ElevatedSlate),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (total > 0L) fraction.coerceAtLeast(0.04f) else 0f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(accent),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    config: CafeConfig,
    isBusy: Boolean,
    onSaveConfig: (CafeConfig) -> Unit,
    onTestMapsUrl: (String) -> Unit,
    onFeedbackMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var cafeName by remember(config) { mutableStateOf(config.cafeName) }
    var ps5Rate by remember(config) { mutableStateOf(config.ps5HourlyRate.toString()) }
    var pcRate by remember(config) { mutableStateOf(config.pcHourlyRate.toString()) }
    var g29Rate by remember(config) { mutableStateOf(config.g29HourlyRate.toString()) }
    var vrRate by remember(config) { mutableStateOf(config.vrHourlyRate.toString()) }
    var tekkenPrice by remember(config) { mutableStateOf(config.tekkenPackPrice.toString()) }
    var tekkenCoins by remember(config) { mutableStateOf(config.tekkenCoinsPerPack.toString()) }
    var boardPrice by remember(config) { mutableStateOf(config.boardGamePrice.toString()) }
    var upiId by remember(config) { mutableStateOf(config.upiId) }
    var upiPayeeName by remember(config) { mutableStateOf(config.upiPayeeName) }
    var gpayQrBase64 by remember(config) { mutableStateOf(config.gpayQrBase64) }
    var paytmQrBase64 by remember(config) { mutableStateOf(config.paytmQrBase64) }
    var mapsUrl by remember(config) { mutableStateOf(config.googleMapsReviewUrl) }
    var cafeMenuEnabled by remember(config) { mutableStateOf(config.cafeMenuEnabled) }

    // Zero-permission Android Photo Picker (Google Play Policy compliant!)
    val gpayQrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = compressUriToQrBase64(context, uri)
                if (encoded != null) {
                    gpayQrBase64 = encoded
                    onFeedbackMessage("Custom GPay QR loaded! Tap 'Save All Settings' to publish.")
                } else {
                    onFeedbackMessage("Could not process QR image. Please pick a clear PNG/JPG.")
                }
            }
        }
    }

    val paytmQrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = compressUriToQrBase64(context, uri)
                if (encoded != null) {
                    paytmQrBase64 = encoded
                    onFeedbackMessage("Custom Paytm QR loaded! Tap 'Save All Settings' to publish.")
                } else {
                    onFeedbackMessage("Could not process QR image. Please pick a clear PNG/JPG.")
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonCyan,
        unfocusedBorderColor = BorderSlate,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "settings_pricing") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("PRICING & RATES (₹)", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                    OutlinedTextField(
                        value = cafeName,
                        onValueChange = { cafeName = it.take(60) },
                        label = { Text("Cafe Display Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ps5Rate,
                            onValueChange = { ps5Rate = it.filter(Char::isDigit).take(5) },
                            label = { Text("PS5 ₹/hr") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = pcRate,
                            onValueChange = { pcRate = it.filter(Char::isDigit).take(5) },
                            label = { Text("PC ₹/hr") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = g29Rate,
                            onValueChange = { g29Rate = it.filter(Char::isDigit).take(5) },
                            label = { Text("G29 Sim ₹/hr") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = vrRate,
                            onValueChange = { vrRate = it.filter(Char::isDigit).take(5) },
                            label = { Text("Quest 3 VR ₹/hr") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = tekkenPrice,
                            onValueChange = { tekkenPrice = it.filter(Char::isDigit).take(4) },
                            label = { Text("Tekken Pack ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = tekkenCoins,
                            onValueChange = { tekkenCoins = it.filter(Char::isDigit).take(3) },
                            label = { Text("Coins / Pack") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = boardPrice,
                            onValueChange = { boardPrice = it.filter(Char::isDigit).take(4) },
                            label = { Text("Board ₹/match") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // UPI ID & Custom QR Upload Section
        item(key = "settings_upi_qr") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("UPI PAYMENT & QR CODES", style = MaterialTheme.typography.titleLarge, color = CyberEmerald)
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it.take(100) },
                        label = { Text("Merchant / Owner UPI ID (e.g., name@okaxis)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_upi_id_input"),
                    )
                    OutlinedTextField(
                        value = upiPayeeName,
                        onValueChange = { upiPayeeName = it.take(80) },
                        label = { Text("UPI Payee Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QrUploadPreviewBox(
                            title = "GPay QR",
                            base64 = gpayQrBase64,
                            accent = NeonCyan,
                            testTag = "upload_gpay_qr_button",
                            onUploadClick = {
                                gpayQrPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            onClearClick = { gpayQrBase64 = "" },
                            modifier = Modifier.weight(1f),
                        )
                        QrUploadPreviewBox(
                            title = "Paytm QR",
                            base64 = paytmQrBase64,
                            accent = Color(0xFF00BAF2),
                            testTag = "upload_paytm_qr_button",
                            onUploadClick = {
                                paytmQrPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            onClearClick = { paytmQrBase64 = "" },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Google Maps Review URL & Cafe Menu Future Toggle
        item(key = "settings_maps_and_future") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, tint = SolarAmber)
                        Text("GOOGLE MAPS REVIEW LINK", style = MaterialTheme.typography.titleLarge, color = SolarAmber)
                    }
                    OutlinedTextField(
                        value = mapsUrl,
                        onValueChange = { mapsUrl = it.take(480) },
                        label = { Text("Google Maps Review URL") },
                        placeholder = { Text("https://g.page/r/your-cafe/review") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_maps_url_input"),
                    )
                    OutlinedButton(
                        onClick = { onTestMapsUrl(mapsUrl) },
                        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Google Maps Review Link", color = SolarAmber)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSlate)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cafe / Food Menu Beta", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Toggle future food menu preview badge", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = cafeMenuEnabled,
                            onCheckedChange = { cafeMenuEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = ElectricViolet,
                            ),
                        )
                    }
                }
            }
        }

        item(key = "settings_save_cta") {
            Button(
                onClick = {
                    val updated = config.copy(
                        cafeName = cafeName.ifBlank { "Battlezone9t" },
                        ps5HourlyRate = ps5Rate.toLongOrNull() ?: config.ps5HourlyRate,
                        pcHourlyRate = pcRate.toLongOrNull() ?: config.pcHourlyRate,
                        g29HourlyRate = g29Rate.toLongOrNull() ?: config.g29HourlyRate,
                        vrHourlyRate = vrRate.toLongOrNull() ?: config.vrHourlyRate,
                        tekkenPackPrice = tekkenPrice.toLongOrNull() ?: config.tekkenPackPrice,
                        tekkenCoinsPerPack = tekkenCoins.toLongOrNull() ?: config.tekkenCoinsPerPack,
                        boardGamePrice = boardPrice.toLongOrNull() ?: config.boardGamePrice,
                        upiId = upiId.ifBlank { config.upiId },
                        upiPayeeName = upiPayeeName.ifBlank { config.upiPayeeName },
                        gpayQrBase64 = gpayQrBase64,
                        paytmQrBase64 = paytmQrBase64,
                        googleMapsReviewUrl = mapsUrl,
                        cafeMenuEnabled = cafeMenuEnabled,
                    )
                    onSaveConfig(updated)
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = ObsidianVoid,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_admin_settings_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save All Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QrUploadPreviewBox(
    title: String,
    base64: String,
    accent: Color,
    testTag: String,
    onUploadClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bmp = remember(base64) { decodeBase64ToImageBitmap(base64) }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedSlate,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = accent)
            if (bmp != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    modifier = Modifier.size(92.dp),
                ) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "$title preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                    )
                }
            } else {
                Text("Default UPI QR", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Button(
                onClick = onUploadClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = ObsidianVoid,
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag(testTag),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (bmp != null) "Replace" else "Upload QR", style = MaterialTheme.typography.labelMedium)
            }
            if (bmp != null) {
                OutlinedButton(
                    onClick = onClearClick,
                    border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                ) {
                    Text("Remove", style = MaterialTheme.typography.labelSmall, color = CrimsonPulse)
                }
            }
        }
    }
}
