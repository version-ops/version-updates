package io.github.version.ops.plugins.versions.util

import java.io.File
import java.io.StringReader
import java.util.Properties

class SyncedProperties(lines: List<String> = emptyList()) {
    private val rawLines: MutableList<String> = lines.toMutableList()

    // In-memory map keeping insertion order
    private val map: LinkedHashMap<String, String> = LinkedHashMap()

    companion object {
        // Regex capturing: (1: leading whitespace)(2: key)(3: separator e.g. " = ")(4: value)
        private val PROPERTY_REGEX = Regex("""^(\s*)([^\s:=#!]+)(\s*[:=]\s*)(.*)$""")

        fun fromFile(file: File): SyncedProperties {
            val lines = if (file.exists()) file.readLines().toMutableList() else mutableListOf()
            return SyncedProperties(lines)
        }

        fun fromLines(lines: List<String>): SyncedProperties =
            SyncedProperties(lines.toMutableList())
    }

    init {
        // Parse initial lines into the in-memory map
        syncMapFromLines()
    }

    private fun syncMapFromLines() {
        map.clear()
        if (rawLines.isNotEmpty()) {
            val temp = Properties()
            StringReader(rawLines.joinToString("\n")).use { temp.load(it) }
            for (key in temp.stringPropertyNames()) {
                map[key] = temp.getProperty(key)
            }
        }
    }

    /** Exposes read-only map view of properties */
    val properties: Map<String, String> get() = map

    /** Read-only view of formatted raw lines */
    val lines: List<String> get() = rawLines.toList()

    /** O(1) property lookup */
    operator fun get(key: String): String? = map[key]

    fun getOrDefault(key: String, default: String): String = map.getOrDefault(key, default)

    fun containsKey(key: String): Boolean = map.containsKey(key)

    /**
     * Updates or adds a property.
     * Synchronizes BOTH the in-memory Map and the raw lines in-place.
     */
    operator fun set(key: String, value: String) {
        // 1. Update in-memory map
        map[key] = value

        // 2. Update raw lines in-place preserving formatting
        var lineUpdated = false
        for (i in rawLines.indices) {
            val match = PROPERTY_REGEX.matchEntire(rawLines[i]) ?: continue
            val (indent, lineKey, separator, _) = match.destructured
            if (lineKey == key) {
                rawLines[i] = "$indent$lineKey$separator$value"
                lineUpdated = true
                break
            }
        }

        // If key did not exist in lines, append to the end
        if (!lineUpdated) {
            rawLines.add("$key=$value")
        }
    }

    /**
     * Removes a property from BOTH the map and the raw lines.
     */
    fun remove(key: String): String? {
        val removed = map.remove(key) ?: return null
        rawLines.removeIf { line ->
            val match = PROPERTY_REGEX.matchEntire(line) ?: return@removeIf false
            match.groupValues[2] == key
        }
        return removed
    }

    /**
     * Updates multiple entries at once.
     */
    fun putAll(entries: Map<String, String>) {
        entries.forEach { (k, v) -> set(k, v) }
    }

    /**
     * Writes the preserved lines directly to file.
     */
    fun store(file: File) {
        file.writeText(rawLines.joinToString("\n", postfix = "\n"))
    }

    fun toProperties(): Properties = Properties().apply { putAll(map) }
}