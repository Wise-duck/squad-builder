package com.wiseduck.squadbuilder.core.ui.team

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

// 팀 유니폼 색 대체값 (squad-design 토큰 color.kit.team). 흰 셔츠만 글자를 어둡게 한다.
private val TeamKitColors = listOf(
    SquadColorTokens.KitTeam1 to Color.White,
    SquadColorTokens.KitTeam2 to Color(0xFF111111),
    SquadColorTokens.KitTeam3 to Color.White,
    SquadColorTokens.KitTeam4 to Color.White,
)

/**
 * 팀을 나타내는 유니폼 아이콘(팀 이니셜 + 팀별 고정 색). 홈 목록과 팀 상세가 같은 모양을 써서
 * 어느 화면에서든 같은 팀으로 알아볼 수 있다.
 */
@Composable
fun TeamKitIcon(
    teamId: Int,
    teamName: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val (kitColor, numberColor) = TeamKitColors[teamKitIndex(teamId, TeamKitColors.size)]
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.27f))
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        KitShirt(
            number = teamInitials(teamName),
            kitColor = kitColor,
            numberColor = numberColor,
            modifier = Modifier.size(size * 0.72f),
        )
    }
}

/**
 * 팀 유니폼 색이 서버에 생기기 전까지 팀 id로 고정 배정하는 색 번호(0 ~ paletteSize-1).
 * 같은 팀은 항상 같은 색이라, 팀이 여러 개여도 아이콘만 보고 구분할 수 있다.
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
