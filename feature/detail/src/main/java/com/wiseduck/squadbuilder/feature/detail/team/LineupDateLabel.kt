package com.wiseduck.squadbuilder.feature.detail.team

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val ThisYear = DateTimeFormatter.ofPattern("M.dd")
private val OtherYear = DateTimeFormatter.ofPattern("yyyy.MM.dd")

fun LineupCard.dateLabel(today: LocalDate, zone: ZoneId = ZoneId.systemDefault()): String? {
    val date = matchAtMillis?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() } ?: return null
    return date.format(if (date.year == today.year) ThisYear else OtherYear)
}
