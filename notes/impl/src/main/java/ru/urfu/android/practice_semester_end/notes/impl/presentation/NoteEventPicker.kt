package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.R
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState

@Composable
internal fun NoteEventPicker(
    state: AddNoteViewState,
    onLoadEvents: () -> Unit,
    onEventChange: (EventSummary?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(stringResource(R.string.note_event_field), style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(
                onClick = {
                    expanded = true
                    onLoadEvents()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving,
            ) {
                Text(state.event?.title ?: stringResource(R.string.note_without_event), Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.widthIn(max = 280.dp),
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.note_without_event)) },
                    onClick = {
                        onEventChange(null)
                        expanded = false
                    },
                )
                when {
                    state.isLoadingEvents -> DropdownMenuItem(
                        text = { Text(stringResource(R.string.note_events_loading)) },
                        enabled = false,
                        onClick = {},
                    )
                    state.eventsLoadFailed -> DropdownMenuItem(
                        text = { Text(stringResource(R.string.note_events_retry)) },
                        onClick = onLoadEvents,
                    )
                    state.events.isEmpty() -> DropdownMenuItem(
                        text = { Text(stringResource(R.string.note_events_empty)) },
                        enabled = false,
                        onClick = {},
                    )
                    else -> state.events.forEach { event ->
                        DropdownMenuItem(
                            text = { Text(event.title) },
                            onClick = {
                                onEventChange(event)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}
