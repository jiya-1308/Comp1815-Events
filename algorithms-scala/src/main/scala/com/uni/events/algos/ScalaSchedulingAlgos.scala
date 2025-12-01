package com.uni.events.algos

import java.time.ZonedDateTime
import scala.jdk.CollectionConverters._
import com.uni.events.model.{Event, Venue, ScheduledEvent}
import com.uni.events.services.SchedulingAlgos
import kotlin.Pair

class ScalaSchedulingAlgos extends SchedulingAlgos {
  override def firstAvailable(
    venues: java.util.List[Venue],
    plannedSize: Int,
    earliestStart: ZonedDateTime,
    existing: java.util.List[ScheduledEvent],
    slotDurationMinutes: Long
  ): Pair[String, ZonedDateTime] = {
    val opt = SlotFinder.firstAvailable(
      venues.asScala.toList,
      plannedSize,
      earliestStart,
      existing.asScala.toList,
      slotDurationMinutes
    )
    opt match {
      case Some((id, when)) => new Pair(id, when)
      case None => null
    }
  }

  override def schedule(
    events: java.util.List[Event],
    venues: java.util.List[Venue]
  ): java.util.List[ScheduledEvent] = {
    Scheduler.schedule(events.asScala.toList, venues.asScala.toList).asJava
  }
}
