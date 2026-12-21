package com.wiseduck.squadbuilder.core.designsystem.component.logo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

/** 로고 크기 단계. 홈 상단은 작게, 시작 화면은 크게 쓴다. */
enum class SquadLogoSize(val shirt: Int, val text: Int, val gap: Int) {
    Small(shirt = 20, text = 17, gap = 6),
    Large(shirt = 24, text = 22, gap = 8),
}

/** 보라 셔츠 + "squad" 글자 로고. 홈과 시작 화면이 같은 모양을 쓴다. */
@Composable
fun SquadLogo(
    modifier: Modifier = Modifier,
    size: SquadLogoSize = SquadLogoSize.Small,
) {
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = "squad" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(size.gap.dp),
    ) {
        KitShirt(number = null, kitColor = SquadColorTokens.Accent, modifier = Modifier.size(size.shirt.dp))
        Text(
            text = "squad",
            fontSize = size.text.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = letterSpacing(size.text),
            color = SquadColorTokens.TextPrimary,
            style = SquadBuilderTheme.typography.body1Bold,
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
