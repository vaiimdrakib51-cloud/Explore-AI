package com.cyberaccount.ai

import android.app.Application
import com.cyberaccount.ai.data.CyberRepository
import com.cyberaccount.ai.data.DeviceTelemetryProvider
import com.cyberaccount.ai.data.FirebaseCyberRepository
import com.cyberaccount.ai.notifications.CyberNotificationManager
import com.cyberaccount.ai.viewmodel.CyberViewModelFactory

class CyberAccountApp : Application() {

    lateinit var notificationManager: CyberNotificationManager
        private set

    lateinit var telemetryProvider: DeviceTelemetryProvider
        private set

    lateinit var repository: CyberRepository
        private set

    lateinit var viewModelFactory: CyberViewModelFactory
        private set

    override fun onCreate() {
        super.onCreate()
        notificationManager = CyberNotificationManager(this)
        telemetryProvider = DeviceTelemetryProvider(this)
        repository = FirebaseCyberRepository(this, notificationManager)
        viewModelFactory = CyberViewModelFactory(
            repository = repository,
            telemetryProvider = telemetryProvider,
            notificationManager = notificationManager
        )
    }
}
