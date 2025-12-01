package com.uni.events.model

import java.time.ZonedDateTime

data class ScheduledEvent(
    val eventId: String,
    val venueId: String,
    val startDateTime: ZonedDateTime,
    val endDateTime: ZonedDateTime
)
