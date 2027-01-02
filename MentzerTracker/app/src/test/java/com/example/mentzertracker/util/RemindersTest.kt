package com.example.mentzertracker.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class RemindersTest {
    private fun day(d: Int): Long = Calendar.getInstance().apply { clear(); set(2027, Calendar.JANUARY, d, 12, 0, 0) }.timeInMillis

    private val push = ReadyTemplate("Push", setOf(1L, 2L))
    private val pull = ReadyTemplate("Pull", setOf(3L, 4L))

    @Test fun nothingBeforeRecoveryIsUp() {
        val h = listOf(testSet(exerciseId = 1, date = day(5), weight = 100f, reps = 8))
        assertNull(readyReminderText(h, listOf(push, pull), 3, day(7)))
    }

    @Test fun landsOnTheThirdDay() {
        val h = listOf(testSet(exerciseId = 1, date = day(5), weight = 100f, reps = 8))
        val text = readyReminderText(h, listOf(push, pull), 3, day(8))
        // Push was trained 3 days ago (ready), Pull never (ready, and gone longest without) -> Pull first.
        assertTrue(text!!.startsWith("Pull is ready"))
    }

    @Test fun picksTheWorkoutGoneLongestWithout() {
        val h = listOf(
            testSet(exerciseId = 1, date = day(1), weight = 100f, reps = 8),
            testSet(exerciseId = 3, date = day(4), weight = 100f, reps = 8)
        )
        val text = readyReminderText(h, listOf(push, pull), 3, day(8))!!
        assertTrue(text, text.startsWith("Push is ready"))
        assertTrue(text, text.contains("7 days"))
    }

    @Test fun fallsBackToGeneralNudgeWithoutTemplates() {
        val h = listOf(testSet(exerciseId = 1, date = day(1), weight = 100f, reps = 8))
        assertTrue(readyReminderText(h, emptyList(), 3, day(6))!!.contains("5 days since your last workout"))
    }

    @Test fun warmUpsDoNotCountAsTraining() {
        val h = listOf(
            testSet(exerciseId = 1, date = day(1), weight = 100f, reps = 8),
            testSet(exerciseId = 1, date = day(6), weight = 45f, reps = 10, warmup = true)
        )
        assertEquals(true, readyReminderText(h, emptyList(), 3, day(7))!!.contains("6 days"))
    }

    @Test fun silentWithNoHistory() {
        assertNull(readyReminderText(emptyList(), listOf(push), 3, day(8)))
    }

    @Test fun backupNudgeRules() {
        val now = day(20)
        val week = 7L * 86_400_000L
        assertFalse(backupDue(2, 0L, 0L, now))                    // too little to lose yet
        assertTrue(backupDue(5, 0L, 0L, now))                     // never backed up
        assertFalse(backupDue(5, now - 5 * 86_400_000L, 0L, now)) // backed up recently
        assertTrue(backupDue(5, now - 40 * 86_400_000L, 0L, now)) // stale backup
        assertFalse(backupDue(5, 0L, now + week, now))            // snoozed
    }
}
