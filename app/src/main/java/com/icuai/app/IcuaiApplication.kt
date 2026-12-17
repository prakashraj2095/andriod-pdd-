package com.icuai.app

import android.app.Application
import com.icuai.app.di.AppContainer

/**
 * Application class for ICUAI that initializes shared dependencies once at startup.
 */
class IcuaiApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
