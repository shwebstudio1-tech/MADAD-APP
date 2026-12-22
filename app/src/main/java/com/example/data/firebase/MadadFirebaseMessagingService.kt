package com.example.data.firebase

import android.os.Build
import android.util.Log
import com.example.core.MadadNotificationManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.security.MessageDigest

class MadadFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        if (token.isBlank()) return
        val tokenId = tokenHashId(token)
        val deviceName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}".take(80)
        val data = mapOf(
            "token" to token.take(512),
            "platform" to "android",
            "deviceName" to deviceName,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("fcm_tokens")
            .document(tokenId)
            .set(data)
            .addOnFailureListener { e ->
                Log.w("MadadFCM", "Failed to save refreshed FCM token: ${e.message}")
            }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "MADAD"
        val body = message.notification?.body ?: message.data["body"] ?: return
        val type = message.data["type"] ?: "BOOKING_STATUS"
        val relatedId = message.data["relatedId"]
        val notifId = message.messageId ?: "${System.currentTimeMillis()}"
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
