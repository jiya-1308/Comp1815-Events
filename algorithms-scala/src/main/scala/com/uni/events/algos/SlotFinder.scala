package com.uni.events.algos

import java.time.ZonedDateTime
import com.uni.events.model.{Venue, ScheduledEvent}

object SlotFinder {
  /** Returns first (venueId, startDateTime) meeting capacity and no overlap with existing. */
  def firstAvailable(
    venues: List[Venue],
    plannedSize: Int,
    earliestStart: ZonedDateTime,
    existing: List[ScheduledEvent],
    // optional knobs:
    slotDurationMinutes: Long = 60
  ): Option[(String, ZonedDateTime)] = {
    val sortedVenues = venues.filter(_.getCapacity >= plannedSize).sortBy(_.getName) // JVM getters from Kotlin
    val step = java.time.Duration.ofMinutes(slotDurationMinutes)
    def overlaps(start: ZonedDateTime, end: ZonedDateTime, s: ScheduledEvent): Boolean =
      !(end.isEqual(s.getStartDateTime) || end.isBefore(s.getStartDateTime) ||
        start.isEqual(s.getEndDateTime) || start.isAfter(s.getEndDateTime))

    val start = earliestStart
    val end   = start.plus(step)
    sortedVenues.find { v =>
      existing.filter(_.getVenueId == v.getId).forall(s => !overlaps(start, end, s))
    }.map(v => (v.getId, start))
  }
}
