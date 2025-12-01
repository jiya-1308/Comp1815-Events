package com.uni.events.algos

import org.scalatest.funsuite.AnyFunSuite
import java.time.{LocalDate, LocalTime, ZoneId, ZonedDateTime}
import com.uni.events.model.{Event, Venue, ScheduledEvent}

class AlgosSpec extends AnyFunSuite {
  private def venue(id: String, cap: Int) = new Venue(id, s"V-$id", cap, "Campus")
  private def event(id: String, cap: Int, date: LocalDate, s: LocalTime, e: LocalTime, v: String) =
    new Event(id, s"Talk-$id", date, s, e, v, cap, null)

  test("SlotFinder finds first venue meeting capacity & no overlap") {
    val venues = List(venue("A", 50), venue("B", 20))
    val now = ZonedDateTime.now()
    val existing = List(
      new ScheduledEvent("e0", "A", now, now.plusHours(1))
    )
    val found = SlotFinder.firstAvailable(venues, plannedSize = 30, earliestStart = now, existing = existing)
    assert(found.exists(_._1 == "A") == false)    // A is busy
    assert(found.exists(_._1 == "B"))             // B is free
  }

  test("Scheduler produces non-overlapping assignments") {
    implicit val zone: ZoneId = ZoneId.systemDefault()
    val v = List(venue("A", 100))
    val d = LocalDate.now()
    val e1 = event("e1", 50, d, LocalTime.of(10,0), LocalTime.of(11,0), "A")
    val e2 = event("e2", 50, d, LocalTime.of(11,0), LocalTime.of(12,0), "A")
    val scheduled = Scheduler.schedule(List(e1, e2), v)
    assert(scheduled.size == 2)
    assert(!scheduled.exists(x => x.getStartDateTime.isBefore(scheduled.head.getEndDateTime) && x ne scheduled.head))
  }
}
