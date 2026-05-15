package com.mediawidget.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.session.MediaController

object StateManager {

    var title: String = "Nothing playing"
        private set
    var artist: String = ""
        private set
    var isPlaying: Boolean = false
        private set
    var artwork: Bitmap? = null
        private set
    var activeController: MediaController? = null
        private set
    var position: Long = 0L
        private set
    var duration: Long = 0L
        private set
    var showTimeRemaining: Boolean = false
        private set

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun reset() {
        title = "Nothing playing"
        artist = ""
        isPlaying = false
        artwork = null
        activeController = null
        position = 0L
        duration = 0L
        showTimeRemaining = false
        pushWidgetUpdate()
    }

    fun restoreFromPrefs(context: Context) {
        val prefs = context.getSharedPreferences("media_state", Context.MODE_PRIVATE)
        title = prefs.getString("title", "Nothing playing") ?: "Nothing playing"
        artist = prefs.getString("artist", "") ?: ""
        isPlaying = false
    }

    fun updateMetadata(newTitle: String, newArtist: String, newArtwork: Bitmap?, newDuration: Long) {
        title = newTitle
        artist = newArtist
        artwork = newArtwork
        duration = newDuration
        saveToPrefs()
        pushWidgetUpdate()
    }

    fun updatePlaybackState(playing: Boolean, newPosition: Long) {
        isPlaying = playing
        position = newPosition
        pushWidgetUpdate()
    }

    fun updatePosition(newPosition: Long) {
        position = newPosition
        pushWidgetUpdate()
    }

    fun updateActiveController(controller: MediaController?) {
        activeController = controller
    }

    fun toggleTimeDisplay() {
        showTimeRemaining = !showTimeRemaining
        pushWidgetUpdate()
    }

    private fun saveToPrefs() {
        val context = appContext ?: return
        val prefs = context.getSharedPreferences("media_state", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("title", title)
            .putString("artist", artist)
            .apply()
    }

    private fun pushWidgetUpdate() {
        val context = appContext ?: return
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, MediaWidgetProvider::class.java)
        )
        for (id in ids) {
            MediaWidgetProvider.updateWidget(context, manager, id)
        }
    }
}
