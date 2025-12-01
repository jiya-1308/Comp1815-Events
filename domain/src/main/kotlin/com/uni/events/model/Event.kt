package com.uni.events.model

import java.time.LocalDate
import java.time.LocalTime

data class Event(
    val id: String,
    val title: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val venueId: String,
    val capacity: Int,
    val notes: String? = null
)
