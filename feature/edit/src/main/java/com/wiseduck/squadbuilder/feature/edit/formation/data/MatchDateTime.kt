package com.wiseduck.squadbuilder.feature.edit.formation.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

private const val HOURS_PER_PERIOD = 12
private const val DAYS_PER_WEEK = 7
private const val MINUTES_PER_HOUR = 60
private const val MINUTE_STEP = 5

enum class QuickMatchDay { ThisSaturday, ThisSunday, NextSaturday, NextSunday }

fun quickMatchDays(today: LocalDate): List<Pair<QuickMatchDay, LocalDate>> {
    val saturday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
    val sunday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
    return if (today.dayOfWeek == DayOfWeek.SUNDAY) {
        listOf(
            QuickMatchDay.ThisSunday to sunday,
            QuickMatchDay.NextSaturday to saturday,
            QuickMatchDay.NextSunday to sunday.plusWeeks(1),
        )
    } else {
        listOf(
            QuickMatchDay.ThisSaturday to saturday,
            QuickMatchDay.ThisSunday to sunday,
            QuickMatchDay.NextSaturday to saturday.plusWeeks(1),
        )
    }
}

fun YearMonth.sundayFirstWeeks(): List<List<LocalDate?>> {
    val leadingBlanks = atDay(1).dayOfWeek.value % DAYS_PER_WEEK
    val cells = List(leadingBlanks) { null } + (1..lengthOfMonth()).map { atDay(it) }
    return cells.chunked(DAYS_PER_WEEK).map { week -> week + List(DAYS_PER_WEEK - week.size) { null } }
}

val LocalTime.isAfternoon: Boolean get() = hour >= HOURS_PER_PERIOD

val LocalTime.hourOfPeriod: Int get() = (hour % HOURS_PER_PERIOD).let { if (it == 0) HOURS_PER_PERIOD else it }

fun LocalTime.withAfternoon(isAfternoon: Boolean): LocalTime =
    withHour(hour % HOURS_PER_PERIOD + if (isAfternoon) HOURS_PER_PERIOD else 0)

fun LocalTime.withHourOfPeriod(hourOfPeriod: Int): LocalTime =
    withHour(hourOfPeriod % HOURS_PER_PERIOD + if (isAfternoon) HOURS_PER_PERIOD else 0)

fun minuteOptions(currentMinute: Int): List<Int> =
    ((0 until MINUTES_PER_HOUR step MINUTE_STEP) + currentMinute).distinct().sorted()
