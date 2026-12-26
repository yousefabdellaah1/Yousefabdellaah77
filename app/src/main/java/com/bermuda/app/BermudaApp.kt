package com.bermuda.app

import android.app.Application
import com.bermuda.app.core.di.AppContainer

class BermudaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
