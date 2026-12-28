package com.wiseduck.squadbuilder.feature.settings.profile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.feature.settings.R
import com.wiseduck.squadbuilder.feature.settings.profile.AccountMergeState
import com.wiseduck.squadbuilder.feature.settings.profile.accountLabel
import com.wiseduck.squadbuilder.feature.settings.profile.label
import com.wiseduck.squadbuilder.feature.settings.profile.mock.accountMergeStateMock
import kotlinx.collections.immutable.toImmutableList

@Composable
internal fun AccountMergeDialog(
    merge: AccountMergeState,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val account = stringResource(merge.provider.accountLabel)
    SquadBuilderDialog(
        onDismissRequest = onCancel,
        onConfirmRequest = onConfirm,
        dismissButtonText = stringResource(R.string.profile_dialog_cancel),
        confirmButtonText = stringResource(R.string.merge_dialog_confirm),
        title = stringResource(R.string.merge_dialog_title),
        content = {
            Column {
                Text(
                    text = stringResource(
                        R.string.merge_dialog_description,
                        merge.accountEmail?.let { "$account($it)" } ?: account,
                    ),
                    style = SquadBuilderTheme.typography.label1Medium,
                    color = SquadColorTokens.TextSecondary,
                )
                Column(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .fillMaxWidth()
                        .background(SquadColorTokens.Surface3, RoundedCornerShape(SquadBuilderTheme.radius.md))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                ) {
                    merge.teams.forEach { team ->
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = team.name,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                style = SquadBuilderTheme.typography.body15SemiBold,
                                color = SquadColorTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(merge.providerOf(team).label),
                                style = SquadBuilderTheme.typography.caption1Regular,
                                color = SquadColorTokens.TextSecondary,
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.merge_dialog_warning),
                    modifier = Modifier.padding(top = 10.dp),
                    style = SquadBuilderTheme.typography.label2Regular,
                    color = SquadColorTokens.Danger,
                )
            }
        },
    )
}

@ComponentPreview
@Composable
private fun AccountMergeDialogPreview() {
    SquadBuilderTheme {
        AccountMergeDialog(
            merge = accountMergeStateMock.copy(
                teams = accountMergeStateMock.teams.filter { it.id in setOf(1, 3) }.toImmutableList(),
            ),
            onConfirm = {},
            onCancel = {},
        )
    }
}
