package com.mediawidget.app

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        StateManager.init(this)
        StateManager.restoreFromPrefs(this)
    }
}
