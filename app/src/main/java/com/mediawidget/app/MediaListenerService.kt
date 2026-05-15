package com.mediawidget.app

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class MediaListenerService : NotificationListenerService() {

    private val TAG = "MediaListenerService"
    private val registeredControllers = mutableListOf<MediaController>()
    private lateinit var sessionManager: MediaSessionManager

    private val sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        refreshSessions(controllers ?: emptyList())
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        val component = ComponentName(this, MediaListenerService::class.java)
        sessionManager.addOnActiveSessionsChangedListener(sessionListener, component)
        refreshSessions(sessionManager.getActiveSessions(component))
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        sessionManager.removeOnActiveSessionsChangedListener(sessionListener)
        registeredControllers.clear()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val component = ComponentName(this, MediaListenerService::class.java)
        refreshSessions(sessionManager.getActiveSessions(component))
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        val component = ComponentName(this, MediaListenerService::class.java)
        refreshSessions(sessionManager.getActiveSessions(component))
    }

    private fun refreshSessions(controllers: List<MediaController>) {
        registeredControllers.clear()
        if (controllers.isEmpty()) {
            StateManager.updateActiveController(null)
            StateManager.reset()
            return
        }
        for (controller in controllers) {
            attachController(controller)
        }
    }

    private fun extractArtwork(metadata: MediaMetadata?): Bitmap? {
        if (metadata == null) return null
        return metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)
    }

    private fun processArtwork(bitmap: Bitmap?, size: Int = 256): Bitmap? {
        bitmap ?: return null
        val side = minOf(bitmap.width, bitmap.height)
        val x = (bitmap.width - side) / 2
        val y = (bitmap.height - side) / 2
        val cropped = Bitmap.createBitmap(bitmap, x, y, side, side)
        return Bitmap.createScaledBitmap(cropped, size, size, true)
    }

    private fun attachController(controller: MediaController) {
        registeredControllers.add(controller)
        StateManager.updateActiveController(controller)
        controller.registerCallback(object : MediaController.Callback() {
            override fun onMetadataChanged(metadata: MediaMetadata?) {
                val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Unknown"
                val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: "Unknown"
                val artwork = processArtwork(extractArtwork(metadata))
                Log.d(TAG, "Track: $title - $artist")
                StateManager.updateMetadata(title, artist, artwork)
            }

            override fun onPlaybackStateChanged(state: PlaybackState?) {
                val playing = state?.state == PlaybackState.STATE_PLAYING
                StateManager.updatePlaybackState(playing)
            }
        })

        controller.metadata?.let {
            val title = it.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Unknown"
            val artist = it.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: "Unknown"
            val artwork = processArtwork(extractArtwork(it))
            StateManager.updateMetadata(title, artist, artwork)
        }
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        StateManager.updatePlaybackState(playing)
    }
}
