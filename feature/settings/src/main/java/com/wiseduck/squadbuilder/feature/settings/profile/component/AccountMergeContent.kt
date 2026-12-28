package com.wiseduck.squadbuilder.feature.settings.profile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.MergeTeam
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.ui.component.SquadSelectionMark
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.feature.settings.R
import com.wiseduck.squadbuilder.feature.settings.profile.AccountMergeState
import com.wiseduck.squadbuilder.feature.settings.profile.accountLabel
import com.wiseduck.squadbuilder.feature.settings.profile.mock.accountMergeStateMock

@Composable
internal fun AccountMergeContent(
    merge: AccountMergeState,
    onTeamClick: (Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val screenX = SquadBuilderTheme.spacing.screenX

    Column(modifier = modifier.fillMaxSize()) {
        SquadTopBar(
            title = stringResource(R.string.merge_pick_title),
            onNavigationClick = onCancel,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = screenX, vertical = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.merge_pick_headline, merge.maxTeams),
                style = SquadBuilderTheme.typography.headline21Bold,
                color = SquadColorTokens.TextPrimary,
            )
            Text(
                text = stringResource(R.string.merge_pick_description, merge.maxTeams, merge.teams.size),
                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
                style = SquadBuilderTheme.typography.label1Medium,
                color = SquadColorTokens.TextSecondary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                merge.teams.forEach { team ->
                    MergeTeamRow(
                        team = team,
                        provider = merge.providerOf(team),
                        isSelected = team.id in merge.selectedTeamIds,
                        onClick = { onTeamClick(team.id) },
                    )
                }
            }
        }
        MergeFooter(
            merge = merge,
            onConfirm = onConfirm,
            modifier = Modifier.padding(start = screenX, end = screenX, top = 8.dp, bottom = 18.dp),
        )
    }
}

@Composable
private fun MergeFooter(
    merge: AccountMergeState,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isReady = merge.remainingCount == 0

    Column(modifier = modifier) {
        if (isReady) {
            Text(
                text = stringResource(R.string.merge_pick_warning, merge.teamsToDelete.joinToString { it.name }),
                modifier = Modifier.padding(bottom = 12.dp),
                style = SquadBuilderTheme.typography.label2Regular,
                color = SquadColorTokens.Danger,
            )
        }
        Button(
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = isReady,
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(
                containerColor = SquadColorTokens.Danger,
                contentColor = Color.White,
                disabledContainerColor = SquadColorTokens.Surface2,
                disabledContentColor = SquadColorTokens.TextTertiary,
            ),
        ) {
            Text(
                text = if (isReady) {
                    stringResource(R.string.merge_pick_confirm, merge.maxTeams)
                } else {
                    stringResource(R.string.merge_pick_remaining, merge.remainingCount)
                },
                style = SquadBuilderTheme.typography.body15Bold,
            )
        }
    }
}

@Composable
private fun MergeTeamRow(
    team: MergeTeam,
    provider: SocialProvider,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(SquadBuilderTheme.radius.lg)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) SquadColorTokens.AccentSoft else SquadColorTokens.Surface1)
            .border(1.5.dp, if (isSelected) SquadColorTokens.Accent else Color.Transparent, shape)
            .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquadSelectionMark(isSelected = isSelected, outlineColor = SquadColorTokens.TextTertiary)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = team.name,
                style = SquadBuilderTheme.typography.body15SemiBold,
                color = SquadColorTokens.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(provider.accountLabel),
                modifier = Modifier.padding(top = 2.dp),
                style = SquadBuilderTheme.typography.caption125Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }
        SocialProviderBadge(provider = provider, size = 22.dp)
    }
}

@DevicePreview
@Composable
private fun AccountMergeContentPreview() {
    SquadBuilderTheme {
        AccountMergeContent(
            merge = accountMergeStateMock,
            onTeamClick = {},
            onConfirm = {},
            onCancel = {},
        )
    }
}

@DevicePreview
@Composable
private fun AccountMergeContentReadyPreview() {
    SquadBuilderTheme {
        AccountMergeContent(
            merge = accountMergeStateMock.toggle(1).toggle(3),
            onTeamClick = {},
            onConfirm = {},
            onCancel = {},
        )
    }
}
