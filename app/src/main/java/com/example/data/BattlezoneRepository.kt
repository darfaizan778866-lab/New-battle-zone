package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BattlezoneRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun syncUserProfile(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String?,
    ): Result<Unit> {
        val docPath = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Signed-in user mismatch." }
            val safeName = displayName.trim().ifBlank { email.substringBefore("@").ifBlank { "Gamer" } }.take(80)
            val safeEmail = email.trim().ifBlank { "gamer@battlezone9t.app" }.take(120)
            val safePhoto = photoUrl?.trim()?.take(500)?.takeIf { it.isNotBlank() }

            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updatePayload = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safePhoto != null) {
                    updatePayload["photoUrl"] = safePhoto
                }
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safePhoto != null) {
                    createPayload["photoUrl"] = safePhoto
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun checkAdminAccess(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (isBootstrappedAdminEmail(email, emailVerified)) return true
        if (uid.isBlank()) return false
        val docPath = "admins/$uid"
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            false
        }
    }

    suspend fun seedInitialCafeIfNeeded(): Result<Unit> {
        return try {
            requireUserId()
            val configRef = db.collection("cafe_config").document("main")
            val configSnap = configRef.get().await()
            if (!configSnap.exists()) {
                val defaults = CafeConfig()
                val configPayload = mapOf(
                    "cafeName" to defaults.cafeName,
                    "ps5HourlyRate" to defaults.ps5HourlyRate,
                    "pcHourlyRate" to defaults.pcHourlyRate,
                    "g29HourlyRate" to defaults.g29HourlyRate,
                    "vrHourlyRate" to defaults.vrHourlyRate,
                    "tekkenPackPrice" to defaults.tekkenPackPrice,
                    "tekkenCoinsPerPack" to defaults.tekkenCoinsPerPack,
                    "boardGamePrice" to defaults.boardGamePrice,
                    "upiId" to defaults.upiId,
                    "upiPayeeName" to defaults.upiPayeeName,
                    "googleMapsReviewUrl" to defaults.googleMapsReviewUrl,
                    "cafeMenuEnabled" to defaults.cafeMenuEnabled,
                    "ownerPin" to defaults.ownerPin,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                configRef.set(configPayload).await()
            }

            for (station in DefaultCafeInventory.defaultStations) {
                val stRef = db.collection("stations").document(station.id)
                val stSnap = stRef.get().await()
                if (!stSnap.exists()) {
                    val payload = mapOf(
                        "stationCode" to station.stationCode,
                        "name" to station.name,
                        "category" to station.category,
                        "status" to station.status,
                        "activeListing" to true,
                        "currentBookingId" to "",
                        "currentPlayerAlias" to "",
                        "sessionEndEpochMs" to 0L,
                        "sortOrder" to station.sortOrder,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    stRef.set(payload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "cafe_config/main")
            Result.failure(e)
        }
    }

    fun observeCafeConfig(): Flow<CafeConfig> = flow {
        val uid = requireUserId()
        val path = "cafe_config/main"
        emitAll(
            db.collection("cafe_config").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CafeConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: CafeConfig()
                    } else {
                        CafeConfig()
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, uid)
                    throw error
                },
        )
    }

    fun observeStations(): Flow<List<GamingStation>> = flow {
        val uid = requireUserId()
        val path = "stations"
        emitAll(
            db.collection("stations")
                .whereEqualTo("activeListing", true)
                .snapshots()
                .map { snapshot ->
                    val list = snapshot.toObjects(
                        GamingStation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    if (list.isEmpty()) {
                        DefaultCafeInventory.defaultStations
                    } else {
                        list.sortedBy { it.sortOrder }
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                },
        )
    }

    fun observeCustomerBookings(userId: String): Flow<List<Booking>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user booking stream denied." }
        val path = "bookings"
        emitAll(
            db.collection("bookings")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Booking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                },
        )
    }

    fun observeAllBookings(): Flow<List<Booking>> = flow {
        val uid = requireUserId()
        val path = "bookings"
        emitAll(
            db.collection("bookings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Booking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                },
        )
    }

    fun observeActivityLogs(): Flow<List<ActivityLog>> = flow {
        val uid = requireUserId()
        val path = "activity_logs"
        emitAll(
            db.collection("activity_logs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ActivityLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                },
        )
    }

    suspend fun createCustomerBooking(
        customerName: String,
        customerEmail: String,
        stationId: String,
        stationLabel: String,
        category: StationCategory,
        slotDate: String,
        slotTimeLabel: String,
        durationHours: Long,
        quantity: Long,
        totalAmountInr: Long,
        paymentMethod: PaymentMethod,
        notes: String,
    ): Result<String> {
        var docPath = "bookings"
        return try {
            val uid = requireUserId()
            val safeName = customerName.trim().ifBlank { "Gamer" }.take(80)
            val safeEmail = customerEmail.trim().ifBlank { "gamer@battlezone9t.app" }.take(120)
            val safeStationId = stationId.trim().take(64)
            val safeStationLabel = stationLabel.trim().take(80)
            val safeSlotDate = slotDate.trim().take(20)
            val safeSlotTime = slotTimeLabel.trim().take(60)
            val safeDuration = durationHours.coerceIn(0L, 12L)
            val safeQty = quantity.coerceIn(1L, 100L)
            val safeAmount = totalAmountInr.coerceIn(0L, 100_000L)
            val safeNotes = notes.trim().take(200)

            require(safeStationId.isNotBlank()) { "Station ID is required." }

            val docRef = db.collection("bookings").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "customerName" to safeName,
                "customerEmail" to safeEmail,
                "stationId" to safeStationId,
                "stationLabel" to safeStationLabel,
                "category" to category.name,
                "slotDate" to safeSlotDate,
                "slotTimeLabel" to safeSlotTime,
                "durationHours" to safeDuration,
                "quantity" to safeQty,
                "totalAmountInr" to safeAmount,
                "paymentMethod" to paymentMethod.name,
                "paymentStatus" to PaymentStatus.PENDING_PAYMENT.name,
                "utrReference" to "",
                "bookingStatus" to BookingStatus.PENDING.name,
                "sessionStartEpochMs" to 0L,
                "sessionEndEpochMs" to 0L,
                "notes" to safeNotes,
                "reviewPromptShown" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitUtrPayment(
        bookingId: String,
        paymentMethod: PaymentMethod,
        utrReference: String,
    ): Result<Unit> {
        val docPath = "bookings/$bookingId"
        return try {
            requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID required." }
            val cleanUtr = utrReference.trim().take(64)
            require(cleanUtr.length >= 6) { "Enter a valid UTR / Transaction Reference (at least 6 characters)." }
            db.collection("bookings").document(bookingId)
                .update(
                    mapOf(
                        "paymentMethod" to paymentMethod.name,
                        "utrReference" to cleanUtr,
                        "paymentStatus" to PaymentStatus.PENDING_VERIFICATION.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingBooking(bookingId: String): Result<Unit> {
        val docPath = "bookings/$bookingId"
        return try {
            requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID required." }
            db.collection("bookings").document(bookingId)
                .update(
                    mapOf(
                        "bookingStatus" to BookingStatus.CANCELLED.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markReviewPromptShown(bookingId: String): Result<Unit> {
        val docPath = "bookings/$bookingId"
        return try {
            requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID required." }
            db.collection("bookings").document(bookingId)
                .update(
                    mapOf(
                        "reviewPromptShown" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun adminApproveAndStartBooking(
        booking: Booking,
        startStationNow: Boolean,
    ): Result<Unit> {
        val docPath = "bookings/${booking.id}"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val isTimedHardware = booking.categoryEnum() in listOf(
                StationCategory.PS5,
                StationCategory.PC,
                StationCategory.RACING_SIM,
                StationCategory.VR,
            )
            val durationMs = (booking.durationHours.coerceAtLeast(1L)) * 3_600_000L
            val endMs = if (startStationNow && isTimedHardware) nowMs + durationMs else 0L
            val targetStatus = when {
                !isTimedHardware -> BookingStatus.COMPLETED.name
                startStationNow -> BookingStatus.ACTIVE.name
                else -> BookingStatus.PENDING.name
            }

            db.collection("bookings").document(booking.id)
                .update(
                    mapOf(
                        "paymentStatus" to PaymentStatus.APPROVED.name,
                        "bookingStatus" to targetStatus,
                        "sessionStartEpochMs" to if (startStationNow && isTimedHardware) nowMs else booking.sessionStartEpochMs,
                        "sessionEndEpochMs" to if (startStationNow && isTimedHardware) endMs else booking.sessionEndEpochMs,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()

            if (startStationNow && isTimedHardware && booking.stationId.isNotBlank()) {
                val alias = booking.customerName.trim().substringBefore(" ").ifBlank { "Gamer" }.take(36)
                db.collection("stations").document(booking.stationId)
                    .update(
                        mapOf(
                            "status" to StationStatus.OCCUPIED.name,
                            "currentBookingId" to booking.id,
                            "currentPlayerAlias" to alias,
                            "sessionEndEpochMs" to endMs,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminRejectPayment(bookingId: String): Result<Unit> {
        val docPath = "bookings/$bookingId"
        return try {
            requireUserId()
            db.collection("bookings").document(bookingId)
                .update(
                    mapOf(
                        "paymentStatus" to PaymentStatus.REJECTED.name,
                        "bookingStatus" to BookingStatus.CANCELLED.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminCompleteBooking(booking: Booking): Result<Unit> {
        val docPath = "bookings/${booking.id}"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            db.collection("bookings").document(booking.id)
                .update(
                    mapOf(
                        "paymentStatus" to PaymentStatus.APPROVED.name,
                        "bookingStatus" to BookingStatus.COMPLETED.name,
                        "sessionEndEpochMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()

            val isTimedHardware = booking.categoryEnum() in listOf(
                StationCategory.PS5,
                StationCategory.PC,
                StationCategory.RACING_SIM,
                StationCategory.VR,
            )
            if (isTimedHardware && booking.stationId.isNotBlank()) {
                db.collection("stations").document(booking.stationId)
                    .update(
                        mapOf(
                            "status" to StationStatus.AVAILABLE.name,
                            "currentBookingId" to "",
                            "currentPlayerAlias" to "",
                            "sessionEndEpochMs" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateStation(
        stationId: String,
        status: StationStatus,
        playerAlias: String = "",
        sessionEndEpochMs: Long = 0L,
        bookingId: String = "",
    ): Result<Unit> {
        val docPath = "stations/$stationId"
        return try {
            requireUserId()
            require(stationId.isNotBlank()) { "Station ID required." }
            db.collection("stations").document(stationId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "currentBookingId" to bookingId.take(128),
                        "currentPlayerAlias" to playerAlias.trim().take(40),
                        "sessionEndEpochMs" to sessionEndEpochMs.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminLogQuickActivity(
        category: StationCategory,
        itemTitle: String,
        units: Long,
        amountInr: Long,
        paymentMethod: PaymentMethod,
        note: String = "",
    ): Result<Unit> {
        var docPath = "activity_logs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("activity_logs").document()
            docPath = docRef.path
            val payload = mapOf(
                "loggedByUid" to uid,
                "category" to category.name,
                "itemTitle" to itemTitle.trim().take(80),
                "units" to units.coerceIn(1L, 500L),
                "amountInr" to amountInr.coerceIn(1L, 50_000L),
                "paymentMethod" to paymentMethod.name,
                "note" to note.trim().take(160),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteActivityLog(logId: String): Result<Unit> {
        val docPath = "activity_logs/$logId"
        return try {
            requireUserId()
            require(logId.isNotBlank()) { "Log ID required." }
            db.collection("activity_logs").document(logId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminSaveCafeConfig(config: CafeConfig): Result<Unit> {
        val docPath = "cafe_config/main"
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "cafeName" to config.cafeName.trim().ifBlank { "Battlezone9t" }.take(80),
                "ps5HourlyRate" to config.ps5HourlyRate.coerceIn(10L, 10_000L),
                "pcHourlyRate" to config.pcHourlyRate.coerceIn(10L, 10_000L),
                "g29HourlyRate" to config.g29HourlyRate.coerceIn(10L, 10_000L),
                "vrHourlyRate" to config.vrHourlyRate.coerceIn(10L, 10_000L),
                "tekkenPackPrice" to config.tekkenPackPrice.coerceIn(1L, 1_000L),
                "tekkenCoinsPerPack" to config.tekkenCoinsPerPack.coerceIn(1L, 100L),
                "boardGamePrice" to config.boardGamePrice.coerceIn(1L, 1_000L),
                "upiId" to config.upiId.trim().ifBlank { "battlezone9t@okaxis" }.take(120),
                "upiPayeeName" to config.upiPayeeName.trim().ifBlank { "Battlezone9t Gaming Cafe" }.take(80),
                "googleMapsReviewUrl" to config.googleMapsReviewUrl.trim().take(500),
                "cafeMenuEnabled" to config.cafeMenuEnabled,
                "ownerPin" to config.ownerPin.trim().filter { it.isDigit() }.ifBlank { "9009" }.take(8).padEnd(4, '0'),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (config.gpayQrBase64.isNotBlank()) {
                payload["gpayQrBase64"] = config.gpayQrBase64.take(350_000)
            }
            if (config.paytmQrBase64.isNotBlank()) {
                payload["paytmQrBase64"] = config.paytmQrBase64.take(350_000)
            }
            db.collection("cafe_config").document("main").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
