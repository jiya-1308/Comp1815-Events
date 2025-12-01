package com.uni.events.json

import com.uni.events.model.Participant
import com.uni.events.ports.ParticipantRepository
import com.uni.events.json.dto.ParticipantDto

class FileParticipantRepository(
    private val file: java.nio.file.Path = FilePaths.participants,
    private val store: JsonFile = JsonFile(JsonConfig.json)
) : ParticipantRepository {

    override fun create(p: Participant): Participant {
        val list = store.readList(file, ParticipantDto.serializer())
        require(list.none { it.id == p.id }) { "Participant id exists: ${p.id}" }
        list.add(ParticipantDto.from(p))
        store.writeListAtomically(file, list, ParticipantDto.serializer())
        return p
    }

    override fun update(p: Participant): Participant {
        val list = store.readList(file, ParticipantDto.serializer())
        val i = list.indexOfFirst { it.id == p.id }
        require(i >= 0) { "Participant not found: ${p.id}" }
        list[i] = ParticipantDto.from(p)
        store.writeListAtomically(file, list, ParticipantDto.serializer())
        return p
    }

    override fun delete(id: String): Boolean {
        val list = store.readList(file, ParticipantDto.serializer())
        val removed = list.removeIf { it.id == id }
        if (removed) store.writeListAtomically(file, list, ParticipantDto.serializer())
        return removed
    }

    override fun findById(id: String): Participant? =
        store.readList(file, ParticipantDto.serializer()).firstOrNull { it.id == id }?.toDomain()

    override fun listAll(): List<Participant> =
        store.readList(file, ParticipantDto.serializer()).map { it.toDomain() }
}
