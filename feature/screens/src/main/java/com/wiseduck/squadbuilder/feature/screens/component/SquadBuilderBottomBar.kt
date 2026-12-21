package com.wiseduck.squadbuilder.feature.screens.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

// 디자인 탭바 82pt 중 홈 인디케이터 영역(22pt)을 뺀 높이. 인디케이터 영역은 navigationBarsPadding이 맡는다
private val TabBarHeight = 60.dp

@Composable
fun SquadBuilderBottomBar(
    modifier: Modifier = Modifier,
    tabs: ImmutableList<SquadBuilderBottomTab>,
    currentTab: SquadBuilderBottomTab,
    onTabSelected: (SquadBuilderBottomTab) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(SquadColorTokens.Line),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TabBarHeight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    BottomBarItem(
                        tab = tab,
                        isSelected = (tab == currentTab),
                        onClick = {
                            onTabSelected(tab)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(
    tab: SquadBuilderBottomTab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // 선택된 탭은 흰색, 나머지는 흐린 회색. 보라 강조색은 화면 안의 주요 동작에만 쓴다.
            val color = if (isSelected) MaterialTheme.colorScheme.onSurface else SquadColorTokens.TextTertiary

            Icon(
                painter = painterResource(tab.iconResId),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = color,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(tab.labelResId),
                color = color,
                style = SquadBuilderTheme.typography.caption105SemiBold,
            )
        }
    }
}

@DevicePreview
@Composable
private fun SquadBuilderBottomBarPreview() {
    SquadBuilderTheme {
        SquadBuilderScaffold(
            bottomBar = {
                SquadBuilderBottomBar(
                    tabs = SquadBuilderBottomTab.entries.toImmutableList(),
                    currentTab = SquadBuilderBottomTab.PROFILE,
                    onTabSelected = {},
                )
            },
        ) {
        }
    }
}
