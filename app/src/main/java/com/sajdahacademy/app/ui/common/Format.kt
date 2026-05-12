package com.sajdahacademy.app.ui.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/* Date/time formatting shared across screens. Supabase returns ISO-8601
   strings (timestamptz → "2026-05-08T17:00:00+00:00", date → "2026-05-08").
   We render in the device's local zone. Bengali numerals are NOT applied
   here — Material renders Latin digits fine and mixing scripts in dates
   gets messy; the surrounding labels carry the Bengali. */

private val DATE_FMT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
private val DATETIME_FMT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH)
private val DAY_FMT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)

fun formatIsoDate(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return runCatching {
        // Accept both "2026-05-08" and full timestamps.
        val date = if (iso.length <= 10) LocalDate.parse(iso)
        else Instant.parse(normalizeIso(iso)).atZone(ZoneId.systemDefault()).toLocalDate()
        date.format(DATE_FMT)
    }.getOrDefault(iso)
}

fun formatIsoDateTime(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return runCatching {
        Instant.parse(normalizeIso(iso)).atZone(ZoneId.systemDefault()).format(DATETIME_FMT)
    }.getOrDefault(iso)
}

fun isoDayOfWeek(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return runCatching {
        val date = if (iso.length <= 10) LocalDate.parse(iso)
        else Instant.parse(normalizeIso(iso)).atZone(ZoneId.systemDefault()).toLocalDate()
        date.format(DAY_FMT)
    }.getOrDefault("")
}

/* Postgres sometimes serializes timestamptz with a "+00" offset (no
   minutes) which Instant.parse() rejects — pad it to "+00:00". Also
   handles a bare " " separator instead of "T". */
private fun normalizeIso(iso: String): String {
    var s = iso.trim().replace(' ', 'T')
    s = Regex("([+-]\\d{2})$").replace(s) { "${it.value}:00" }
    return s
}
