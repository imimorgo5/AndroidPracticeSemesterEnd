package ru.urfu.android.practice_semester_end.notes.impl.presentation.navigation

import ru.urfu.android.practice_semester_end.core.navigation.Route
import ru.urfu.android.practice_semester_end.events.api.EventSummary

data object NotesRoute : Route

data class AddNoteRoute(val event: EventSummary? = null) : Route
