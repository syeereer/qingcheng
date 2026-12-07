package com.qingcheng.app

import android.content.Context
import com.qingcheng.app.data.QingChengRepository
import com.qingcheng.app.data.health.HealthConnectManager
import com.qingcheng.app.data.local.QingChengDatabase
import com.qingcheng.app.data.network.OpenAiClient
import com.qingcheng.app.data.settings.AppSettingsRepository
import com.qingcheng.app.data.update.UpdateManager
import okhttp3.OkHttpClient

class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext
    private val database = QingChengDatabase.create(applicationContext)
    private val httpClient = OkHttpClient()

    val repository = QingChengRepository(database)
    val settingsRepository = AppSettingsRepository(applicationContext)
    val healthConnectManager = HealthConnectManager(applicationContext, repository)
    val openAiClient = OpenAiClient(settingsRepository, httpClient)
    val updateManager = UpdateManager(applicationContext, settingsRepository, httpClient)
}
