package com.wiseduck.squadbuilder.feature.home

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** 팀 행 오른쪽의 짧은 날짜 표시: 오늘 / 어제 / 12.12. */
sealed interface DateLabel {
    data object Today : DateLabel
    data object Yesterday : DateLabel
    data class MonthDay(val month: Int, val day: Int) : DateLabel
}

/**
 * 서버 날짜 문자열(ISO-8601 Instant 또는 yyyy-MM-dd…)을 기기 시간대 기준 짧은 표시로 바꾼다.
 * 읽을 수 없으면 null.
 */
fun shortDateLabel(raw: String, today: LocalDate, zone: ZoneId = ZoneId.systemDefault()): DateLabel? {
    val date = runCatching { Instant.parse(raw).atZone(zone).toLocalDate() }.getOrNull()
        ?: runCatching { LocalDate.parse(raw.take(10)) }.getOrNull()
        ?: return null
    return when (date) {
        today -> DateLabel.Today
        today.minusDays(1) -> DateLabel.Yesterday
        else -> DateLabel.MonthDay(date.monthValue, date.dayOfMonth)
    }
}
