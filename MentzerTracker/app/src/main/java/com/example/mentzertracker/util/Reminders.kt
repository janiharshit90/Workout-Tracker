package com.example.mentzertracker.util

import com.example.mentzertracker.data.SetWithExercise

/** A workout template as the reminder sees it. */
data class ReadyTemplate(val name: String, val exerciseIds: Set<Long>)

private const val DAY_MS = 86_400_000L

private fun daysBetween(fromDay: Long, toDay: Long): Int = ((startOfDay(toDay) - startOfDay(fromDay)) / DAY_MS).toInt()

/**
 * What to tell you at reminder time, or null for "say nothing": only when your last workout was at
 * least [recoveryDays] ago (so on a 3-day recovery the nudge lands on day 3). If a workout is ready,
 * it names the one you've gone longest without; otherwise it's a general "ready to train?".
 */
fun readyReminderText(
    history: List<SetWithExercise>,
    templates: List<ReadyTemplate>,
    recoveryDays: Int,
    now: Long
): String? {
    val working = history.filter { !it.isWarmup }
    val lastWorkout = working.maxOfOrNull { it.sessionDate } ?: return null
    val sinceAny = daysBetween(lastWorkout, now)
    if (sinceAny < recoveryDays) return null

    val lastByExercise = working.groupBy { it.exerciseId }.mapValues { (_, l) -> l.maxOf { it.sessionDate } }
    data class Candidate(val name: String, val lastTrained: Long)
    val candidates = templates.filter { it.exerciseIds.isNotEmpty() }.map { t ->
        Candidate(t.name, t.exerciseIds.mapNotNull { lastByExercise[it] }.maxOrNull() ?: 0L)
    }.filter { it.lastTrained == 0L || daysBetween(it.lastTrained, now) >= recoveryDays }

    val pick = candidates.minByOrNull { it.lastTrained }
        ?: return "It's been $sinceAny days since your last workout \u2014 ready to train?"
    return if (pick.lastTrained == 0L) "${pick.name} is ready \u2014 you haven't done it yet."
    else "${pick.name} is ready \u2014 ${daysBetween(pick.lastTrained, now)} days since you last trained it."
}

/** Stop nagging: after this many unanswered reminders in a row, stay quiet until you train again. */
const val MAX_UNANSWERED_REMINDERS = 3

/** Backup nudge: 3+ sessions logged, and no backup in the last 30 days (or never), and not snoozed. */
fun backupDue(sessionCount: Int, lastBackupAt: Long, snoozedUntil: Long, now: Long): Boolean =
    sessionCount >= 3 && now >= snoozedUntil && (lastBackupAt == 0L || now - lastBackupAt > 30 * DAY_MS)
