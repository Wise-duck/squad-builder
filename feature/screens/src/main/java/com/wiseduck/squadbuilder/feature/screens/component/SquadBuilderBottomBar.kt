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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadMascot
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

private val TabBarHeight = 60.dp
private const val UNSELECTED_MASCOT_ALPHA = 0.4f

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
                    .height(TabBarHeight)
                    .padding(horizontal = SquadBuilderTheme.spacing.screenX, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
    val color = if (isSelected) MaterialTheme.colorScheme.onSurface else SquadColorTokens.TextTertiary

    Row(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(if (isSelected) SquadColorTokens.Surface2 else Color.Transparent)
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ),
        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val iconResId = if (isSelected) tab.selectedIconResId else tab.iconResId
        if (iconResId != null) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = color,
            )
        } else {
            SquadMascot(
                height = 28.dp,
                modifier = Modifier.alpha(if (isSelected) 1f else UNSELECTED_MASCOT_ALPHA),
            )
        }
        Text(
            text = stringResource(tab.labelResId),
            color = color,
            style = SquadBuilderTheme.typography.label1SemiBold,
        )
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
