package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import ru.urfu.android.practice_semester_end.events.impl.R
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val eventTimeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)

@Composable
fun EventListItem(
    event: Event,
    onRemind: () -> Unit,
    onAddNote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier,
        headlineContent = { Text(event.title) },
        supportingContent = {
            Column {
                Text(event.details)
                TextButton(onClick = onAddNote) {
                    Text(stringResource(R.string.event_add_note))
                }
            }
        },
        overlineContent = event.time?.let { time -> { Text(time.format(eventTimeFormatter)) } },
        trailingContent = {
            IconButton(onClick = onRemind, enabled = event.time != null) {
                Icon(
                    painter = painterResource(R.drawable.ic_event_reminder),
                    contentDescription = stringResource(R.string.event_reminder_action),
                )
            }
        },
    )
}
