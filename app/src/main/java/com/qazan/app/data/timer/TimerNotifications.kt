package com.qazan.app.data.timer

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.qazan.app.MainActivity
import com.qazan.app.R

/** Builds the notifications of the cooking timer. */
class TimerNotifications(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    fun createChannels() {
        val running = NotificationChannelCompat
            .Builder(CHANNEL_RUNNING, NotificationManagerCompat.IMPORTANCE_LOW)
            .setName(context.getString(R.string.timer_channel_running))
            .build()
        val finished = NotificationChannelCompat
            .Builder(CHANNEL_FINISHED, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.timer_channel_finished))
            .build()
        manager.createNotificationChannelsCompat(listOf(running, finished))
    }

    /** The system draws the countdown itself, so there is no need to update it every second. */
    fun running(recipeTitle: String, durationMillis: Long): Notification =
        NotificationCompat.Builder(context, CHANNEL_RUNNING)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.timer_notification_running, recipeTitle))
            .setContentIntent(openAppIntent())
            .addAction(0, context.getString(R.string.timer_stop), stopIntent())
            .setWhen(System.currentTimeMillis() + durationMillis)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .build()

    fun showFinished(recipeTitle: String) {
        if (!canPostNotifications()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_FINISHED)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.timer_notification_finished, recipeTitle))
            .setContentText(context.getString(R.string.timer_notification_finished_text))
            .setContentIntent(openAppIntent())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(FINISHED_ID, notification)
        } catch (_: SecurityException) {
            // The permission was taken away between the check and the call: nothing to show.
        }
    }

    private fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun stopIntent(): PendingIntent = PendingIntent.getService(
        context,
        0,
        CookingTimerService.stopIntent(context),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        const val RUNNING_ID = 1
        private const val FINISHED_ID = 2
        private const val CHANNEL_RUNNING = "timer_running"
        private const val CHANNEL_FINISHED = "timer_finished"
    }
}
