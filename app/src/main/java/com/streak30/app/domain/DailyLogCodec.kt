package com.streak30.app.domain

import java.time.LocalDate

/**
 * Lightweight, dependency-free serializer for storing [DailyLog] entries in DataStore Preferences.
 * Format: one entry per line: "YYYY-MM-DD|<bitmask>|<weightOrEmpty>"
 */
object DailyLogCodec {
    fun encode(logs: Map<LocalDate, DailyLog>): String {
        return logs.values
            .sortedBy { it.date }
            .joinToString(separator = "\n") { log ->
                val mask = log.completedTasks.fold(0) { acc, task -> acc or task.bitMask }
                val weightStr = log.weightKg?.let { String.format(java.util.Locale.US, "%.2f", it) }.orEmpty()
                "${log.date}|$mask|$weightStr"
            }
    }

    fun decode(raw: String?): Map<LocalDate, DailyLog> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = linkedMapOf<LocalDate, DailyLog>()
        raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { line ->
                val parts = line.split('|')
                if (parts.size >= 2) {
                    val date = runCatching { LocalDate.parse(parts[0]) }.getOrNull() ?: return@forEach
                    val mask = parts[1].toIntOrNull() ?: 0
                    val weight = parts.getOrNull(2)?.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                    val tasks = DailyTask.entries.filter { (mask and it.bitMask) != 0 }.toSet()
                    result[date] = DailyLog(
                        date = date,
                        completedTasks = tasks,
                        weightKg = weight
                    )
                }
            }
        return result
    }
}
