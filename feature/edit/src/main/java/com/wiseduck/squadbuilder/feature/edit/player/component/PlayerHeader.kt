package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.edit.R

/** 상단: 뒤로 · "선수 관리 n" · 추가. 팀 이름은 이전 화면에서 봤으므로 인원 수와 추가 버튼을 우선한다. */
@Composable
fun PlayerHeader(
    playerCount: Int,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 4.dp),
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(
                painter = painterResource(com.wiseduck.squadbuilder.core.ui.R.drawable.ic_back),
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Row(modifier = Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.player_management_screen_header_title),
                style = SquadBuilderTheme.typography.headline2SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = " $playerCount",
                style = SquadBuilderTheme.typography.headline2Medium,
                color = SquadColorTokens.TextTertiary,
            )
        }
        TextButton(onClick = onAddClick, modifier = Modifier.align(Alignment.CenterEnd)) {
            Text(
                text = stringResource(R.string.players_add),
                style = SquadBuilderTheme.typography.body1SemiBold,
                color = SquadColorTokens.AccentText,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PlayerHeaderPreview() {
    SquadBuilderTheme {
        PlayerHeader(playerCount = 14, onBackClick = {}, onAddClick = {})
    }
}
