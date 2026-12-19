package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.component.kit.EmptyKitSlot
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf

/** 칩 전체 크기. 드래그 경계 계산에서도 같은 값을 쓴다. */
val PlayerChipWidth = 64.dp
val PlayerChipHeight = 64.dp

private val ShirtSize = 40.dp
private const val QUARTER_COUNT = 4

// 이름표: 잔디 줄무늬가 어떤 색이어도 이름이 읽히도록 반투명 검정 바탕
private val NameTagBackground = Color.Black.copy(alpha = 0.55f)
private val NameTagShape = RoundedCornerShape(4.dp)

// 출전 막대: 채운 칸 = 출전한 쿼터. 빈 칸은 흰색 22%라 색 없이도 채움/비움이 구분된다
private val QuarterOn = SquadColorTokens.AccentText
private val QuarterOff = Color.White.copy(alpha = 0.22f)

/**
 * 피치 위 선수 칩 = 셔츠 + 이름표 + 출전 막대.
 *
 * 포지션 글자는 피치 위 위치가 이미 말해 주므로 표시하지 않는다. 빈 자리에서만 어느 자리인지 알 수 있게
 * 포지션을 이름표에 쓴다.
 *
 * @param number 등번호. 비어 있으면 빈 자리(EmptyKitSlot)로 그린다.
 * @param playedQuarters 이번 경기에서 출전한 쿼터 번호(1~4).
 */
@Composable
fun PlayerChip(
    position: String,
    number: String?,
    name: String,
    modifier: Modifier = Modifier,
    isEmpty: Boolean = number.isNullOrBlank(),
    playedQuarters: ImmutableSet<Int> = persistentSetOf(),
    kitColor: Color? = null,
) {
    val isGoalkeeper = position == "GK"

    Column(
        modifier = modifier
            .size(width = PlayerChipWidth, height = PlayerChipHeight)
            .semantics {
                contentDescription = if (isEmpty) {
                    "$position 빈 자리"
                } else {
                    "$number 번 $name, ${playedQuarters.size}쿼터 출전"
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isEmpty) {
            EmptyKitSlot(modifier = Modifier.size(ShirtSize))
        } else {
            KitShirt(
                number = number,
                isGoalkeeper = isGoalkeeper,
                kitColor = kitColor ?: if (isGoalkeeper) SquadColorTokens.KitGk else SquadColorTokens.KitField,
                modifier = Modifier.size(ShirtSize),
            )
        }

        Spacer(modifier = Modifier.height(1.dp))

        Text(
            text = if (isEmpty) position else name,
            modifier = Modifier
                .background(NameTagBackground, NameTagShape)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            color = if (isEmpty) Color.White.copy(alpha = 0.7f) else Color.White,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (!isEmpty) {
            Spacer(modifier = Modifier.height(3.dp))
            QuarterBars(playedQuarters = playedQuarters)
        }
    }
}

@Composable
private fun QuarterBars(playedQuarters: ImmutableSet<Int>) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (quarter in 1..QUARTER_COUNT) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(3.dp)
                    .background(if (quarter in playedQuarters) QuarterOn else QuarterOff),
            )
        }
    }
}

@ComponentPreview
@Composable
private fun PlayerChipPreview() {
    SquadBuilderTheme {
        Row(
            modifier = Modifier
                .background(SquadColorTokens.PitchGrassA)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PlayerChip(position = "ST", number = "9", name = "한유찬", playedQuarters = persistentSetOf(1, 3))
            PlayerChip(position = "CM", number = "10", name = "장건우", playedQuarters = persistentSetOf(1, 2, 3))
            PlayerChip(position = "GK", number = "1", name = "박서준", playedQuarters = persistentSetOf(1, 2, 3, 4))
            PlayerChip(position = "LW", number = null, name = "Player")
        }
    }
}
