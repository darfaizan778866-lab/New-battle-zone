package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StationCategory(val displayName: String, val shortLabel: String) {
    PS5("PlayStation 5", "PS5"),
    PC("Gaming PC", "PC"),
    RACING_SIM("Racing Sim (G29)", "G29 Sim"),
    VR("Meta Quest 3 VR", "VR"),
    ARCADE("Tekken 3 Arcade", "Arcade"),
    BOARD_GAME("Carrom & Ludo", "Boards");

    companion object {
        fun safeValueOf(raw: String?): StationCategory =
            entries.firstOrNull { it.name == raw } ?: PS5
    }
}

enum class StationStatus(val label: String) {
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    MAINTENANCE("Maintenance");

    companion object {
        fun safeValueOf(raw: String?): StationStatus =
            entries.firstOrNull { it.name == raw } ?: AVAILABLE
    }
}

enum class PaymentMethod(val label: String) {
    GPAY("Google Pay"),
    PAYTM("Paytm"),
    UPI_DIRECT("UPI Direct"),
    CASH("Cash / Counter");

    companion object {
        fun safeValueOf(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: GPAY
    }
}

enum class PaymentStatus(val label: String) {
    PENDING_PAYMENT("Awaiting Payment"),
    PENDING_VERIFICATION("Verifying UTR"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun safeValueOf(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING_PAYMENT
    }
}

enum class BookingStatus(val label: String) {
    PENDING("Pending"),
    ACTIVE("Live Session"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun safeValueOf(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CafeConfig(
    @DocumentId val id: String = "main",
    val cafeName: String = "Battlezone9t",
    val ps5HourlyRate: Long = 120L,
    val pcHourlyRate: Long = 100L,
    val g29HourlyRate: Long = 150L,
    val vrHourlyRate: Long = 200L,
    val tekkenPackPrice: Long = 10L,
    val tekkenCoinsPerPack: Long = 4L,
    val boardGamePrice: Long = 20L,
    val upiId: String = "battlezone9t@okaxis",
    val upiPayeeName: String = "Battlezone9t Gaming Cafe",
    val gpayQrBase64: String = "",
    val paytmQrBase64: String = "",
    val googleMapsReviewUrl: String = "https://www.google.com/maps/search/?api=1&query=Battlezone9t+Gaming+Cafe",
    val cafeMenuEnabled: Boolean = false,
    val ownerPin: String = "9009",
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun hourlyRateFor(category: StationCategory): Long = when (category) {
        StationCategory.PS5 -> ps5HourlyRate
        StationCategory.PC -> pcHourlyRate
        StationCategory.RACING_SIM -> g29HourlyRate
        StationCategory.VR -> vrHourlyRate
        StationCategory.ARCADE -> tekkenPackPrice
        StationCategory.BOARD_GAME -> boardGamePrice
    }
}

@Keep
@IgnoreExtraProperties
data class GamingStation(
    @DocumentId val id: String = "",
    val stationCode: String = "",
    val name: String = "",
    val category: String = StationCategory.PS5.name,
    val status: String = StationStatus.AVAILABLE.name,
    val activeListing: Boolean = true,
    val currentBookingId: String = "",
    val currentPlayerAlias: String = "",
    val sessionEndEpochMs: Long = 0L,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun categoryEnum(): StationCategory = StationCategory.safeValueOf(category)
    fun statusEnum(): StationStatus = StationStatus.safeValueOf(status)
}

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val stationId: String = "",
    val stationLabel: String = "",
    val category: String = StationCategory.PS5.name,
    val slotDate: String = "",
    val slotTimeLabel: String = "",
    val durationHours: Long = 1L,
    val quantity: Long = 1L,
    val totalAmountInr: Long = 0L,
    val paymentMethod: String = PaymentMethod.GPAY.name,
    val paymentStatus: String = PaymentStatus.PENDING_PAYMENT.name,
    val utrReference: String = "",
    val bookingStatus: String = BookingStatus.PENDING.name,
    val sessionStartEpochMs: Long = 0L,
    val sessionEndEpochMs: Long = 0L,
    val notes: String = "",
    val reviewPromptShown: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun categoryEnum(): StationCategory = StationCategory.safeValueOf(category)
    fun paymentMethodEnum(): PaymentMethod = PaymentMethod.safeValueOf(paymentMethod)
    fun paymentStatusEnum(): PaymentStatus = PaymentStatus.safeValueOf(paymentStatus)
    fun bookingStatusEnum(): BookingStatus = BookingStatus.safeValueOf(bookingStatus)
}

@Keep
@IgnoreExtraProperties
data class ActivityLog(
    @DocumentId val id: String = "",
    val loggedByUid: String = "",
    val category: String = StationCategory.ARCADE.name,
    val itemTitle: String = "",
    val units: Long = 1L,
    val amountInr: Long = 0L,
    val paymentMethod: String = PaymentMethod.CASH.name,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun categoryEnum(): StationCategory = StationCategory.safeValueOf(category)
    fun paymentMethodEnum(): PaymentMethod = PaymentMethod.safeValueOf(paymentMethod)
}

object DefaultCafeInventory {
    val defaultStations: List<GamingStation> = listOf(
        GamingStation(
            id = "ps5_1",
            stationCode = "PS5-1",
            name = "PlayStation 5 • Bay 1",
            category = StationCategory.PS5.name,
            status = StationStatus.AVAILABLE.name,
            activeListing = true,
            sortOrder = 1L,
        ),
        GamingStation(
            id = "ps5_2",
            stationCode = "PS5-2",
            name = "PlayStation 5 • Bay 2",
            category = StationCategory.PS5.name,
            status = StationStatus.AVAILABLE.name,
            activeListing = true,
            sortOrder = 2L,
        ),
        GamingStation(
            id = "ps5_3",
            stationCode = "PS5-3",
            name = "PlayStation 5 • Bay 3",
            category = StationCategory.PS5.name,
            status = StationStatus.AVAILABLE.name,
            activeListing = true,
            sortOrder = 3L,
        ),
        GamingStation(
            id = "pc_1",
            stationCode = "PC-1",
            name = "RTX Pro Gaming PC",
            category = StationCategory.PC.name,
            status = StationStatus.AVAILABLE.name,
            activeListing = true,
            sortOrder = 4L,
        ),
        GamingStation(
            id = "g29_1",
            stationCode = "G29-1",
            name = "Logitech G29 Racing Cockpit",
            category = StationCategory.RACING_SIM.name,
            status = StationStatus.AVAILABLE.name,
            activeListing = true,
            sortOrder = 5L,
        ),
        GamingStation(
            id = "vr_1",
            stationCode = "VR-1",
            name = "Meta Quest 3 • Pod 1",
            category = StationCategory.VR.name,
            status = StationStatus.AVAILABLE.name,
            activeListing = true,
            sortOrder = 6L,
        ),
        GamingStation(
            id = "vr_2",
            stationCode = "VR-2",
            name = "Meta Quest 3 • Pod 2",
            category = StationCategory.VR.name,
            status = StationStatus.AVAILABLE.name,
            activeListing = true,
            sortOrder = 7L,
        ),
    )

    val timeSlots: List<String> = listOf(
        "Now (Walk-In)",
        "10:00 AM",
        "11:00 AM",
        "12:00 PM",
        "01:00 PM",
        "02:00 PM",
        "03:00 PM",
        "04:00 PM",
        "05:00 PM",
        "06:00 PM",
        "07:00 PM",
        "08:00 PM",
        "09:00 PM",
        "10:00 PM",
    )
}
