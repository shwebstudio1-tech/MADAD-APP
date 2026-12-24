package com.example.data.firebase

import android.util.Log
import android.util.Patterns
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.Locale

object EmailAuthManager {
    private const val TAG = "EmailAuth"
    private const val RESEND_COOLDOWN_MS = 60_000L

    @Volatile
    private var lastVerificationSentAtMs: Long = 0L

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return Result.failure(Exception("Please enter a valid email address."))
        }
        if (password.isEmpty()) {
            return Result.failure(Exception("Please enter your password."))
        }
        return try {
            Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Email sign-in failed (${e::class.java.simpleName}): ${e.message}")
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    suspend fun signUpWithEmail(
        fullName: String,
        email: String,
        password: String
    ): Result<Boolean> {
        val cleanEmail = email.trim()
        val cleanName = fullName.trim()
        return try {
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user
            if (user != null) {
                if (cleanName.isNotEmpty()) {
                    try {
                        user.updateProfile(
                            UserProfileChangeRequest.Builder()
                                .setDisplayName(cleanName)
                                .build()
                        ).await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        // Profile display name update can retry after verification.
                    }
                }
                val sent = try {
                    Firebase.auth.useAppLanguage()
                    user.sendEmailVerification().await()
                    lastVerificationSentAtMs = System.currentTimeMillis()
                    true
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (BuildConfig.DEBUG) Log.w(TAG, "Verification email failed (${e::class.java.simpleName}): ${e.message}")
                    false
                }
                return Result.success(sent)
            }
            Result.success(false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Email sign-up failed (${e::class.java.simpleName}): ${e.message}")
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    suspend fun refreshVerificationStatus(): Result<Boolean> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("No active session found. Please sign in again."))
        return try {
            user.reload().await()
            Result.success(Firebase.auth.currentUser?.isEmailVerified == true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Email reload failed (${e::class.java.simpleName}): ${e.message}")
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    suspend fun resendVerificationEmail(): Result<Unit> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("No active session found. Please sign in again."))
        val elapsed = System.currentTimeMillis() - lastVerificationSentAtMs
        if (lastVerificationSentAtMs > 0L && elapsed < RESEND_COOLDOWN_MS) {
            val waitSec = ((RESEND_COOLDOWN_MS - elapsed) / 1000L).coerceAtLeast(1L)
            return Result.failure(
                IllegalStateException("Please wait ${waitSec}s before resending the verification email.")
            )
        }
        return try {
            Firebase.auth.useAppLanguage()
            user.sendEmailVerification().await()
            lastVerificationSentAtMs = System.currentTimeMillis()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Resend verification failed (${e::class.java.simpleName}): ${e.message}")
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        return try {
            Firebase.auth.useAppLanguage()
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Password reset failed (${e::class.java.simpleName}): ${e.message}")
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    private fun mapAuthError(e: Exception): String {
        if (e is FirebaseNetworkException) {
            return "Network error. Please check your internet connection and try again."
        }
        if (e is FirebaseTooManyRequestsException) {
            return "Too many email requests. Wait a few minutes or sign in instantly with Google."
        }
        val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
        val msg = e.message.orEmpty().lowercase()
        return when {
            code == "ERROR_INVALID_EMAIL" ->
                "Please enter a valid email address."
            e is FirebaseAuthInvalidCredentialsException ||
                code == "ERROR_WRONG_PASSWORD" ||
                code == "ERROR_INVALID_CREDENTIAL" ||
                msg.contains("malformed") ||
                msg.contains("incorrect") ->
                "Incorrect email or password. If you signed up with Google, tap Continue with Google — or reset your password."
            code == "ERROR_USER_NOT_FOUND" ->
                "No account found with this email. Tap Sign Up or Continue with Google."
            code == "ERROR_EMAIL_ALREADY_IN_USE" ->
                "This email is already registered. Please Sign In or use Continue with Google."
            code == "ERROR_WEAK_PASSWORD" ->
                "Use at least 8 characters with letters and numbers."
            code == "ERROR_USER_DISABLED" ->
                "This account has been disabled. Contact MADAD support."
            code == "ERROR_OPERATION_NOT_ALLOWED" ->
                "Email/Password login is disabled in Firebase Console. Use Continue with Google."
            code == "ERROR_TOO_MANY_REQUESTS" || msg.contains("too many") ->
                "Too many attempts. Please wait a few minutes or use Continue with Google."
            msg.contains("network") || msg.contains("timeout") ->
                "Network error. Please check your internet connection and try again."
            else ->
                "Authentication failed. Please try again or use Continue with Google."
        }
    }
}
