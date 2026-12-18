package com.vortex.browser

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder

class MediaPlaybackService : Service() {
    private lateinit var session: MediaSession
    private var title = "Media playing"
    private var playing = false
    private var foregroundStarted = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
        session = MediaSession(this, "AetherBrowserMedia").apply {
            setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = sendControl("play")
                override fun onPause() = sendControl("pause")
                override fun onStop() = sendControl("pause")
            })
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                title = intent.getStringExtra(EXTRA_TITLE)?.take(180)?.ifBlank { "Media playing" } ?: "Media playing"
                playing = intent.getBooleanExtra(EXTRA_PLAYING, true)
                updateSession()
                val notification = buildNotification()
                if (!foregroundStarted) {
                    startForeground(NOTIFICATION_ID, notification)
                    foregroundStarted = true
                } else {
                    getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
                }
            }
            ACTION_UPDATE -> {
                if (!foregroundStarted) return START_NOT_STICKY
                title = intent.getStringExtra(EXTRA_TITLE)?.take(180)?.ifBlank { title } ?: title
                playing = intent.getBooleanExtra(EXTRA_PLAYING, false)
                updateSession()
                getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification())
            }
            ACTION_PLAY -> sendControl("play")
            ACTION_PAUSE -> sendControl("pause")
        }
        return START_NOT_STICKY
    }

    private fun updateSession() {
        session.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, "Aether Browser")
                .build()
        )
        val state = if (playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP)
                .setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1f)
                .build()
        )
    }

    private fun sendControl(action: String) {
        sendBroadcast(
            Intent(ACTION_MEDIA_CONTROL)
                .setPackage(packageName)
                .putExtra(EXTRA_CONTROL, action)
        )
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 10, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pauseIntent = PendingIntent.getService(
            this, 11, Intent(this, MediaPlaybackService::class.java).setAction(ACTION_PAUSE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val playIntent = PendingIntent.getService(
            this, 12, Intent(this, MediaPlaybackService::class.java).setAction(ACTION_PLAY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        builder
            .setSmallIcon(applicationInfo.icon)
            .setContentTitle(title)
            .setContentText("Aether Browser")
            .setContentIntent(openIntent)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(playing)
            .addAction(
                Notification.Action.Builder(
                    if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                    if (playing) "Pause" else "Play",
                    if (playing) pauseIntent else playIntent
                ).build()
            )
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(session.sessionToken)
                    .setShowActionsInCompactView(0)
            )
        return builder.build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Media playback", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Playback controls for audio and video in Aether Browser"
                    setShowBadge(false)
                }
            )
        }
    }

    override fun onDestroy() {
        if (::session.isInitialized) {
            session.isActive = false
            session.release()
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.vortex.browser.MEDIA_START"
        const val ACTION_UPDATE = "com.vortex.browser.MEDIA_UPDATE"
        const val ACTION_PLAY = "com.vortex.browser.MEDIA_PLAY"
        const val ACTION_PAUSE = "com.vortex.browser.MEDIA_PAUSE"
        const val ACTION_MEDIA_CONTROL = "com.vortex.browser.MEDIA_CONTROL"
        const val EXTRA_TITLE = "media_title"
        const val EXTRA_PLAYING = "media_playing"
        const val EXTRA_CONTROL = "media_control"
        private const val CHANNEL_ID = "aether_media_playback"
        private const val NOTIFICATION_ID = 4201
    }
}
