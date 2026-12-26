package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.annotation.StringRes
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.component.tag.PositionTag
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadDimenTokens
import com.wiseduck.squadbuilder.core.designsystem.theme.barlowCondensedFamily
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.data.ParticipationStats
import com.wiseduck.squadbuilder.feature.edit.formation.data.participationStats
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet

private val CellShape = RoundedCornerShape(5.dp)
private val CellSize = 22.dp
private const val LOW_HIGHLIGHT_GAP = 2

/**
 * 선수별 쿼터 출전 표. 가장 적게 뛴 선수가 위로 오게 정렬한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuarterStatusSheet(
    roster: ImmutableList<TeamPlayer>,
    playedQuarters: ImmutableMap<Int, ImmutableSet<Int>>,
    onDismissRequest: () -> Unit,
) {
    val rows = roster
        .map { it to (playedQuarters[it.id] ?: emptySet()) }
        .sortedWith(compareBy({ it.second.size }, { it.first.backNumber ?: Int.MAX_VALUE }))
    val stats = participationStats(rows.map { it.second.size })
    val highlightLow = stats.max - stats.min >= LOW_HIGHLIGHT_GAP

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SquadColorTokens.Surface1,
        shape = RoundedCornerShape(topStart = SquadDimenTokens.RadiusSheet, topEnd = SquadDimenTokens.RadiusSheet),
        dragHandle = { SheetGrabber() },
    ) {
        Text(
            text = stringResource(R.string.quarter_status_title),
            style = SquadBuilderTheme.typography.headline18Bold,
            color = SquadColorTokens.TextPrimary,
            modifier = Modifier.padding(horizontal = SquadBuilderTheme.spacing.screenX),
        )
        if (rows.isNotEmpty()) {
            StatsRow(stats)
        }
        Spacer(modifier = Modifier.height(16.dp))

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
                        isLow = highlightLow && quarters.size == stats.min,
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

/** "평균 2.4쿼터  최소 2  최대 4". 숫자만 밝게 해서 한눈에 들어오게 한다. */
@Composable
private fun StatsRow(stats: ParticipationStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        StatText(emphasizedStringResource(R.string.quarter_status_stat_average, "%.1f".format(stats.average)))
        StatText(emphasizedStringResource(R.string.quarter_status_stat_min, stats.min.toString()))
        StatText(emphasizedStringResource(R.string.quarter_status_stat_max, stats.max.toString()))
    }
}

@Composable
private fun StatText(marked: String) {
    Text(
        text = marked.emphasized(SquadColorTokens.TextPrimary),
        style = SquadBuilderTheme.typography.label2Regular,
        color = SquadColorTokens.TextTertiary,
    )
}

// 문장 속 강조할 값 표시. 번역마다 어순이 달라서 값에 표시를 붙여 넘기고, 표시된 부분만 굵게 칠한다
internal const val EMPHASIS_START = '\u0001'
internal const val EMPHASIS_END = '\u0002'

private fun emphasis(value: String): String = "$EMPHASIS_START$value$EMPHASIS_END"

/** 숫자가 들어갈 자리는 "%s"로 받는 문구용: 값에 강조 표시를 붙인다. */
@Composable
private fun emphasizedStringResource(@StringRes id: Int, value: String): String = stringResource(id, emphasis(value))

internal fun String.emphasized(color: Color, weight: FontWeight = FontWeight.Bold): AnnotatedString {
    val marked = this
    return buildAnnotatedString {
        var index = 0
        while (index < marked.length) {
            val start = marked.indexOf(EMPHASIS_START, index)
            if (start < 0) {
                append(marked.substring(index))
                break
            }
            append(marked.substring(index, start))
            val end = marked.indexOf(EMPHASIS_END, start + 1).takeIf { it >= 0 } ?: marked.length
            withStyle(SpanStyle(color = color, fontWeight = weight)) { append(marked.substring(start + 1, end)) }
            index = end + 1
        }
    }
}

@Composable
private fun TableHeader() {
    TableRow {
        HeaderText(stringResource(R.string.quarter_status_col_number), Modifier.width(30.dp), TextAlign.Center)
        HeaderText(stringResource(R.string.quarter_status_col_name), Modifier.weight(1f))
        HeaderText(stringResource(R.string.quarter_status_col_position), Modifier.width(34.dp))
        for (quarter in 1..4) {
            HeaderText(stringResource(R.string.formation_quarter_tab_label, quarter), Modifier.width(CellSize), TextAlign.Center)
        }
    }
}

@Composable
private fun HeaderText(text: String, modifier: Modifier, align: TextAlign = TextAlign.Start) {
    Text(
        text = text,
        modifier = modifier,
        style = SquadBuilderTheme.typography.caption2Regular.copy(fontWeight = FontWeight.SemiBold),
        color = SquadColorTokens.TextTertiary,
        textAlign = align,
    )
}

@Composable
private fun StatusRow(player: TeamPlayer, quarters: Set<Int>, isLow: Boolean) {
    TableRow {
        Box(modifier = Modifier.width(30.dp), contentAlignment = Alignment.Center) {
            if (player.isGuest) {
                KitShirt(
                    number = null,
                    isGoalkeeper = player.position == "GK",
                    isGuest = true,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Text(
                    text = player.backNumber?.toString().orEmpty(),
                    style = SquadBuilderTheme.typography.numberBold.copy(fontFamily = barlowCondensedFamily, fontSize = 17.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = player.name,
                style = SquadBuilderTheme.typography.label1SemiBold.copy(fontSize = 13.5.sp),
                color = SquadColorTokens.TextPrimary,
                maxLines = 1,
            )
            if (isLow) {
                Text(
                    text = stringResource(R.string.quarter_status_low, quarters.size),
                    modifier = Modifier.padding(start = 4.dp),
                    style = SquadBuilderTheme.typography.caption2Regular.copy(fontWeight = FontWeight.SemiBold),
                    color = SquadColorTokens.PositionFw,
                )
            }
        }
        Box(modifier = Modifier.width(34.dp)) {
            PositionTag(position = player.position)
        }
        for (quarter in 1..4) {
            Box(modifier = Modifier.width(CellSize), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(CellSize)
                        .clip(CellShape)
                        .background(if (quarter in quarters) SquadColorTokens.Accent else SquadColorTokens.Surface2),
                )
            }
        }
    }
}

@Composable
internal fun SheetGrabber() {
    Box(
        modifier = Modifier
            .padding(top = 8.dp, bottom = 14.dp)
            .size(width = 36.dp, height = 5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(SquadColorTokens.Surface3),
    )
}

@Composable
private fun TableRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SquadBuilderTheme.spacing.screenX, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}
