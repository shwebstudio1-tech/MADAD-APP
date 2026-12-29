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
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

object PhoneAuthManager {
    private const val TAG = "PhoneAuth"
    private const val TIMEOUT_SECONDS = 60L

    private val rateLimiter = OtpRateLimiter(
        maxRequestsPerWindow = 3,
        requestWindowSec = 10L * 60L,
        maxVerifyFailures = 5,
        lockoutSec = 15L * 60L
    )

    private fun nowSec(): Long = System.currentTimeMillis() / 1000L

    /**
     * Unwraps Compose/Theme ContextWrappers so Firebase Phone Auth always receives
     * a real Activity reference for Play Integrity / reCAPTCHA verification.
     */
    private tailrec fun findActivity(context: Context): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> findActivity(context.baseContext)
        else -> null
    }

    fun startPhoneVerification(
        context: Context,
        phoneE164: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        linkToCurrentUser: Boolean = false,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
        onAutoVerified: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanPhone = phoneE164.trim()
        val now = nowSec()
        val key = MobileSessionSecurity.sha256Hex("phone:$cleanPhone")

        if (rateLimiter.isLockedOut(key, now)) {
            val mins = ((rateLimiter.remainingLockoutSec(key, now) + 59L) / 60L).coerceAtLeast(1L)
            onError("Too many failed OTP attempts. Please wait $mins minute(s) or use Google Sign-In.")
            return
        }

        if (!rateLimiter.allowOtpRequest(key, now)) {
            val waitMins = ((rateLimiter.remainingRequestWaitSec(key, now) + 59L) / 60L).coerceAtLeast(1L)
            onError("OTP request limit reached (max 3 per 10 min). Wait $waitMins minute(s) or use Google Sign-In.")
            return
        }

        val activity = findActivity(context)
        if (activity == null) {
            onError("Unable to start SMS verification from this screen. Please reopen the app and try again.")
            return
        }

        try {
            Firebase.auth.useAppLanguage()
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    val activeUser = Firebase.auth.currentUser
                    val task = if (linkToCurrentUser) {
                        if (activeUser == null) {
                            onError("Your session expired. Please sign in again and retry.")
                            return
                        }
                        activeUser.linkWithCredential(credential)
                    } else {
                        Firebase.auth.signInWithCredential(credential)
                    }
                    task
                        .addOnSuccessListener {
                            rateLimiter.recordVerifyAttempt(key, success = true, nowEpochSec = nowSec())
                            onAutoVerified()
                        }
                        .addOnFailureListener { e ->
                            if (BuildConfig.DEBUG) Log.w(TAG, "Auto phone verification failed: ${e.message}")
                            onError(mapPhoneError(e))
                        }
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    if (BuildConfig.DEBUG) {
                        Log.e(
                            TAG,
                            "Phone verification failed (${e::class.java.simpleName}, code=${(e as? FirebaseAuthException)?.errorCode}): ${e.message}"
                        )
                    }
                    onError(mapPhoneError(e))
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    onCodeSent(verificationId, token)
                }
            }

            val optionsBuilder = PhoneAuthOptions.newBuilder(Firebase.auth)
                .setPhoneNumber(cleanPhone)
                .setTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)

            if (resendToken != null) {
                optionsBuilder.setForceResendingToken(resendToken)
            }

            PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.e(TAG, "startPhoneVerification threw (${e::class.java.simpleName}): ${e.message}")
            onError(mapPhoneError(e))
        }
    }

    suspend fun verifyOtpCode(
        phoneE164: String,
        verificationId: String,
        smsCode: String,
        linkToCurrentUser: Boolean = false
    ): Result<Unit> {
        val cleanPhone = phoneE164.trim()
        val cleanOtp = smsCode.trim()
        val key = MobileSessionSecurity.sha256Hex("phone:$cleanPhone")
        val now = nowSec()

        if (rateLimiter.isLockedOut(key, now)) {
            val mins = ((rateLimiter.remainingLockoutSec(key, now) + 59L) / 60L).coerceAtLeast(1L)
            return Result.failure(
                IllegalStateException("Too many failed OTP attempts. Account locked for $mins minute(s).")
            )
        }

        if (!MobileSessionSecurity.isValidSixDigitOtp(cleanOtp)) {
            return Result.failure(IllegalArgumentException("Enter the 6-digit OTP sent to your phone."))
        }

        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
            val activeUser = Firebase.auth.currentUser
            if (linkToCurrentUser) {
                if (activeUser == null) {
                    return Result.failure(IllegalStateException("Your session expired. Please sign in again and retry."))
                }
                activeUser.linkWithCredential(credential).await()
            } else {
                Firebase.auth.signInWithCredential(credential).await()
            }
            rateLimiter.recordVerifyAttempt(key, success = true, nowEpochSec = nowSec())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "OTP verification failed (${e::class.java.simpleName}): ${e.message}")
            val stillAllowed = rateLimiter.recordVerifyAttempt(key, success = false, nowEpochSec = nowSec())
            val msg = if (!stillAllowed) {
                "5 incorrect OTP attempts. Verification locked for 15 minutes."
            } else {
                mapPhoneError(e)
            }
            Result.failure(Exception(msg))
        }
    }

    private fun mapPhoneError(e: Exception): String {
        if (e is FirebaseNetworkException) {
            return "Network error. Check your internet connection and try again."
        }
        if (e is FirebaseTooManyRequestsException) {
            return "Too many SMS requests right now. Please wait a while or use Google / Email sign-in."
        }
        val authEx = e as? FirebaseAuthException
        val code = authEx?.errorCode.orEmpty()
        val raw = e.message.orEmpty().lowercase()

        if (e is FirebaseAuthInvalidCredentialsException) {
            return when {
                code == "ERROR_INVALID_PHONE_NUMBER" ->
                    "Invalid Pakistani mobile number. Use 03001234567 or +923001234567."
                code == "ERROR_SESSION_EXPIRED" || raw.contains("expired") ->
                    "OTP expired. Tap Resend OTP to receive a new code."
                else ->
                    "Invalid 6-digit OTP code. Please check your SMS and try again."
            }
        }

        return when {
            code == "ERROR_BILLING_NOT_ENABLED" ||
                code == "ERROR_OPERATION_NOT_ALLOWED" ||
                raw.contains("billing") ||
                raw.contains("sms unable to be sent") ||
                raw.contains("region") ->
                "SMS verification is temporarily unavailable. Please sign in with Google or Email."
            code == "ERROR_MISSING_CLIENT_IDENTIFIER" ||
                code == "ERROR_APP_NOT_AUTHORIZED" ||
                code == "ERROR_INVALID_APP_CREDENTIAL" ||
                code == "ERROR_CAPTCHA_CHECK_FAILED" ||
                raw.contains("play integrity") ||
                raw.contains("recaptcha") ||
                raw.contains("sha") ||
                raw.contains("17093") ||
                raw.contains("17499") ->
                "Verification check could not be completed. Please try again or use Continue with Google."
            code == "ERROR_QUOTA_EXCEEDED" || raw.contains("quota") ->
                "Daily SMS limit reached. Please try again later or continue with Google or Email."
            code == "ERROR_MISSING_PHONE_NUMBER" || code == "ERROR_INVALID_PHONE_NUMBER" ->
                "Invalid Pakistani mobile number. Use 03001234567 or +923001234567."
            code == "ERROR_SESSION_EXPIRED" || raw.contains("expired") ->
                "OTP expired. Tap Resend OTP to receive a new code."
            code == "ERROR_TOO_MANY_REQUESTS" || raw.contains("blocked all requests") ->
                "Too many attempts from this device. Please wait a while or use Google Sign-In."
            else ->
                "Could not send SMS code right now. Please try again or continue with Google or Email."
        }
    }
}
