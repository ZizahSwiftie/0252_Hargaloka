package com.example.hargaloka.util

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String =
    "Rp " + NumberFormat.getNumberInstance(Locale("in", "ID")).format(value)

private val bulan = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

// "2026-12-24 10:30:00" -> "24 Des 2026"
fun formatDate(raw: String?): String {
    if (raw.isNullOrBlank() || raw.length < 10) return "-"
    return try {
        val y = raw.substring(0, 4)
        val m = raw.substring(5, 7).toInt()
        val d = raw.substring(8, 10).toInt()
        "$d ${bulan[m - 1]} $y"
    } catch (e: Exception) {
        raw
    }
}
