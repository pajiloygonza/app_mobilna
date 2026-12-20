package com.studenttaskmanager.view.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.FormatStyle

private val displayFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

/** Дата из модели (`yyyy-MM-dd`) в виде для пользователя; null — даты нет. */
fun formatIsoDate(iso: String?): String? {
    if (iso.isNullOrBlank()) return null
    return parseIsoDate(iso)?.format(displayFormat) ?: iso
}

fun formatDate(date: LocalDate): String = date.format(displayFormat)

fun parseIsoDate(iso: String?): LocalDate? = try {
    iso?.let(LocalDate::parse)
} catch (_: DateTimeParseException) {
    null
}
