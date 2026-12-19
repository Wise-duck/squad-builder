package com.wiseduck.squadbuilder.feature.home

/**
 * 팀 유니폼 색이 서버에 생기기 전까지 팀 id로 고정 배정하는 색 번호(0~3).
 * 같은 팀은 항상 같은 색이라, 팀이 3개여도 아이콘만 보고 구분할 수 있다.
 */
fun teamKitIndex(teamId: Int, paletteSize: Int = 4): Int = Math.floorMod(teamId, paletteSize)

/**
 * 유니폼 아이콘에 넣을 팀 이니셜. "FC 서울" → "서", "Bianco United" → "BU", "a1" → "A1".
 * 앞의 FC/SC 같은 접두어는 거의 모든 팀에 붙어 있어 구분에 도움이 안 되므로 뺀다.
 */
fun teamInitials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val meaningful = words.filterNot { it.uppercase() in CLUB_PREFIXES }.ifEmpty { words }
    val first = meaningful.firstOrNull() ?: return "?"
    return if (first.first().isLatinLetterOrDigit()) {
        val initials = if (meaningful.size >= 2) {
            meaningful.take(2).map { it.first() }.joinToString("")
        } else {
            first.take(2)
        }
        initials.uppercase()
    } else {
        first.first().toString()
    }
}

private fun Char.isLatinLetterOrDigit() = this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'

private val CLUB_PREFIXES = setOf("FC", "SC", "AFC", "CF")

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
