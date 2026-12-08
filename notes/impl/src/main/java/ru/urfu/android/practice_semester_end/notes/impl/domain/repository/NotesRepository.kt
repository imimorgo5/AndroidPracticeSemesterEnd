package ru.urfu.android.practice_semester_end.notes.impl.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note

interface NotesRepository {
    suspend fun deleteAll()
    fun getNotes(): Flow<List<Note>>
    suspend fun addNote(text: String, photoUri: String? = null, event: EventSummary? = null)
}
