package com.chronosflow.app

import com.chronosflow.app.model.ChronosState
import com.chronosflow.app.model.RoutineBlock
import com.chronosflow.app.model.RoutineTemplates
import com.chronosflow.app.model.classifyRoutineBlock
import com.chronosflow.app.model.computeProductivityScore
import com.chronosflow.app.model.formatTime12Hour
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChronosLogicTest {

    @Test
    fun testRoutineBlockClassification() {
        assertEquals(RoutineBlock.MORNING, classifyRoutineBlock("06:30"))
        assertEquals(RoutineBlock.AFTERNOON, classifyRoutineBlock("14:00"))
        assertEquals(RoutineBlock.EVENING, classifyRoutineBlock("18:15"))
        assertEquals(RoutineBlock.NIGHT, classifyRoutineBlock("22:00"))
    }

    @Test
    fun testTimeFormatting() {
        assertEquals("6:30 AM", formatTime12Hour("06:30"))
        assertEquals("12:00 PM", formatTime12Hour("12:00"))
        assertEquals("9:15 PM", formatTime12Hour("21:15"))
    }

    @Test
    fun testProductivityScoreBounds() {
        val full = computeProductivityScore(5, 5, 5, 5, 90)
        assertEquals(100, full)
        val zero = computeProductivityScore(0, 5, 0, 5, 0)
        assertEquals(0, zero)
    }

    @Test
    fun testSerializationRoundTrip() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val original = RoutineTemplates.defaultState()
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<ChronosState>(encoded)
        assertEquals(original.tasks.size, decoded.tasks.size)
        assertTrue(decoded.habits.isNotEmpty())
    }
}
