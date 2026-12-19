package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.designsystem.theme.barlowCondensedFamily
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.data.BALANCE_GAP_THRESHOLD
import com.wiseduck.squadbuilder.feature.edit.formation.data.BalanceSwap
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet

private val CellShape = RoundedCornerShape(5.dp)

/**
 * 선수별 쿼터 출전 표. 가장 적게 뛴 선수가 위로 오게 정렬하고, 교체 제안을 바로 적용할 수 있다.
 * 현황을 본 뒤 보드로 돌아가 손으로 선수를 찾지 않아도 되게 하려는 것이 목적이다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuarterStatusSheet(
    roster: ImmutableList<TeamPlayer>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>>,
    suggestion: BalanceSwap?,
    onApplySuggestion: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val rows = roster
        .map { it to (playedQuarters[it.id] ?: emptySet()) }
        .sortedWith(compareBy({ it.second.size }, { it.first.backNumber }))
    val fieldCounts = rows.filter { it.first.position != "GK" }.map { it.second.size }
    val minField = fieldCounts.minOrNull() ?: 0
    val maxField = fieldCounts.maxOrNull() ?: 0
    val highlightLow = maxField - minField >= BALANCE_GAP_THRESHOLD
    val average = if (rows.isEmpty()) 0.0 else rows.sumOf { it.second.size }.toDouble() / rows.size

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.quarter_status_title),
                style = SquadBuilderTheme.typography.headline1SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.quarter_status_average, average),
                style = SquadBuilderTheme.typography.label2Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        SuggestionCard(suggestion = suggestion, onApply = onApplySuggestion)
        Spacer(modifier = Modifier.height(14.dp))

        if (rows.isEmpty()) {
            Text(
                text = stringResource(R.string.quarter_status_empty),
                modifier = Modifier.padding(16.dp),
                style = SquadBuilderTheme.typography.body2Regular,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            TableHeader()
            HorizontalDivider(color = SquadColorTokens.Line)
            LazyColumn(modifier = Modifier.navigationBarsPadding()) {
                items(rows, key = { it.first.id }) { (player, quarters) ->
                    StatusRow(
                        player = player,
                        quarters = quarters,
                        isLow = highlightLow && player.position != "GK" && quarters.size == minField,
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SuggestionCard(suggestion: BalanceSwap?, onApply: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.md))
            .background(SquadColorTokens.AccentSoft)
            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = if (suggestion != null) {
                stringResource(
                    R.string.quarter_status_suggestion,
                    suggestion.quarter,
                    suggestion.outPlayer.name,
                    suggestion.inPlayer.name,
                )
            } else {
                stringResource(R.string.quarter_status_balanced)
            },
            modifier = Modifier.weight(1f),
            style = SquadBuilderTheme.typography.label2Regular,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (suggestion != null) {
            Button(
                onClick = onApply,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                contentPadding = ButtonDefaults.TextButtonContentPadding,
            ) {
                Text(
                    text = stringResource(R.string.quarter_status_apply),
                    style = SquadBuilderTheme.typography.label2SemiBold,
                )
            }
        }
    }
}

@Composable
private fun TableHeader() {
    TableRow {
        HeaderText(stringResource(R.string.quarter_status_col_number), Modifier.width(32.dp), TextAlign.Center)
        HeaderText(stringResource(R.string.quarter_status_col_name), Modifier.weight(1f))
        HeaderText(stringResource(R.string.quarter_status_col_position), Modifier.width(44.dp))
        for (quarter in 1..4) {
            HeaderText(stringResource(R.string.formation_quarter_tab_label, quarter), Modifier.width(24.dp), TextAlign.Center)
        }
    }
}

@Composable
private fun HeaderText(text: String, modifier: Modifier, align: TextAlign = TextAlign.Start) {
    Text(
        text = text,
        modifier = modifier,
        style = SquadBuilderTheme.typography.caption2Regular,
        color = SquadColorTokens.TextTertiary,
        textAlign = align,
    )
}

@Composable
private fun StatusRow(player: TeamPlayer, quarters: Set<Int>, isLow: Boolean) {
    TableRow {
        Text(
            text = player.backNumber.toString(),
            modifier = Modifier.width(32.dp),
            style = SquadBuilderTheme.typography.numberBold.copy(fontFamily = barlowCondensedFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = player.name,
                style = SquadBuilderTheme.typography.label1SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            if (isLow) {
                Text(
                    text = " " + stringResource(R.string.quarter_status_low, quarters.size),
                    style = SquadBuilderTheme.typography.caption2Regular,
                    color = SquadColorTokens.PositionFw,
                )
            }
        }
        Text(
            text = player.position,
            modifier = Modifier.width(44.dp),
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.TextTertiary,
        )
        for (quarter in 1..4) {
            Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CellShape)
                        .background(if (quarter in quarters) MaterialTheme.colorScheme.primary else SquadColorTokens.Surface2),
                )
            }
        }
    }
}

@Composable
private fun TableRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}
