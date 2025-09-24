package com.example.testo

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdkManager.initialize(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        FaceSdkManager.deinitialize()
    }
}