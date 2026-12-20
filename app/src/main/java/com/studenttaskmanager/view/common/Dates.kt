package com.studenttaskmanager.view.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Interfejs jest po polsku, więc i daty: „12 gru 2026”, „20 grudnia”. */
private val polish = Locale.forLanguageTag("pl-PL")
private val shortDate = DateTimeFormatter.ofPattern("d MMM yyyy", polish)
private val dayMonth = DateTimeFormatter.ofPattern("d MMMM", polish)

/** Instant z API (ISO-8601) → „12 gru 2026”; null, gdy brak lub zły format. */
fun formatInstantDate(iso: String?, zone: ZoneId = ZoneId.systemDefault()): String? {
    val instant = parseInstant(iso) ?: return null
    return shortDate.format(instant.atZone(zone)).removeSuffix(".").replace(". ", " ")
}

fun formatDayMonth(date: LocalDate): String = dayMonth.format(date)

fun parseInstant(iso: String?): Instant? = try {
    iso?.let(Instant::parse)
} catch (_: DateTimeParseException) {
    null
}
