package com.example.ui.customer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Booking
import com.example.data.CafeConfig
import com.example.data.DefaultCafeInventory
import com.example.data.GamingStation
import com.example.data.PaymentMethod
import com.example.ui.components.NeonStatusPill
import com.example.ui.components.UpiQrVisualCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.paymentStatusColor
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.GPAY_PACKAGE
import com.example.util.PAYTM_PACKAGE
import com.example.util.buildUpiDeepLinkUri
import com.example.util.formatDateKey
import com.example.util.formatDisplayDate
import com.example.util.launchUpiPayment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotBookingBottomSheet(
    station: GamingStation,
    hourlyRate: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmBooking: (
        slotDate: String,
        slotTimeLabel: String,
        durationHours: Long,
        paymentMethod: PaymentMethod,
        notes: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dayOffset by remember { mutableStateOf(0) }
    var selectedSlot by remember { mutableStateOf(DefaultCafeInventory.timeSlots.first()) }
    var durationHours by remember { mutableLongStateOf(1L) }
    var preferredPayment by remember { mutableStateOf(PaymentMethod.GPAY) }
    var notes by remember { mutableStateOf("") }

    val accent = categoryAccentColor(station.categoryEnum())
    val totalAmount = hourlyRate * durationHours

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CarbonSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "BOOK ${station.stationCode}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = accent,
                    )
                    Text(
                        text = "${station.name} • ₹$hourlyRate / hr",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            // Day Selector
            Text("SELECT DATE", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(0, 1).forEach { offset ->
                    val selected = dayOffset == offset
                    Surface(
                        onClick = { dayOffset = offset },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.2f) else ElevatedSlate,
                        border = BorderStroke(1.dp, if (selected) accent else BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("slot_date_$offset"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = formatDisplayDate(offset),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent else TextSecondary,
                            )
                        }
                    }
                }
            }

            // Time Slot Selector
            Text("START TIME SLOT", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DefaultCafeInventory.timeSlots.forEach { slot ->
                    val selected = selectedSlot == slot
                    Surface(
                        onClick = { selectedSlot = slot },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.2f) else ElevatedSlate,
                        border = BorderStroke(1.dp, if (selected) accent else BorderSlate),
                        modifier = Modifier.height(44.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Text(
                                text = slot,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent else TextSecondary,
                            )
                        }
                    }
                }
            }

            // Duration Selector
            Text("DURATION (HOURS)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(1L, 2L, 3L, 4L).forEach { hrs ->
                    val selected = durationHours == hrs
                    Surface(
                        onClick = { durationHours = hrs },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.2f) else ElevatedSlate,
                        border = BorderStroke(1.dp, if (selected) accent else BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("duration_${hrs}h"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${hrs}h",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) accent else TextSecondary,
                            )
                        }
                    }
                }
            }

            // Preferred UPI App
            Text("UPI PAYMENT APP", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(PaymentMethod.GPAY, PaymentMethod.PAYTM).forEach { method ->
                    val selected = preferredPayment == method
                    Surface(
                        onClick = { preferredPayment = method },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NeonCyan.copy(alpha = 0.2f) else ElevatedSlate,
                        border = BorderStroke(1.dp, if (selected) NeonCyan else BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("payment_method_${method.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = method.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) NeonCyan else TextSecondary,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(180) },
                label = { Text("Special request (e.g., 2nd controller, FIFA 25)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = BorderSlate,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_notes_input"),
            )

            // Price Breakdown & Confirm CTA
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "TOTAL PAYABLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = "₹$totalAmount",
                            style = MaterialTheme.typography.headlineMedium,
                            color = accent,
                        )
                    }
                    Button(
                        onClick = {
                            onConfirmBooking(
                                formatDateKey(dayOffset),
                                selectedSlot,
                                durationHours,
                                preferredPayment,
                                notes,
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("confirm_slot_booking_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ObsidianVoid,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Proceed to UPI", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpiCheckoutBottomSheet(
    booking: Booking,
    config: CafeConfig,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmitUtr: (paymentMethod: PaymentMethod, utr: String) -> Unit,
    onFeedbackMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedProvider by remember(booking.id) {
        mutableStateOf(
            if (booking.paymentMethodEnum() == PaymentMethod.PAYTM) PaymentMethod.PAYTM else PaymentMethod.GPAY,
        )
    }
    var utrInput by remember(booking.id) { mutableStateOf(booking.utrReference) }

    val activeQrBase64 = if (selectedProvider == PaymentMethod.GPAY) {
        config.gpayQrBase64
    } else {
        config.paytmQrBase64
    }
    val providerAccent = if (selectedProvider == PaymentMethod.GPAY) NeonCyan else Color(0xFF00BAF2)
    val upiUri = remember(config.upiId, config.upiPayeeName, booking.id, booking.totalAmountInr) {
        buildUpiDeepLinkUri(
            upiId = config.upiId,
            payeeName = config.upiPayeeName,
            amountInr = booking.totalAmountInr,
            transactionNote = "${config.cafeName} ${booking.stationLabel}",
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CarbonSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "UPI CHECKOUT",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NeonCyan,
                    )
                    Text(
                        text = "${booking.stationLabel} • ${booking.slotTimeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close Checkout", tint = TextSecondary)
                }
            }

            // Order Total Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("AMOUNT TO PAY", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "₹${booking.totalAmountInr}",
                            style = MaterialTheme.typography.displaySmall,
                            color = CyberEmerald,
                        )
                    }
                    NeonStatusPill(
                        label = booking.paymentStatusEnum().label,
                        color = paymentStatusColor(booking.paymentStatusEnum()),
                    )
                }
            }

            // GPay / Paytm Tab Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(
                    PaymentMethod.GPAY to NeonCyan,
                    PaymentMethod.PAYTM to Color(0xFF00BAF2),
                ).forEach { (method, accent) ->
                    val selected = selectedProvider == method
                    Surface(
                        onClick = { selectedProvider = method },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent.copy(alpha = 0.2f) else ElevatedSlate,
                        border = BorderStroke(1.dp, if (selected) accent else BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("checkout_tab_${method.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = method.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent else TextSecondary,
                            )
                        }
                    }
                }
            }

            // Customizable QR Code Card
            UpiQrVisualCard(
                providerTitle = selectedProvider.label,
                accentColor = providerAccent,
                upiId = config.upiId,
                payeeName = config.upiPayeeName,
                amountInr = booking.totalAmountInr,
                customQrBase64 = activeQrBase64,
                onCopyUpiId = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("UPI ID", config.upiId))
                    onFeedbackMessage("Copied UPI ID: ${config.upiId}")
                },
            )

            // Direct UPI Deep Link Action Buttons (upi://pay?...)
            Text(
                text = "TAP TO PAY DIRECTLY (UPI DEEP LINK)",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        selectedProvider = PaymentMethod.GPAY
                        val launched = launchUpiPayment(context, upiUri, GPAY_PACKAGE)
                        if (!launched) {
                            onFeedbackMessage("No UPI app detected on this device. Scan the QR or copy UPI ID: ${config.upiId}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pay_gpay_deeplink_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pay GPay", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        selectedProvider = PaymentMethod.PAYTM
                        val launched = launchUpiPayment(context, upiUri, PAYTM_PACKAGE)
                        if (!launched) {
                            onFeedbackMessage("No UPI app detected on this device. Scan the QR or copy UPI ID: ${config.upiId}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00BAF2),
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pay_paytm_deeplink_button"),
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pay Paytm", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = {
                    selectedProvider = PaymentMethod.UPI_DIRECT
                    val launched = launchUpiPayment(context, upiUri, null)
                    if (!launched) {
                        onFeedbackMessage("Direct UPI link ready (${config.upiId}). Enter your UTR after paying from your phone.")
                    }
                },
                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pay_any_upi_button"),
            ) {
                Text("Open Any UPI App (upi://pay)", color = ElectricViolet)
            }

            // Payment Confirmation / UTR Input
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "PAYMENT CONFIRMATION (UTR / REF NO.)",
                        style = MaterialTheme.typography.labelLarge,
                        color = SolarAmber,
                    )
                    Text(
                        text = "After paying ₹${booking.totalAmountInr}, enter your 12-digit UPI UTR / Transaction ID below so the Battlezone9t admin can verify & start your timer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    OutlinedTextField(
                        value = utrInput,
                        onValueChange = { utrInput = it.take(40) },
                        label = { Text("Enter UTR / UPI Reference Number") },
                        placeholder = { Text("e.g., 434129876543") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberEmerald,
                            unfocusedBorderColor = BorderSlate,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("utr_reference_input"),
                    )
                    Button(
                        onClick = { onSubmitUtr(selectedProvider, utrInput) },
                        enabled = !isBusy && utrInput.trim().length >= 6,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberEmerald,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_utr_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ObsidianVoid,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Confirm Payment & Send UTR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
