package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

/**
 * 빈 화면 공통 레이아웃: 스플래시의 마스코트 + 제목 + 설명 + 다음 행동 버튼.
 * 처음 들어온 사용자가 뭘 해야 할지 바로 보이게 하고, 앱 고유의 캐릭터로 빈 화면을 덜 딱딱하게 만든다.
 */
@Composable
fun MascotEmptyState(
    title: String,
    description: String,
    buttonText: String?,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(com.wiseduck.squadbuilder.core.designsystem.R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(160.dp),
        )
        Text(
            text = title,
            style = SquadBuilderTheme.typography.headline1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = SquadBuilderTheme.typography.label1Medium,
            color = SquadColorTokens.TextSecondary,
            textAlign = TextAlign.Center,
        )
        if (buttonText == null) return@Column
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onButtonClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        ) {
            Text(text = buttonText, style = SquadBuilderTheme.typography.body1Bold)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MascotEmptyStatePreview() {
    SquadBuilderTheme {
        MascotEmptyState(
            title = "첫 팀을 만들어 보세요",
            description = "팀을 만들고 선수를 등록하면\n쿼터별 라인업을 짤 수 있어요",
            buttonText = "새 팀 만들기",
            onButtonClick = {},
        )
    }
}
