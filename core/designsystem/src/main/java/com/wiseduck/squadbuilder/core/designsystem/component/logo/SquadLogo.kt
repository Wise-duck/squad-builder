package com.wiseduck.squadbuilder.core.designsystem.component.logo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.R
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

/** 로고 크기 단계. 홈 상단은 작게, 시작 화면은 크게 쓴다. */
enum class SquadLogoSize(val mascot: Int, val text: Int, val gap: Int) {
    Small(mascot = 37, text = 21, gap = 7),
    Large(mascot = 40, text = 22, gap = 8),
}

private const val WORDMARK = "squad builder"
private const val MASCOT_CANVAS = 512f
private const val MASCOT_LEFT = 140f
private const val MASCOT_TOP = 100f
private const val MASCOT_WIDTH = 256f
private const val MASCOT_HEIGHT = 364f

/** 캐릭터 + "squad builder" 글자 로고. 홈과 시작 화면이 같은 모양을 쓴다. */
@Composable
fun SquadLogo(
    modifier: Modifier = Modifier,
    size: SquadLogoSize = SquadLogoSize.Small,
) {
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = WORDMARK },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(size.gap.dp),
    ) {
        SquadMascot(height = size.mascot.dp)
        LogoWordmark(fontSize = size.text)
    }
}

@Composable
fun SquadSplashLogo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = WORDMARK },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        SquadMascot(height = 190.dp)
        LogoWordmark(fontSize = 34)
    }
}

@Composable
private fun LogoWordmark(fontSize: Int) {
    Text(
        text = WORDMARK,
        fontSize = fontSize.sp,
        lineHeight = fontSize.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = letterSpacing(fontSize),
        color = SquadColorTokens.TextPrimary,
        style = SquadBuilderTheme.typography.body1Bold,
    )
}

@Composable
fun SquadMascot(
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val scale = height / MASCOT_HEIGHT
    Box(
        modifier = modifier
            .size(width = scale * MASCOT_WIDTH, height = height)
            .clipToBounds(),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                .offset(x = scale * -MASCOT_LEFT, y = scale * -MASCOT_TOP)
                .size(scale * MASCOT_CANVAS),
        )
    }
}

// 디자인의 letter-spacing -0.03em
private fun letterSpacing(fontSize: Int): TextUnit = (-0.03f * fontSize).sp

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SquadLogoPreview() {
    SquadBuilderTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SquadLogo()
            SquadLogo(size = SquadLogoSize.Large)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SquadSplashLogoPreview() {
    SquadBuilderTheme {
        SquadSplashLogo()
    }
}
