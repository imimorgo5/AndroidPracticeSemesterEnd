package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import ru.urfu.android.practice_semester_end.events.impl.R
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.reminders.EventReminderScheduler

@Composable
internal fun rememberEventReminderAction(events: List<Event>): (Event, Long) -> Unit {
    val context = LocalContext.current
    val scheduler = remember(context) { EventReminderScheduler(context) }
    var pendingEventId by rememberSaveable { mutableStateOf<Long?>(null) }
    var pendingTriggerAt by rememberSaveable { mutableStateOf<Long?>(null) }

    fun showMessage(@StringRes message: Int) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun clearPendingEvent() {
        pendingEventId = null
        pendingTriggerAt = null
    }

    fun schedulePendingEvent() {
        val event = events.find { it.id == pendingEventId }
        val triggerAt = pendingTriggerAt
        clearPendingEvent()
        if (event != null && triggerAt != null) showMessage(scheduler.schedule(event, triggerAt))
    }

    val exactAlarmPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { schedulePendingEvent() }

    fun requestExactAlarmOrSchedule() {
        if (scheduler.canScheduleExactAlarms()) {
            schedulePendingEvent()
        } else {
            val appUri = Uri.fromParts("package", context.packageName, null)
            try {
                showMessage(R.string.event_reminder_exact_alarm_permission)
                exactAlarmPermission.launch(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, appUri))
            } catch (_: ActivityNotFoundException) {
                clearPendingEvent()
                showMessage(R.string.event_reminder_exact_alarm_disabled)
            }
        }
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            requestExactAlarmOrSchedule()
        } else {
            clearPendingEvent()
            showMessage(R.string.event_reminder_notifications_disabled)
        }
    }

    return onReminderClick@{ event, triggerAt ->
        if (pendingEventId != null) return@onReminderClick
        if (triggerAt <= System.currentTimeMillis()) {
            showMessage(R.string.event_reminder_past)
            return@onReminderClick
        }

        pendingEventId = event.id
        pendingTriggerAt = triggerAt
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            requestExactAlarmOrSchedule()
        }
    }
}
