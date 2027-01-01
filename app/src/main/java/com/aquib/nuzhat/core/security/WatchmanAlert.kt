package com.aquib.nuzhat.core.security

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat

/**
 * Watchman intruder alert: sounds the alarm ringtone, vibrates and posts a
 * high-priority notification after repeated failed unlock attempts.
 */
object WatchmanAlert {

    private const val TAG = "WatchmanAlert"
    private const val CHANNEL_ID = "watchman_alerts"
    private const val NOTIFICATION_ID = 0x4E5A
    private const val RING_DURATION_MS = 10_000L

    @SuppressLint("MissingPermission")
    fun trigger(context: Context) {
        val appContext = context.applicationContext
        try {
            val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager != null) {
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                try {
                    audioManager.setStreamVolume(AudioManager.STREAM_ALARM, max, 0)
                } catch (_: SecurityException) {
                    // Volume change can be refused in DND; still try to ring below.
                }
            }

            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val ringtone: Ringtone? = alarmUri?.let { RingtoneManager.getRingtone(appContext, it) }
            ringtone?.play()
            if (ringtone != null) {
                Handler(Looper.getMainLooper()).postDelayed(
                    { runCatching { ringtone.stop() } },
                    RING_DURATION_MS
                )
            }
        } catch (error: Exception) {
            Log.e(TAG, "Watchman ringtone failed: ${error.message}")
        }

        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 700, 300, 700, 300, 700), -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 700, 300, 700, 300, 700), -1)
                }
            }
        } catch (error: Exception) {
            Log.e(TAG, "Watchman vibration failed: ${error.message}")
        }

        try {
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Watchman Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Intruder alerts for repeated failed Nuzhat unlock attempts"
                }
                manager.createNotificationChannel(channel)
            }
            val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
                .setContentTitle("Watchman Alert")
                .setContentText("Repeated failed unlock attempts detected on Nuzhat.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            manager.notify(NOTIFICATION_ID, notification)
        } catch (error: Exception) {
            Log.e(TAG, "Watchman notification failed: ${error.message}")
        }
    }
}
