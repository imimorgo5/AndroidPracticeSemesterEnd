package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ru.urfu.android.practice_semester_end.notes.impl.R
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import java.io.File

@Composable
fun NoteListItem(
    note: Note,
    modifier: Modifier = Modifier,
) {
    val filesDir = LocalContext.current.filesDir
    ListItem(
        modifier = modifier,
        headlineContent = { Text(note.text.ifBlank { stringResource(R.string.note_photo_only) }) },
        supportingContent = note.event?.let { event ->
            { Text(stringResource(R.string.note_linked_event, event.title)) }
        },
        leadingContent = note.photoPath?.let { path ->
            {
                AsyncImage(
                    model = File(filesDir, path),
                    contentDescription = stringResource(R.string.note_photo_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.medium),
                )
            }
        },
    )
}
