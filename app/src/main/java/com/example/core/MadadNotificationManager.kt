package com.example.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object MadadNotificationManager {
    const val CHANNEL_BOOKINGS = "madad_bookings"
    const val CHANNEL_CHAT = "madad_chat"
    const val EXTRA_BOOKING_ID = "madad_extra_booking_id"
    const val EXTRA_OPEN_NOTIFICATIONS = "madad_extra_open_notifs"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val bookingsChannel = NotificationChannel(
            CHANNEL_BOOKINGS,
            "Booking & Account Updates",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts for new bookings, acceptances, completions, KYC, and payouts."
        }

        val chatChannel = NotificationChannel(
            CHANNEL_CHAT,
            "Messages & Coordination",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Messages from customers or service providers across Pakistan."
        }

        manager.createNotificationChannels(listOf(bookingsChannel, chatChannel))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showNotification(
        context: Context,
        notificationId: String,
        title: String,
        body: String,
        type: String = "BOOKING_STATUS",
        relatedBookingId: String? = null
    ) {
        if (!hasNotificationPermission(context)) return
        createNotificationChannels(context)

        val channelId = if (type.contains("CHAT", ignoreCase = true) || type.contains("MESSAGE", ignoreCase = true)) {
            CHANNEL_CHAT
        } else {
            CHANNEL_BOOKINGS
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_NOTIFICATIONS, true)
            if (!relatedBookingId.isNullOrBlank()) {
                putExtra(EXTRA_BOOKING_ID, relatedBookingId)
            }
        }
        val reqCode = notificationId.hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            reqCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title.ifBlank { "MADAD" })
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_BOOKINGS) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        runCatching {
            NotificationManagerCompat.from(context).notify(reqCode, notification)
        }
    }
}
