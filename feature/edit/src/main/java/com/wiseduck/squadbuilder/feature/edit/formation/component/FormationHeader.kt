package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.feature.edit.R

/**
 * 상단 바: 뒤로 · 포메이션 이름(팀 이름) · 출전 현황.
 * 출전 현황은 보드에서 가장 자주 확인하는 정보라 오른쪽 위 고정 버튼으로 둔다.
 * [hasStatusBadge]가 true면 줄일 수 있는 출전 차이가 있다는 뜻으로 보라 점을 띄운다.
 */
@Composable
fun FormationHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    hasStatusBadge: Boolean = false,
    onBackClick: () -> Unit = {},
    onStatusClick: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
    ) {
        IconButton(
            modifier = Modifier.align(Alignment.CenterStart),
            onClick = onBackClick,
        ) {
            Icon(
                painter = painterResource(com.wiseduck.squadbuilder.core.ui.R.drawable.ic_back),
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = SquadBuilderTheme.typography.headline2SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = SquadBuilderTheme.typography.caption2Regular,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }

        IconButton(
            modifier = Modifier.align(Alignment.CenterEnd),
            onClick = onStatusClick,
        ) {
            Box {
                Icon(
                    painter = painterResource(R.drawable.ic_list),
                    contentDescription = stringResource(R.string.formation_status_button_description),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
                if (hasStatusBadge) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun FormationHeaderPreview() {
    SquadBuilderTheme {
        FormationHeader(title = "12/20 vs 강남 유나이티드", subtitle = "FC 와이즈덕", hasStatusBadge = true)
    }
}
