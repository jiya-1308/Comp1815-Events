package com.uni.events.di

import com.uni.events.services.*
import com.uni.events.ports.*
import com.uni.events.json.*
import com.uni.events.algos.ScalaSchedulingAlgos

data class AppContext(
    val venueRepo: VenueRepository,
    val eventRepo: EventRepository,
    val participantRepo: ParticipantRepository,
    val venueService: VenueService,
    val eventService: EventService,
    val registrationService: RegistrationService,
    val schedulingService: SchedulingService
)

object Wiring {
    fun make(): AppContext {
        val venues: VenueRepository = FileVenueRepository()
        val events: EventRepository = FileEventRepository()
        val participants: ParticipantRepository = FileParticipantRepository()

        val venueSvc = VenueService(venues)
        val eventSvc = EventService(events)
        val regSvc = RegistrationService(events, participants)

        val algos = ScalaSchedulingAlgos()
        val schedSvc = SchedulingService(events, venues, algos)

        return AppContext(
            venues, events, participants,
            venueSvc, eventSvc, regSvc, schedSvc
        )
    }
}
