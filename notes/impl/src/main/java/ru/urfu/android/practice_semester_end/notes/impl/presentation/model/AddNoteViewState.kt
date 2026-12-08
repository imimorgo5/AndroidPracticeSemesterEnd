package ru.urfu.android.practice_semester_end.notes.impl.presentation.model

import ru.urfu.android.practice_semester_end.events.api.EventSummary

data class AddNoteViewState(
    val text: String = "",
    val photoUri: String? = null,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
    val event: EventSummary? = null,
    val events: List<EventSummary> = emptyList(),
    val isLoadingEvents: Boolean = false,
    val eventsLoadFailed: Boolean = false,
) {
    val canSave: Boolean
        get() = !isSaving && (text.isNotBlank() || photoUri != null)
}
