package com.qingcheng.app

import android.app.Application
import com.qingcheng.app.data.health.HealthSyncWorker

class QingChengApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        HealthSyncWorker.schedule(this)
    }
}
