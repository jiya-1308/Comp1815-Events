package com.uni.events.services

import com.uni.events.model.Event
import com.uni.events.ports.EventRepository

class EventService(private val events: EventRepository) {
    private fun validate(e: Event) {
        require(e.title.isNotBlank()) { "title must not be blank" }
        require(e.venueId.isNotBlank()) { "venueId must not be blank" }
        require(e.capacity > 0) { "capacity must be positive" }
        require(e.endTime.isAfter(e.startTime)) { "endTime must be after startTime" }
    }
    fun create(e: Event): Event { validate(e); return events.create(e) }
    fun update(e: Event): Event { validate(e); return events.update(e) }
    fun find(id: String) = events.findById(id)
    fun list() = events.listAll()
    fun listByVenue(venueId: String) = events.listByVenue(venueId)
    fun delete(id: String) = events.delete(id)
}
