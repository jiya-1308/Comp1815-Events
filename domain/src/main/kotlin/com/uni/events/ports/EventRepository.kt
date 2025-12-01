package com.uni.events.ports

import com.uni.events.model.Event

interface EventRepository {
    fun create(event: Event): Event
    fun update(event: Event): Event
    fun delete(id: String): Boolean

    fun findById(id: String): Event?
    fun listAll(): List<Event>
    fun listByVenue(venueId: String): List<Event>
}
