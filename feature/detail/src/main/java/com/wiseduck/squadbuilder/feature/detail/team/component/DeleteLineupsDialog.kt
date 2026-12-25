package com.wiseduck.squadbuilder.feature.detail.team.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.feature.detail.R
import com.wiseduck.squadbuilder.feature.detail.team.LineupCard
import com.wiseduck.squadbuilder.feature.detail.team.dateLabel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import java.time.LocalDate

@Composable
internal fun DeleteLineupsDialog(
    lineups: ImmutableList<LineupCard>,
    onDismissRequest: () -> Unit,
    onConfirmRequest: () -> Unit,
) {
    val single = lineups.singleOrNull()
    SquadBuilderDialog(
        onDismissRequest = onDismissRequest,
        onConfirmRequest = onConfirmRequest,
        dismissButtonText = stringResource(R.string.team_detail_delete_cancel),
        confirmButtonText = stringResource(R.string.team_detail_delete_confirm),
        title = if (single != null) {
            stringResource(R.string.team_detail_delete_lineup_title)
        } else {
            stringResource(R.string.team_detail_delete_lineups_title, lineups.size)
        },
        isDestructive = true,
        content = {
            Column {
                if (single != null) {
                    Text(
                        text = single.name,
                        style = SquadBuilderTheme.typography.label1SemiBold,
                        color = SquadColorTokens.TextPrimary,
                    )
                    val opponent = single.opponent?.let { stringResource(R.string.team_detail_lineup_opponent, it) }
                    val match = listOfNotNull(opponent, single.dateLabel(LocalDate.now())).joinToString(" · ")
                    if (match.isNotEmpty()) {
                        Text(
                            text = match,
                            style = SquadBuilderTheme.typography.label1Medium,
                            color = SquadColorTokens.TextSecondary,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.team_detail_delete_lineups_description),
                    style = SquadBuilderTheme.typography.label1Medium,
                    color = SquadColorTokens.TextSecondary,
                )
            }
        },
    )
}

@ComponentPreview
@Composable
private fun DeleteLineupsDialogSinglePreview() {
    SquadBuilderTheme {
        DeleteLineupsDialog(
            lineups = persistentListOf(
                LineupCard(1, "새 포메이션", persistentListOf(), opponent = "강남 유나이티드", matchAtMillis = 1_797_721_200_000L),
            ),
            onDismissRequest = {},
            onConfirmRequest = {},
        )
    }
}

@ComponentPreview
@Composable
private fun DeleteLineupsDialogMultiplePreview() {
    SquadBuilderTheme {
        DeleteLineupsDialog(
            lineups = persistentListOf(
                LineupCard(1, "새 포메이션", persistentListOf()),
                LineupCard(2, "자체 청백전", persistentListOf()),
            ),
            onDismissRequest = {},
            onConfirmRequest = {},
        )
    }
}
