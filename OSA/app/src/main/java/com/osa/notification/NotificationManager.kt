package com.osa.notification

import android.app.NotificationManager as AndroidNotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.osa.MainActivity
import com.osa.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_CHECK_IN = "check_in_channel"
        const val CHANNEL_CHECK_OUT = "check_out_channel"
        const val CHANNEL_LATE = "late_channel"
        const val CHANNEL_MISSING_CHECKOUT = "missing_checkout_channel"
        const val CHANNEL_DAILY_SUMMARY = "daily_summary_channel"
        const val CHANNEL_MONTHLY = "monthly_channel"
    }

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as AndroidNotificationManager

    fun showCheckInNotification(employeeName: String, time: String) {
        showNotification(
            CHANNEL_CHECK_IN,
            "Check-In",
            "$employeeName checked in at $time",
            1001
        )
    }

    fun showCheckOutNotification(employeeName: String, time: String) {
        showNotification(
            CHANNEL_CHECK_OUT,
            "Check-Out",
            "$employeeName checked out at $time",
            1002
        )
    }

    fun showLateNotification(employeeName: String, time: String) {
        showNotification(
            CHANNEL_LATE,
            "Late Arrival",
            "$employeeName arrived late at $time",
            1003
        )
    }

    fun showMissingCheckoutNotification(employeeName: String) {
        showNotification(
            CHANNEL_MISSING_CHECKOUT,
            "Missing Checkout",
            "$employeeName has not checked out yet.",
            1004
        )
    }

    fun showDailySummaryNotification(present: Int, absent: Int) {
        showNotification(
            CHANNEL_DAILY_SUMMARY,
            "Daily Attendance Summary",
            "Today: $present present, $absent absent",
            1005
        )
    }

    fun showMonthlyReportNotification() {
        showNotification(
            CHANNEL_MONTHLY,
            "Monthly Report Ready",
            "Your monthly attendance report is now available.",
            1006
        )
    }

    private fun showNotification(channelId: String, title: String, message: String, notificationId: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification_type", channelId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
