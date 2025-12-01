package com.uni.events.json.dto

import kotlinx.serialization.Serializable
import com.uni.events.model.Participant

@Serializable
data class ParticipantDto(
    val id: String,
    val name: String,
    val email: String
) {
    fun toDomain() = Participant(id, name, email)
    
    companion object {
        fun from(p: Participant) = ParticipantDto(p.id, p.name, p.email)
    }
}
