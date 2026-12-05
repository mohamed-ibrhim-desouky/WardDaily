package com.wardaily.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wardaily.app.WardDailyApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Re-arms reminders after a reboot or an app update (alarms do not survive a reboot). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        val app = context.applicationContext as WardDailyApplication
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler.apply(app, app.container.settings.flow.first())
            } finally {
                pending.finish()
            }
        }
    }
}
