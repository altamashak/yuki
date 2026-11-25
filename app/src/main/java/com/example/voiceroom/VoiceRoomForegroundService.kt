package com.example.voiceroom

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.YukiApplication

class VoiceRoomForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_MIC -> {
                (application as? YukiApplication)?.voiceRoomSessionManager?.toggleSelfMic()
            }
            ACTION_LEAVE_ROOM -> {
                (application as? YukiApplication)?.voiceRoomSessionManager?.leaveActiveRoom()
                stopForegroundCompat()
                stopSelf()
            }
            ACTION_STOP -> {
                stopForegroundCompat()
                stopSelf()
            }
            else -> {
                val roomTitle = intent?.getStringExtra(EXTRA_ROOM_TITLE) ?: "Voice Room"
                val seated = intent?.getBooleanExtra(EXTRA_IS_SEATED, false) ?: false
                val micOn = intent?.getBooleanExtra(EXTRA_MIC_ENABLED, false) ?: false
                val notification = buildNotification(roomTitle, seated, micOn)
                startForegroundWithSafeType(notification, seated && micOn)
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundWithSafeType(notification: Notification, wantsMicrophone: Boolean) {
        val hasMicPerm = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (wantsMicrophone && hasMicPerm) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            }
        } else {
            0
        }

        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)
    }

    private fun stopForegroundCompat() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Voice Room Audio",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps your active YUKI Voice Room audio live while minimised or locked."
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(roomTitle: String, isSeated: Boolean, micEnabled: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ACTIVE_ROOM, true)
        }
        val openPending = PendingIntent.getActivity(
            this,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val leaveIntent = Intent(this, VoiceRoomForegroundService::class.java).apply {
            action = ACTION_LEAVE_ROOM
        }
        val leavePending = PendingIntent.getService(
            this,
            101,
            leaveIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val statusText = when {
            isSeated && micEnabled -> "Live in Voice Room · Mic On"
            isSeated && !micEnabled -> "Live in Voice Room · Mic Muted"
            else -> "Listening in Voice Room"
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(roomTitle)
            .setContentText(statusText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPending)

        if (isSeated) {
            val toggleIntent = Intent(this, VoiceRoomForegroundService::class.java).apply {
                action = ACTION_TOGGLE_MIC
            }
            val togglePending = PendingIntent.getService(
                this,
                102,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                0,
                if (micEnabled) "Mute Mic" else "Unmute Mic",
                togglePending
            )
        }

        builder.addAction(0, "Leave", leavePending)
        return builder.build()
    }

    companion object {
        private const val CHANNEL_ID = "yuki_voice_room_channel"
        private const val NOTIFICATION_ID = 4201

        const val ACTION_START_OR_UPDATE = "com.example.voiceroom.ACTION_START_OR_UPDATE"
        const val ACTION_TOGGLE_MIC = "com.example.voiceroom.ACTION_TOGGLE_MIC"
        const val ACTION_LEAVE_ROOM = "com.example.voiceroom.ACTION_LEAVE_ROOM"
        const val ACTION_STOP = "com.example.voiceroom.ACTION_STOP"

        const val EXTRA_ROOM_TITLE = "extra_room_title"
        const val EXTRA_IS_SEATED = "extra_is_seated"
        const val EXTRA_MIC_ENABLED = "extra_mic_enabled"
        const val EXTRA_OPEN_ACTIVE_ROOM = "extra_open_active_room"

        fun sync(context: Context, roomTitle: String, isSeated: Boolean, micEnabled: Boolean) {
            val intent = Intent(context, VoiceRoomForegroundService::class.java).apply {
                action = ACTION_START_OR_UPDATE
                putExtra(EXTRA_ROOM_TITLE, roomTitle)
                putExtra(EXTRA_IS_SEATED, isSeated)
                putExtra(EXTRA_MIC_ENABLED, micEnabled)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, VoiceRoomForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
