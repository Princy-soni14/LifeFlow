package com.example.lifeflow.other

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {

        Log.d("FCM_DEBUG", "Message received")

        val title = message.notification?.title ?: "LifeFlow"
        val body = message.notification?.body ?: "New Alert"

        val channelId = "lifeflow_channel"

        val manager = getSystemService(NotificationManager::class.java)

        // 🔥 Create channel properly
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "LifeFlow Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.enableLights(true)
            channel.enableVibration(true)
            manager.createNotificationChannel(channel)
        }

        // 🔥 Build notification
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_dialog_info) // safest
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        // 🔥 SHOW notification
        manager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
    }
}