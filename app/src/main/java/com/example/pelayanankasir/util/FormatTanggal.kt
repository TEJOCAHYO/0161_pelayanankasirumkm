package com.example.pelayanankasir.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatTanggal {
    private val isoFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val indoFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID"))

