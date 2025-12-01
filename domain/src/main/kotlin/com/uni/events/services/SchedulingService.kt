package com.uni.events.services

import com.uni.events.model.ScheduledEvent
import com.uni.events.ports.EventRepository
import com.uni.events.ports.VenueRepository
import java.time.ZoneId
import java.time.ZonedDateTime

class SchedulingService(
    private val events: EventRepository,
    private val venues: VenueRepository,
    private val algos: SchedulingAlgos,
    private val zone: ZoneId = ZoneId.systemDefault()
) {
    fun findFirstSlot(plannedSize: Int, earliest: ZonedDateTime): Pair<String, ZonedDateTime>? {
        val vs = venues.listAll()
        val existing = emptyList<ScheduledEvent>() // you may pull from persistence later
        return algos.firstAvailable(vs, plannedSize, earliest, existing)
    }

    fun buildSchedule(): List<ScheduledEvent> {
        val es = events.listAll()
        val vs = venues.listAll()
        return algos.schedule(es, vs)
    }
}
