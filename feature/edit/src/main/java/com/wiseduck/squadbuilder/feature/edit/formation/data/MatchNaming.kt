package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.MatchInfo
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun matchTitle(teamName: String, info: MatchInfo?): String {
    val opponent = info?.opponent?.trim()?.takeIf { it.isNotEmpty() } ?: return teamName
    return "$teamName vs $opponent"
}

/** 입력값 정리: 공백만 있는 값은 비우고, 셋 다 비면 null. */
fun MatchInfo.normalized(): MatchInfo? =
    copy(place = place?.trim()?.takeIf { it.isNotEmpty() }, opponent = opponent?.trim()?.takeIf { it.isNotEmpty() })
        .takeUnless { it.isEmpty }

/**
 * 보드 경기 정보 줄: "12.20 (일) 08:00 · 탄천 풋살장".
 * 상대 팀은 상단 제목에 있어서 넣지 않는다. 날짜와 장소가 모두 없으면 null.
 */
fun matchBarLabel(
    info: MatchInfo?,
    zone: ZoneId = ZoneId.systemDefault(),
    locale: java.util.Locale = java.util.Locale.getDefault(),
): String? {
    if (info == null) return null
    val date = info.matchAtMillis?.let {
        DateTimeFormatter.ofPattern("M.dd (E) HH:mm", locale).format(Instant.ofEpochMilli(it).atZone(zone))
    }
    val place = info.place?.trim()?.takeIf { it.isNotEmpty() }
    return listOfNotNull(date, place).joinToString(" · ").ifEmpty { null }
}
