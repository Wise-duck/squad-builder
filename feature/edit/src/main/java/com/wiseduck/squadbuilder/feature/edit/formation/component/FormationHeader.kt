package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBarIconAction
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBarSubtitle
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.core.ui.R as CoreUiR

// 오른쪽 버튼이 두 개(출전 현황, 더보기)라 제목 좌우 여백을 넓힌다
private val TitleSideInset = 100.dp

/**
 * 상단 바: 뒤로 · 라인업 이름(팀 이름) · 출전 현황 · 더보기.
 * 출전 현황은 보드에서 가장 자주 확인하는 정보라 오른쪽 위 고정 버튼으로 둔다.
 * 자주 쓰지 않는 라인업 목록은 더보기 메뉴 안에 둔다.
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
    onListClick: () -> Unit = {},
) {
    var menuExpanded by remember { mutableStateOf(false) }

    SquadTopBar(
        modifier = modifier,
        title = title,
        subtitle = subtitle.takeIf { it.isNotBlank() }?.let { { SquadTopBarSubtitle(it) } },
        onNavigationClick = onBackClick,
        titleSideInset = TitleSideInset,
    ) {
        IconButton(onClick = onStatusClick) {
            Box {
                Icon(
                    painter = painterResource(R.drawable.ic_list),
                    contentDescription = stringResource(R.string.formation_status_button_description),
                    modifier = Modifier.size(22.dp),
                    tint = SquadColorTokens.TextPrimary,
                )
                if (hasStatusBadge) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-1).dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(SquadColorTokens.Accent),
                    )
                }
            }
        }
        Box {
            SquadTopBarIconAction(
                icon = CoreUiR.drawable.ic_more,
                contentDescription = stringResource(R.string.formation_more_description),
                onClick = { menuExpanded = true },
            )
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = SquadColorTokens.Surface2,
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.formation_menu_list), color = SquadColorTokens.TextPrimary) },
                    onClick = {
                        menuExpanded = false
                        onListClick()
                    },
                )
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
