package com.example.clinicqueue

import android.app.Application
import com.example.clinicqueue.di.AppContainer

class ClinicQueueApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
