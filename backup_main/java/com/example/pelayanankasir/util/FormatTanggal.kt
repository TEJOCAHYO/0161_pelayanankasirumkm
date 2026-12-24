package com.example.pelayanankasir.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatTanggal {
    private val isoFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val indoFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID"))

    fun todayIso(): String = LocalDate.now().format(isoFormatter)

    fun daysAgoIso(days: Long): String = LocalDate.now().minusDays(days).format(isoFormatter)

    fun firstDayOfMonthIso(): String = LocalDate.now().withDayOfMonth(1).format(isoFormatter)

    fun formatIndo(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            val clean = isoDate.take(10)
            LocalDate.parse(clean, isoFormatter).format(indoFormatter)
        } catch (_: Exception) {
            isoDate
        }
    }
}