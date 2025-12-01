package com.uni.events.json.dto

import kotlinx.serialization.Serializable
import com.uni.events.model.Event
import java.time.LocalDate
import java.time.LocalTime

@Serializable
data class EventDto(
    val id: String,
    val title: String,
    val date: String,        // ISO yyyy-MM-dd
    val startTime: String,   // ISO HH:mm[:ss]
    val endTime: String,     // ISO HH:mm[:ss]
    val venueId: String,
    val capacity: Int,
    val notes: String? = null
) {
    fun toDomain(): Event = Event(
        id = id,
        title = title,
        date = LocalDate.parse(date),
        startTime = LocalTime.parse(startTime),
        endTime = LocalTime.parse(endTime),
        venueId = venueId,
        capacity = capacity,
        notes = notes
    )
    
    companion object {
        fun from(e: Event) = EventDto(
            id = e.id,
            title = e.title,
            date = e.date.toString(),
            startTime = e.startTime.toString(),
            endTime = e.endTime.toString(),
            venueId = e.venueId,
            capacity = e.capacity,
            notes = e.notes
        )
    }
}
