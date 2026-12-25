package com.wiseduck.squadbuilder.feature.edit.formation.data

import com.wiseduck.squadbuilder.core.model.MatchInfo
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val NameDate = DateTimeFormatter.ofPattern("MM/dd")

/**
 * 경기 정보로 만든 라인업 이름 제안. 이름 칸의 힌트로 보여주고, 비워 둔 채 저장하면 이 이름을 쓴다.
 * - 날짜 + 상대: "12/20 vs 강남 유나이티드"
 * - 상대만: "vs 강남 유나이티드"
 * - 상대가 없으면 제안하지 않는다(날짜만으로는 라인업을 구분하기 어렵다).
 */
fun suggestLineupName(info: MatchInfo?, zone: ZoneId = ZoneId.systemDefault()): String? {
    val opponent = info?.opponent?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val date = info.matchAtMillis?.let { NameDate.format(Instant.ofEpochMilli(it).atZone(zone)) }
    return if (date != null) "$date vs $opponent" else "vs $opponent"
}

/** 입력값 정리: 공백만 있는 값은 비우고, 셋 다 비면 null. */
fun MatchInfo.normalized(): MatchInfo? =
    copy(place = place?.trim()?.takeIf { it.isNotEmpty() }, opponent = opponent?.trim()?.takeIf { it.isNotEmpty() })
        .takeUnless { it.isEmpty }

/**
 * 보드 경기 정보 줄: "12.20 (일) 08:00 · 탄천 풋살장".
 * 상대 팀은 보통 라인업 이름(상단 제목)에 들어가 있어서, 날짜·장소가 모두 없을 때만 대신 보여준다.
 * 아무것도 없으면 null.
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
    val opponent = info.opponent?.trim()?.takeIf { it.isNotEmpty() }?.let { "vs $it" }
    return listOfNotNull(date, place).ifEmpty { listOfNotNull(opponent) }.joinToString(" · ").ifEmpty { null }
}
