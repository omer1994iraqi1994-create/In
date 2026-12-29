package com.example

import android.app.Application
import com.example.data.local.AppPreferences
import com.example.data.local.RecoveryDatabase
import com.example.data.repository.AiRepository
import com.example.data.repository.RecoveryRepository
import com.example.data.repository.SampleAiRepository

class AppContainer(application: Application) {
    private val database: RecoveryDatabase by lazy {
        RecoveryDatabase.getInstance(application)
    }

    val preferences: AppPreferences by lazy {
        AppPreferences(application)
    }

    val aiRepository: AiRepository by lazy {
        SampleAiRepository()
    }

    val recoveryRepository: RecoveryRepository by lazy {
        RecoveryRepository(database.recoveryDao(), aiRepository)
    }
}

class RecoveryApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
