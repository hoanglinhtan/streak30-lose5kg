package com.streak30.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DailyLogCodecTest {

    @Test
    fun roundTripsLogsWithTasksAndOptionalWeights() {
        val d1 = LocalDate.of(2026, 12, 1)
        val d2 = LocalDate.of(2026, 12, 2)
        val original = mapOf(
            d1 to DailyLog(d1, setOf(DailyTask.DIET, DailyTask.WATER), 69.45),
            d2 to DailyLog(d2, DailyTask.entries.toSet(), null)
        )

        val encoded = DailyLogCodec.encode(original)
        val decoded = DailyLogCodec.decode(encoded)

        assertEquals(2, decoded.size)
        assertEquals(original[d1]!!.completedTasks, decoded[d1]!!.completedTasks)
        assertEquals(69.45, decoded[d1]!!.weightKg!!, 0.001)
        assertEquals(original[d2]!!.completedTasks, decoded[d2]!!.completedTasks)
        assertEquals(null, decoded[d2]!!.weightKg)
    }
}
