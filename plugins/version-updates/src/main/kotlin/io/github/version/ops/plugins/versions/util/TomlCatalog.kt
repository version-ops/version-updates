package io.github.version.ops.plugins.versions.util

import java.io.File

data class Coordinate(val group: String, val artifact: String)

data class VersionEntry(val key: String, val currentVersion: String, val lineIndex: Int)

class TomlCatalog(
    val versionEntries: Map<String, VersionEntry>,
    val coordinatesByVersionKey: Map<String, Coordinate>
) {
    companion object {
        private val SECTION_HEADER = Regex("""^\[(\w+)]\s*$""")
        private val VERSION_LINE = Regex("""^([\w.\-]+)\s*=\s*"([^"]+)"\s*$""")
        private val MODULE_ATTR = Regex("""module\s*=\s*"([^":]+):([^"]+)"\s?""")
        private val VERSION_REF_ATTR = Regex("""version\.ref\s*=\s*"([^"]+)"\s?""")

        fun parse(file: File): TomlCatalog = parse(file.readLines())

        fun parse(lines: List<String>): TomlCatalog {
            val versionEntries = LinkedHashMap<String, VersionEntry>()
            val coordinatesByVersionKey = HashMap<String, Coordinate>()

            var section = ""

            lines.forEachIndexed { index, rawLine ->
                val trimmed = rawLine.trim()
                val headerMatch = SECTION_HEADER.matchEntire(trimmed)
                if (headerMatch != null) {
                    section = headerMatch.groupValues[1]
                    return@forEachIndexed
                }

                when (section) {
                    "versions" -> {
                        VERSION_LINE.matchEntire(trimmed)?.let { m ->
                            val (key, value) = m.destructured
                            versionEntries[key] = VersionEntry(key, value, index)
                        }
                    }

                    "libraries" -> {
                        val moduleMatch = MODULE_ATTR.find(rawLine)
                        val refMatch = VERSION_REF_ATTR.find(rawLine)
                        if (moduleMatch != null && refMatch != null) {
                            val (group, artifact) = moduleMatch.destructured
                            val versionKey = refMatch.groupValues[1]
                            coordinatesByVersionKey.putIfAbsent(versionKey, Coordinate(group, artifact))
                        }
                    }
                }
            }

            return TomlCatalog(versionEntries, coordinatesByVersionKey)
        }

        fun replaceQuotedValue(line: String, oldValue: String, newValue: String): String =
            line.replaceFirst("\"$oldValue\"", "\"$newValue\"")
    }
}