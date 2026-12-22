package com.example.data.repository

import android.content.Context
import android.os.Build
import com.example.R
import com.example.core.MobileSessionSecurity
import com.example.data.firebase.MadadFirebaseMessagingService
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AccountStatus
import com.example.data.model.AppNotification
import com.example.data.model.AuditLog
import com.example.data.model.Booking
import com.example.data.model.BookingEvent
import com.example.data.model.BookingMessage
import com.example.data.model.BookingMessageType
import com.example.data.model.BookingStatus
import com.example.data.model.Complaint
import com.example.data.model.ComplaintStatus
import com.example.data.model.DeviceType
import com.example.data.model.LinkedDevice
import com.example.data.model.MardanArea
import com.example.data.model.MediaAsset
import com.example.data.model.MediaPurpose
import com.example.data.model.ProviderProfile
import com.example.data.model.ProviderService
import com.example.data.model.Review
import com.example.data.model.SecurityAuditLog
import com.example.data.model.SecurityEventType
import com.example.data.model.ServiceCategory
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.google.firebase.messaging.FirebaseMessaging
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun isBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("shwebstudio1@gmail.com", ignoreCase = true) && user.isEmailVerified
    }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (isBootstrappedAdmin()) return true
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    // --- USER PROFILE ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile observation." }
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, docRef.path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        preferredLang: String,
        selectedAreaId: String?
    ): Result<UserProfile> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val parsed = existing.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (parsed != null) return Result.success(parsed)
            }
            val displayName = user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                ?: user.phoneNumber?.takeIf { it.isNotBlank() }
                ?: "MADAD User"
            val newProfile = UserProfile(
                uid = user.uid,
                displayName = displayName.take(60),
                email = user.email?.takeIf { it.isNotBlank() }?.take(120),
                phoneE164 = user.phoneNumber?.takeIf { it.isNotBlank() }?.take(20),
                preferredLang = if (preferredLang == "ur") "ur" else "en",
                selectedAreaId = selectedAreaId?.takeIf { it.isNotBlank() },
                activeRole = UserRole.CUSTOMER.value,
                providerEnabled = false,
                status = AccountStatus.ACTIVE.value,
                deletionRequested = false
            )
            docRef.set(newProfile.toCreateMap()).await()
            val saved = docRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: newProfile
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        preferredLang: String? = null,
        selectedAreaId: String? = null,
        phoneE164: String? = null,
        displayName: String? = null,
        activeRole: UserRole? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "users/$uid"
        return try {
            val updates = buildMap<String, Any> {
                if (preferredLang != null) put("preferredLang", if (preferredLang == "ur") "ur" else "en")
                if (selectedAreaId != null) put("selectedAreaId", selectedAreaId.take(64))
                if (phoneE164 != null) put("phoneE164", phoneE164.take(20))
                if (displayName != null && displayName.isNotBlank()) put("displayName", displayName.take(60))
                if (activeRole != null && activeRole != UserRole.ADMIN) put("activeRole", activeRole.value)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- CATALOG: CATEGORIES & MARDAN AREAS ---

    fun observeCategories(): Flow<List<ServiceCategory>> = flow {
        val uid = requireUserId()
        val path = "categories"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ServiceCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAreas(): Flow<List<MardanArea>> = flow {
        val uid = requireUserId()
        val path = "areas"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MardanArea::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun seedMardanPilotDefaultsIfAdmin(): Result<Unit> {
        return try {
            if (!checkIsAdmin()) return Result.success(Unit)
            val existingCategories = db.collection("categories").limit(1).get().await()
            val existingAreas = db.collection("areas").limit(1).get().await()
            if (!existingCategories.isEmpty && !existingAreas.isEmpty) return Result.success(Unit)

            val batch = db.batch()
            if (existingCategories.isEmpty) {
                val categories = listOf(
                    ServiceCategory(id = "electrician", slug = "electrician", nameEn = "Electrician", nameUr = "الیکٹریشن", iconKey = "bolt", sortOrder = 1),
                    ServiceCategory(id = "plumber", slug = "plumber", nameEn = "Plumber", nameUr = "پلمبر", iconKey = "plumbing", sortOrder = 2),
                    ServiceCategory(id = "mechanic", slug = "mechanic", nameEn = "Mechanic", nameUr = "مکینک", iconKey = "build", sortOrder = 3),
                    ServiceCategory(id = "ac_technician", slug = "ac-technician", nameEn = "AC Technician", nameUr = "اے سی ٹیکنیشن", iconKey = "ac_unit", sortOrder = 4),
                    ServiceCategory(id = "carpenter", slug = "carpenter", nameEn = "Carpenter", nameUr = "بڑھئی", iconKey = "carpenter", sortOrder = 5),
                    ServiceCategory(id = "cleaner", slug = "cleaner", nameEn = "Cleaner", nameUr = "صفائی والا", iconKey = "cleaning_services", sortOrder = 6),
                    ServiceCategory(id = "home_tutor", slug = "home-tutor", nameEn = "Home Tutor", nameUr = "ہوم ٹیوٹر", iconKey = "school", sortOrder = 7),
                    ServiceCategory(id = "painter", slug = "painter", nameEn = "Painter", nameUr = "پینٹر", iconKey = "format_paint", sortOrder = 8)
                )
                categories.forEach { cat ->
                    batch.set(db.collection("categories").document(cat.id), cat.toCreateMap())
                }
            }
            if (existingAreas.isEmpty) {
                val areas = listOf(
                    MardanArea(id = "sheikh_maltoon", city = "Mardan", nameEn = "Sheikh Maltoon Town", nameUr = "شیخ ملتون ٹاؤن", sortOrder = 1),
                    MardanArea(id = "par_hoti", city = "Mardan", nameEn = "Par Hoti", nameUr = "پار ہوتی", sortOrder = 2),
                    MardanArea(id = "city_bazaar", city = "Mardan", nameEn = "City Bazaar", nameUr = "سٹی بازار", sortOrder = 3),
                    MardanArea(id = "baghdada", city = "Mardan", nameEn = "Baghdada", nameUr = "بغدادہ", sortOrder = 4),
                    MardanArea(id = "gujar_garhi", city = "Mardan", nameEn = "Gujar Garhi", nameUr = "گجر گڑھی", sortOrder = 5),
                    MardanArea(id = "college_chowk", city = "Mardan", nameEn = "College Chowk / Bank Road", nameUr = "کالج چوک / بینک روڈ", sortOrder = 6),
                    MardanArea(id = "takht_bhai_road", city = "Mardan", nameEn = "Takht Bhai Road", nameUr = "تخت بھائی روڈ", sortOrder = 7)
                )
                areas.forEach { area ->
                    batch.set(db.collection("areas").document(area.id), area.toCreateMap())
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "categories|areas")
            Result.failure(e)
        }
    }

    // --- PROVIDERS & SERVICES ---

    fun observeActiveProviders(): Flow<List<ProviderProfile>> = flow {
        val uid = requireUserId()
        val path = "providers"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", AccountStatus.ACTIVE.value)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ProviderProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeProviderProfile(providerId: String): Flow<ProviderProfile?> = flow {
        val uid = requireUserId()
        val docRef = db.collection("providers").document(providerId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(ProviderProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, docRef.path, uid)
                    throw error
                }
        )
    }

    fun observeProviderServices(providerId: String, includeInactive: Boolean): Flow<List<ProviderService>> = flow {
        val uid = requireUserId()
        val path = "providers/$providerId/services"
        val query = if (includeInactive && uid == providerId) {
            db.collection("providers").document(providerId).collection("services")
        } else {
            db.collection("providers").document(providerId).collection("services").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ProviderService::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun registerOrUpdateProvider(profile: ProviderProfile): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "providers/$uid"
        return try {
            val docRef = db.collection("providers").document(uid)
            val existing = docRef.get().await()
            val batch = db.batch()
            if (!existing.exists()) {
                val created = profile.copy(userId = uid)
                batch.set(docRef, created.toCreateMap())
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "providerEnabled" to true,
                        "activeRole" to UserRole.PROVIDER.value,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val updates = buildMap<String, Any> {
                    put("displayName", profile.displayName.take(60))
                    put("businessType", profile.businessType)
                    put("phoneE164", profile.phoneE164.take(20))
                    put("bio", profile.bio.take(500))
                    put("experienceYears", profile.experienceYears.coerceIn(0L, 60L))
                    put("categoryIds", profile.categoryIds.take(10))
                    put("coverageAreaIds", profile.coverageAreaIds.take(20))
                    put("available", profile.available)
                    put("workingDays", profile.workingDays.take(7))
                    put("workingHoursLabel", profile.workingHoursLabel.take(60))
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                batch.update(docRef, updates)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setProviderAvailability(available: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "providers/$uid"
        return try {
            db.collection("providers").document(uid).update(
                mapOf(
                    "available" to available,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProviderSchedule(
        available: Boolean,
        workingDays: List<String>,
        workingHoursLabel: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "providers/$uid"
        return try {
            db.collection("providers").document(uid).update(
                mapOf(
                    "available" to available,
                    "workingDays" to workingDays.distinct().take(7),
                    "workingHoursLabel" to workingHoursLabel.trim().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveProviderService(service: ProviderService): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val servicesCol = db.collection("providers").document(uid).collection("services")
        val docRef = if (service.id.isNotBlank()) servicesCol.document(service.id) else servicesCol.document()
        return try {
            if (service.id.isNotBlank()) {
                val updates = buildMap<String, Any> {
                    put("categoryId", service.categoryId.take(64))
                    put("title", service.title.take(80))
                    service.titleUr?.takeIf { it.isNotBlank() }?.let { put("titleUr", it.take(80)) }
                    put("description", service.description.take(400))
                    put("priceType", service.priceType)
                    put("priceMinPkr", service.priceMinPkr.coerceIn(0L, 5_000_000L))
                    put("priceMaxPkr", maxOf(service.priceMinPkr, service.priceMaxPkr).coerceIn(0L, 5_000_000L))
                    put("active", service.active)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            } else {
                val ready = service.copy(id = docRef.id, providerId = uid)
                docRef.set(ready.toCreateMap()).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProviderService(serviceId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("providers").document(uid).collection("services").document(serviceId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitProviderKyc(docType: String, docRefUri: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "providers/$uid"
        return try {
            require(docType.isNotBlank() && docRefUri.isNotBlank()) { "Document type and selection required" }
            db.collection("providers").document(uid).update(
                mapOf(
                    "verificationStatus" to VerificationStatus.PENDING.value,
                    "kycDocType" to docType.take(40),
                    "kycDocRef" to docRefUri.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- BOOKINGS & STATE MACHINE ---

    fun observeCustomerBookings(customerId: String): Flow<List<Booking>> = flow {
        val uid = requireUserId()
        check(uid == customerId) { "Refusing cross-user booking query." }
        val path = "bookings"
        emitAll(
            db.collection(path)
                .whereEqualTo("customerId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeProviderBookings(providerId: String): Flow<List<Booking>> = flow {
        val uid = requireUserId()
        check(uid == providerId) { "Refusing cross-provider booking query." }
        val path = "bookings"
        emitAll(
            db.collection(path)
                .whereEqualTo("providerId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createBookingWithEvent(booking: Booking): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val bookingRef = db.collection("bookings").document()
        return try {
            require(booking.issueDescription.trim().length >= 3) { "Description must be at least 3 characters" }
            require(booking.providerId != uid) { "Cannot book your own provider profile" }
            val readyBooking = booking.copy(customerId = uid)
            val eventRef = bookingRef.collection("events").document()
            val event = BookingEvent(
                bookingId = bookingRef.id,
                customerId = uid,
                providerId = readyBooking.providerId,
                oldStatus = "NONE",
                newStatus = BookingStatus.REQUESTED.value,
                actorId = uid,
                note = "Booking requested"
            )
            val notificationRef = db.collection("notifications").document()
            val notification = AppNotification(
                userId = readyBooking.providerId,
                actorId = uid,
                type = "BOOKING_REQUESTED",
                title = "New Booking Request",
                body = "${readyBooking.serviceTitle} in ${readyBooking.areaLabel}",
                relatedId = bookingRef.id
            )
            val batch = db.batch()
            batch.set(bookingRef, readyBooking.toCreateMap())
            batch.set(eventRef, event.toCreateMap())
            batch.set(notificationRef, notification.toCreateMap())
            batch.commit().await()
            Result.success(bookingRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, bookingRef.path)
            Result.failure(e)
        }
    }

    suspend fun transitionBookingStatus(
        booking: Booking,
        newStatus: BookingStatus,
        note: String,
        proposedAtText: String? = null,
        confirmedPreferredAtText: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (uid != booking.customerId && uid != booking.providerId) {
            return Result.failure(SecurityException("Only booking participants can update status."))
        }
        val bookingRef = db.collection("bookings").document(booking.id)
        return try {
            val updates = buildMap<String, Any> {
                put("status", newStatus.value)
                if (proposedAtText != null) put("proposedAtText", proposedAtText.take(60))
                if (confirmedPreferredAtText != null) put("preferredAtText", confirmedPreferredAtText.take(60))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            val eventRef = bookingRef.collection("events").document()
            val event = BookingEvent(
                bookingId = booking.id,
                customerId = booking.customerId,
                providerId = booking.providerId,
                oldStatus = booking.status,
                newStatus = newStatus.value,
                actorId = uid,
                note = note.take(300)
            )
            val recipientId = if (uid == booking.providerId) booking.customerId else booking.providerId
            val notificationRef = db.collection("notifications").document()
            val notification = AppNotification(
                userId = recipientId,
                actorId = uid,
                type = "BOOKING_${newStatus.value}",
                title = "Booking ${newStatus.value.lowercase().replace('_', ' ')}",
                body = "${booking.serviceTitle} • ${note.take(120)}",
                relatedId = booking.id
            )
            val batch = db.batch()
            batch.update(bookingRef, updates)
            batch.set(eventRef, event.toCreateMap())
            batch.set(notificationRef, notification.toCreateMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bookingRef.path)
            Result.failure(e)
        }
    }

    fun observeBookingEvents(bookingId: String, expectedParticipantId: String): Flow<List<BookingEvent>> = flow {
        val uid = requireUserId()
        val path = "bookings/$bookingId/events"
        val query = if (uid == expectedParticipantId) {
            db.collection("bookings").document(bookingId).collection("events")
                .whereEqualTo("customerId", uid)
        } else {
            db.collection("bookings").document(bookingId).collection("events")
                .whereEqualTo("providerId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BookingEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeBookingMessages(booking: Booking): Flow<List<BookingMessage>> = flow {
        val uid = requireUserId()
        val path = "bookings/${booking.id}/messages"
        val filterField = if (uid == booking.providerId) "providerId" else "customerId"
        emitAll(
            db.collection("bookings").document(booking.id).collection("messages")
                .whereEqualTo(filterField, uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BookingMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun sendBookingMessage(
        booking: Booking,
        senderName: String,
        text: String,
        messageType: BookingMessageType = BookingMessageType.TEXT,
        locationLabel: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val msgRef = db.collection("bookings").document(booking.id).collection("messages").document()
        return try {
            val message = BookingMessage(
                bookingId = booking.id,
                customerId = booking.customerId,
                providerId = booking.providerId,
                senderId = uid,
                senderName = senderName.trim().ifBlank { "MADAD User" }.take(60),
                text = cleanText.take(500),
                messageType = messageType.value,
                locationLabel = locationLabel?.take(80)
            )
            val recipientId = if (uid == booking.providerId) booking.customerId else booking.providerId
            val notifyRef = db.collection("notifications").document()
            val notify = AppNotification(
                userId = recipientId,
                actorId = uid,
                type = "NEW_MESSAGE",
                title = "New Message from ${message.senderName}".take(80),
                body = cleanText.take(200),
                relatedId = booking.id
            )
            val batch = db.batch()
            batch.set(msgRef, message.toCreateMap())
            batch.set(notifyRef, notify.toCreateMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- REVIEWS, COMPLAINTS, NOTIFICATIONS & ADMIN ---

    suspend fun submitReviewOnce(
        booking: Booking,
        rating: Long,
        comment: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val reviewRef = db.collection("reviews").document(booking.id)
        return try {
            require(booking.status == BookingStatus.COMPLETED.value) { "Booking must be completed first" }
            val review = Review(
                bookingId = booking.id,
                customerId = uid,
                customerName = booking.customerName,
                providerId = booking.providerId,
                rating = rating.coerceIn(1L, 5L),
                comment = comment.take(500)
            )
            val batch = db.batch()
            batch.set(reviewRef, review.toCreateMap())
            batch.update(
                db.collection("bookings").document(booking.id),
                mapOf("reviewed" to true, "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, reviewRef.path)
            Result.failure(e)
        }
    }

    fun observeVisibleReviews(): Flow<List<Review>> = flow {
        val uid = requireUserId()
        val path = "reviews"
        emitAll(
            db.collection(path)
                .whereEqualTo("moderationStatus", "VISIBLE")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createComplaint(complaint: Complaint): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("complaints").document()
        return try {
            require(complaint.reason.trim().length >= 2 && complaint.description.trim().length >= 5) {
                "Complaint reason and description are required"
            }
            val payload = complaint.copy(reporterId = uid).toCreateMap()
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeUserNotifications(userId: String): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user notifications query." }
        val path = "notifications"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId).update(
                mapOf("readFlag" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllUserNotifications(notificationIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (notificationIds.isEmpty()) return Result.success(Unit)
        return try {
            notificationIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { notifId ->
                    batch.delete(db.collection("notifications").document(notifId))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "notifications/$uid")
            Result.failure(e)
        }
    }

    suspend fun uploadMediaAsset(
        purpose: MediaPurpose,
        base64Data: String,
        byteSize: Long,
        recipientId: String? = null,
        relatedId: String? = null
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("media_assets").document()
        return try {
            require(base64Data.isNotBlank() && byteSize in 1L..250_000L) {
                "Image exceeds 250 KB upload limit."
            }
            val asset = MediaAsset(
                id = docRef.id,
                ownerId = uid,
                recipientId = recipientId,
                purpose = purpose.value,
                relatedId = relatedId,
                mimeType = "image/jpeg",
                base64Data = base64Data,
                byteSize = byteSize
            )
            docRef.set(asset.toCreateMap()).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun getMediaAsset(mediaId: String): Result<MediaAsset?> {
        if (mediaId.isBlank()) return Result.success(null)
        val docRef = db.collection("media_assets").document(mediaId)
        return try {
            val snap = docRef.get().await()
            Result.success(snap.toObject(MediaAsset::class.java))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveFcmToken(token: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (token.isBlank()) return Result.success(Unit)
        val tokenId = MadadFirebaseMessagingService.tokenHashId(token)
        val docRef = db.collection("users").document(uid).collection("fcm_tokens").document(tokenId)
        val deviceName = "${Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }} ${Build.MODEL.orEmpty()}".trim().ifBlank { "Android Mobile" }
        return try {
            docRef.set(
                mapOf(
                    "token" to token.take(512),
                    "platform" to "android",
                    "deviceName" to deviceName.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncCurrentFcmToken(): Result<Unit> {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            saveFcmToken(token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEditedProfile(
        displayName: String,
        phoneE164: String?,
        selectedAreaId: String,
        providerBio: String?,
        avatarMediaId: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = displayName.trim().take(60)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Full name is required"))
        return try {
            val batch = db.batch()
            val userUpdates = buildMap<String, Any> {
                put("displayName", cleanName)
                if (!phoneE164.isNullOrBlank()) put("phoneE164", phoneE164.take(20))
                if (selectedAreaId.isNotBlank()) put("selectedAreaId", selectedAreaId.take(64))
                if (!avatarMediaId.isNullOrBlank()) put("avatarMediaId", avatarMediaId.take(128))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.update(db.collection("users").document(uid), userUpdates)

            val provSnap = db.collection("providers").document(uid).get().await()
            if (provSnap.exists()) {
                val provUpdates = buildMap<String, Any> {
                    put("displayName", cleanName)
                    if (!phoneE164.isNullOrBlank()) put("phoneE164", phoneE164.take(20))
                    if (providerBio != null) put("bio", providerBio.trim().take(500))
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                batch.update(db.collection("providers").document(uid), provUpdates)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun submitAdminVerificationDecision(
        providerId: String,
        newStatus: VerificationStatus,
        identityChecked: Boolean,
        qualificationChecked: Boolean,
        note: String
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val providerRef = db.collection("providers").document(providerId)
        return try {
            val batch = db.batch()
            batch.update(
                providerRef,
                mapOf(
                    "verificationStatus" to newStatus.value,
                    "identityChecked" to identityChecked,
                    "qualificationChecked" to qualificationChecked,
                    "verificationNote" to note.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val auditRef = db.collection("audit_logs").document()
            val log = AuditLog(
                actorId = user.uid,
                actorEmail = user.email ?: "admin",
                action = "VERIFY_PROVIDER_${newStatus.value}",
                entityType = "provider",
                entityId = providerId,
                note = note.take(400)
            )
            batch.set(auditRef, log.toCreateMap())
            val notifyRef = db.collection("notifications").document()
            val notify = AppNotification(
                userId = providerId,
                actorId = user.uid,
                type = "VERIFICATION_RESULT",
                title = "Verification ${newStatus.value}",
                body = note.ifBlank { "Your verification review has been updated." }.take(200),
                relatedId = providerId
            )
            batch.set(notifyRef, notify.toCreateMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, providerRef.path)
            Result.failure(e)
        }
    }

    fun observeUserComplaints(userId: String): Flow<List<Complaint>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user complaints query." }
        val path = "complaints"
        emitAll(
            db.collection(path)
                .whereEqualTo("reporterId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAllProvidersForAdmin(): Flow<List<ProviderProfile>> = flow {
        val uid = requireUserId()
        check(checkIsAdmin()) { "Admin access required." }
        val path = "providers"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ProviderProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<ProviderProfile> {
                                when (VerificationStatus.fromRaw(it.verificationStatus)) {
                                    VerificationStatus.PENDING -> 0
                                    VerificationStatus.MORE_INFO_NEEDED -> 1
                                    VerificationStatus.UNVERIFIED -> 2
                                    VerificationStatus.REJECTED -> 3
                                    VerificationStatus.VERIFIED -> 4
                                }
                            }.thenByDescending { it.updatedAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAllComplaintsForAdmin(): Flow<List<Complaint>> = flow {
        val uid = requireUserId()
        check(checkIsAdmin()) { "Admin access required." }
        val path = "complaints"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<Complaint> {
                                when (ComplaintStatus.fromRaw(it.status)) {
                                    ComplaintStatus.OPEN -> 0
                                    ComplaintStatus.IN_REVIEW -> 1
                                    ComplaintStatus.RESOLVED -> 2
                                    ComplaintStatus.DISMISSED -> 3
                                }
                            }.thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAllWithdrawalsForAdmin(): Flow<List<WithdrawalRequest>> = flow {
        val uid = requireUserId()
        check(checkIsAdmin()) { "Admin access required." }
        val path = "withdrawals"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<WithdrawalRequest> {
                                when (WithdrawalStatus.fromRaw(it.status)) {
                                    WithdrawalStatus.PENDING -> 0
                                    WithdrawalStatus.APPROVED -> 1
                                    WithdrawalStatus.PAID -> 2
                                    WithdrawalStatus.REJECTED -> 3
                                }
                            }.thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAuditLogsForAdmin(): Flow<List<AuditLog>> = flow {
        val uid = requireUserId()
        check(checkIsAdmin()) { "Admin access required." }
        val path = "audit_logs"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(50)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun submitAdminProviderStatus(
        providerId: String,
        newStatus: AccountStatus,
        reason: String
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val providerRef = db.collection("providers").document(providerId)
        return try {
            val batch = db.batch()
            val cleanReason = reason.trim().take(300)
            batch.update(
                providerRef,
                mapOf(
                    "status" to newStatus.value,
                    "suspensionReason" to if (newStatus == AccountStatus.SUSPENDED) cleanReason else "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val auditRef = db.collection("audit_logs").document()
            batch.set(
                auditRef,
                AuditLog(
                    actorId = user.uid,
                    actorEmail = user.email ?: "admin",
                    action = "PROVIDER_${newStatus.value}",
                    entityType = "provider",
                    entityId = providerId,
                    note = cleanReason.ifBlank { "Status updated to ${newStatus.value}" }
                ).toCreateMap()
            )
            val notifyRef = db.collection("notifications").document()
            batch.set(
                notifyRef,
                AppNotification(
                    userId = providerId,
                    actorId = user.uid,
                    type = "VERIFICATION_RESULT",
                    title = if (newStatus == AccountStatus.SUSPENDED) "Provider Account Suspended" else "Provider Account Activated",
                    body = cleanReason.ifBlank { "Your provider account status is now ${newStatus.value}." }.take(200),
                    relatedId = providerId
                ).toCreateMap()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, providerRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitAdminComplaintDecision(
        complaint: Complaint,
        newStatus: ComplaintStatus,
        resolution: String
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val complaintRef = db.collection("complaints").document(complaint.id)
        return try {
            val cleanResolution = resolution.trim().take(500)
            val batch = db.batch()
            batch.update(
                complaintRef,
                mapOf(
                    "status" to newStatus.value,
                    "resolution" to cleanResolution,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val auditRef = db.collection("audit_logs").document()
            batch.set(
                auditRef,
                AuditLog(
                    actorId = user.uid,
                    actorEmail = user.email ?: "admin",
                    action = "COMPLAINT_${newStatus.value}",
                    entityType = "complaint",
                    entityId = complaint.id,
                    note = cleanResolution.ifBlank { complaint.reason }
                ).toCreateMap()
            )
            val notifyRef = db.collection("notifications").document()
            batch.set(
                notifyRef,
                AppNotification(
                    userId = complaint.reporterId,
                    actorId = user.uid,
                    type = "COMPLAINT_UPDATED",
                    title = "Support Ticket ${newStatus.value.replace('_', ' ')}",
                    body = cleanResolution.ifBlank { "Your support ticket (${complaint.reason}) was updated to ${newStatus.value}." }.take(200),
                    relatedId = complaint.id
                ).toCreateMap()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, complaintRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitAdminWithdrawalDecision(
        withdrawal: WithdrawalRequest,
        newStatus: WithdrawalStatus,
        note: String
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val wdRef = db.collection("withdrawals").document(withdrawal.id)
        return try {
            val batch = db.batch()
            batch.update(
                wdRef,
                mapOf(
                    "status" to newStatus.value,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val auditRef = db.collection("audit_logs").document()
            batch.set(
                auditRef,
                AuditLog(
                    actorId = user.uid,
                    actorEmail = user.email ?: "admin",
                    action = "WITHDRAWAL_${newStatus.value}",
                    entityType = "withdrawal",
                    entityId = withdrawal.id,
                    note = note.trim().ifBlank { "PKR ${withdrawal.netAmountPkr} via ${withdrawal.method}" }
                ).toCreateMap()
            )
            val notifyRef = db.collection("notifications").document()
            batch.set(
                notifyRef,
                AppNotification(
                    userId = withdrawal.providerId,
                    actorId = user.uid,
                    type = "WITHDRAWAL_UPDATED",
                    title = "Payout ${newStatus.value}",
                    body = "PKR ${withdrawal.netAmountPkr} (${withdrawal.method.lowercase().replace('_', ' ')}) is now ${newStatus.value}. ${note.trim()}".trim().take(200),
                    relatedId = withdrawal.id
                ).toCreateMap()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, wdRef.path)
            Result.failure(e)
        }
    }

    // --- PROVIDER WALLET & WITHDRAWALS ---

    fun observeProviderWithdrawals(providerId: String): Flow<List<WithdrawalRequest>> = flow {
        val uid = requireUserId()
        check(uid == providerId) { "Refusing cross-provider withdrawal query." }
        val path = "withdrawals"
        emitAll(
            db.collection(path)
                .whereEqualTo("providerId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun requestWithdrawal(withdrawal: WithdrawalRequest): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("withdrawals").document()
        return try {
            require(withdrawal.amountPkr >= 500L) { "Minimum withdrawal is PKR 500" }
            require(withdrawal.accountLabel.trim().length >= 4) { "Enter a valid payout account or mobile number" }
            val fee = withdrawal.feePkr.coerceIn(0L, withdrawal.amountPkr - 1L)
            val ready = withdrawal.copy(
                id = docRef.id,
                providerId = uid,
                feePkr = fee,
                netAmountPkr = withdrawal.amountPkr - fee,
                accountLabel = withdrawal.accountLabel.trim().take(80),
                status = WithdrawalStatus.PENDING.value
            )
            val notifyRef = db.collection("notifications").document()
            val notify = AppNotification(
                userId = uid,
                actorId = uid,
                type = "WITHDRAWAL_REQUESTED",
                title = "Withdrawal Requested",
                body = "PKR ${ready.amountPkr} via ${ready.method.lowercase().replace('_', ' ')}",
                relatedId = docRef.id
            )
            val batch = db.batch()
            batch.set(docRef, ready.toCreateMap())
            batch.set(notifyRef, notify.toCreateMap())
            batch.commit().await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- MOBILE SESSIONS & SECURITY AUDIT LOGS ---

    fun observeLinkedDevices(userId: String): Flow<List<LinkedDevice>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user mobile session query." }
        val path = "linked_devices"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LinkedDevice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<LinkedDevice> { it.revoked }
                                .thenByDescending { it.lastActiveAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeSecurityAuditLogs(userId: String): Flow<List<SecurityAuditLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user security audit log query." }
        val path = "security_audit_logs"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SecurityAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(30)
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensurePrimaryMobileDevice(
        deviceName: String,
        userAgent: String,
        location: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val deviceId = "mob_${uid.take(40)}"
        val docRef = db.collection("linked_devices").document(deviceId)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val mobile = LinkedDevice(
                    id = deviceId,
                    userId = uid,
                    deviceName = deviceName.ifBlank { "Android Mobile" }.take(80),
                    deviceType = DeviceType.MOBILE.value,
                    userAgent = userAgent.ifBlank { "MADAD Android" }.take(240),
                    location = location.ifBlank { "Mardan, PK" }.take(100),
                    ipAddress = "Primary Device",
                    tokenFamilyId = "fam_${MobileSessionSecurity.generateSecureToken(16)}",
                    revoked = false
                )
                val logRef = db.collection("security_audit_logs").document()
                val log = SecurityAuditLog(
                    userId = uid,
                    eventType = SecurityEventType.LOGIN_SUCCESS.value,
                    deviceId = deviceId,
                    ipAddress = "Primary Device",
                    metadata = "Primary mobile session active (${mobile.deviceName})".take(300)
                )
                val batch = db.batch()
                batch.set(docRef, mobile.toCreateMap())
                batch.set(logRef, log.toCreateMap())
                batch.commit().await()
            } else {
                docRef.update(
                    mapOf(
                        "lastActiveAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun revokeLinkedDevice(device: LinkedDevice): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (device.userId != uid) {
            return Result.failure(SecurityException("Cannot revoke another user's session."))
        }
        val docRef = db.collection("linked_devices").document(device.id)
        return try {
            val batch = db.batch()
            batch.update(
                docRef,
                mapOf(
                    "revoked" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val logRef = db.collection("security_audit_logs").document()
            batch.set(
                logRef,
                SecurityAuditLog(
                    userId = uid,
                    eventType = SecurityEventType.DEVICE_REVOKED.value,
                    deviceId = device.id,
                    ipAddress = device.ipAddress,
                    metadata = "Revoked ${device.deviceName} (${device.location})".take(300)
                ).toCreateMap()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun revokeAllOtherSessions(
        devices: List<LinkedDevice>,
        currentDeviceId: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val otherActive = devices.filter {
            it.userId == uid && it.id != currentDeviceId && !it.revoked
        }
        if (otherActive.isEmpty()) return Result.success(Unit)
        return try {
            otherActive.chunked(350).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { dev ->
                    batch.update(
                        db.collection("linked_devices").document(dev.id),
                        mapOf("revoked" to true, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
                batch.commit().await()
            }
            db.collection("security_audit_logs").document().set(
                SecurityAuditLog(
                    userId = uid,
                    eventType = SecurityEventType.ALL_DEVICES_REVOKED.value,
                    deviceId = currentDeviceId.take(128),
                    ipAddress = "Primary Device",
                    metadata = "Revoked ${otherActive.size} other mobile session(s)".take(300)
                ).toCreateMap()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "linked_devices/$uid")
            Result.failure(e)
        }
    }

    suspend fun deleteAccountCascade(): Result<Unit> {
        val currentUser = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = currentUser.uid
        return try {
            // Delete user-owned Firestore records before invalidating FirebaseAuth session
            val devicesSnap = db.collection("linked_devices").whereEqualTo("userId", uid).get().await()
            val auditSnap = db.collection("security_audit_logs").whereEqualTo("userId", uid).get().await()
            val notifsSnap = db.collection("notifications").whereEqualTo("userId", uid).get().await()
            val mediaSnap = db.collection("media_assets").whereEqualTo("ownerId", uid).get().await()
            val fcmSnap = db.collection("users").document(uid).collection("fcm_tokens").get().await()
            val servicesSnap = db.collection("providers").document(uid).collection("services").get().await()
            val providerSnap = db.collection("providers").document(uid).get().await()
            val userSnap = db.collection("users").document(uid).get().await()

            val refsToDelete = buildList {
                devicesSnap.documents.forEach { add(it.reference) }
                auditSnap.documents.forEach { add(it.reference) }
                notifsSnap.documents.forEach { add(it.reference) }
                mediaSnap.documents.forEach { add(it.reference) }
                fcmSnap.documents.forEach { add(it.reference) }
                servicesSnap.documents.forEach { add(it.reference) }
                if (providerSnap.exists()) add(providerSnap.reference)
                if (userSnap.exists()) add(userSnap.reference)
            }
            refsToDelete.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }

            currentUser.delete().await()
            Result.success(Unit)
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(IllegalStateException("RECENT_LOGIN_REQUIRED"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    private fun logStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
