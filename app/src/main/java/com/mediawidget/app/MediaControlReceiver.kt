package com.mediawidget.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.session.PlaybackState

class MediaControlReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_PLAY_PAUSE = "com.mediawidget.app.PLAY_PAUSE"
        const val ACTION_NEXT = "com.mediawidget.app.NEXT"
        const val ACTION_PREVIOUS = "com.mediawidget.app.PREVIOUS"
        const val ACTION_FORWARD = "com.mediawidget.app.FORWARD"
        const val ACTION_REWIND = "com.mediawidget.app.REWIND"
        const val SEEK_INTERVAL = 10000L
    }

    override fun onReceive(context: Context, intent: Intent) {
        val controller = StateManager.activeController ?: return
        val controls = controller.transportControls

        when (intent.action) {
            ACTION_PLAY_PAUSE -> {
                if (StateManager.isPlaying) controls.pause()
                else controls.play()
            }
            ACTION_NEXT -> controls.skipToNext()
            ACTION_PREVIOUS -> controls.skipToPrevious()
            ACTION_FORWARD -> {
                val pos = controller.playbackState?.position ?: 0L
                controls.seekTo(pos + SEEK_INTERVAL)
            }
            ACTION_REWIND -> {
                val pos = controller.playbackState?.position ?: 0L
                controls.seekTo(maxOf(0L, pos - SEEK_INTERVAL))
            }
        }
    }
}
