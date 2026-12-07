package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.BattlezoneRepository
import com.example.data.BookingStatus
import com.example.data.CafeConfig
import com.example.data.DefaultCafeInventory
import com.example.data.GamingStation
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.components.GoogleMapsReviewModal
import com.example.ui.customer.CafeMenuFutureScreen
import com.example.ui.customer.CustomerArenaScreen
import com.example.ui.customer.MyBookingsScreen
import com.example.ui.customer.SlotBookingBottomSheet
import com.example.ui.customer.UpiCheckoutBottomSheet
import com.example.ui.theme.BattlezoneTheme
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.formatDateKey
import com.example.util.launchGoogleMapsReview
import com.example.viewmodel.BattlezoneViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BattlezoneTheme {
                BattlezoneRootApp()
            }
        }
    }
}

private enum class CustomerTab(val label: String) {
    ARENA("Arena"),
    BOOKINGS("Bookings"),
    CAFE("Cafe Menu"),
}

@Composable
fun BattlezoneRootApp(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var preferAdminOnLogin by remember { mutableStateOf(false) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { preferAdmin ->
                preferAdminOnLogin = preferAdmin
            },
        )
    } else {
        key(user.uid) {
            BattlezoneAuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "Gamer",
                userEmail = user.email ?: "gamer@battlezone9t.app",
                userPhotoUrl = user.photoUrl?.toString(),
                userEmailVerified = user.isEmailVerified,
                initialPreferAdmin = preferAdminOnLogin,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BattlezoneAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    userPhotoUrl: String?,
    userEmailVerified: Boolean,
    initialPreferAdmin: Boolean,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BattlezoneViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BattlezoneViewModel(
                    repository = BattlezoneRepository(db),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail,
                    userPhotoUrl = userPhotoUrl,
                    userEmailVerified = userEmailVerified,
                )
            }
        },
    )

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminCheckComplete by viewModel.adminCheckComplete.collectAsStateWithLifecycle()
    val configState by viewModel.cafeConfigState.collectAsStateWithLifecycle()
    val stationsState by viewModel.stationsState.collectAsStateWithLifecycle()
    val customerBookingsState by viewModel.customerBookingsState.collectAsStateWithLifecycle()
    val adminBookingsState by viewModel.adminBookingsState.collectAsStateWithLifecycle()
    val adminLogsState by viewModel.adminActivityLogsState.collectAsStateWithLifecycle()
    val currentTimeMs by viewModel.currentTimeMs.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val activeCheckoutBookingId by viewModel.activeCheckoutBookingId.collectAsStateWithLifecycle()
    val isBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()

    var inAdminMode by remember { mutableStateOf(initialPreferAdmin) }
    var customerTab by remember { mutableStateOf(CustomerTab.ARENA) }
    var bookingTargetStation by remember { mutableStateOf<GamingStation?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    // BackHandler returns from Owner Dashboard or secondary Customer tabs to Arena Home
    BackHandler(enabled = inAdminMode || customerTab != CustomerTab.ARENA) {
        if (inAdminMode) {
            inAdminMode = false
        } else {
            customerTab = CustomerTab.ARENA
        }
    }

    val config = (configState as? UiState.Success)?.data ?: CafeConfig()
    val stations = (stationsState as? UiState.Success)?.data ?: DefaultCafeInventory.defaultStations
    val customerBookings = (customerBookingsState as? UiState.Success)?.data ?: emptyList()
    val adminBookings = (adminBookingsState as? UiState.Success)?.data ?: emptyList()
    val adminLogs = (adminLogsState as? UiState.Success)?.data ?: emptyList()

    val checkoutBooking = remember(activeCheckoutBookingId, customerBookings) {
        customerBookings.firstOrNull { it.id == activeCheckoutBookingId }
    }

    // Automatically show Google Maps Review prompt modal once a customer booking is completed
    val reviewPromptBooking = remember(customerBookings, inAdminMode) {
        if (inAdminMode) {
            null
        } else {
            customerBookings.firstOrNull {
                it.bookingStatusEnum() == BookingStatus.COMPLETED && !it.reviewPromptShown
            }
        }
    }

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ElevatedSlate,
                    contentColor = TextPrimary,
                )
            }
        },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CarbonSurface,
                    titleContentColor = TextPrimary,
                ),
                title = {
                    Column {
                        Text(
                            text = if (inAdminMode) "OWNER DASHBOARD" else config.cafeName.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (inAdminMode) ElectricViolet else NeonCyan,
                        )
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                },
                actions = {
                    // Role-based Portal Switcher Button (Owner Panel / Gamer View)
                    Surface(
                        onClick = { inAdminMode = !inAdminMode },
                        shape = RoundedCornerShape(10.dp),
                        color = if (inAdminMode) NeonCyan.copy(alpha = 0.16f) else ElectricViolet.copy(alpha = 0.18f),
                        border = BorderStroke(
                            1.dp,
                            if (inAdminMode) NeonCyan.copy(alpha = 0.6f) else ElectricViolet.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("toggle_admin_mode_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (inAdminMode) Icons.Default.SportsEsports else Icons.Default.AdminPanelSettings,
                                contentDescription = if (inAdminMode) "Switch to Gamer View" else "Open Owner Panel",
                                tint = if (inAdminMode) NeonCyan else ElectricViolet,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (inAdminMode) "Gamer View" else "Owner",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (inAdminMode) NeonCyan else ElectricViolet,
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            signOutUser(credentialManager = credentialManager, scope = scope)
                        },
                        modifier = Modifier.testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            tint = TextSecondary,
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (!inAdminMode) {
                NavigationBar(
                    containerColor = CarbonSurface,
                    contentColor = TextPrimary,
                ) {
                    val items = listOf(
                        Triple(CustomerTab.ARENA, Icons.Default.SportsEsports, "nav_arena"),
                        Triple(CustomerTab.BOOKINGS, Icons.Default.ConfirmationNumber, "nav_bookings"),
                        Triple(CustomerTab.CAFE, Icons.Default.Fastfood, "nav_cafe"),
                    )
                    items.forEach { (tab, icon, tag) ->
                        val selected = customerTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { customerTab = tab },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = NeonCyan.copy(alpha = 0.16f),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                            ),
                            modifier = Modifier.testTag(tag),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ObsidianVoid),
        ) {
            if (inAdminMode) {
                when {
                    !adminCheckComplete -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ElectricViolet)
                        }
                    }

                    !isAdmin -> {
                        AdminAccessRestrictedCard(
                            userEmail = userEmail,
                            onReturnCustomer = { inAdminMode = false },
                        )
                    }

                    else -> {
                        AdminDashboardScreen(
                            stations = stations,
                            bookings = adminBookings,
                            activityLogs = adminLogs,
                            config = config,
                            currentTimeMs = currentTimeMs,
                            isBusy = isBusy,
                            onApproveBooking = { booking, startNow ->
                                viewModel.adminApproveBooking(booking, startNow)
                            },
                            onRejectBooking = { id -> viewModel.adminRejectBooking(id) },
                            onCompleteBooking = { booking -> viewModel.adminCompleteBooking(booking) },
                            onStartWalkIn = { station, hrs, alias ->
                                viewModel.adminStartWalkInStation(station, hrs, alias)
                            },
                            onExtendStation = { station, mins ->
                                viewModel.adminExtendStationTimer(station, mins)
                            },
                            onSetStationStatus = { station, status ->
                                viewModel.adminSetStationStatus(station, status)
                            },
                            onLogQuickSale = { cat, title, units, amount, method, note ->
                                viewModel.adminLogQuickSale(cat, title, units, amount, method, note)
                            },
                            onDeleteLog = { id -> viewModel.adminDeleteLog(id) },
                            onSaveConfig = { updated -> viewModel.adminSaveConfig(updated) },
                            onTestMapsUrl = { url ->
                                if (!launchGoogleMapsReview(context, url)) {
                                    viewModel.showMessage("Could not open browser for Google Maps link.")
                                }
                            },
                            onFeedbackMessage = { msg -> viewModel.showMessage(msg) },
                        )
                    }
                }
            } else {
                when (customerTab) {
                    CustomerTab.ARENA -> CustomerArenaScreen(
                        stations = stations,
                        config = config,
                        currentTimeMs = currentTimeMs,
                        onBookStation = { station -> bookingTargetStation = station },
                        onBuyTekkenCoins = { packs ->
                            viewModel.createTekkenCoinOrder(
                                packs = packs,
                                config = config,
                                slotDate = formatDateKey(0),
                            )
                        },
                        onBookBoardGame = { gameName, matches ->
                            viewModel.createBoardGameBooking(
                                gameName = gameName,
                                matches = matches,
                                config = config,
                                slotDate = formatDateKey(0),
                                opponentNote = "Lose to Pay mode: Loser pays ₹${config.boardGamePrice}/match",
                            )
                        },
                        onRateOnGoogleMaps = {
                            if (!launchGoogleMapsReview(context, config.googleMapsReviewUrl)) {
                                viewModel.showMessage("Unable to launch Google Maps on this device.")
                            }
                        },
                    )

                    CustomerTab.BOOKINGS -> MyBookingsScreen(
                        bookings = customerBookings,
                        currentTimeMs = currentTimeMs,
                        onOpenCheckout = { booking -> viewModel.openCheckoutForBooking(booking.id) },
                        onCancelBooking = { id -> viewModel.cancelMyBooking(id) },
                        onRateGoogleMaps = {
                            if (!launchGoogleMapsReview(context, config.googleMapsReviewUrl)) {
                                viewModel.showMessage("Unable to launch Google Maps on this device.")
                            }
                        },
                    )

                    CustomerTab.CAFE -> CafeMenuFutureScreen(config = config)
                }
            }
        }
    }

    // Slot Booking Bottom Sheet
    val targetStation = bookingTargetStation
    if (targetStation != null) {
        SlotBookingBottomSheet(
            station = targetStation,
            hourlyRate = config.hourlyRateFor(targetStation.categoryEnum()),
            isBusy = isBusy,
            onDismiss = { bookingTargetStation = null },
            onConfirmBooking = { slotDate, slotTime, durationHrs, payMethod, notes ->
                bookingTargetStation = null
                viewModel.createSlotBooking(
                    station = targetStation,
                    slotDate = slotDate,
                    slotTimeLabel = slotTime,
                    durationHours = durationHrs,
                    hourlyRate = config.hourlyRateFor(targetStation.categoryEnum()),
                    paymentMethod = payMethod,
                    notes = notes,
                )
            },
        )
    }

    // UPI Checkout Sheet (GPay / Paytm QR + Direct UPI Deep Link + UTR Verification)
    if (checkoutBooking != null) {
        UpiCheckoutBottomSheet(
            booking = checkoutBooking,
            config = config,
            isBusy = isBusy,
            onDismiss = { viewModel.closeCheckout() },
            onSubmitUtr = { method, utr ->
                viewModel.submitUtrReference(checkoutBooking.id, method, utr)
            },
            onFeedbackMessage = { msg -> viewModel.showMessage(msg) },
        )
    }

    // Post-Completion Automatic Google Maps Review Prompt Modal
    if (reviewPromptBooking != null) {
        GoogleMapsReviewModal(
            stationLabel = reviewPromptBooking.stationLabel,
            onRateNow = {
                viewModel.acknowledgeReviewPrompt(reviewPromptBooking.id)
                launchGoogleMapsReview(context, config.googleMapsReviewUrl)
            },
            onDismiss = {
                viewModel.acknowledgeReviewPrompt(reviewPromptBooking.id)
            },
        )
    }
}

@Composable
private fun AdminAccessRestrictedCard(
    userEmail: String,
    onReturnCustomer: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CarbonSurface,
            border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Admin Access Restricted",
                    tint = SolarAmber,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = "Owner Access Required",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "Signed in as $userEmail. The Battlezone9t Owner Dashboard is restricted to verified cafe owner accounts configured in Firebase security rules.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onReturnCustomer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("return_to_arena_button"),
                ) {
                    Text("Return to Gamer Arena")
                }
            }
        }
    }
}
