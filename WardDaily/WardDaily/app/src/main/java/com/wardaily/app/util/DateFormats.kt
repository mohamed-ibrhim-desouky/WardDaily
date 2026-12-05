package com.wardaily.app.util

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

object DateFormats {
    private val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val gregorianFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", Locale("ar"))

    /** Umm al-Qura calendar. May differ by a day from local moon sighting. */
    fun hijri(date: LocalDate): String = try {
        val h = HijrahDate.from(date)
        val day = h.get(ChronoField.DAY_OF_MONTH)
        val month = hijriMonths[h.get(ChronoField.MONTH_OF_YEAR) - 1]
        val year = h.get(ChronoField.YEAR)
        "$day $month $year هـ"
    } catch (e: Exception) {
        ""
    }

    fun gregorian(date: LocalDate): String = date.format(gregorianFormatter)
}
