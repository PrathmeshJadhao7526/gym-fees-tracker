package com.example.somethingapp

import android.app.Application
import com.example.somethingapp.data.AppDatabase

class GymFeesApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    companion object {
        lateinit var instance: GymFeesApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
