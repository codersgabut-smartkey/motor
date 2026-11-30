package com.example

import android.app.Application
import com.example.data.SettingsDataStore
import com.example.data.WifiMotorDatabase
import com.example.data.WifiMotorRepository
import com.example.network.LocalIpScanner
import com.example.network.MotorHttpClient
import com.example.network.MotorWebSocketClient

class WifiMotorApp : Application() {
    lateinit var repository: WifiMotorRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = WifiMotorDatabase.getInstance(this)
        val settingsStore = SettingsDataStore(this)
        val sharedOkHttp = MotorHttpClient.createDefaultSharedClient()
        val httpClient = MotorHttpClient(sharedOkHttp)
        val webSocketClient = MotorWebSocketClient(sharedOkHttp)
        val ipScanner = LocalIpScanner(this)
        repository = WifiMotorRepository(
            context = this,
            dao = database.wifiMotorDao(),
            settingsStore = settingsStore,
            httpClient = httpClient,
            ipScanner = ipScanner,
            webSocketClient = webSocketClient
        )
    }
}
