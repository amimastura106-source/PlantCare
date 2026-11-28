package com.example.plantcare

import android.app.Application
import com.example.plantcare.util.ThemePrefs

class PlantCareApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemePrefs.apply(this)
    }
}
