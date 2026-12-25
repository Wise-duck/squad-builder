package com.wiseduck.squadbuilder.feature.home.notice

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val NoticeDateFormat = DateTimeFormatter.ofPattern("yyyy.MM.dd")

internal fun noticeDateLabel(
    date: String,
    today: LocalDate,
    sameYearPattern: String,
    otherYearPattern: String,
    locale: Locale,
): String = try {
    val parsed = LocalDate.parse(date, NoticeDateFormat)
    val pattern = if (parsed.year == today.year) sameYearPattern else otherYearPattern
    DateTimeFormatter.ofPattern(pattern, locale).format(parsed)
} catch (_: DateTimeParseException) {
    date
}
