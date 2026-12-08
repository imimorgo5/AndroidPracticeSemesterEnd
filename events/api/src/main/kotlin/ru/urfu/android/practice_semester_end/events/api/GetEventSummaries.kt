package ru.urfu.android.practice_semester_end.events.api

fun interface GetEventSummaries {
    suspend operator fun invoke(): List<EventSummary>
}
