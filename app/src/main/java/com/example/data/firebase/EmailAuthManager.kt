package com.example.data.firebase

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

object EmailAuthManager {
    private const val TAG = "EmailAuth"

    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = Firebase.auth
                .signInWithEmailAndPassword(email.trim(), password)
                .await()
            val user = result.user
                ?: return Result.failure(IllegalStateException("Authentication succeeded but user is missing."))
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Email sign-in failed (${e::class.java.simpleName})")
            Result.failure(Exception(friendlyErrorMessage(e)))
        }
    }

    suspend fun signUpWithEmail(
        fullName: String,
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = Firebase.auth
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()
            val user = result.user
                ?: return Result.failure(IllegalStateException("Account created but user is missing."))
            val cleanName = fullName.trim()
            if (cleanName.isNotEmpty()) {
                try {
                    user.updateProfile(
                        userProfileChangeRequest {
                            displayName = cleanName.take(60)
                        }
                    ).await()
                } catch (profileErr: CancellationException) {
                    throw profileErr
                } catch (profileErr: Exception) {
                    if (BuildConfig.DEBUG) Log.w(TAG, "Profile displayName update skipped (${profileErr::class.java.simpleName})")
                }
            }
            user.sendEmailVerification().await()
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Email sign-up failed (${e::class.java.simpleName})")
            Result.failure(Exception(friendlyErrorMessage(e)))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            Firebase.auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Password reset failed (${e::class.java.simpleName})")
            Result.failure(Exception(friendlyErrorMessage(e)))
        }
    }

    suspend fun resendVerificationEmail(): Result<Unit> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("No signed-in account found."))
        return try {
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Resend verification failed (${e::class.java.simpleName})")
            Result.failure(Exception(friendlyErrorMessage(e)))
        }
    }

    suspend fun refreshVerificationStatus(): Result<Boolean> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("No signed-in account found."))
        return try {
            user.reload().await()
            val refreshed = Firebase.auth.currentUser
                ?: return Result.failure(IllegalStateException("Session expired. Please sign in again."))
            if (refreshed.isEmailVerified) {
                refreshed.getIdToken(true).await()
            }
            Result.success(refreshed.isEmailVerified)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Reload verification status failed (${e::class.java.simpleName})")
            Result.failure(Exception(friendlyErrorMessage(e)))
        }
    }

    private fun friendlyErrorMessage(e: Exception): String {
        return when (e) {
            is FirebaseAuthWeakPasswordException ->
                "Password is too weak. Please use at least 8 characters with letters and numbers."
            is FirebaseAuthInvalidCredentialsException ->
                "Invalid email address or password."
            is FirebaseAuthUserCollisionException ->
                "An account with this email already exists. Please Sign In instead."
            is FirebaseAuthInvalidUserException ->
                "No account found for this email. Please Sign Up first."
            else -> "Authentication failed. Please check your connection and try again."
        }
    }
}
