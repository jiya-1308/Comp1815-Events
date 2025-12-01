package com.uni.events.json

import kotlinx.serialization.json.Json

object JsonConfig {
    val json: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }
}
