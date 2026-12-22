package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

// 야간 조명 경기장 톤. 채도를 낮춰서 보라 셔츠와 형광 골키퍼 셔츠가 잔디에 묻히지 않는다
private val StripeA = SquadColorTokens.PitchGrassA
private val StripeB = SquadColorTokens.PitchGrassB
private val LineColor = SquadColorTokens.PitchChalk
private const val STRIPE_COUNT = 12

// 라인은 칩보다 눈에 띄면 안 되므로 얇게, 바깥 라인은 경기장 가장자리에서 살짝 안쪽으로
private val LineWidth = 1.dp
private const val INSET_RATIO = 0.04f

/** 보드·공유 카드 피치의 기본 가로:세로 비율. */
const val SOCCER_FIELD_ASPECT_RATIO = 100f / 140f

@Composable
fun SoccerField(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SquadBuilderTheme.radius.md,
    // null이면 비율을 강제하지 않고 받은 크기를 그대로 채운다. 폭·높이를 둘 다 정해 주는 썸네일용.
    // 비율을 강제한 채 높이를 고정하면 피치가 자리보다 커져 위아래로 넘친다.
    aspectRatio: Float? = SOCCER_FIELD_ASPECT_RATIO,
    content: @Composable BoxWithConstraintsScope.() -> Unit = {},
) {
    BoxWithConstraints(
        modifier = modifier
            .then(if (aspectRatio != null) Modifier.aspectRatio(aspectRatio) else Modifier)
            .clip(RoundedCornerShape(cornerRadius)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = LineWidth.toPx())
            val stripeHeight = size.height / STRIPE_COUNT
            for (i in 0 until STRIPE_COUNT) {
                drawRect(
                    color = if (i % 2 == 0) StripeA else StripeB,
                    topLeft = Offset(x = 0f, y = i * stripeHeight),
                    size = Size(width = size.width, height = stripeHeight + 1f),
                )
            }

            val inset = size.width * INSET_RATIO
            val left = inset
            val top = inset
            val width = size.width - inset * 2
            val height = size.height - inset * 2
            val midY = top + height / 2

            // 바깥 라인, 하프라인, 센터 서클
            drawRect(LineColor, Offset(left, top), Size(width, height), style = stroke)
            drawLine(LineColor, Offset(left, midY), Offset(left + width, midY), stroke.width)
            drawCircle(LineColor, radius = width * 0.14f, center = Offset(center.x, midY), style = stroke)
            drawCircle(LineColor, radius = 1.5.dp.toPx(), center = Offset(center.x, midY))

            // 페널티 박스, 골 에어리어, 페널티 아크 (위·아래 대칭)
            val boxW = width * 0.56f
            val boxH = height * 0.15f
            val goalW = width * 0.28f
            val goalH = height * 0.05f
            val arcW = width * 0.24f
            val arcH = height * 0.07f
            listOf(false, true).forEach { bottom ->
                val boxTop = if (bottom) top + height - boxH else top
                val goalTop = if (bottom) top + height - goalH else top
                drawRect(LineColor, Offset(center.x - boxW / 2, boxTop), Size(boxW, boxH), style = stroke)
                drawRect(LineColor, Offset(center.x - goalW / 2, goalTop), Size(goalW, goalH), style = stroke)
                val arcEdge = if (bottom) top + height - boxH else top + boxH
                drawArc(
                    color = LineColor,
                    startAngle = if (bottom) 180f else 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(center.x - arcW / 2, arcEdge - arcH / 2),
                    size = Size(arcW, arcH),
                    style = stroke,
                )
            }
        }

        content()
    }
}

@Preview
@Composable
private fun SoccerFieldPreview() {
    SquadBuilderTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SoccerField {
                PlayerChip(
                    position = "ST",
                    number = "9",
                    name = "한유찬",
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}
