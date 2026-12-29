package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val value: String) {
    CUSTOMER("customer"),
    PROVIDER("provider"),
    ADMIN("admin");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: CUSTOMER
    }
}

enum class AccountStatus(val value: String) {
    ACTIVE("ACTIVE"),
    SUSPENDED("SUSPENDED");

    companion object {
        fun fromRaw(raw: String?): AccountStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

enum class BusinessType(val value: String) {
    INDIVIDUAL("INDIVIDUAL"),
    BUSINESS("BUSINESS");

    companion object {
        fun fromRaw(raw: String?): BusinessType =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: INDIVIDUAL
    }
}

enum class VerificationStatus(val value: String) {
    UNVERIFIED("UNVERIFIED"),
    PENDING("PENDING"),
    VERIFIED("VERIFIED"),
    REJECTED("REJECTED"),
    MORE_INFO_NEEDED("MORE_INFO_NEEDED");

    companion object {
        fun fromRaw(raw: String?): VerificationStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: UNVERIFIED
    }
}

enum class PriceType(val value: String) {
    FIXED("FIXED"),
    STARTING_FROM("STARTING_FROM"),
    QUOTE_REQUIRED("QUOTE_REQUIRED");

    companion object {
        fun fromRaw(raw: String?): PriceType =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: STARTING_FROM
    }
}

object EscrowConfig {
    /**
     * Public HTTPS base URL of the deployed Firebase Cloud Functions backend
     * (e.g., "https://asia-south1-<PROJECT_ID>.cloudfunctions.net").
     * NOT a secret — JazzCash Merchant ID, Password, and Integrity Salt live strictly
     * inside Firebase Secret Manager on the backend and are NEVER stored in the APK.
     */
    const val PAYMENT_BACKEND_BASE_URL = ""
    const val COMMISSION_PERCENT = 10L
    const val MIN_WITHDRAWAL_PKR = 500L

    fun isBackendConfigured(): Boolean =
        PAYMENT_BACKEND_BASE_URL.startsWith("https://") && PAYMENT_BACKEND_BASE_URL.length > 12

    fun calculateCommissionPkr(amountPkr: Long): Long =
        if (amountPkr <= 0L) 0L else (amountPkr * COMMISSION_PERCENT) / 100L

    fun calculateProviderNetPkr(amountPkr: Long): Long =
        (amountPkr - calculateCommissionPkr(amountPkr)).coerceAtLeast(0L)
}

enum class PaymentMethod(val value: String) {
    CASH_ON_DELIVERY("CASH_ON_DELIVERY"),
    DIRECT_TRANSFER_AGREED("DIRECT_TRANSFER_AGREED"),
    JAZZCASH_ESCROW("JAZZCASH_ESCROW");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: CASH_ON_DELIVERY
    }
}

enum class EscrowStatus(val value: String) {
    NONE("NONE"),
    INITIATED("INITIATED"),
    HELD("HELD"),
    RELEASED("RELEASED"),
    FAILED("FAILED"),
    REFUNDED("REFUNDED"),
    DISPUTED("DISPUTED");

    companion object {
        fun fromRaw(raw: String?): EscrowStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class BookingStatus(val value: String) {
    REQUESTED("REQUESTED"),
    ACCEPTED("ACCEPTED"),
    TIME_PROPOSED("TIME_PROPOSED"),
    IN_PROGRESS("IN_PROGRESS"),
    COMPLETED("COMPLETED"),
    DECLINED("DECLINED"),
    CANCELLED("CANCELLED"),
    DISPUTED("DISPUTED");

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: REQUESTED
    }
}

enum class ComplaintStatus(val value: String) {
    OPEN("OPEN"),
    IN_REVIEW("IN_REVIEW"),
    RESOLVED("RESOLVED"),
    DISMISSED("DISMISSED");

    companion object {
        fun fromRaw(raw: String?): ComplaintStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: OPEN
    }
}

enum class BookingMessageType(val value: String) {
    TEXT("TEXT"),
    LOCATION("LOCATION");

    companion object {
        fun fromRaw(raw: String?): BookingMessageType =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: TEXT
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val email: String? = null,
    val phoneE164: String? = null,
    val preferredLang: String = "en",
    val selectedAreaId: String? = null,
    val activeRole: String = UserRole.CUSTOMER.value,
    val providerEnabled: Boolean = false,
    val avatarMediaId: String? = null,
    val status: String = AccountStatus.ACTIVE.value,
    val suspensionReason: String? = null,
    val deletionRequested: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("uid", uid)
        put("displayName", displayName.take(60))
        put("email", email?.take(120))
        put("phoneE164", phoneE164?.take(20))
        put("preferredLang", if (preferredLang in listOf("en", "ur", "ps")) preferredLang else "en")
        put("selectedAreaId", selectedAreaId?.take(64))
        put("activeRole", activeRole)
        put("providerEnabled", providerEnabled)
        put("avatarMediaId", avatarMediaId?.take(128))
        put("status", AccountStatus.ACTIVE.value)
        put("deletionRequested", false)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class ServiceCategory(
    @DocumentId val id: String = "",
    val slug: String = "",
    val nameEn: String = "",
    val nameUr: String = "",
    val namePs: String? = null,
    val iconKey: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedName(isUrdu: Boolean, isPashto: Boolean = false): String = when {
        isPashto && !namePs.isNullOrBlank() -> namePs
        isUrdu || isPashto -> nameUr.ifBlank { nameEn }
        else -> nameEn
    }

    fun localizedName(lang: com.example.core.AppLanguage): String =
        localizedName(isUrdu = lang == com.example.core.AppLanguage.UR, isPashto = lang == com.example.core.AppLanguage.PS)

    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("slug", slug.take(40))
        put("nameEn", nameEn.take(60))
        put("nameUr", nameUr.take(60))
        put("namePs", namePs?.takeIf { it.isNotBlank() }?.take(60))
        put("iconKey", iconKey.take(40))
        put("sortOrder", sortOrder)
        put("active", active)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class MardanArea(
    @DocumentId val id: String = "",
    val city: String = "Mardan",
    val nameEn: String = "",
    val nameUr: String = "",
    val namePs: String? = null,
    val areaName: String? = null,
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedNameEn(): String = nameEn.ifBlank { areaName.orEmpty() }

    fun localizedName(isUrdu: Boolean, isPashto: Boolean = false): String {
        val fallbackEn = resolvedNameEn()
        return when {
            isPashto && !namePs.isNullOrBlank() -> namePs
            isUrdu || isPashto -> nameUr.ifBlank { fallbackEn }
            else -> fallbackEn.ifBlank { nameUr }
        }
    }

    fun localizedName(lang: com.example.core.AppLanguage): String =
        localizedName(isUrdu = lang == com.example.core.AppLanguage.UR, isPashto = lang == com.example.core.AppLanguage.PS)

    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        val en = resolvedNameEn().take(80)
        put("city", city.take(40))
        put("nameEn", en)
        put("nameUr", nameUr.ifBlank { en }.take(80))
        put("namePs", namePs?.takeIf { it.isNotBlank() }?.take(80))
        put("areaName", en)
        put("sortOrder", sortOrder)
        put("active", active)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class ProviderProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val businessType: String = BusinessType.INDIVIDUAL.value,
    val phoneE164: String = "",
    val businessPhonePublic: String? = null,
    val bio: String = "",
    val experienceYears: Long = 0L,
    val categoryIds: List<String> = emptyList(),
    val coverageAreaIds: List<String> = emptyList(),
    val available: Boolean = true,
    val workingDays: List<String> = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT"),
    val workingHoursLabel: String = "9:00 AM - 9:00 PM",
    val verificationStatus: String = VerificationStatus.UNVERIFIED.value,
    val verificationNote: String? = null,
    val phoneVerified: Boolean = false,
    val identityChecked: Boolean = false,
    val qualificationChecked: Boolean = false,
    val kycDocRef: String? = null,
    val kycDocType: String? = null,
    val ratingAvg: Double = 0.0,
    val reviewCount: Long = 0L,
    val completedCount: Long = 0L,
    val minRatePkr: Long? = null,
    val maxRatePkr: Long? = null,
    val status: String = AccountStatus.ACTIVE.value,
    val suspensionReason: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun publicContactPhone(): String? =
        businessPhonePublic?.takeIf { it.isNotBlank() } ?: phoneE164.takeIf { it.isNotBlank() }

    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("userId", userId)
        put("displayName", displayName.take(60))
        put("businessType", businessType)
        put("phoneE164", phoneE164.take(20))
        put("businessPhonePublic", businessPhonePublic?.takeIf { it.isNotBlank() }?.take(20))
        put("bio", bio.take(500))
        put("experienceYears", experienceYears.coerceIn(0L, 60L))
        put("categoryIds", categoryIds.take(10))
        put("coverageAreaIds", coverageAreaIds.take(20))
        put("available", available)
        put("workingDays", workingDays.take(7))
        put("workingHoursLabel", workingHoursLabel.take(60))
        put("verificationStatus", VerificationStatus.UNVERIFIED.value)
        put("phoneVerified", false)
        put("identityChecked", false)
        put("qualificationChecked", false)
        put("kycDocRef", kycDocRef?.take(500))
        put("kycDocType", kycDocType?.take(40))
        put("ratingAvg", 0.0)
        put("reviewCount", 0L)
        put("completedCount", 0L)
        put("minRatePkr", minRatePkr?.coerceIn(0L, 5_000_000L))
        put("maxRatePkr", maxRatePkr?.coerceIn(0L, 5_000_000L))
        put("status", AccountStatus.ACTIVE.value)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class ProviderService(
    @DocumentId val id: String = "",
    val providerId: String = "",
    val categoryId: String = "",
    val title: String = "",
    val titleUr: String? = null,
    val description: String = "",
    val priceType: String = PriceType.STARTING_FROM.value,
    val priceMinPkr: Long = 0L,
    val priceMaxPkr: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("providerId", providerId)
        put("categoryId", categoryId.take(64))
        put("title", title.take(80))
        put("titleUr", titleUr?.take(80))
        put("description", description.take(400))
        put("priceType", priceType)
        put("priceMinPkr", priceMinPkr.coerceIn(0L, 5_000_000L))
        put("priceMaxPkr", maxOf(priceMinPkr, priceMaxPkr).coerceIn(0L, 5_000_000L))
        put("active", active)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val providerPhone: String? = null,
    val serviceId: String = "",
    val serviceTitle: String = "",
    val areaId: String = "",
    val areaLabel: String = "",
    val addressInstructions: String = "",
    val issueDescription: String = "",
    val paymentMethod: String = PaymentMethod.CASH_ON_DELIVERY.value,
    val paymentChannel: String? = null,
    val paymentReference: String? = null,
    val paymentReceiptMediaId: String? = null,
    val escrowStatus: String? = null,
    val buyerConfirmedCompletion: Boolean = false,
    val buyerConfirmedAt: Timestamp? = null,
    val estimatedPricePkr: Long = 0L,
    val finalAmountPkr: Long? = null,
    val preferredAtText: String = "",
    val proposedAtText: String? = null,
    val status: String = BookingStatus.REQUESTED.value,
    val idempotencyKey: String = "",
    val reviewed: Boolean = false,
    val completedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("customerId", customerId)
        put("customerName", customerName.take(60))
        put("customerPhone", customerPhone.take(20))
        put("providerId", providerId)
        put("providerName", providerName.take(60))
        put("providerPhone", providerPhone?.takeIf { it.isNotBlank() }?.take(20))
        put("serviceId", serviceId)
        put("serviceTitle", serviceTitle.take(80))
        put("areaId", areaId.take(64))
        put("areaLabel", areaLabel.take(80))
        put("addressInstructions", addressInstructions.take(200))
        put("issueDescription", issueDescription.take(500))
        put("paymentMethod", paymentMethod)
        put("paymentChannel", paymentChannel?.take(32))
        put("paymentReference", paymentReference?.take(80))
        put("paymentReceiptMediaId", paymentReceiptMediaId?.take(128))
        put("escrowStatus", escrowStatus?.take(32))
        put("buyerConfirmedCompletion", buyerConfirmedCompletion)
        put("estimatedPricePkr", estimatedPricePkr.coerceIn(0L, 5_000_000L))
        put("preferredAtText", preferredAtText.take(60))
        put("status", BookingStatus.REQUESTED.value)
        put("idempotencyKey", idempotencyKey.take(80))
        put("reviewed", false)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class BookingEvent(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val customerId: String = "",
    val providerId: String = "",
    val oldStatus: String = "NONE",
    val newStatus: String = BookingStatus.REQUESTED.value,
    val actorId: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "bookingId" to bookingId,
        "customerId" to customerId,
        "providerId" to providerId,
        "oldStatus" to oldStatus,
        "newStatus" to newStatus,
        "actorId" to actorId,
        "note" to note.take(300),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class BookingMessage(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val customerId: String = "",
    val providerId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageType: String = BookingMessageType.TEXT.value,
    val locationLabel: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("bookingId", bookingId)
        put("customerId", customerId)
        put("providerId", providerId)
        put("senderId", senderId)
        put("senderName", senderName.take(60))
        put("text", text.take(500))
        put("messageType", messageType)
        put("locationLabel", locationLabel?.take(80))
        put("createdAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class DirectChatThread(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val providerId: String = "",
    val customerName: String = "",
    val providerName: String = "",
    val providerPhone: String = "",
    val serviceTitle: String = "",
    val lastMessageText: String = "",
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("customerId", customerId)
        put("providerId", providerId)
        put("customerName", customerName.trim().ifBlank { "Customer" }.take(60))
        put("providerName", providerName.trim().ifBlank { "Provider" }.take(60))
        put("providerPhone", providerPhone.trim())
        put("serviceTitle", serviceTitle.trim().ifBlank { "Direct Message" }.take(80))
        put("lastMessageText", lastMessageText.trim().take(500))
        put("lastMessageAt", FieldValue.serverTimestamp())
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val providerId: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val moderationStatus: String = "VISIBLE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "bookingId" to bookingId,
        "customerId" to customerId,
        "customerName" to customerName.take(60),
        "providerId" to providerId,
        "rating" to rating.coerceIn(1L, 5L),
        "comment" to comment.take(500),
        "moderationStatus" to "VISIBLE",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val bookingId: String? = null,
    val providerId: String? = null,
    val reason: String = "",
    val description: String = "",
    val status: String = ComplaintStatus.OPEN.value,
    val resolution: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("reporterId", reporterId)
        put("reporterName", reporterName.take(60))
        put("bookingId", bookingId?.take(128))
        put("providerId", providerId?.take(128))
        put("reason", reason.take(100))
        put("description", description.take(600))
        put("status", ComplaintStatus.OPEN.value)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actorId: String = "",
    val type: String = "",
    val title: String = "",
    val body: String = "",
    val relatedId: String? = null,
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("userId", userId)
        put("actorId", actorId)
        put("type", type.take(40))
        put("title", title.take(80))
        put("body", body.take(200))
        put("relatedId", relatedId?.take(128))
        put("readFlag", false)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val entityType: String = "",
    val entityId: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "actorId" to actorId,
        "actorEmail" to actorEmail.take(120),
        "action" to action.take(60),
        "entityType" to entityType.take(40),
        "entityId" to entityId.take(128),
        "note" to note.take(400),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

enum class WithdrawalMethod(val value: String) {
    JAZZCASH("JAZZCASH"),
    EASYPAISA("EASYPAISA"),
    BANK_TRANSFER("BANK_TRANSFER");

    companion object {
        fun fromRaw(raw: String?): WithdrawalMethod =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: JAZZCASH
    }
}

enum class WithdrawalStatus(val value: String) {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    PAID("PAID"),
    REJECTED("REJECTED");

    companion object {
        fun fromRaw(raw: String?): WithdrawalStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val serviceTitle: String = "",
    val method: String = PaymentMethod.JAZZCASH_ESCROW.value,
    val paymentSource: String = "JAZZCASH_MERCHANT",
    val merchantTxnRefNo: String = "",
    val gatewayRrn: String? = null,
    val gatewayResponseCode: String? = null,
    val gatewayResponseMessage: String? = null,
    val amountPkr: Long = 0L,
    val commissionPercent: Long = EscrowConfig.COMMISSION_PERCENT,
    val commissionPkr: Long = 0L,
    val providerNetPkr: Long = 0L,
    val escrowStatus: String = EscrowStatus.INITIATED.value,
    val adminNote: String? = null,
    val verifiedBy: String? = null,
    val verifiedAt: Timestamp? = null,
    val releasedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProviderWallet(
    @DocumentId val id: String = "",
    val providerId: String = "",
    val heldBalancePkr: Long = 0L,
    val availableBalancePkr: Long = 0L,
    val pendingWithdrawalPkr: Long = 0L,
    val totalEarnedPkr: Long = 0L,
    val totalCommissionPkr: Long = 0L,
    val totalWithdrawnPkr: Long = 0L,
    val lastPaymentBookingId: String? = null,
    val lastWithdrawalId: String? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val providerId: String = "",
    val providerName: String? = null,
    val amountPkr: Long = 0L,
    val feePkr: Long = 0L,
    val netAmountPkr: Long = 0L,
    val method: String = WithdrawalMethod.JAZZCASH.value,
    val accountLabel: String = "",
    val status: String = WithdrawalStatus.PENDING.value,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val safeAmt = amountPkr.coerceIn(EscrowConfig.MIN_WITHDRAWAL_PKR, 5_000_000L)
        return buildMap<String, Any?> {
            put("providerId", providerId)
            put("providerName", providerName?.trim()?.takeIf { it.isNotBlank() }?.take(60))
            put("amountPkr", safeAmt)
            put("feePkr", 0L)
            put("netAmountPkr", safeAmt)
            put("method", if (method == WithdrawalMethod.EASYPAISA.value) WithdrawalMethod.EASYPAISA.value else WithdrawalMethod.JAZZCASH.value)
            put("accountLabel", accountLabel.take(80))
            put("status", WithdrawalStatus.PENDING.value)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }.filterValues { it != null } as Map<String, Any>
    }
}

enum class DeviceType(val value: String) {
    MOBILE("mobile");

    companion object {
        fun fromRaw(raw: String?): DeviceType =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: MOBILE
    }
}

enum class SecurityEventType(val value: String) {
    LOGIN_SUCCESS("LOGIN_SUCCESS"),
    PHONE_OTP_SENT("PHONE_OTP_SENT"),
    PHONE_OTP_FAILED("PHONE_OTP_FAILED"),
    DEVICE_REVOKED("DEVICE_REVOKED"),
    ALL_DEVICES_REVOKED("ALL_DEVICES_REVOKED"),
    TOKEN_REUSE_DETECTED("TOKEN_REUSE_DETECTED"),
    OTP_FAILED("OTP_FAILED"),
    ACCOUNT_DELETED("ACCOUNT_DELETED");

    companion object {
        fun fromRaw(raw: String?): SecurityEventType =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: LOGIN_SUCCESS
    }
}

@Keep
@IgnoreExtraProperties
data class LinkedDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceName: String = "",
    val deviceType: String = DeviceType.MOBILE.value,
    val userAgent: String = "",
    val location: String = "",
    val ipAddress: String = "",
    val tokenFamilyId: String = "",
    val revoked: Boolean = false,
    @ServerTimestamp val lastActiveAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "deviceName" to deviceName.take(80),
        "deviceType" to deviceType,
        "userAgent" to userAgent.take(240),
        "location" to location.take(100),
        "ipAddress" to ipAddress.take(64),
        "tokenFamilyId" to tokenFamilyId.take(128),
        "revoked" to false,
        "lastActiveAt" to FieldValue.serverTimestamp(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SecurityAuditLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventType: String = SecurityEventType.LOGIN_SUCCESS.value,
    val deviceId: String = "",
    val ipAddress: String = "",
    val metadata: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "eventType" to eventType,
        "deviceId" to deviceId.take(128),
        "ipAddress" to ipAddress.take(64),
        "metadata" to metadata.take(300),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

enum class MediaPurpose(val value: String) {
    AVATAR("AVATAR"),
    KYC("KYC"),
    RECEIPT("RECEIPT");

    companion object {
        fun fromRaw(raw: String?): MediaPurpose =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: AVATAR
    }
}

@Keep
@IgnoreExtraProperties
data class MediaAsset(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val recipientId: String? = null,
    val purpose: String = MediaPurpose.AVATAR.value,
    val relatedId: String? = null,
    val mimeType: String = "image/jpeg",
    val base64Data: String = "",
    val byteSize: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("ownerId", ownerId)
        put("recipientId", recipientId?.take(128))
        put("purpose", purpose)
        put("relatedId", relatedId?.take(128))
        put("mimeType", mimeType.take(40))
        put("base64Data", base64Data.take(360_000))
        put("byteSize", byteSize.coerceIn(1L, 250_000L))
        put("createdAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}



