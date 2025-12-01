package com.uni.events.services

import com.uni.events.model.Venue
import com.uni.events.ports.VenueRepository

class VenueService(private val venues: VenueRepository) {
    fun create(v: Venue): Venue {
        require(v.name.isNotBlank()) { "name must not be blank" }
        require(v.location.isNotBlank()) { "location must not be blank" }
        require(v.capacity > 0) { "capacity must be positive" }
        return venues.create(v)
    }
    fun update(v: Venue) = venues.update(v)
    fun find(id: String) = venues.findById(id)
    fun list() = venues.listAll()
    fun delete(id: String) = venues.delete(id)
}
