package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadDimenTokens
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf

/** 칩 전체 크기. 드래그 경계 계산에서도 같은 값을 쓴다. */
val PlayerChipWidth = 62.dp
val PlayerChipHeight = 56.dp

private val ShirtSize = SquadDimenTokens.SizeChipShirt
private const val QUARTER_COUNT = 4

// 이름표: 잔디 줄무늬가 어떤 색이어도 이름이 읽히도록 반투명 검정 바탕
private val NameTagBackground = Color.Black.copy(alpha = 0.55f)
private val NameTagShape = RoundedCornerShape(4.dp)

// 교체 대기 표시: 셔츠 둘레 점선 + 좌우로 살짝 흔들기
private val PickOutlineColor = SquadColorTokens.AccentText
private val PickOutlineGap = 3.dp
private const val WOBBLE_DEGREES = 3f
private const val WOBBLE_HALF_PERIOD_MS = 600

// 드래그 중인 셔츠는 손가락 위로 들어 올린 것처럼 키우고 띄운다
private const val DRAG_SCALE = 1.15f
private val DragLift = 3.dp

// 출전 막대: 채운 칸 = 출전한 쿼터. 빈 칸은 흰색 22%라 색 없이도 채움/비움이 구분된다
private val QuarterOn = SquadColorTokens.ShareLabel
private val QuarterOff = Color.White.copy(alpha = 0.22f)

/**
 * 피치 위 선수 칩 = 셔츠 + 이름표 + 출전 막대.
 *
 * 포지션 글자는 피치 위 위치가 이미 말해 주므로 표시하지 않는다. 빈 자리에서만 어느 자리인지 알 수 있게
 * 포지션을 이름표에 쓴다.
 *
 * @param number 등번호. 비어 있으면 빈 자리(EmptyKitSlot)로 그린다.
 * @param playedQuarters 이번 경기에서 출전한 쿼터 번호(1~4).
 * @param isPickTarget 벤치 선수를 고른 상태. 바꿀 자리를 누르라는 뜻으로 셔츠가 점선 테두리와 함께 흔들린다.
 * @param isDragging 드래그 중. 셔츠를 키우고 위로 띄운다.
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
    isPickTarget: Boolean = false,
    isDragging: Boolean = false,
) {
    val isGoalkeeper = position == "GK"
    val shirtModifier = Modifier
        .size(ShirtSize)
        .pickTarget(isPickTarget)
        .lifted(isDragging)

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
            EmptyKitSlot(modifier = shirtModifier)
        } else {
            KitShirt(
                number = number,
                isGoalkeeper = isGoalkeeper,
                kitColor = kitColor ?: if (isGoalkeeper) SquadColorTokens.KitGk else SquadColorTokens.KitField,
                castShadow = true,
                modifier = shirtModifier,
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = if (isEmpty) position else name,
            modifier = Modifier
                .background(NameTagBackground, NameTagShape)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            color = if (isEmpty) Color.White.copy(alpha = 0.7f) else Color.White,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (!isEmpty) {
            Spacer(modifier = Modifier.height(2.dp))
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
                    .width(5.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (quarter in playedQuarters) QuarterOn else QuarterOff),
            )
        }
    }
}

private fun Modifier.pickTarget(enabled: Boolean): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "pick-wobble")
    val rotation by transition.animateFloat(
        initialValue = -WOBBLE_DEGREES,
        targetValue = WOBBLE_DEGREES,
        animationSpec = infiniteRepeatable(
            animation = tween(WOBBLE_HALF_PERIOD_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pick-rotation",
    )
    this
        .drawWithContent {
            drawContent()
            val dash = 3.dp.toPx()
            drawCircle(
                color = PickOutlineColor,
                radius = size.minDimension / 2 + PickOutlineGap.toPx(),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                ),
            )
        }
        .graphicsLayer { rotationZ = rotation }
}

private fun Modifier.lifted(enabled: Boolean): Modifier = composed {
    val progress by animateFloatAsState(
        targetValue = if (enabled) 1f else 0f,
        animationSpec = tween(150),
        label = "drag-lift",
    )
    graphicsLayer {
        val scale = 1f + (DRAG_SCALE - 1f) * progress
        scaleX = scale
        scaleY = scale
        translationY = -DragLift.toPx() * progress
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
            PlayerChip(position = "GK", number = "1", name = "박서준", playedQuarters = persistentSetOf(1, 2, 3, 4), isPickTarget = true)
            PlayerChip(position = "RW", number = "7", name = "임현우", playedQuarters = persistentSetOf(1), isDragging = true)
            PlayerChip(position = "LW", number = null, name = "Player")
        }
    }
}
