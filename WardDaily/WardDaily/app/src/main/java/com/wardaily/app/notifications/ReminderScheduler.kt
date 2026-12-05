package com.wardaily.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.wardaily.app.data.prefs.AppSettings
import com.wardaily.app.data.prefs.KIND_EVENING
import com.wardaily.app.data.prefs.KIND_MORNING
import java.time.ZonedDateTime

/**
 * Uses inexact (but Doze-friendly) alarms so no special exact-alarm permission is needed.
 * Delivery may be a few minutes late on some devices. Each fire re-schedules the next day.
 */
object ReminderScheduler {
    const val EXTRA_KIND = "kind"
    const val EXTRA_HOUR = "hour"
    const val EXTRA_MINUTE = "minute"

    fun apply(context: Context, settings: AppSettings) {
        for (kind in listOf(KIND_MORNING, KIND_EVENING)) {
            if (settings.enabled(kind)) {
                schedule(context, kind, settings.hour(kind), settings.minute(kind))
            } else {
                cancel(context, kind)
            }
        }
    }

    fun schedule(context: Context, kind: Int, hour: Int, minute: Int) {
        val am = context.getSystemService(AlarmManager::class.java)
        am.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextTriggerMillis(hour, minute),
            pendingIntent(context, kind, hour, minute)
        )
    }

    fun cancel(context: Context, kind: Int) {
        val am = context.getSystemService(AlarmManager::class.java)
        am.cancel(pendingIntent(context, kind, 0, 0))
    }

    private fun nextTriggerMillis(hour: Int, minute: Int): Long {
        val now = ZonedDateTime.now()
        var t = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!t.isAfter(now)) t = t.plusDays(1)
        return t.toInstant().toEpochMilli()
    }

    private fun pendingIntent(context: Context, kind: Int, hour: Int, minute: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(EXTRA_KIND, kind)
            .putExtra(EXTRA_HOUR, hour)
            .putExtra(EXTRA_MINUTE, minute)
        return PendingIntent.getBroadcast(
            context, kind, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
