package com.uni.events.json.dto

import kotlinx.serialization.Serializable
import com.uni.events.model.Venue

@Serializable
data class VenueDto(
    val id: String,
    val name: String,
    val capacity: Int,
    val location: String
) {
    fun toDomain() = Venue(id, name, capacity, location)
    
    companion object {
        fun from(v: Venue) = VenueDto(v.id, v.name, v.capacity, v.location)
    }
}
