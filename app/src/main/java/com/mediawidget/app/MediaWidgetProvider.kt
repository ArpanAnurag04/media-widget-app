package com.mediawidget.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews

class MediaWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {

        private fun makePendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MediaControlReceiver::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            widgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            views.setTextViewText(R.id.widget_title, StateManager.title)
            views.setTextViewText(R.id.widget_artist, StateManager.artist)
            views.setTextViewText(
                R.id.btn_play_pause,
                if (StateManager.isPlaying) "⏸" else "▶"
            )

            val artwork = StateManager.artwork
            if (artwork != null) {
                views.setImageViewBitmap(R.id.widget_artwork, artwork)
                views.setViewVisibility(R.id.widget_artwork, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_artwork, View.GONE)
            }

            views.setOnClickPendingIntent(
                R.id.btn_play_pause,
                makePendingIntent(context, MediaControlReceiver.ACTION_PLAY_PAUSE, 0)
            )
            views.setOnClickPendingIntent(
                R.id.btn_next,
                makePendingIntent(context, MediaControlReceiver.ACTION_NEXT, 1)
            )
            views.setOnClickPendingIntent(
                R.id.btn_previous,
                makePendingIntent(context, MediaControlReceiver.ACTION_PREVIOUS, 2)
            )
            views.setOnClickPendingIntent(
                R.id.btn_forward,
                makePendingIntent(context, MediaControlReceiver.ACTION_FORWARD, 3)
            )
            views.setOnClickPendingIntent(
                R.id.btn_rewind,
                makePendingIntent(context, MediaControlReceiver.ACTION_REWIND, 4)
            )

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
