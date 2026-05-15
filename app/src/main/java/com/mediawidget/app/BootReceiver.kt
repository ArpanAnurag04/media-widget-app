package com.mediawidget.app

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            StateManager.init(context)
            StateManager.reset()
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, MediaWidgetProvider::class.java)
            )
            for (id in ids) {
                MediaWidgetProvider.updateWidget(context, manager, id)
            }
        }
    }
}
