package com.wardaily.app.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class HistoryStats(
    val bestStreak: Int,
    val currentStreak: Int,
    val weekAveragePercent: Int,
    val monthAveragePercent: Int,
    val weekCompleteDays: Int,
    val monthCompleteDays: Int,
    val daysTracked: Int
) {
    companion object {
        val EMPTY = HistoryStats(0, 0, 0, 0, 0, 0, 0)
    }
}

/**
 * Pure statistics logic.
 *
 * - A day is "complete" when every task is done.
 * - Streak = consecutive calendar days that are complete. A day with no record breaks it.
 *   Today does not break the current streak while it is still in progress.
 * - Week = last 7 days, Month = last 30 days (both include today). Days after the first tracked day
 *   that have no record count as 0 %. Days before the first record are ignored.
 */
object StatsCalculator {

    fun compute(
        trackedDates: Set<LocalDate>,
        completedCounts: Map<LocalDate, Int>,
        totalTasks: Int,
        today: LocalDate
    ): HistoryStats {
        if (trackedDates.isEmpty() || totalTasks <= 0) return HistoryStats.EMPTY

        fun percentOf(d: LocalDate): Int {
            if (d !in trackedDates) return 0
            val c = completedCounts[d] ?: 0
            return minOf(100, c * 100 / totalTasks)
        }

        fun isComplete(d: LocalDate) = d in trackedDates && (completedCounts[d] ?: 0) >= totalTasks

        val complete = trackedDates.filter(::isComplete).sorted()

        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in complete) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            if (run > best) best = run
            prev = d
        }

        var current = 0
        var cursor = if (isComplete(today)) today else today.minusDays(1)
        while (isComplete(cursor)) {
            current++
            cursor = cursor.minusDays(1)
        }

        val first = trackedDates.min()

        fun window(days: Int): Pair<Int, Int> {
            val start = maxOf(today.minusDays(days - 1L), first)
            if (start.isAfter(today)) return 0 to 0
            val n = (ChronoUnit.DAYS.between(start, today) + 1).toInt()
            var sum = 0
            var full = 0
            for (i in 0 until n) {
                val d = start.plusDays(i.toLong())
                sum += percentOf(d)
                if (isComplete(d)) full++
            }
            return (sum / n) to full
        }

        val (weekAvg, weekFull) = window(7)
        val (monthAvg, monthFull) = window(30)

        return HistoryStats(best, current, weekAvg, monthAvg, weekFull, monthFull, trackedDates.size)
    }
}
