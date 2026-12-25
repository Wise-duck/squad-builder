package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBarSubtitle

@Composable
fun FormationHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    SquadTopBar(
        modifier = modifier,
        title = title,
        subtitle = subtitle.takeIf { it.isNotBlank() }?.let { { SquadTopBarSubtitle(it) } },
        onNavigationClick = onBackClick,
        titleSideInset = 48.dp,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun FormationHeaderPreview() {
    SquadBuilderTheme {
        Column {
            FormationHeader(title = "FC 와이즈덕 vs 강남 유나이티드", subtitle = "새 포메이션")
            FormationHeader(title = "FC 와이즈덕", subtitle = "새 포메이션")
        }
    }
}
