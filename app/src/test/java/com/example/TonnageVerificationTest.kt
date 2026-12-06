package com.example

import com.example.data.ExerciseLibrarySeed
import com.example.data.JsonCodec
import com.example.data.Plan12WeekSeed
import com.example.engine.TonnageCalculator
import com.example.model.PersonalRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TonnageVerificationTest {

    @Test
    fun verifyExact12WeekTonnageAndSessionCounts() {
        val sessions = Plan12WeekSeed.all36Sessions()
        assertEquals("Must have exactly 36 sessions", 36, sessions.size)

        val expectedWeeklyKg = mapOf(
            1 to 17072.0,
            2 to 19576.0,
            3 to 21392.0,
            4 to 23024.0,
            5 to 20944.0,
            6 to 23464.0,
            7 to 24176.0,
            8 to 11840.0,
            9 to 20224.0,
            10 to 22992.0,
            11 to 23696.0,
            12 to 10544.0
        )

        var grandTotal = 0.0
        expectedWeeklyKg.forEach { (week, expected) ->
            val wkTotal = sessions
                .filter { it.weekNumber == week }
                .sumOf { TonnageCalculator.calculateSession(it).plannedTonnageKg }
            assertEquals("Week T$week tonnage mismatch", expected, wkTotal, 0.01)
            grandTotal += wkTotal
        }

        assertEquals("Grand total 12-week tonnage must be 238,944 kg", 238944.0, grandTotal, 0.01)

        // Verify T12 Pt exact C block values (8 Chin-ups, 12 Deficit Push-ups, 10 Hollow Pullover)
        val t12Pt = sessions.first { it.id == "T12_PT" }
        val blockC = t12Pt.blocks.first { it.code == "C" }
        assertEquals(8, blockC.exercises[0].reps)
        assertEquals(12, blockC.exercises[1].reps)
        assertEquals(10, blockC.exercises[2].reps)
    }

    @Test
    fun verifyExerciseLibraryHasAtLeast50Exercises() {
        val exercises = ExerciseLibrarySeed.allExercises()
        assertTrue("Expected >= 50 exercises, got ${exercises.size}", exercises.size >= 50)
    }
}
