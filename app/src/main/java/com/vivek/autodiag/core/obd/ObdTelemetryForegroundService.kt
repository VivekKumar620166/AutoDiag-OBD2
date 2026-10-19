package com.vivek.autodiag.core.obd

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.vivek.autodiag.R
import com.vivek.autodiag.core.utils.constants.ObdConstants

class ObdTelemetryForegroundService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureNotificationChannel()
        val notification = Notification.Builder(this, ObdConstants.Service.CHANNEL_ID)
            .setContentTitle(getString(R.string.fg_notif_title))
            .setContentText(getString(R.string.fg_notif_body))
            .setSmallIcon(R.drawable.ic_autodiag_logo)
            .setOngoing(true)
            .build()
        startForeground(ObdConstants.Service.NOTIFICATION_ID, notification)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun ensureNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(ObdConstants.Service.CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                ObdConstants.Service.CHANNEL_ID,
                getString(R.string.fg_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            )
            manager.createNotificationChannel(channel)
        }
    }
}
