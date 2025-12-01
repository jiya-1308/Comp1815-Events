package com.uni.events.json

import com.uni.events.model.Event
import com.uni.events.ports.EventRepository
import com.uni.events.json.dto.EventDto

class FileEventRepository(
    private val file: java.nio.file.Path = FilePaths.events,
    private val store: JsonFile = JsonFile(JsonConfig.json)
) : EventRepository {

    override fun create(event: Event): Event {
        val list = store.readList(file, EventDto.serializer())
        require(list.none { it.id == event.id }) { "Event id exists: ${event.id}" }
        list.add(EventDto.from(event))
        store.writeListAtomically(file, list, EventDto.serializer())
        return event
    }

    override fun update(event: Event): Event {
        val list = store.readList(file, EventDto.serializer())
        val i = list.indexOfFirst { it.id == event.id }
        require(i >= 0) { "Event not found: ${event.id}" }
        list[i] = EventDto.from(event)
        store.writeListAtomically(file, list, EventDto.serializer())
        return event
    }

    override fun delete(id: String): Boolean {
        val list = store.readList(file, EventDto.serializer())
        val removed = list.removeIf { it.id == id }
        if (removed) store.writeListAtomically(file, list, EventDto.serializer())
        return removed
    }

    override fun findById(id: String): Event? =
        store.readList(file, EventDto.serializer()).firstOrNull { it.id == id }?.toDomain()

    override fun listAll(): List<Event> =
        store.readList(file, EventDto.serializer()).map { it.toDomain() }

    override fun listByVenue(venueId: String): List<Event> =
        store.readList(file, EventDto.serializer())
            .filter { it.venueId == venueId }
            .map { it.toDomain() }
}
