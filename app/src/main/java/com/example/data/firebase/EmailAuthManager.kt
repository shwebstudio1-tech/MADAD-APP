package com.example.data.firebase

import android.util.Log
import android.util.Patterns
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.Locale

data class VerificationEmailState(
    val isSending: Boolean = false,
    val targetUid: String = "",
    val targetEmail: String = "",
    val lastSentAtMs: Long = 0L,
    val errorMessage: String? = null,
    val sentSuccess: Boolean = false
)

object EmailAuthManager {
    private const val TAG = "EmailAuth"
    private const val RESEND_COOLDOWN_MS = 60_000L

    private val _verificationState = MutableStateFlow(VerificationEmailState())
    val verificationState: StateFlow<VerificationEmailState> = _verificationState.asStateFlow()

    @Volatile
    private var lastVerificationSentAtMs: Long = 0L

    fun cooldownRemainingSec(nowMs: Long = System.currentTimeMillis()): Int {
        val sentAt = lastVerificationSentAtMs
        if (sentAt <= 0L) return 0
        val elapsed = nowMs - sentAt
        if (elapsed >= RESEND_COOLDOWN_MS) return 0
        return (((RESEND_COOLDOWN_MS - elapsed) + 999L) / 1000L).toInt().coerceAtLeast(1)
    }

    fun clearVerificationState() {
        lastVerificationSentAtMs = 0L
        _verificationState.value = VerificationEmailState()
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return Result.failure(Exception("Please enter a valid email address."))
        }
        if (password.isEmpty()) {
            return Result.failure(Exception("Please enter your password."))
        }
        return try {
            val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user
            if (user != null && !user.isEmailVerified) {
                if (cooldownRemainingSec() == 0) {
                    sendVerificationEmailInternal(user)
                }
            }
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
        val cleanEmail = email.trim().lowercase(Locale.US)
        val cleanName = fullName.trim()
        clearVerificationState()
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
                val sent = sendVerificationEmailInternal(user).isSuccess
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

    suspend fun ensureVerificationEmailSent(): Result<Boolean> {
        val initialUser = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("No active session found. Please sign in again."))
        runCatching { initialUser.reload().await() }
        val user = Firebase.auth.currentUser ?: initialUser
        if (user.isEmailVerified) {
            runCatching { user.getIdToken(true).await() }
            return Result.success(true)
        }
        val current = _verificationState.value
        if (current.isSending) return Result.success(false)
        if (current.targetUid == user.uid && (current.sentSuccess || current.errorMessage != null)) {
            return Result.success(false)
        }
        return sendVerificationEmailInternal(user).map { false }
    }

    suspend fun discardUnverifiedAndSignOut() {
        val user = Firebase.auth.currentUser
        if (user != null && !user.isEmailVerified) {
            runCatching { user.delete().await() }
        }
        clearVerificationState()
        runCatching { Firebase.auth.signOut() }
    }

    suspend fun refreshVerificationStatus(): Result<Boolean> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("No active session found. Please sign in again."))
        return try {
            user.reload().await()
            val refreshed = Firebase.auth.currentUser
            val verified = refreshed?.isEmailVerified == true
            if (verified && refreshed != null) {
                // Force-refresh ID token so Firestore Security Rules immediately see email_verified == true.
                runCatching { refreshed.getIdToken(true).await() }
            }
            Result.success(verified)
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
        val waitSec = cooldownRemainingSec()
        if (waitSec > 0) {
            return Result.failure(
                IllegalStateException("Please wait ${waitSec}s before resending the verification email.")
            )
        }
        return sendVerificationEmailInternal(user)
    }

    private suspend fun sendVerificationEmailInternal(user: FirebaseUser): Result<Unit> {
        val email = user.email.orEmpty()
        _verificationState.value = VerificationEmailState(
            isSending = true,
            targetUid = user.uid,
            targetEmail = email,
            lastSentAtMs = lastVerificationSentAtMs,
            errorMessage = null,
            sentSuccess = false
        )
        return try {
            // Use explicit "en" so Firebase always resolves the built-in email verification template reliably.
            Firebase.auth.setLanguageCode("en")
            user.sendEmailVerification().await()
            val now = System.currentTimeMillis()
            lastVerificationSentAtMs = now
            _verificationState.value = VerificationEmailState(
                isSending = false,
                targetUid = user.uid,
                targetEmail = email,
                lastSentAtMs = now,
                errorMessage = null,
                sentSuccess = true
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Verification email failed (${e::class.java.simpleName}): ${e.message}")
            // Reset cooldown on failure so the user can retry immediately once fixed.
            lastVerificationSentAtMs = 0L
            val mapped = mapAuthError(e)
            _verificationState.value = VerificationEmailState(
                isSending = false,
                targetUid = user.uid,
                targetEmail = email,
                lastSentAtMs = 0L,
                errorMessage = mapped,
                sentSuccess = false
            )
            Result.failure(Exception(mapped))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        return try {
            Firebase.auth.setLanguageCode("en")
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
            return "Too many email verification requests. Please wait a few minutes or use Continue with Google."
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
            code == "ERROR_CAPTCHA_CHECK_FAILED" || msg.contains("recaptcha") ->
                "Security verification failed. Check your internet connection or try again in a moment."
            code == "ERROR_TOO_MANY_REQUESTS" || msg.contains("too many") ->
                "Too many attempts. Please wait a few minutes or use Continue with Google."
            msg.contains("network") || msg.contains("timeout") ->
                "Network error. Please check your internet connection and try again."
            code.isNotBlank() ->
                "Authentication error ($code). Please try again or use Continue with Google."
            else ->
                "Authentication failed. Please try again or use Continue with Google."
        }
    }
}
