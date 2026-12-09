package com.example.perfumestockmanager.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.perfumestockmanager.R
import com.example.perfumestockmanager.data.local.PerfumeEntity

class NotificationHelper(
    private val context: Context
) {

    fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                LOW_STOCK_CHANNEL,
                "Perfume stock alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description =
                    "Alerts when an owned perfume is running low"
            }

            context.getSystemService(
                NotificationManager::class.java
            ).createNotificationChannel(channel)
        }
    }

    fun showLowStock(perfume: PerfumeEntity) {
        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification =
            NotificationCompat.Builder(
                context,
                LOW_STOCK_CHANNEL
            )
                .setSmallIcon(
                    R.drawable.ic_launcher_foreground
                )
                .setContentTitle("Low perfume stock")
                .setContentText(
                    "${perfume.brand} ${perfume.name}: " +
                            "only ${perfume.remainingMl} ml remaining"
                )
                .setPriority(
                    NotificationCompat.PRIORITY_DEFAULT
                )
                .setAutoCancel(true)
                .build()

        NotificationManagerCompat
            .from(context)
            .notify(
                LOW_STOCK_NOTIFICATION_BASE + perfume.id,
                notification
            )
    }

    companion object {
        const val LOW_STOCK_THRESHOLD_ML = 10

        private const val LOW_STOCK_CHANNEL =
            "low_stock_channel"

        private const val LOW_STOCK_NOTIFICATION_BASE =
            3000
    }
}