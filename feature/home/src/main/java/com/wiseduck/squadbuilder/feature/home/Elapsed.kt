package com.wiseduck.squadbuilder.feature.home

/** "이어서 짜기" 카드의 수정 시각 표시 단위. */
sealed interface Elapsed {
    data object JustNow : Elapsed
    data class Minutes(val value: Long) : Elapsed
    data class Hours(val value: Long) : Elapsed
    data class Days(val value: Long) : Elapsed
}

fun elapsedSince(thenMillis: Long, nowMillis: Long): Elapsed {
    val minutes = ((nowMillis - thenMillis).coerceAtLeast(0)) / 60_000
    return when {
        minutes < 1 -> Elapsed.JustNow
        minutes < 60 -> Elapsed.Minutes(minutes)
        minutes < 60 * 24 -> Elapsed.Hours(minutes / 60)
        else -> Elapsed.Days(minutes / (60 * 24))
    }
}
