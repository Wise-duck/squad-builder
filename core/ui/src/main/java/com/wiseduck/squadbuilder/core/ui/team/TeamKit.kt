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

private val TeamKitNumberColor = Color(0xFF111111)

/**
 * 팀을 나타내는 유니폼 아이콘(흰 셔츠 + 팀 이니셜). 홈 목록과 팀 상세가 같은 모양을 써서
 * 어느 화면에서든 같은 팀으로 알아볼 수 있다.
 */
@Composable
fun TeamKitIcon(
    teamName: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.27f))
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        KitShirt(
            number = teamInitials(teamName),
            kitColor = SquadColorTokens.KitTeam2,
            numberColor = TeamKitNumberColor,
            modifier = Modifier.size(size * 0.72f),
        )
    }
}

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
