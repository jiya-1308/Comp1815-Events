package com.uni.events.json

import java.nio.file.Path
import java.nio.file.Paths

object FilePaths {
    private val base: Path = Paths.get("data") // working-dir data folder
    val events: Path = base.resolve("events.json")
    val venues: Path = base.resolve("venues.json")
    val participants: Path = base.resolve("participants.json")
}
