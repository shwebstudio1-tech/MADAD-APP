package com.example

import com.example.core.MadadStrings
import com.example.core.MobileSessionSecurity
import com.example.core.OtpRateLimiter
import com.example.core.RefreshTokenRotationEngine
import com.example.core.TokenRotationResult
import com.example.data.model.SecurityEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MobileSessionSecurityTest {

    @Test
    fun `normalizePakistanPhoneToE164 normalizes valid Pakistani formats and rejects invalid numbers`() {
        assertEquals("+923001234567", MadadStrings.normalizePakistanPhoneToE164("03001234567"))
        assertEquals("+923001234567", MadadStrings.normalizePakistanPhoneToE164("3001234567"))
        assertEquals("+923001234567", MadadStrings.normalizePakistanPhoneToE164("+923001234567"))
        assertEquals("+923001234567", MadadStrings.normalizePakistanPhoneToE164("0300-1234567"))

        assertNull(MadadStrings.normalizePakistanPhoneToE164("12345"))
        assertNull(MadadStrings.normalizePakistanPhoneToE164("04212345678"))
        assertNull(MadadStrings.normalizePakistanPhoneToE164(""))
    }

    @Test
    fun `six digit OTP validation and phone masking behave as expected`() {
        assertTrue(MobileSessionSecurity.isValidSixDigitOtp("482910"))
        assertTrue(MobileSessionSecurity.isValidSixDigitOtp(" 001234 "))
        assertFalse(MobileSessionSecurity.isValidSixDigitOtp("12345"))
        assertFalse(MobileSessionSecurity.isValidSixDigitOtp("12345a"))

        assertEquals("+923••••4567", MobileSessionSecurity.maskPhoneE164("+923001234567"))
        assertEquals("0300", MobileSessionSecurity.maskPhoneE164("0300"))
    }

    @Test
    fun `otp rate limiter enforces 3 requests per 10 min and 15 min lockout after 5 failures`() {
        val limiter = OtpRateLimiter(
            maxRequestsPerWindow = 3,
            requestWindowSec = 600L,
            maxVerifyFailures = 5,
            lockoutSec = 900L
        )
        val key = MobileSessionSecurity.sha256Hex("+923001234567")

        assertTrue(limiter.allowOtpRequest(key, 1000L))
        assertTrue(limiter.allowOtpRequest(key, 1060L))
        assertTrue(limiter.allowOtpRequest(key, 1120L))
        assertFalse(limiter.allowOtpRequest(key, 1180L))
        assertTrue(limiter.remainingRequestWaitSec(key, 1180L) > 0L)

        // After 10-minute window passes for oldest request, next request is allowed
        assertTrue(limiter.allowOtpRequest(key, 1600L))

        // 5 consecutive failed verifications trigger 15-minute lockout
        repeat(4) { attempt ->
            assertTrue(limiter.recordVerifyAttempt(key, success = false, nowEpochSec = 2000L + attempt))
        }
        assertFalse(limiter.recordVerifyAttempt(key, success = false, nowEpochSec = 2010L))
        assertTrue(limiter.isLockedOut(key, 2011L))
        assertFalse(limiter.allowOtpRequest(key, 2011L))
        assertTrue(limiter.remainingLockoutSec(key, 2011L) > 800L)

        // Unlocks after 15 minutes and success clears failure counter
        assertFalse(limiter.isLockedOut(key, 2910L))
        assertTrue(limiter.recordVerifyAttempt(key, success = true, nowEpochSec = 2910L))
        assertEquals(5, limiter.remainingVerifyAttempts(key))
    }

    @Test
    fun `refresh token rotation detects token reuse and blacklists active access tokens`() {
        val engine = RefreshTokenRotationEngine(accessTokenTtlSec = 900L, refreshTokenTtlSec = 2_592_000L)
        val (initialAccess, initialRefresh) = engine.issueSessionTokens(
            userId = "user_1",
            deviceId = "mob_user_1",
            nowEpochSec = 10_000L
        )
        assertTrue(engine.isAccessTokenValid(initialAccess, 10_100L))

        val rotated = engine.rotateRefreshToken(
            rawRefreshToken = initialRefresh,
            presentingDeviceId = "mob_user_1",
            nowEpochSec = 10_200L
        )
        assertTrue(rotated is TokenRotationResult.Rotated)
        val rotatedResult = rotated as TokenRotationResult.Rotated
        assertNotEquals(initialRefresh, rotatedResult.rawRefreshToken)
        assertTrue(engine.isAccessTokenValid(rotatedResult.accessToken, 10_250L))

        // Replaying the already-used initial refresh token revokes entire family & blacklists active JWT jti
        val reuseResult = engine.rotateRefreshToken(
            rawRefreshToken = initialRefresh,
            presentingDeviceId = "mob_user_1",
            nowEpochSec = 10_300L
        )
        assertTrue(reuseResult is TokenRotationResult.ReuseDetected)
        assertFalse(engine.isAccessTokenValid(rotatedResult.accessToken, 10_310L))
        assertTrue(
            engine.getAuditTrail().any { it.eventType == SecurityEventType.TOKEN_REUSE_DETECTED.value }
        )
    }

    @Test
    fun `remote device revocation immediately invalidates active access tokens and records audit event`() {
        val engine = RefreshTokenRotationEngine()
        val (accessClaims, refreshToken) = engine.issueSessionTokens(
            userId = "user_2",
            deviceId = "mob_old_phone",
            nowEpochSec = 5_000L
        )
        assertTrue(engine.isAccessTokenValid(accessClaims, 5_100L))

        engine.revokeDevice(userId = "user_2", deviceId = "mob_old_phone")

        assertFalse(engine.isAccessTokenValid(accessClaims, 5_101L))
        val refreshAttempt = engine.rotateRefreshToken(
            rawRefreshToken = refreshToken,
            presentingDeviceId = "mob_old_phone",
            nowEpochSec = 5_102L
        )
        assertTrue(refreshAttempt is TokenRotationResult.ReuseDetected)
        assertTrue(
            engine.getAuditTrail().any { it.eventType == SecurityEventType.DEVICE_REVOKED.value }
        )
    }

    @Test
    fun `sha256Hex and constantTimeEquals behave securely`() {
        val h1 = MobileSessionSecurity.sha256Hex("madad-otp-secret")
        val h2 = MobileSessionSecurity.sha256Hex("madad-otp-secret")
        val h3 = MobileSessionSecurity.sha256Hex("madad-otp-other")

        assertEquals(64, h1.length)
        assertTrue(MobileSessionSecurity.constantTimeEquals(h1, h2))
        assertFalse(MobileSessionSecurity.constantTimeEquals(h1, h3))
    }
}
