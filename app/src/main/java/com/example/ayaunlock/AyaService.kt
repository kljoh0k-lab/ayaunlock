package com.example.ayaunlock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import java.io.File
import kotlin.random.Random

class AyaService : Service() {

    private var player: MediaPlayer? = null
    private var unlockReceiver: UnlockReceiver? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        ServiceCompat.startForeground(
            this,
            1,
            buildNotification("Ожидание разблокировки"),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
        )

        val folder = File(getExternalFilesDir(null), "ayahs")
        if (!folder.exists()) {
            folder.mkdirs()
        }

        unlockReceiver = UnlockReceiver()
        ContextCompat.registerReceiver(
            this,
            unlockReceiver,
            IntentFilter(Intent.ACTION_USER_PRESENT),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_PLAY_RANDOM) {
            playRandomAyah()
        }
        return START_STICKY
    }

    private fun playRandomAyah() {
        val folder = File(getExternalFilesDir(null), "ayahs")
        val files = folder.listFiles { f ->
            f.isFile && (
                f.extension.equals("mp3", true) ||
                f.extension.equals("ogg", true) ||
                f.extension.equals("m4a", true) ||
                f.extension.equals("wav", true)
            )
        } ?: emptyArray()

        if (files.isEmpty()) return

        val chosen = files[Random.nextInt(files.size)]
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(chosen.absolutePath)
            setOnCompletionListener {
                it.release()
                player = null
            }
            prepare()
            start()
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Aya Unlock",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("Aya Unlock")
            .setContentText(text)
            .setOngoing(true)
            .build()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        unlockReceiver?.let { unregisterReceiver(it) }
        player?.release()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "aya_unlock_channel"
        const val ACTION_PLAY_RANDOM = "com.example.ayaunlock.PLAY_RANDOM"
    }
}
