package com.uni.events.json

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.*
import java.util.concurrent.locks.ReentrantLock
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeBytes

class JsonFile(private val json: Json, private val lock: ReentrantLock = ReentrantLock()) {

    fun <T> readList(path: Path, serializer: KSerializer<T>): MutableList<T> {
        lock.lock()
        try {
            if (!path.parent.exists()) path.parent.createDirectories()
            if (!path.exists()) return mutableListOf()
            val text = path.readText()
            val listSerializer = ListSerializer(serializer)
            return json.decodeFromString(listSerializer, text).toMutableList()
        } finally {
            lock.unlock()
        }
    }

    fun <T> writeListAtomically(path: Path, items: List<T>, serializer: KSerializer<T>) {
        lock.lock()
        try {
            if (!path.parent.exists()) path.parent.createDirectories()
            val listSerializer = ListSerializer(serializer)
            val payload = json.encodeToString(listSerializer, items).toByteArray(StandardCharsets.UTF_8)
            val dir = path.parent
            val tmp = Files.createTempFile(dir, path.fileName.toString(), ".tmp")
            tmp.writeBytes(payload)
            try {
                Files.move(tmp, path, ATOMIC_MOVE, REPLACE_EXISTING)
            } catch (e: IOException) {
                // Fallback if ATOMIC_MOVE not supported
                Files.move(tmp, path, REPLACE_EXISTING)
            }
        } finally {
            lock.unlock()
        }
    }
}
