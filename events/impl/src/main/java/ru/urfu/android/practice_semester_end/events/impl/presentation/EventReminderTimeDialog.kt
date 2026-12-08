package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.urfu.android.practice_semester_end.events.impl.R
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val reminderDateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EventReminderTimeDialog(
    eventTime: LocalDateTime,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = eventTime.hour,
        initialMinute = eventTime.minute,
        is24Hour = true,
    )
    val eventDate = eventTime.toLocalDate()
    var reminderDateMillis by rememberSaveable {
        mutableStateOf(eventDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
    }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val reminderDate = Instant.ofEpochMilli(reminderDateMillis).atOffset(ZoneOffset.UTC).toLocalDate()

    if (showDatePicker) {
        val defaultYears = DatePickerDefaults.YearRange
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = reminderDateMillis,
            yearRange = minOf(defaultYears.first, eventDate.year)..maxOf(defaultYears.last, eventDate.year),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                val selection = dateState.selectedDateMillis
                TextButton(
                    enabled = selection != null,
                    onClick = {
                        if (selection != null) {
                            reminderDateMillis = selection
                            showDatePicker = false
                        }
                    },
                ) {
                    Text(stringResource(R.string.event_reminder_select_date))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        ) {
            DatePicker(state = dateState, modifier = Modifier.verticalScroll(rememberScrollState()))
        }
        return
    }

    val selectedTime = if (state.hour == eventTime.hour && state.minute == eventTime.minute) {
        eventTime.toLocalTime()
    } else {
        LocalTime.of(state.hour, state.minute)
    }
    val triggerAt = reminderDate.atTime(selectedTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val isPast = triggerAt <= System.currentTimeMillis()

    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(stringResource(R.string.event_reminder_time_title))
                TextButton(
                    onClick = { showDatePicker = true },
                    contentPadding = PaddingValues(horizontal = 0.dp),
                ) {
                    Text(stringResource(R.string.event_reminder_edit_date, reminderDate.format(reminderDateFormatter)))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(triggerAt) }, enabled = !isPast) {
                Text(stringResource(R.string.event_reminder_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    ) {
        TimePicker(state = state)
        if (isPast) {
            Text(
                text = stringResource(R.string.event_reminder_past),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
