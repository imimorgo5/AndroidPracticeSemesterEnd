package ru.urfu.android.practice_semester_end.notes.impl.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.R
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState
import ru.urfu.android.practice_semester_end.notes.impl.presentation.navigation.AddNoteRoute

@Composable
fun AddNoteDialog(
    route: AddNoteRoute,
    viewModel: AddNoteViewModel = koinViewModel(parameters = { parametersOf(route) }),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) viewModel.onPhotoChange(uri.toString())
    }
    val localNetworkPermission = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        if (granted) viewModel.loadEvents() else viewModel.onEventsUnavailable()
    }

    AddNoteDialog(
        state = state,
        onTextChange = viewModel::onTextChange,
        onPickPhoto = { photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
        onRemovePhoto = { viewModel.onPhotoChange(null) },
        onSaveClick = viewModel::onSaveClicked,
        onDismiss = viewModel::onBack,
        onLoadEvents = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
                context.checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED
            ) {
                localNetworkPermission.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
            } else {
                viewModel.loadEvents()
            }
        },
        onEventChange = viewModel::onEventChange,
    )
}

@Composable
fun AddNoteDialog(
    state: AddNoteViewState,
    onTextChange: (String) -> Unit = {},
    onPickPhoto: () -> Unit = {},
    onRemovePhoto: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onDismiss: () -> Unit = {},
    onLoadEvents: () -> Unit = {},
    onEventChange: (EventSummary?) -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая заметка") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.text,
                    onValueChange = onTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving,
                    placeholder = { Text("Текст заметки") },
                )
                NoteEventPicker(state = state, onLoadEvents = onLoadEvents, onEventChange = onEventChange)
                state.photoUri?.let { uri ->
                    AsyncImage(
                        model = uri.toUri(),
                        contentDescription = stringResource(R.string.note_photo_description),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(132.dp).clip(MaterialTheme.shapes.medium),
                    )
                }
                Row {
                    val pickLabel = if (state.photoUri == null) R.string.note_add_photo else R.string.note_replace_photo
                    TextButton(onClick = onPickPhoto, enabled = !state.isSaving) {
                        Text(stringResource(pickLabel))
                    }
                    if (state.photoUri != null) {
                        TextButton(onClick = onRemovePhoto, enabled = !state.isSaving) {
                            Text(stringResource(R.string.note_remove_photo))
                        }
                    }
                }
                if (state.saveFailed) {
                    Text(
                        text = stringResource(R.string.note_save_failed),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSaveClick,
                enabled = state.canSave,
            ) {
                Text(if (state.isSaving) stringResource(R.string.note_saving) else "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) {
                Text("Отмена")
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun AddNoteDialogPreview() {
    MaterialTheme {
        AddNoteDialog(state = AddNoteViewState("Пример текста"))
    }
}
