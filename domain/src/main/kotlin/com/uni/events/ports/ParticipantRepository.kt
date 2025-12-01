package com.uni.events.ports

import com.uni.events.model.Participant

interface ParticipantRepository {
    fun create(p: Participant): Participant
    fun update(p: Participant): Participant
    fun delete(id: String): Boolean

    fun findById(id: String): Participant?
    fun listAll(): List<Participant>
}
