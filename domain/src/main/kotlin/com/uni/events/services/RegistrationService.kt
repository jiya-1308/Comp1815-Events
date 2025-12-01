package com.uni.events.services

import com.uni.events.ports.EventRepository
import com.uni.events.ports.ParticipantRepository

class RegistrationService(
    private val events: EventRepository,
    private val participants: ParticipantRepository
) {
    // For Phase 6 keep it simple; later we can persist this relation
    private val registrations = mutableMapOf<String, MutableSet<String>>() // eventId -> participantIds

    fun register(eventId: String, participantId: String) {
        val e = events.findById(eventId) ?: error("Event not found: $eventId")
        require(participants.findById(participantId) != null) { "Participant not found: $participantId" }

        val current = registrations.getOrPut(eventId) { mutableSetOf() }
        require(current.size < e.capacity) { "Event capacity exceeded" }
        if (!current.add(participantId)) return // already registered
    }

    fun registeredCount(eventId: String): Int = registrations[eventId]?.size ?: 0
    fun registeredIds(eventId: String): Set<String> = registrations[eventId]?.toSet() ?: emptySet()
}
