package com.wardaily.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StatsCalculatorTest {
    private val today = LocalDate.of(2026, 12, 4)
    private fun d(offset: Int) = today.minusDays(offset.toLong())

    @Test
    fun emptyHistoryGivesZeros() {
        assertEquals(HistoryStats.EMPTY, StatsCalculator.compute(emptySet(), emptyMap(), 6, today))
    }

    @Test
    fun bestStreakCountsConsecutiveCompleteDays() {
        val tracked = (0..9).map(::d).toSet()
        val counts = mapOf(
            d(9) to 6, d(8) to 6, d(7) to 6, d(6) to 6, // streak of 4
            d(5) to 3,                                  // partial day breaks it
            d(4) to 6, d(3) to 6, d(2) to 6,            // streak of 3
            d(0) to 2                                   // today in progress
        )
        val stats = StatsCalculator.compute(tracked, counts, 6, today)
        assertEquals(4, stats.bestStreak)
        assertEquals(0, stats.currentStreak) // yesterday (d1) has 0 completed
    }

    @Test
    fun currentStreakIgnoresUnfinishedToday() {
        val tracked = (0..3).map(::d).toSet()
        val counts = mapOf(d(1) to 6, d(2) to 6, d(3) to 6, d(0) to 1)
        assertEquals(3, StatsCalculator.compute(tracked, counts, 6, today).currentStreak)
    }

    @Test
    fun currentStreakIncludesCompleteToday() {
        val tracked = (0..2).map(::d).toSet()
        val counts = mapOf(d(0) to 6, d(1) to 6, d(2) to 6)
        assertEquals(3, StatsCalculator.compute(tracked, counts, 6, today).currentStreak)
    }

    @Test
    fun missingDayBreaksStreak() {
        val tracked = setOf(d(0), d(1), d(3)) // d(2) has no record
        val counts = mapOf(d(0) to 6, d(1) to 6, d(3) to 6)
        val stats = StatsCalculator.compute(tracked, counts, 6, today)
        assertEquals(2, stats.bestStreak)
    }

    @Test
    fun weekAverageOnlyCoversDaysSinceFirstRecord() {
        val tracked = setOf(d(1), d(0))
        val counts = mapOf(d(1) to 6, d(0) to 3)
        val stats = StatsCalculator.compute(tracked, counts, 6, today)
        assertEquals(75, stats.weekAveragePercent)
        assertEquals(1, stats.weekCompleteDays)
    }

    @Test
    fun untrackedDayInsideWindowCountsAsZero() {
        val tracked = setOf(d(2), d(0)) // d(1) never opened the app
        val counts = mapOf(d(2) to 6, d(0) to 6)
        val stats = StatsCalculator.compute(tracked, counts, 6, today)
        assertEquals(66, stats.weekAveragePercent) // (100 + 0 + 100) / 3
    }
}
