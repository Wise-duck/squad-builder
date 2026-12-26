package com.wiseduck.squadbuilder.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.R

/** 상단 바 높이 (디자인 nav 44pt) */
val SquadTopBarHeight = 44.dp

// 제목이 양쪽 버튼과 겹치지 않도록 가운데 영역 좌우 여백 (버튼 하나 기준)
private val DefaultTitleSideInset = 60.dp

/**
 * 공통 상단 바: 왼쪽 아이콘(뒤로·닫기) · 가운데 제목(+부제) · 오른쪽 동작.
 *
 * @param subtitle 부제 영역. 누를 수 있는 부제처럼 모양이 화면마다 달라서 슬롯으로 받는다.
 * @param navigationIcon null이면 왼쪽 버튼을 그리지 않는다.
 * @param titleSideInset 오른쪽 버튼이 두 개 이상이면 늘려서 제목이 버튼 밑으로 들어가지 않게 한다.
 */
@Composable
fun SquadTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: (@Composable () -> Unit)? = null,
    @DrawableRes navigationIcon: Int? = R.drawable.ic_back,
    navigationDescription: String = "뒤로",
    onNavigationClick: () -> Unit = {},
    titleSideInset: Dp = DefaultTitleSideInset,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SquadTopBarHeight)
            .padding(horizontal = 4.dp),
    ) {
        if (navigationIcon != null) {
            IconButton(
                modifier = Modifier.align(Alignment.CenterStart),
                onClick = onNavigationClick,
            ) {
                Icon(
                    painter = painterResource(navigationIcon),
                    contentDescription = navigationDescription,
                    modifier = Modifier.size(22.dp),
                    tint = SquadColorTokens.TextSecondary,
                )
            }
        }

        if (title != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = titleSideInset),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = SquadBuilderTheme.typography.title16SemiBold,
                    color = SquadColorTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                subtitle?.invoke()
            }
        }

        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/** 상단 바 오른쪽의 아이콘 버튼. */
@Composable
fun SquadTopBarIconAction(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp),
            tint = SquadColorTokens.TextSecondary,
        )
    }
}

/** 상단 바 오른쪽의 글자 버튼 (보라 글자). 보조 동작은 [isSecondary]로 회색 글자를 쓴다. */
@Composable
fun SquadTopBarTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSecondary: Boolean = false,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = if (isSecondary) PaddingValues(horizontal = 8.dp) else ButtonDefaults.TextButtonContentPadding,
    ) {
        Text(
            text = text,
            style = if (isSecondary) SquadBuilderTheme.typography.label1SemiBold else SquadBuilderTheme.typography.body15SemiBold,
            color = if (isSecondary) SquadColorTokens.TextSecondary else SquadColorTokens.AccentText,
        )
    }
}

/** 제목 아래 작은 회색 부제 (예: 팀 이름, 경기 요약). */
@Composable
fun SquadTopBarSubtitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = SquadBuilderTheme.typography.caption2Regular,
        color = SquadColorTokens.TextTertiary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SquadTopBarPreview() {
    SquadBuilderTheme {
        Column {
            SquadTopBar(
                title = "출전 현황",
                subtitle = { SquadTopBarSubtitle("12/20 vs 강남 유나이티드") },
            )
            SquadTopBar(
                title = "선수 관리",
                actions = {
                    SquadTopBarTextAction(text = "선택", onClick = {}, isSecondary = true)
                    SquadTopBarTextAction(text = "추가", onClick = {})
                },
            )
            SquadTopBar(
                actions = { SquadTopBarIconAction(icon = R.drawable.ic_more, contentDescription = "더보기", onClick = {}) },
            )
        }
    }
}
