package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

/**
 * 라인업에 붙는 경기 일정. 모두 선택 입력이라 비어 있을 수 있다.
 * [matchAtMillis]는 epoch millis(UTC 기준 시각)라 표시할 때 기기 시간대로 바꾼다.
 */
@Immutable
data class MatchInfo(
    val matchAtMillis: Long? = null,
    val place: String? = null,
    val opponent: String? = null,
) {
    val isEmpty: Boolean get() = matchAtMillis == null && place.isNullOrBlank() && opponent.isNullOrBlank()
}
