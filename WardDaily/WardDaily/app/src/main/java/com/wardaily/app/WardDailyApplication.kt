package com.wardaily.app

import android.app.Application
import com.wardaily.app.notifications.Notifier
import com.wardaily.app.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class WardDailyApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notifier.createChannel(this)
        scope.launch {
            container.repository.seedTasks()
            container.repository.ensureRecord(LocalDate.now())
            ReminderScheduler.apply(this@WardDailyApplication, container.settings.flow.first())
        }
    }
}
