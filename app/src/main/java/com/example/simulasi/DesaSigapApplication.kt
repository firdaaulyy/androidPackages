package com.example.simulasi

import android.app.Application
import org.osmdroid.config.Configuration

class DesaSigapApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid_prefs", MODE_PRIVATE))

        config.userAgentValue = packageName

        val osmdroidBaseDir = cacheDir.resolve("osmdroid")
        config.osmdroidBasePath = osmdroidBaseDir
        config.osmdroidTileCache = osmdroidBaseDir.resolve("tiles")
    }
}