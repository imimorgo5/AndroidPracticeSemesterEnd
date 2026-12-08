package ru.urfu.android.practice_semester_end.events.impl.reminders

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import ru.urfu.android.practice_semester_end.events.impl.R

internal class EventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.data?.schemeSpecificPart ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val details = intent.getStringExtra(EXTRA_DETAILS).orEmpty()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = Notification.Builder(context, EVENT_REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_event_reminder)
            .setContentTitle(title)
            .setContentText(details)
            .setStyle(Notification.BigTextStyle().bigText(details))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setAutoCancel(true)
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { launchIntent ->
            notification.setContentIntent(
                PendingIntent.getActivity(context, 0, launchIntent, PendingIntent.FLAG_IMMUTABLE),
            )
        }
        context.getSystemService(NotificationManager::class.java).notify(eventId, 0, notification.build())
    }

    companion object {
        const val EXTRA_TITLE = "title"
        const val EXTRA_DETAILS = "details"
    }
}
