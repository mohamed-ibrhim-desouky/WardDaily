package com.wardaily.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getIntExtra(ReminderScheduler.EXTRA_KIND, 0)
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTE, -1)
        if (kind == 0 || hour < 0 || minute < 0) return
        Notifier.show(context, kind)
        // Schedule the same reminder for the next day.
        ReminderScheduler.schedule(context, kind, hour, minute)
    }
}
