package com.uni.events.services

import com.uni.events.model.Event
import com.uni.events.model.Participant
import com.uni.events.ports.EventRepository
import com.uni.events.ports.ParticipantRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import java.time.LocalTime

class RegistrationServiceTest {
    
    private class FakeEventRepository : EventRepository {
        private val store = mutableMapOf<String, Event>()
        fun add(e: Event) { store[e.id] = e }
        override fun create(event: Event) = event.also { store[it.id] = it }
        override fun update(event: Event) = event.also { store[it.id] = it }
        override fun delete(id: String) = store.remove(id) != null
        override fun findById(id: String) = store[id]
        override fun listAll() = store.values.toList()
        override fun listByVenue(venueId: String) = store.values.filter { it.venueId == venueId }
    }

    private class FakeParticipantRepository : ParticipantRepository {
        private val store = mutableMapOf<String, Participant>()
        fun add(p: Participant) { store[p.id] = p }
        override fun create(p: Participant) = p.also { store[it.id] = it }
        override fun update(p: Participant) = p.also { store[it.id] = it }
        override fun delete(id: String) = store.remove(id) != null
        override fun findById(id: String) = store[id]
        override fun listAll() = store.values.toList()
    }

    @Test
    fun `registers participant up to capacity`() {
        val events = FakeEventRepository()
        val participants = FakeParticipantRepository()
        
        val e = Event("e1", "Talk", LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(11, 0), "v1", 2, null)
        events.add(e)
        participants.add(Participant("p1", "Alice", "alice@test.com"))
        participants.add(Participant("p2", "Bob", "bob@test.com"))
        
        val service = RegistrationService(events, participants)
        service.register("e1", "p1")
        service.register("e1", "p2")
        
        assert(service.registeredCount("e1") == 2)
    }

    @Test
    fun `rejects registration when capacity exceeded`() {
        val events = FakeEventRepository()
        val participants = FakeParticipantRepository()
        
        val e = Event("e1", "Talk", LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(11, 0), "v1", 1, null)
        events.add(e)
        participants.add(Participant("p1", "Alice", "alice@test.com"))
        participants.add(Participant("p2", "Bob", "bob@test.com"))
        
        val service = RegistrationService(events, participants)
        service.register("e1", "p1")
        
        assertThrows<IllegalArgumentException> {
            service.register("e1", "p2")
        }
    }

    @Test
    fun `rejects registration for non-existent event`() {
        val events = FakeEventRepository()
        val participants = FakeParticipantRepository()
        participants.add(Participant("p1", "Alice", "alice@test.com"))
        
        val service = RegistrationService(events, participants)
        
        assertThrows<IllegalStateException> {
            service.register("invalid", "p1")
        }
    }
}
