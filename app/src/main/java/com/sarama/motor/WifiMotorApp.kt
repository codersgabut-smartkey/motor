package com.sarama.motor

import android.app.Application
import com.sarama.motor.data.SettingsDataStore
import com.sarama.motor.data.WifiMotorDatabase
import com.sarama.motor.data.WifiMotorRepository
import com.sarama.motor.network.LocalIpScanner
import com.sarama.motor.network.MotorHttpClient
import com.sarama.motor.network.MotorWebSocketClient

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
