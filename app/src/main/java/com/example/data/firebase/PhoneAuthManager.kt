package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.example.BuildConfig
import com.example.core.MobileSessionSecurity
import com.example.core.OtpRateLimiter
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

sealed interface PhoneOtpStartResult {
    data class CodeSent(
        val verificationId: String,
        val resendToken: PhoneAuthProvider.ForceResendingToken
    ) : PhoneOtpStartResult

    data class AutoVerified(val user: FirebaseUser) : PhoneOtpStartResult
}

object PhoneAuthManager {
    private const val TAG = "PhoneAuth"
    private val rateLimiter = OtpRateLimiter(
        maxRequestsPerWindow = 3,
        requestWindowSec = 10L * 60L,
        maxVerifyFailures = 5,
        lockoutSec = 15L * 60L
    )

    tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    fun isLockedOut(phoneE164: String): Boolean {
        val key = MobileSessionSecurity.sha256Hex(phoneE164.trim())
        return rateLimiter.isLockedOut(key, nowEpochSeconds())
    }

    fun remainingLockoutMinutes(phoneE164: String): Long {
        val key = MobileSessionSecurity.sha256Hex(phoneE164.trim())
        val secs = rateLimiter.remainingLockoutSec(key, nowEpochSeconds())
        return ((secs + 59L) / 60L).coerceAtLeast(1L)
    }

    fun startPhoneVerification(
        context: Context,
        phoneE164: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
        onAutoVerified: (FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            onError("Unable to open verification screen from current context.")
            return
        }

        val key = MobileSessionSecurity.sha256Hex(phoneE164.trim())
        val now = nowEpochSeconds()
        if (rateLimiter.isLockedOut(key, now)) {
            val mins = ((rateLimiter.remainingLockoutSec(key, now) + 59L) / 60L).coerceAtLeast(1L)
            onError("Too many failed attempts. Try again in $mins minute(s).")
            return
        }
        if (!rateLimiter.allowOtpRequest(key, now)) {
            val waitMins = ((rateLimiter.remainingRequestWaitSec(key, now) + 59L) / 60L).coerceAtLeast(1L)
            onError("OTP request limit reached (max 3 per 10 min). Please wait $waitMins minute(s).")
            return
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithCredentialAsync(
                    credential = credential,
                    phoneKey = key,
                    onSuccess = onAutoVerified,
                    onError = onError
                )
            }

            override fun onVerificationFailed(e: FirebaseException) {
                if (BuildConfig.DEBUG) Log.w(TAG, "Phone verification failed (${e::class.java.simpleName})")
                onError(friendlyPhoneErrorMessage(e))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
            }
        }

        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(phoneE164.trim())
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }

        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    suspend fun verifyOtpCode(
        phoneE164: String,
        verificationId: String,
        smsCode: String
    ): Result<FirebaseUser> {
        val key = MobileSessionSecurity.sha256Hex(phoneE164.trim())
        val now = nowEpochSeconds()
        if (rateLimiter.isLockedOut(key, now)) {
            val mins = ((rateLimiter.remainingLockoutSec(key, now) + 59L) / 60L).coerceAtLeast(1L)
            return Result.failure(
                IllegalStateException("Too many failed OTP attempts. Account locked for $mins minute(s).")
            )
        }
        val cleanOtp = smsCode.trim()
        if (!MobileSessionSecurity.isValidSixDigitOtp(cleanOtp)) {
            return Result.failure(IllegalArgumentException("Enter the 6-digit OTP sent to your phone."))
        }

        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
            val result = Firebase.auth.signInWithCredential(credential).await()
            val user = result.user
                ?: return Result.failure(IllegalStateException("Phone verification succeeded but user is missing."))
            rateLimiter.recordVerifyAttempt(key, success = true, nowEpochSec = now)
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val stillAllowed = rateLimiter.recordVerifyAttempt(key, success = false, nowEpochSec = now)
            if (BuildConfig.DEBUG) Log.w(TAG, "OTP verification failed (${e::class.java.simpleName})")
            val msg = if (!stillAllowed) {
                "5 incorrect OTP attempts. Verification locked for 15 minutes."
            } else {
                val left = rateLimiter.remainingVerifyAttempts(key)
                "${friendlyPhoneErrorMessage(e)} ($left attempt(s) remaining)"
            }
            Result.failure(Exception(msg))
        }
    }

    private fun signInWithCredentialAsync(
        credential: PhoneAuthCredential,
        phoneKey: String,
        onSuccess: (FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        Firebase.auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    rateLimiter.recordVerifyAttempt(phoneKey, success = true, nowEpochSec = nowEpochSeconds())
                    onSuccess(user)
                } else {
                    onError("Phone authentication succeeded but user session was missing.")
                }
            }
            .addOnFailureListener { err ->
                if (BuildConfig.DEBUG) Log.w(TAG, "Auto sign-in failed (${err::class.java.simpleName})")
                onError(friendlyPhoneErrorMessage(err))
            }
    }

    private fun nowEpochSeconds(): Long = System.currentTimeMillis() / 1000L

    private fun friendlyPhoneErrorMessage(e: Exception): String {
        val raw = e.message.orEmpty()
        return when {
            e is FirebaseTooManyRequestsException || raw.contains("TOO_SHORT", ignoreCase = true) ->
                if (e is FirebaseTooManyRequestsException) {
                    "Too many SMS requests from this device or project. Please wait before retrying."
                } else {
                    "Phone number is invalid or too short."
                }
            e is FirebaseAuthInvalidCredentialsException || raw.contains("INVALID_VERIFICATION_CODE", ignoreCase = true) ->
                "Invalid 6-digit OTP code. Please check the SMS and try again."
            raw.contains("SESSION_EXPIRED", ignoreCase = true) ->
                "OTP expired. Tap Resend OTP to receive a new code."
            raw.contains("BILLING_NOT_ENABLED", ignoreCase = true) ||
                raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ->
                "Phone SMS authentication is not enabled in Firebase Console yet (enable Phone provider & Blaze SMS quota)."
            raw.contains("APP_NOT_AUTHORIZED", ignoreCase = true) ||
                raw.contains("MISSING_CLIENT_IDENTIFIER", ignoreCase = true) ->
                "App signature / Play Integrity verification failed. Add this app SHA-1/SHA-256 in Firebase Console."
            else -> "Phone verification failed. Please check your number and connection."
        }
    }
}
