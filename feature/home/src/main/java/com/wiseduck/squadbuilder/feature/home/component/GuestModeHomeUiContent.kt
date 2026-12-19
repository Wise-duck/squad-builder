package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.feature.home.R

@Composable
fun GuestModeHomeUiContent(
    adUnitId: String,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            MascotEmptyState(
                title = stringResource(R.string.home_screen_header_title),
                description = stringResource(R.string.guest_mode_team_list_empty),
                buttonText = stringResource(R.string.login_text_button),
                onButtonClick = onLoginClick,
            )
        }

        AdBanner(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SquadBuilderTheme.spacing.spacing4),
            adUnitId = adUnitId,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun GuestModeHomeUiContentPreview() {
    SquadBuilderTheme {
        GuestModeHomeUiContent(adUnitId = "", onLoginClick = {})
    }
}
