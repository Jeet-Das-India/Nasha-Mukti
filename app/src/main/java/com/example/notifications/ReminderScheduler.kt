package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.ReminderSettings
import java.util.Calendar

object ReminderScheduler {
    private const val REQ_MORNING = 2001
    private const val REQ_CHAI = 2002

    fun syncReminders(context: Context, settings: ReminderSettings) {
        ReminderReceiver.ensureChannel(context)
        if (settings.morningEnabled) {
            scheduleDaily(
                context = context,
                requestCode = REQ_MORNING,
                type = ReminderReceiver.TYPE_MORNING,
                hour = settings.morningHour,
                minute = settings.morningMinute
            )
        } else {
            cancel(context, REQ_MORNING, ReminderReceiver.TYPE_MORNING)
        }

        if (settings.chaiEnabled) {
            scheduleDaily(
                context = context,
                requestCode = REQ_CHAI,
                type = ReminderReceiver.TYPE_CHAI,
                hour = settings.chaiHour,
                minute = settings.chaiMinute
            )
        } else {
            cancel(context, REQ_CHAI, ReminderReceiver.TYPE_CHAI)
        }
    }

    private fun scheduleDaily(
        context: Context,
        requestCode: Int,
        type: String,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(context, requestCode, type)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun cancel(context: Context, requestCode: Int, type: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildPendingIntent(context, requestCode, type))
    }

    private fun buildPendingIntent(context: Context, requestCode: Int, type: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_TYPE, type)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
