package com.techflyers.compose.file.explorer.screen.viewer.media

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/**
 * Holds the player's media notification as a foreground service while something plays, so Android
 * does not freeze or kill playback once the screen is off or the app is in the background.
 */
class MediaPlaybackService : Service() {

    companion object {
        @Volatile private var pending: Pair<Int, Notification>? = null
        @Volatile private var running: MediaPlaybackService? = null

        // shortcut: one foreground notification at a time; with audio and video playing together the
        // last one to start playing wins. Give each player its own service if that ever matters.
        fun start(context: Context, notificationId: Int, notification: Notification) {
            pending = notificationId to notification
            running?.let { it.promote(); return }
            try {
                ContextCompat.startForegroundService(context, Intent(context, MediaPlaybackService::class.java))
            } catch (_: Exception) {
                // Android refuses foreground starts from the background; the plain notification stays.
            }
        }

        /** Leaves foreground but keeps the notification, so a paused player can still be resumed from it. */
        fun stop() {
            running?.let {
                ServiceCompat.stopForeground(it, ServiceCompat.STOP_FOREGROUND_DETACH)
                it.stopSelf()
            }
            pending = null
        }
    }

    override fun onCreate() {
        super.onCreate()
        running = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!promote()) stopSelf()
        return START_NOT_STICKY
    }

    private fun promote(): Boolean {
        val (id, notification) = pending ?: return false
        ServiceCompat.startForeground(this, id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        return true
    }

    override fun onDestroy() {
        if (running === this) running = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
