package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import com.example.BuildConfig
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

object GoogleAuthManager {
    private const val TAG = "Auth"

    private tailrec fun findActivity(context: Context): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> findActivity(context.baseContext)
        else -> null
    }

    fun isVerifiedGoogleUser(user: FirebaseUser?): Boolean {
        return user != null &&
            user.isEmailVerified &&
            user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
    }

    fun attemptAutoSignIn(
        context: Context,
        credentialManager: CredentialManager,
        onAuthSuccess: () -> Unit,
        onUnauthenticated: () -> Unit,
        scope: CoroutineScope
    ) {
        val existing = Firebase.auth.currentUser
        if (existing != null) {
            onAuthSuccess()
            return
        }
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            onUnauthenticated()
            return
        }
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        scope.launch {
            try {
                val targetContext = findActivity(context) ?: context
                val cred = credentialManager.getCredential(targetContext, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val authResult = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    if (isVerifiedGoogleUser(authResult.user)) {
                        onAuthSuccess()
                    } else {
                        Firebase.auth.signOut()
                        onUnauthenticated()
                    }
                } else {
                    onUnauthenticated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                onUnauthenticated()
            }
        }
    }

    fun onGoogleSignInClicked(
        context: Context,
        credentialManager: CredentialManager,
        onAuthSuccess: () -> Unit,
        onAuthError: (String) -> Unit,
        scope: CoroutineScope,
        onAuthCancelled: () -> Unit = {}
    ) {
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            onAuthError("Google Sign-In is not configured for this build.")
            return
        }
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        scope.launch {
            try {
                val targetContext = findActivity(context) ?: context
                val cred = credentialManager.getCredential(targetContext, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val authResult = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    if (isVerifiedGoogleUser(authResult.user)) {
                        onAuthSuccess()
                    } else {
                        Firebase.auth.signOut()
                        onAuthError("Only verified Google / Gmail accounts can sign in.")
                    }
                } else {
                    onAuthError("Unexpected Google credential response. Please try again.")
                }
            } catch (e: GetCredentialCancellationException) {
                if (BuildConfig.DEBUG) Log.w(TAG, "Google Sign-In cancelled (${e::class.java.simpleName})")
                onAuthCancelled()
            } catch (e: androidx.credentials.exceptions.NoCredentialException) {
                if (BuildConfig.DEBUG) Log.w(TAG, "No Google credential available (${e::class.java.simpleName})")
                onAuthError("No Google / Gmail account found on this device. Add your Gmail in Settings and try again.")
            } catch (e: GetCredentialUnsupportedException) {
                if (BuildConfig.DEBUG) Log.w(TAG, "Credential Manager unsupported (${e::class.java.simpleName})")
                onAuthError("Google Sign-In is not supported on this device. Update Google Play Services or use Email/Password.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) Log.e(TAG, "Google Sign-In failed (${e::class.java.simpleName}): ${e.message}")
                val raw = e.message.orEmpty().lowercase()
                val friendly = when {
                    raw.contains("network") || raw.contains("unavailable") || raw.contains("timeout") ->
                        "Network error. Please check your internet connection and try again."
                    raw.contains("developer") || raw.contains("sha") || raw.contains("10:") || raw.contains("reauth") ->
                        "Google Sign-In blocked (SHA-1 mismatch). Add this APK's SHA-1 & SHA-256 in Firebase Console for com.aistudio.madad.mrdnkp."
                    else ->
                        "Google Sign-In failed. Check SHA-1/SHA-256 and Google Sign-In provider in Firebase Console."
                }
                onAuthError(friendly)
            }
        }
    }

    fun signOut(
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        onSignOutComplete: () -> Unit = {}
    ) {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    if (BuildConfig.DEBUG) Log.w(TAG, "Failed to clear credential state (${e::class.java.simpleName})")
                } finally {
                    Firebase.auth.signOut()
                    onSignOutComplete()
                }
            }
        }
    }
}
