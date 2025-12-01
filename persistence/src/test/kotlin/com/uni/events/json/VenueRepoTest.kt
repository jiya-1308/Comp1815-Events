package com.uni.events.json

import com.uni.events.model.Venue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.nio.file.Files

class VenueRepoTest {
    @Test
    fun roundtrip() {
        val dir = Files.createTempDirectory("venues")
        val repo = FileVenueRepository(file = dir.resolve("venues.json"))
        val v = Venue("v1", "Hall", 100, "Campus")
        repo.create(v)
        val fetched = repo.findById("v1")
        assertEquals(v, fetched)
    }
}
