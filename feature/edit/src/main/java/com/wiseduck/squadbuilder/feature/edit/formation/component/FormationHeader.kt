package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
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
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun FormationHeaderPreview() {
    SquadBuilderTheme {
        FormationHeader(title = "12/20 vs 강남 유나이티드", subtitle = "FC 와이즈덕")
    }
}
