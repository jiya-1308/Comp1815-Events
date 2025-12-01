package com.uni.events.algos

import java.time.{LocalDate, LocalTime, ZoneId, ZonedDateTime}
import com.uni.events.model.{Event, Venue, ScheduledEvent}

object Scheduler {
  /** Greedy scheduler: for each event (date/time), pick first feasible venue/time. */
  def schedule(events: List[Event], venues: List[Venue])(implicit zone: ZoneId = ZoneId.systemDefault()): List[ScheduledEvent] = {
    val sorted = events.sortBy(e => (e.getDate, e.getStartTime))
    val acc    = scala.collection.mutable.ListBuffer.empty[ScheduledEvent]

    def toZdt(d: LocalDate, t: LocalTime): ZonedDateTime =
      ZonedDateTime.of(d, t, zone)

    sorted.foreach { e =>
      val earliest = toZdt(e.getDate, e.getStartTime)
      val duration = java.time.Duration.between(e.getStartTime, e.getEndTime)
      val existing = acc.toList
      val fit = SlotFinder.firstAvailable(
        venues            = venues,
        plannedSize       = e.getCapacity,
        earliestStart     = earliest,
        existing          = existing,
        slotDurationMinutes = duration.toMinutes
      )
      fit.foreach { case (venueId, start) =>
        acc += new ScheduledEvent(e.getId, venueId, start, start.plus(duration))
      }
    }
    acc.toList
  }
}
