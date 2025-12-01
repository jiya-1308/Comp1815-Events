package com.uni.events.json

import com.uni.events.model.Venue
import com.uni.events.ports.VenueRepository
import com.uni.events.json.dto.VenueDto

class FileVenueRepository(
    private val file: java.nio.file.Path = FilePaths.venues,
    private val store: JsonFile = JsonFile(JsonConfig.json)
) : VenueRepository {

    override fun create(venue: Venue): Venue {
        val list = store.readList(file, VenueDto.serializer())
        require(list.none { it.id == venue.id }) { "Venue id exists: ${venue.id}" }
        list.add(VenueDto.from(venue))
        store.writeListAtomically(file, list, VenueDto.serializer())
        return venue
    }

    override fun update(venue: Venue): Venue {
        val list = store.readList(file, VenueDto.serializer())
        val i = list.indexOfFirst { it.id == venue.id }
        require(i >= 0) { "Venue not found: ${venue.id}" }
        list[i] = VenueDto.from(venue)
        store.writeListAtomically(file, list, VenueDto.serializer())
        return venue
    }

    override fun delete(id: String): Boolean {
        val list = store.readList(file, VenueDto.serializer())
        val removed = list.removeIf { it.id == id }
        if (removed) store.writeListAtomically(file, list, VenueDto.serializer())
        return removed
    }

    override fun findById(id: String): Venue? =
        store.readList(file, VenueDto.serializer()).firstOrNull { it.id == id }?.toDomain()

    override fun listAll(): List<Venue> =
        store.readList(file, VenueDto.serializer()).map { it.toDomain() }
}
