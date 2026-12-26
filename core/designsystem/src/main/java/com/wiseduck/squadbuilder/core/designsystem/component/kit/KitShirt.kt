package com.wiseduck.squadbuilder.core.designsystem.component.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadKitPaths

private class KitPaths(body: String, cuffs: String, collar: String) {
    val body: Path = PathParser().parsePathString(body).toPath()
    val cuffs: Path = PathParser().parsePathString(cuffs).toPath()
    val collar: Path = PathParser().parsePathString(collar).toPath()
}

private val FieldKit by lazy {
    KitPaths(SquadKitPaths.Shirt.Body, SquadKitPaths.Shirt.Cuffs, SquadKitPaths.Shirt.Collar)
}
private val GuestVest by lazy { PathParser().parsePathString(SquadKitPaths.Vest.Body).toPath() }
private val GoalkeeperKit by lazy {
    KitPaths(SquadKitPaths.ShirtGk.Body, SquadKitPaths.ShirtGk.Cuffs, SquadKitPaths.ShirtGk.Collar)
}

// 소매 끝단·칼라는 검정 반투명이라 어떤 팀 색 위에서도 같은 음영이 남는다
private val CuffShade = Color.Black.copy(alpha = 0.22f)
private val CollarShade = Color.Black.copy(alpha = 0.30f)
private const val COLLAR_STROKE = 1.6f
private val ShadowColor = Color.Black.copy(alpha = 0.35f)
private const val SHADOW_OFFSET_Y = 2.2f

// 등번호 위치·크기 (viewBox 40 기준). 두 자리 번호는 한 단계 작게 해서 셔츠 폭 안에 들어가게 한다
private const val NUMBER_CENTER_Y = 23.5f
private const val NUMBER_SIZE_ONE_DIGIT = 16f
private const val NUMBER_SIZE_TWO_DIGITS = 15f

/**
 * 등번호가 적힌 유니폼 셔츠.
 *
 * [castShadow]가 true면 셔츠 아래에 그림자를 깐다. 피치 위 칩처럼 잔디 위에 올라간 셔츠에만 쓴다.
 *
 * 골키퍼는 긴팔 실루엣과 형광색을 함께 쓴다. 색만으로 구분하면 색각이상 사용자가 놓칠 수 있어서
 * 실루엣도 다르게 했다. 모양 원본은 squad-design 레포 assets/kit 폴더의 SVG.
 */
@Composable
fun KitShirt(
    number: String?,
    modifier: Modifier = Modifier,
    isGoalkeeper: Boolean = false,
    kitColor: Color = if (isGoalkeeper) SquadColorTokens.KitGk else SquadColorTokens.KitField,
    numberColor: Color = if (isGoalkeeper) SquadColorTokens.KitGkNumber else SquadColorTokens.KitFieldNumber,
    castShadow: Boolean = false,
    isGuest: Boolean = false,
) {
    val textMeasurer = rememberTextMeasurer()
    val numberStyle = SquadBuilderTheme.typography.numberBold

    Canvas(
        modifier = modifier.semantics {
            contentDescription = when {
                isGuest -> "용병 유니폼"
                number.isNullOrBlank() -> "유니폼"
                else -> "등번호 $number"
            }
        },
    ) {
        val kit = if (isGoalkeeper) GoalkeeperKit else FieldKit
        drawInViewport {
            if (castShadow) {
                // 잔디 위에서 셔츠가 떠 보이도록 아래로 살짝 밀린 그림자 (디자인 drop-shadow 0 2px)
                translate(top = SHADOW_OFFSET_Y) { drawPath(kit.body, ShadowColor) }
            }
            drawPath(kit.body, kitColor)
            drawPath(kit.cuffs, CuffShade)
            if (isGuest) {
                drawPath(GuestVest, SquadColorTokens.KitGuestVest)
            } else {
                drawPath(
                    path = kit.collar,
                    color = CollarShade,
                    style = Stroke(width = COLLAR_STROKE, cap = StrokeCap.Round),
                )
            }
        }

        if (!isGuest && !number.isNullOrBlank()) {
            val unit = size.minDimension / SquadKitPaths.VIEWPORT
            val fontPx = unit * if (number.length > 1) NUMBER_SIZE_TWO_DIGITS else NUMBER_SIZE_ONE_DIGIT
            val layout = textMeasurer.measure(
                text = number,
                style = numberStyle.copy(
                    color = numberColor,
                    fontSize = fontPx.toSp(),
                    lineHeight = TextUnit.Unspecified,
                ),
            )
            val top = (size.height - size.minDimension) / 2f + unit * NUMBER_CENTER_Y
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    x = center.x - layout.size.width / 2f,
                    y = top - layout.size.height / 2f,
                ),
            )
        }
    }
}

/**
 * 아직 선수를 배정하지 않은 자리. 같은 셔츠 실루엣을 점선으로만 그리고 가운데 + 를 둔다.
 * 채워진 셔츠와 크기·위치가 같아서 배정 후에도 레이아웃이 흔들리지 않는다.
 */
@Composable
fun EmptyKitSlot(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.55f),
) {
    Canvas(modifier = modifier.semantics { contentDescription = "빈 자리, 선수 배정" }) {
        drawInViewport {
            drawPath(
                path = FieldKit.body,
                color = color,
                style = Stroke(
                    width = 1.4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.6f, 2f)),
                ),
            )
            val plus = Stroke(width = 1.8f, cap = StrokeCap.Round)
            drawLine(color, Offset(20f, 17.5f), Offset(20f, 27.5f), plus.width, plus.cap)
            drawLine(color, Offset(15f, 22.5f), Offset(25f, 22.5f), plus.width, plus.cap)
        }
    }
}

/** 40×40 viewBox 좌표를 현재 캔버스 크기에 맞춰 가운데 정렬로 그린다. */
private inline fun DrawScope.drawInViewport(crossinline block: DrawScope.() -> Unit) {
    val scale = size.minDimension / SquadKitPaths.VIEWPORT
    val dx = (size.width - SquadKitPaths.VIEWPORT * scale) / 2f
    val dy = (size.height - SquadKitPaths.VIEWPORT * scale) / 2f
    withTransform(
        {
            translate(dx, dy)
            scale(scale, scale, pivot = Offset.Zero)
        },
    ) {
        block()
    }
}

@ComponentPreview
@Composable
private fun KitShirtPreview() {
    SquadBuilderTheme {
        Row(
            modifier = Modifier
                .background(SquadColorTokens.PitchGrassA)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KitShirt(number = "9", modifier = Modifier.size(34.dp))
            KitShirt(number = "10", modifier = Modifier.size(34.dp))
            KitShirt(number = "1", isGoalkeeper = true, modifier = Modifier.size(34.dp))
            KitShirt(number = "7", kitColor = Color(0xFF2F6BFF), modifier = Modifier.size(34.dp))
            KitShirt(number = null, isGuest = true, modifier = Modifier.size(34.dp))
            KitShirt(number = null, isGoalkeeper = true, isGuest = true, modifier = Modifier.size(34.dp))
            EmptyKitSlot(modifier = Modifier.size(34.dp))
            KitShirt(number = "23", modifier = Modifier.size(72.dp))
        }
    }
}
