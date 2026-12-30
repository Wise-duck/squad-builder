package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.RecentSharedLineup
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import com.wiseduck.squadbuilder.core.ui.component.MiniPitch
import com.wiseduck.squadbuilder.feature.home.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 최근 공유한 라인업 가로 목록. 공유할 때 저장한 썸네일 선수로 그려서 추가 요청이 없다.
 * 단톡방에 올린 라인업을 경기 직전에 다시 여는 흐름을 한 번에 끝낸다.
 */
private val ThumbnailRadius = 10.dp

@Composable
fun RecentSharesRow(
    shares: ImmutableList<RecentSharedLineup>,
    onClick: (RecentSharedLineup) -> Unit,
) {
    val dateFormat = SimpleDateFormat("MM.dd", Locale.getDefault())
    LazyRow(
        contentPadding = PaddingValues(horizontal = SquadBuilderTheme.spacing.screenX),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(shares, key = { it.formationId }) { share ->
            Column(
                modifier = Modifier
                    .width(128.dp)
                    .clip(RoundedCornerShape(ThumbnailRadius))
                    .clickable(role = Role.Button) { onClick(share) },
            ) {
                MiniPitch(
                    players = share.players.toPersistentList(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    cornerRadius = ThumbnailRadius,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = share.formationName,
                    style = SquadBuilderTheme.typography.label2SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.home_recent_share_caption, share.quarterCount, dateFormat.format(Date(share.sharedAtMillis))),
                    modifier = Modifier.padding(top = 2.dp),
                    style = SquadBuilderTheme.typography.caption125Regular,
                    color = SquadColorTokens.TextTertiary,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun RecentSharesRowPreview() {
    val players = listOf(
        PitchPoint(0.5f, 0.88f),
        PitchPoint(0.16f, 0.71f), PitchPoint(0.38f, 0.74f), PitchPoint(0.62f, 0.74f), PitchPoint(0.84f, 0.71f),
        PitchPoint(0.16f, 0.46f), PitchPoint(0.38f, 0.5f), PitchPoint(0.62f, 0.5f), PitchPoint(0.84f, 0.46f),
        PitchPoint(0.37f, 0.22f), PitchPoint(0.63f, 0.22f),
    ).mapIndexed { index, point -> ThumbnailPlayer(point, isGuest = index == 6) }
    SquadBuilderTheme {
        RecentSharesRow(
            shares = persistentListOf(
                RecentSharedLineup(1, "FC 와이즈덕", 10, "12/13 자체 청백전", 2, 0L, players),
                RecentSharedLineup(1, "FC 와이즈덕", 11, "12/06 vs 분당 FC", 4, 0L, players),
            ),
            onClick = {},
        )
    }
}
