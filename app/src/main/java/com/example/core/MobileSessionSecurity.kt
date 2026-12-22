package com.example.core

import com.example.data.model.SecurityAuditLog
import com.example.data.model.SecurityEventType
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

sealed interface TokenRotationResult {
    data class Rotated(
        val accessToken: AccessTokenClaims,
        val rawRefreshToken: String,
        val tokenFamilyId: String
    ) : TokenRotationResult

    data class ReuseDetected(
        val deviceId: String,
        val tokenFamilyId: String,
        val reason: String
    ) : TokenRotationResult

    data class Denied(val reason: String) : TokenRotationResult
}

data class AccessTokenClaims(
    val jti: String,
    val userId: String,
    val deviceId: String,
    val sessionType: String,
    val issuedAtEpochSec: Long,
    val expiresAtEpochSec: Long
)

data class StoredRefreshToken(
    val tokenHash: String,
    val tokenFamilyId: String,
    val deviceId: String,
    val userId: String,
    val sessionType: String,
    val used: Boolean = false,
    val revoked: Boolean = false,
    val expiresAtEpochSec: Long
)

object MobileSessionSecurity {

    private val secureRandom = SecureRandom()
    private val sixDigitOtpRegex = Regex("^[0-9]{6}$")

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun constantTimeEquals(first: String, second: String): Boolean {
        val a = first.toByteArray(StandardCharsets.UTF_8)
        val b = second.toByteArray(StandardCharsets.UTF_8)
        return a.size == b.size && MessageDigest.isEqual(a, b)
    }

    fun generateSecureToken(byteLength: Int = 32): String {
        require(byteLength >= 16) { "Secure token must be at least 16 bytes" }
        val bytes = ByteArray(byteLength)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun isValidSixDigitOtp(code: String): Boolean {
        return sixDigitOtpRegex.matches(code.trim())
    }

    fun maskPhoneE164(phoneE164: String): String {
        val clean = phoneE164.trim()
        if (clean.length < 7) return clean
        val prefix = clean.take(4)
        val suffix = clean.takeLast(4)
        return "$prefix••••$suffix"
    }
}

class RefreshTokenRotationEngine(
    private val accessTokenTtlSec: Long = 15L * 60L,
    private val refreshTokenTtlSec: Long = 30L * 24L * 60L * 60L
) {
    private val refreshTokens = mutableListOf<StoredRefreshToken>()
    private val revokedFamilies = mutableSetOf<String>()
    private val revokedDeviceIds = mutableSetOf<String>()
    private val blacklistedJtis = mutableSetOf<String>()
    private val activeDeviceJtis = mutableMapOf<String, MutableSet<String>>()
    private val auditTrail = mutableListOf<SecurityAuditLog>()

    fun issueSessionTokens(
        userId: String,
        deviceId: String,
        sessionType: String = "mobile",
        nowEpochSec: Long
    ): Pair<AccessTokenClaims, String> {
        val familyId = "fam_${MobileSessionSecurity.generateSecureToken(16)}"
        return issueInsideFamily(
            userId = userId,
            deviceId = deviceId,
            sessionType = sessionType,
            tokenFamilyId = familyId,
            nowEpochSec = nowEpochSec
        )
    }

    private fun issueInsideFamily(
        userId: String,
        deviceId: String,
        sessionType: String,
        tokenFamilyId: String,
        nowEpochSec: Long
    ): Pair<AccessTokenClaims, String> {
        val jti = "jti_${MobileSessionSecurity.generateSecureToken(16)}"
        val rawRefresh = MobileSessionSecurity.generateSecureToken(32)
        val claims = AccessTokenClaims(
            jti = jti,
            userId = userId,
            deviceId = deviceId,
            sessionType = sessionType,
            issuedAtEpochSec = nowEpochSec,
            expiresAtEpochSec = nowEpochSec + accessTokenTtlSec
        )
        activeDeviceJtis.getOrPut(deviceId) { mutableSetOf() }.add(jti)
        refreshTokens.add(
            StoredRefreshToken(
                tokenHash = MobileSessionSecurity.sha256Hex(rawRefresh),
                tokenFamilyId = tokenFamilyId,
                deviceId = deviceId,
                userId = userId,
                sessionType = sessionType,
                used = false,
                revoked = false,
                expiresAtEpochSec = nowEpochSec + refreshTokenTtlSec
            )
        )
        return claims to rawRefresh
    }

    fun rotateRefreshToken(
        rawRefreshToken: String,
        presentingDeviceId: String,
        nowEpochSec: Long
    ): TokenRotationResult {
        val hash = MobileSessionSecurity.sha256Hex(rawRefreshToken)
        val idx = refreshTokens.indexOfFirst {
            MobileSessionSecurity.constantTimeEquals(it.tokenHash, hash)
        }
        if (idx < 0) {
            return TokenRotationResult.Denied("Unknown refresh token.")
        }
        val record = refreshTokens[idx]
        if (record.deviceId != presentingDeviceId) {
            revokeFamilyAndDevice(
                userId = record.userId,
                deviceId = record.deviceId,
                tokenFamilyId = record.tokenFamilyId,
                reason = "Refresh token bound to another deviceId."
            )
            return TokenRotationResult.ReuseDetected(
                deviceId = record.deviceId,
                tokenFamilyId = record.tokenFamilyId,
                reason = "Device binding mismatch; token family revoked."
            )
        }

        if (record.used || record.revoked ||
            record.tokenFamilyId in revokedFamilies ||
            record.deviceId in revokedDeviceIds
        ) {
            revokeFamilyAndDevice(
                userId = record.userId,
                deviceId = record.deviceId,
                tokenFamilyId = record.tokenFamilyId,
                reason = "Reused or revoked refresh token presented."
            )
            return TokenRotationResult.ReuseDetected(
                deviceId = record.deviceId,
                tokenFamilyId = record.tokenFamilyId,
                reason = "Refresh token reuse detected; entire device session family revoked."
            )
        }

        if (nowEpochSec > record.expiresAtEpochSec) {
            return TokenRotationResult.Denied("Refresh token expired.")
        }

        refreshTokens[idx] = record.copy(used = true)
        val (newAccess, newRawRefresh) = issueInsideFamily(
            userId = record.userId,
            deviceId = record.deviceId,
            sessionType = record.sessionType,
            tokenFamilyId = record.tokenFamilyId,
            nowEpochSec = nowEpochSec
        )
        return TokenRotationResult.Rotated(
            accessToken = newAccess,
            rawRefreshToken = newRawRefresh,
            tokenFamilyId = record.tokenFamilyId
        )
    }

    fun revokeDevice(userId: String, deviceId: String) {
        revokedDeviceIds.add(deviceId)
        activeDeviceJtis[deviceId]?.let { blacklistedJtis.addAll(it) }
        for (i in refreshTokens.indices) {
            if (refreshTokens[i].deviceId == deviceId) {
                revokedFamilies.add(refreshTokens[i].tokenFamilyId)
                refreshTokens[i] = refreshTokens[i].copy(revoked = true)
            }
        }
        auditTrail.add(
            SecurityAuditLog(
                userId = userId,
                eventType = SecurityEventType.DEVICE_REVOKED.value,
                deviceId = deviceId,
                metadata = "Mobile session revocation; active JWTs blacklisted."
            )
        )
    }

    fun isAccessTokenValid(claims: AccessTokenClaims, nowEpochSec: Long): Boolean {
        if (nowEpochSec >= claims.expiresAtEpochSec) return false
        if (claims.deviceId in revokedDeviceIds) return false
        if (claims.jti in blacklistedJtis) return false
        return true
    }

    fun getAuditTrail(): List<SecurityAuditLog> = auditTrail.toList()

    private fun revokeFamilyAndDevice(
        userId: String,
        deviceId: String,
        tokenFamilyId: String,
        reason: String
    ) {
        revokedFamilies.add(tokenFamilyId)
        revokedDeviceIds.add(deviceId)
        activeDeviceJtis[deviceId]?.let { blacklistedJtis.addAll(it) }
        for (i in refreshTokens.indices) {
            if (refreshTokens[i].tokenFamilyId == tokenFamilyId || refreshTokens[i].deviceId == deviceId) {
                refreshTokens[i] = refreshTokens[i].copy(revoked = true)
            }
        }
        auditTrail.add(
            SecurityAuditLog(
                userId = userId,
                eventType = SecurityEventType.TOKEN_REUSE_DETECTED.value,
                deviceId = deviceId,
                metadata = "$reason (family=$tokenFamilyId)".take(300)
            )
        )
    }
}

class OtpRateLimiter(
    private val maxRequestsPerWindow: Int = 3,
    private val requestWindowSec: Long = 10L * 60L,
    private val maxVerifyFailures: Int = 5,
    private val lockoutSec: Long = 15L * 60L
) {
    private val requestTimestamps = mutableMapOf<String, MutableList<Long>>()
    private val verifyFailureCount = mutableMapOf<String, Int>()
    private val lockedUntilEpochSec = mutableMapOf<String, Long>()

    @Synchronized
    fun allowOtpRequest(key: String, nowEpochSec: Long): Boolean {
        if (isLockedOut(key, nowEpochSec)) return false
        val list = requestTimestamps.getOrPut(key) { mutableListOf() }
        list.removeAll { nowEpochSec - it >= requestWindowSec }
        if (list.size >= maxRequestsPerWindow) return false
        list.add(nowEpochSec)
        return true
    }

    @Synchronized
    fun remainingRequestWaitSec(key: String, nowEpochSec: Long): Long {
        val list = requestTimestamps[key] ?: return 0L
        list.removeAll { nowEpochSec - it >= requestWindowSec }
        if (list.size < maxRequestsPerWindow) return 0L
        val oldest = list.minOrNull() ?: return 0L
        return (requestWindowSec - (nowEpochSec - oldest)).coerceAtLeast(0L)
    }

    @Synchronized
    fun isLockedOut(key: String, nowEpochSec: Long): Boolean {
        val until = lockedUntilEpochSec[key] ?: return false
        if (nowEpochSec >= until) {
            lockedUntilEpochSec.remove(key)
            verifyFailureCount.remove(key)
            return false
        }
        return true
    }

    @Synchronized
    fun remainingLockoutSec(key: String, nowEpochSec: Long): Long {
        if (!isLockedOut(key, nowEpochSec)) return 0L
        val until = lockedUntilEpochSec[key] ?: return 0L
        return (until - nowEpochSec).coerceAtLeast(0L)
    }

    @Synchronized
    fun recordVerifyAttempt(key: String, success: Boolean, nowEpochSec: Long): Boolean {
        if (isLockedOut(key, nowEpochSec)) return false
        if (success) {
            verifyFailureCount.remove(key)
            lockedUntilEpochSec.remove(key)
            return true
        }
        val nextCount = (verifyFailureCount[key] ?: 0) + 1
        verifyFailureCount[key] = nextCount
        if (nextCount >= maxVerifyFailures) {
            lockedUntilEpochSec[key] = nowEpochSec + lockoutSec
            return false
        }
        return true
    }

    @Synchronized
    fun remainingVerifyAttempts(key: String): Int {
        val used = verifyFailureCount[key] ?: 0
        return (maxVerifyFailures - used).coerceAtLeast(0)
    }
}
