package ru.urfu.android.practice_semester_end.notes.impl.data.repository

import android.content.Context
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NoteEntity
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NotesDao
import ru.urfu.android.practice_semester_end.notes.impl.data.mapper.toNote
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository
import java.io.File
import java.io.IOException

private const val PHOTO_DIRECTORY = "note_photos"

class NotesRepositoryImpl(
    private val dao: NotesDao,
    private val context: Context,
) : NotesRepository {

    private val writes = Mutex()

    override suspend fun deleteAll() = writes.withLock {
        withContext(Dispatchers.IO + NonCancellable) {
            dao.deleteAll()
            if (!File(context.filesDir, PHOTO_DIRECTORY).deleteRecursively()) {
                throw IOException("Unable to delete note photos")
            }
        }
    }

    override fun getNotes(): Flow<List<Note>> =
        dao.getAll().map { notes -> notes.map { it.toNote() } }

    override suspend fun addNote(text: String, photoUri: String?, event: EventSummary?) = writes.withLock {
        val note = NoteEntity(text = text, eventId = event?.id, eventTitle = event?.title)
        if (photoUri == null) {
            dao.insert(note)
            return@withLock
        }

        withContext(Dispatchers.IO) {
            val directory = File(context.filesDir, PHOTO_DIRECTORY).apply { mkdirs() }
            val photo = File.createTempFile("photo_", ".img", directory)
            var inserted = false
            try {
                val input = context.contentResolver.openInputStream(photoUri.toUri())
                    ?: throw IOException("Unable to open the selected photo")
                val copied = input.use { from -> photo.outputStream().use { to -> from.copyTo(to) } }
                if (copied == 0L) throw IOException("The selected photo is empty")

                ensureActive()
                withContext(NonCancellable) {
                    dao.insert(note.copy(photoPath = "$PHOTO_DIRECTORY/${photo.name}"))
                    inserted = true
                }
            } finally {
                if (!inserted) photo.delete()
            }
        }
    }
}
