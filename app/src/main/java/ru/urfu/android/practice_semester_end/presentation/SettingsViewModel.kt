package ru.urfu.android.practice_semester_end.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository

internal enum class NotesCleanup {
    Idle, Running, Done, Failed,
}

internal class SettingsViewModel(private val notesRepository: NotesRepository) : ViewModel() {
    private val mutableCleanup = MutableStateFlow(NotesCleanup.Idle)
    val cleanup = mutableCleanup.asStateFlow()

    fun clearNotes() {
        if (mutableCleanup.value == NotesCleanup.Running) return
        mutableCleanup.value = NotesCleanup.Running
        viewModelScope.launch {
            mutableCleanup.value = try {
                notesRepository.deleteAll()
                NotesCleanup.Done
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                NotesCleanup.Failed
            }
        }
    }
}
