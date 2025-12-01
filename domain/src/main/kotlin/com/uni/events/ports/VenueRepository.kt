package com.uni.events.ports

import com.uni.events.model.Venue

interface VenueRepository {
    fun create(venue: Venue): Venue
    fun update(venue: Venue): Venue
    fun delete(id: String): Boolean

    fun findById(id: String): Venue?
    fun listAll(): List<Venue>
}
