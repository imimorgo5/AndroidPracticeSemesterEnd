package ru.urfu.android.practice_semester_end.events.impl.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.annotation.StringRes
import ru.urfu.android.practice_semester_end.events.impl.R
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

internal const val EVENT_REMINDER_CHANNEL = "event_reminders"

internal class EventReminderScheduler(private val context: Context) {
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val notifications = context.getSystemService(NotificationManager::class.java)

    fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    @StringRes
    fun schedule(event: Event, triggerAt: Long): Int {
        if (triggerAt <= System.currentTimeMillis()) return R.string.event_reminder_past
        if (!canScheduleExactAlarms()) return R.string.event_reminder_exact_alarm_disabled

        notifications.createNotificationChannel(
            NotificationChannel(
                EVENT_REMINDER_CHANNEL,
                context.getString(R.string.event_reminder_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        if (!notifications.areNotificationsEnabled() ||
            notifications.getNotificationChannel(EVENT_REMINDER_CHANNEL).importance == NotificationManager.IMPORTANCE_NONE
        ) {
            return R.string.event_reminder_notifications_disabled
        }

        val intent = Intent(context, EventReminderReceiver::class.java).apply {
            data = Uri.fromParts("event-reminder", event.id.toString(), null)
            putExtra(EventReminderReceiver.EXTRA_TITLE, event.title)
            putExtra(EventReminderReceiver.EXTRA_DETAILS, event.details)
        }
        val operation = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return try {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, operation)
            R.string.event_reminder_scheduled
        } catch (_: SecurityException) {
            R.string.event_reminder_exact_alarm_disabled
        }
    }
}
