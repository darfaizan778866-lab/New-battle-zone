package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLog
import com.example.data.BattlezoneRepository
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.CafeConfig
import com.example.data.GamingStation
import com.example.data.PaymentMethod
import com.example.data.StationCategory
import com.example.data.StationStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class BattlezoneViewModel(
    private val repository: BattlezoneRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String,
    val userPhotoUrl: String?,
    val userEmailVerified: Boolean,
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminCheckComplete = MutableStateFlow(false)
    val adminCheckComplete: StateFlow<Boolean> = _adminCheckComplete.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _activeCheckoutBookingId = MutableStateFlow<String?>(null)
    val activeCheckoutBookingId: StateFlow<String?> = _activeCheckoutBookingId.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    // Live 1-second clock for active countdown timers across customer & admin screens
    val currentTimeMs: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = System.currentTimeMillis(),
    )

    val cafeConfigState: StateFlow<UiState<CafeConfig>> = repository.observeCafeConfig()
        .asUiState("Failed to load cafe settings")

    val stationsState: StateFlow<UiState<List<GamingStation>>> = repository.observeStations()
        .asUiState("Failed to load live station status")

    val customerBookingsState: StateFlow<UiState<List<Booking>>> = repository.observeCustomerBookings(currentUserId)
        .asUiState("Failed to load your bookings")

    val adminBookingsState: StateFlow<UiState<List<Booking>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllBookings().map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
                    .catchFirestoreError("Failed to load live cafe bookings")
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val adminActivityLogsState: StateFlow<UiState<List<ActivityLog>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeActivityLogs().map<List<ActivityLog>, UiState<List<ActivityLog>>> { UiState.Success(it) }
                    .catchFirestoreError("Failed to load walk-in activity logs")
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    init {
        viewModelScope.launch {
            repository.syncUserProfile(
                uid = currentUserId,
                displayName = userDisplayName,
                email = userEmail,
                photoUrl = userPhotoUrl,
            )
            val adminGranted = repository.checkAdminAccess(
                uid = currentUserId,
                email = userEmail,
                emailVerified = userEmailVerified,
            )
            _isAdmin.value = adminGranted
            _adminCheckComplete.value = true
            if (adminGranted) {
                repository.seedInitialCafeIfNeeded()
            }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun openCheckoutForBooking(bookingId: String) {
        _activeCheckoutBookingId.value = bookingId
    }

    fun closeCheckout() {
        _activeCheckoutBookingId.value = null
    }

    // --- CUSTOMER ACTIONS ---

    fun createSlotBooking(
        station: GamingStation,
        slotDate: String,
        slotTimeLabel: String,
        durationHours: Long,
        hourlyRate: Long,
        paymentMethod: PaymentMethod,
        notes: String,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val total = hourlyRate * durationHours.coerceIn(1L, 12L)
            val result = repository.createCustomerBooking(
                customerName = userDisplayName,
                customerEmail = userEmail,
                stationId = station.id,
                stationLabel = "${station.stationCode} (${station.categoryEnum().shortLabel})",
                category = station.categoryEnum(),
                slotDate = slotDate,
                slotTimeLabel = "$slotTimeLabel • ${durationHours}h",
                durationHours = durationHours,
                quantity = durationHours,
                totalAmountInr = total,
                paymentMethod = paymentMethod,
                notes = notes,
            )
            _isActionBusy.value = false
            result.onSuccess { bookingId ->
                _activeCheckoutBookingId.value = bookingId
                _snackbarMessage.value = "Slot reserved! Complete UPI payment to confirm."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Could not create booking."
            }
        }
    }

    fun createTekkenCoinOrder(
        packs: Long,
        config: CafeConfig,
        slotDate: String,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val safePacks = packs.coerceIn(1L, 50L)
            val totalCoins = safePacks * config.tekkenCoinsPerPack
            val totalAmount = safePacks * config.tekkenPackPrice
            val result = repository.createCustomerBooking(
                customerName = userDisplayName,
                customerEmail = userEmail,
                stationId = "arcade_tekken3",
                stationLabel = "Tekken 3 Arcade ($totalCoins Coins)",
                category = StationCategory.ARCADE,
                slotDate = slotDate,
                slotTimeLabel = "$safePacks Pack${if (safePacks > 1) "s" else ""} • $totalCoins Coins",
                durationHours = 0L,
                quantity = totalCoins,
                totalAmountInr = totalAmount,
                paymentMethod = PaymentMethod.GPAY,
                notes = "Tekken 3 Arcade Coin Pack (₹${config.tekkenPackPrice} = ${config.tekkenCoinsPerPack} coins)",
            )
            _isActionBusy.value = false
            result.onSuccess { bookingId ->
                _activeCheckoutBookingId.value = bookingId
                _snackbarMessage.value = "$totalCoins Tekken 3 coins queued! Pay via UPI."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to order coin pack."
            }
        }
    }

    fun createBoardGameBooking(
        gameName: String,
        matches: Long,
        config: CafeConfig,
        slotDate: String,
        opponentNote: String,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val safeMatches = matches.coerceIn(1L, 20L)
            val totalAmount = safeMatches * config.boardGamePrice
            val stationId = if (gameName.contains("Carrom", ignoreCase = true)) "board_carrom" else "board_ludo"
            val result = repository.createCustomerBooking(
                customerName = userDisplayName,
                customerEmail = userEmail,
                stationId = stationId,
                stationLabel = "$gameName (Lose to Pay)",
                category = StationCategory.BOARD_GAME,
                slotDate = slotDate,
                slotTimeLabel = "$safeMatches Match${if (safeMatches > 1) "es" else ""} • Lose to Pay",
                durationHours = 0L,
                quantity = safeMatches,
                totalAmountInr = totalAmount,
                paymentMethod = PaymentMethod.GPAY,
                notes = opponentNote.ifBlank { "Lose to Pay mode: Loser pays ₹${config.boardGamePrice}/match" },
            )
            _isActionBusy.value = false
            result.onSuccess { bookingId ->
                _activeCheckoutBookingId.value = bookingId
                _snackbarMessage.value = "$gameName match logged! Complete ₹$totalAmount UPI checkout."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to book board game."
            }
        }
    }

    fun submitUtrReference(
        bookingId: String,
        paymentMethod: PaymentMethod,
        utrReference: String,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.submitUtrPayment(bookingId, paymentMethod, utrReference)
            _isActionBusy.value = false
            result.onSuccess {
                _activeCheckoutBookingId.value = null
                _snackbarMessage.value = "UTR submitted! Waiting for Battlezone9t admin approval."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Invalid UTR reference."
            }
        }
    }

    fun cancelMyBooking(bookingId: String) {
        viewModelScope.launch {
            val result = repository.cancelPendingBooking(bookingId)
            result.onSuccess {
                _snackbarMessage.value = "Booking cancelled."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Unable to cancel booking."
            }
        }
    }

    fun acknowledgeReviewPrompt(bookingId: String) {
        viewModelScope.launch {
            repository.markReviewPromptShown(bookingId)
        }
    }

    // --- ADMIN ACTIONS ---

    fun adminApproveBooking(booking: Booking, startStationNow: Boolean) {
        viewModelScope.launch {
            val result = repository.adminApproveAndStartBooking(booking, startStationNow)
            result.onSuccess {
                val msg = if (startStationNow) {
                    "Payment approved & live timer started for ${booking.stationLabel}!"
                } else {
                    "Payment approved for ${booking.customerName}."
                }
                _snackbarMessage.value = msg
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Approval failed."
            }
        }
    }

    fun adminRejectBooking(bookingId: String) {
        viewModelScope.launch {
            val result = repository.adminRejectPayment(bookingId)
            result.onSuccess {
                _snackbarMessage.value = "Booking marked rejected."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Action failed."
            }
        }
    }

    fun adminCompleteBooking(booking: Booking) {
        viewModelScope.launch {
            val result = repository.adminCompleteBooking(booking)
            result.onSuccess {
                _snackbarMessage.value = "Session completed! ${booking.stationLabel} is now Available."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Could not complete session."
            }
        }
    }

    fun adminStartWalkInStation(station: GamingStation, hours: Long, playerAlias: String) {
        viewModelScope.launch {
            val nowMs = System.currentTimeMillis()
            val endMs = nowMs + (hours.coerceIn(1L, 8L) * 3_600_000L)
            val result = repository.adminUpdateStation(
                stationId = station.id,
                status = StationStatus.OCCUPIED,
                playerAlias = playerAlias.ifBlank { "Walk-In" },
                sessionEndEpochMs = endMs,
            )
            result.onSuccess {
                val config = (cafeConfigState.value as? UiState.Success)?.data ?: CafeConfig()
                val amount = config.hourlyRateFor(station.categoryEnum()) * hours
                repository.adminLogQuickActivity(
                    category = station.categoryEnum(),
                    itemTitle = "${station.stationCode} Walk-In (${hours}h)",
                    units = hours,
                    amountInr = amount,
                    paymentMethod = PaymentMethod.CASH,
                    note = "Player: ${playerAlias.ifBlank { "Walk-In" }}",
                )
                _snackbarMessage.value = "${station.stationCode} timer started for ${hours}h (₹$amount logged)."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to update station."
            }
        }
    }

    fun adminExtendStationTimer(station: GamingStation, extraMinutes: Long) {
        viewModelScope.launch {
            val baseEnd = maxOf(station.sessionEndEpochMs, System.currentTimeMillis())
            val newEnd = baseEnd + (extraMinutes * 60_000L)
            val result = repository.adminUpdateStation(
                stationId = station.id,
                status = StationStatus.OCCUPIED,
                playerAlias = station.currentPlayerAlias.ifBlank { "Gamer" },
                sessionEndEpochMs = newEnd,
                bookingId = station.currentBookingId,
            )
            result.onSuccess {
                _snackbarMessage.value = "${station.stationCode} extended by +${extraMinutes}m."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to extend timer."
            }
        }
    }

    fun adminSetStationStatus(station: GamingStation, status: StationStatus) {
        viewModelScope.launch {
            val result = repository.adminUpdateStation(
                stationId = station.id,
                status = status,
                playerAlias = if (status == StationStatus.OCCUPIED) station.currentPlayerAlias else "",
                sessionEndEpochMs = if (status == StationStatus.OCCUPIED) station.sessionEndEpochMs else 0L,
                bookingId = if (status == StationStatus.OCCUPIED) station.currentBookingId else "",
            )
            result.onSuccess {
                _snackbarMessage.value = "${station.stationCode} set to ${status.label}."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to update station."
            }
        }
    }

    fun adminLogQuickSale(
        category: StationCategory,
        itemTitle: String,
        units: Long,
        amountInr: Long,
        paymentMethod: PaymentMethod,
        note: String = "",
    ) {
        viewModelScope.launch {
            val result = repository.adminLogQuickActivity(
                category = category,
                itemTitle = itemTitle,
                units = units,
                amountInr = amountInr,
                paymentMethod = paymentMethod,
                note = note,
            )
            result.onSuccess {
                _snackbarMessage.value = "Logged: $itemTitle • ₹$amountInr"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to log activity."
            }
        }
    }

    fun adminDeleteLog(logId: String) {
        viewModelScope.launch {
            val result = repository.adminDeleteActivityLog(logId)
            result.onSuccess {
                _snackbarMessage.value = "Log entry removed."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to remove entry."
            }
        }
    }

    fun adminSaveConfig(config: CafeConfig) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.adminSaveCafeConfig(config)
            _isActionBusy.value = false
            result.onSuccess {
                _snackbarMessage.value = "Battlezone9t settings saved & synced live!"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save settings."
            }
        }
    }

    // Two-tier Flow error unwrapping (re-throws pure CancellationException, surfaces FirebaseFirestoreException cleanly)
    private fun <T> Flow<T>.asUiState(fallbackMessage: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catchFirestoreError(fallbackMessage)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    private fun <T> Flow<UiState<T>>.catchFirestoreError(fallbackMessage: String): Flow<UiState<T>> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, fallbackMessage, rootError)
            emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
        }

    companion object {
        private const val TAG = "BattlezoneVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
