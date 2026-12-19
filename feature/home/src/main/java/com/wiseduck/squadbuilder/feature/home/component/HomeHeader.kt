package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.feature.home.R

/**
 * 홈 상단: 큰 제목 + 새 팀 버튼.
 * 팀은 최대 3개라 거의 한 번만 만들므로, 입력칸을 화면에 늘 두지 않고 버튼 → 바텀시트로 뺐다.
 */
@Composable
fun HomeHeader(
    modifier: Modifier = Modifier,
    showAddButton: Boolean = true,
    onAddClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.home_screen_header_title),
            style = SquadBuilderTheme.typography.title2SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (showAddButton) {
            IconButton(onClick = onAddClick) {
                Icon(
                    painter = painterResource(com.wiseduck.squadbuilder.core.designsystem.R.drawable.ic_add),
                    contentDescription = stringResource(R.string.home_add_team_description),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun HomeHeaderPreview() {
    SquadBuilderTheme {
        HomeHeader()
    }
}
