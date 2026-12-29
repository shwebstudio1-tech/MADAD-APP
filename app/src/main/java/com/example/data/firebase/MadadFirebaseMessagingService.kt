package com.example.data.firebase

import android.os.Build
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.core.MadadNotificationManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.security.MessageDigest

class MadadFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        if (token.length !in 20..4096) return
        val app = runCatching {
            FirebaseApp.getApps(applicationContext).firstOrNull()
                ?: FirebaseApp.initializeApp(applicationContext)
        }.getOrNull() ?: return
        val uid = FirebaseAuth.getInstance(app).currentUser?.uid ?: return
        val tokenId = tokenHashId(token)
        val deviceName = "${Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }} ${Build.MODEL.orEmpty()}"
            .trim()
            .ifBlank { "Android Mobile" }
            .take(80)
        val data = mapOf(
            "token" to token,
            "platform" to "android",
            "deviceName" to deviceName,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val databaseId = applicationContext.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(app, databaseId)
            .collection("users")
            .document(uid)
            .collection("fcm_tokens")
            .document(tokenId)
            .set(data)
            .addOnFailureListener { e ->
                if (BuildConfig.DEBUG) {
                    Log.w("TrustServiceFCM", "Failed to save refreshed push token: ${e.message}")
                }
            }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = message.notification?.title ?: data["title"] ?: "Trust Service"
        val body = message.notification?.body ?: data["body"] ?: "You have a new update."
        val type = data["type"] ?: "BOOKING_STATUS"
        val relatedId = data["relatedId"] ?: data["bookingId"] ?: data[MadadNotificationManager.EXTRA_BOOKING_ID]
        val notifId = data["notifId"]?.takeIf { it.isNotBlank() }
            ?: message.messageId
            ?: "${System.currentTimeMillis()}"
        MadadNotificationManager.showNotification(
            context = applicationContext,
            notificationId = notifId,
            title = title,
            body = body,
            type = type,
            relatedBookingId = relatedId
        )
    }

    companion object {
        fun tokenHashId(token: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(token.toByteArray())
            return digest.joinToString("") { "%02x".format(it) }.take(32)
        }
    }
}
