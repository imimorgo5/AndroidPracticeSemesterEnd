package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.events.api.GetEventSummaries
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState

class AddNoteViewModel(
    private val navigator: Navigator,
    private val addNote: AddNoteUseCase,
    private val getEventSummaries: GetEventSummaries,
    initialEvent: EventSummary?,
) : ViewModel() {

    private val mutableState = MutableStateFlow(AddNoteViewState(event = initialEvent))
    val viewState = mutableState.asStateFlow()

    fun onTextChange(text: String) {
        mutableState.update { it.copy(text = text, saveFailed = false) }
    }

    fun onPhotoChange(uri: String?) {
        mutableState.update { it.copy(photoUri = uri, saveFailed = false) }
    }

    fun onEventChange(event: EventSummary?) {
        mutableState.update { it.copy(event = event, saveFailed = false) }
    }

    fun loadEvents() {
        val state = mutableState.value
        if (state.isLoadingEvents || state.events.isNotEmpty()) return
        mutableState.update { it.copy(isLoadingEvents = true, eventsLoadFailed = false) }

        viewModelScope.launch {
            try {
                val events = getEventSummaries()
                mutableState.update { it.copy(events = events, isLoadingEvents = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                onEventsUnavailable()
            }
        }
    }

    fun onEventsUnavailable() {
        mutableState.update { it.copy(isLoadingEvents = false, eventsLoadFailed = true) }
    }

    fun onBack() {
        if (!mutableState.value.isSaving) navigator.goBack()
    }

    fun onSaveClicked() {
        val state = mutableState.value
        if (!state.canSave) return
        mutableState.update { it.copy(isSaving = true, saveFailed = false) }

        viewModelScope.launch {
            try {
                addNote(state.text, state.photoUri, state.event)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutableState.update { it.copy(isSaving = false, saveFailed = true) }
                return@launch
            }
            navigator.goBack()
        }
    }
}
