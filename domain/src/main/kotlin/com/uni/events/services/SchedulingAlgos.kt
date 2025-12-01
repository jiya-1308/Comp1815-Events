package com.uni.events.services

import com.uni.events.model.Event
import com.uni.events.model.Venue
import com.uni.events.model.ScheduledEvent
import java.time.ZonedDateTime

interface SchedulingAlgos {
    fun firstAvailable(
        venues: List<Venue>,
        plannedSize: Int,
        earliestStart: ZonedDateTime,
        existing: List<ScheduledEvent>,
        slotDurationMinutes: Long = 60
    ): Pair<String, ZonedDateTime>?

    fun schedule(events: List<Event>, venues: List<Venue>): List<ScheduledEvent>
}
