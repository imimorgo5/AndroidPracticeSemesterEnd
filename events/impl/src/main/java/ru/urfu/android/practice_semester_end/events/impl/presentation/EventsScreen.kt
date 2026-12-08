package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.events.impl.R

@Composable
fun EventsScreen(onAddNote: (EventSummary) -> Unit) {
    val context = LocalContext.current
    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
        Manifest.permission.ACCESS_LOCAL_NETWORK
    } else {
        null
    }
    fun canAccessLocalNetwork() = permission == null ||
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    var canLoadEvents by remember(context) { mutableStateOf(canAccessLocalNetwork()) }
    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        canLoadEvents = granted
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canLoadEvents = canAccessLocalNetwork()
    }
    LaunchedEffect(permission) {
        if (permission != null && !canLoadEvents && !permissionRequested) {
            permissionRequested = true
            permissionLauncher.launch(permission)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle()
        if (canLoadEvents) {
            EventList(onAddNote = onAddNote)
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(stringResource(R.string.event_local_network_required))
                Button(onClick = {
                    val appUri = Uri.fromParts("package", context.packageName, null)
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appUri))
                }) {
                    Text(stringResource(R.string.event_open_app_settings))
                }
            }
        }
    }
}

@Composable
private fun EventList(
    onAddNote: (EventSummary) -> Unit,
    viewModel: EventsViewModel = koinViewModel(),
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val scheduleReminder = rememberEventReminderAction(events)
    var reminderEventId by rememberSaveable { mutableStateOf<Long?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(events, key = { it.id }) { event ->
            EventListItem(
                event = event,
                onRemind = { reminderEventId = event.id },
                onAddNote = { onAddNote(EventSummary(event.id, event.title)) },
            )
        }
    }

    val event = events.find { it.id == reminderEventId }
    val eventTime = event?.time
    if (event != null && eventTime != null) {
        key(event.id) {
            EventReminderTimeDialog(
                eventTime = eventTime,
                onDismiss = { reminderEventId = null },
                onConfirm = { triggerAt ->
                    reminderEventId = null
                    scheduleReminder(event, triggerAt)
                },
            )
        }
    }
}

@Composable
private fun ScreenTitle() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(text = "События", style = MaterialTheme.typography.titleLarge)
    }
}
