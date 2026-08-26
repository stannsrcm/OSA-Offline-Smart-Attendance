package com.osa

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.osa.notification.NotificationManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class OSAApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    NotificationManager.CHANNEL_CHECK_IN,
                    "Check-In",
                    NotificationManager.IMPORTANCE_DEFAULT
                ),
                NotificationChannel(
                    NotificationManager.CHANNEL_CHECK_OUT,
                    "Check-Out",
                    NotificationManager.IMPORTANCE_DEFAULT
                ),
                NotificationChannel(
                    NotificationManager.CHANNEL_LATE,
                    "Late Arrivals",
                    NotificationManager.IMPORTANCE_HIGH
                ),
                NotificationChannel(
                    NotificationManager.CHANNEL_MISSING_CHECKOUT,
                    "Missing Checkouts",
                    NotificationManager.IMPORTANCE_HIGH
                ),
                NotificationChannel(
                    NotificationManager.CHANNEL_DAILY_SUMMARY,
                    "Daily Summary",
                    NotificationManager.IMPORTANCE_LOW
                ),
                NotificationChannel(
                    NotificationManager.CHANNEL_MONTHLY,
                    "Monthly Reports",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannels(channels)
        }
    }
}
