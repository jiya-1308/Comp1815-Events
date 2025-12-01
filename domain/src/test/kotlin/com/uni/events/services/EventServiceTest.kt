package com.uni.events.services

import com.uni.events.model.Event
import com.uni.events.ports.EventRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import java.time.LocalTime

class EventServiceTest {
    
    private class FakeEventRepository : EventRepository {
        private val store = mutableMapOf<String, Event>()
        
        override fun create(event: Event): Event {
            store[event.id] = event
            return event
        }
        override fun update(event: Event): Event {
            store[event.id] = event
            return event
        }
        override fun delete(id: String): Boolean {
            return store.remove(id) != null
        }
        override fun findById(id: String): Event? = store[id]
        override fun listAll(): List<Event> = store.values.toList()
        override fun listByVenue(venueId: String): List<Event> = 
            store.values.filter { it.venueId == venueId }
    }

    @Test
    fun `rejects event with blank title`() {
        val service = EventService(FakeEventRepository())
        val e = Event("e1", "", LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(11, 0), "v1", 50, null)
        assertThrows<IllegalArgumentException> { service.create(e) }
    }

    @Test
    fun `rejects event with end before start`() {
        val service = EventService(FakeEventRepository())
        val e = Event("e1", "Talk", LocalDate.now(), LocalTime.of(11, 0), LocalTime.of(10, 0), "v1", 50, null)
        assertThrows<IllegalArgumentException> { service.create(e) }
    }

    @Test
    fun `rejects event with zero capacity`() {
        val service = EventService(FakeEventRepository())
        val e = Event("e1", "Talk", LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(11, 0), "v1", 0, null)
        assertThrows<IllegalArgumentException> { service.create(e) }
    }

    @Test
    fun `accepts valid event`() {
        val service = EventService(FakeEventRepository())
        val e = Event("e1", "Talk", LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(11, 0), "v1", 50, null)
        val created = service.create(e)
        assert(created.id == "e1")
    }
}
