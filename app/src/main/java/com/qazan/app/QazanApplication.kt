package com.qazan.app

import android.app.Application
import com.qazan.app.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class QazanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@QazanApplication)
            modules(appModules)
        }
    }
}
