package com.wiseduck.squadbuilder.feature.home.notice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.Notice
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.notice.mock.noticeUiStateMock
import com.wiseduck.squadbuilder.feature.screens.NoticeScreen
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.persistentListOf

/** 공지 목록. 내용은 Firebase Remote Config(home_notices)에서 관리해 앱 배포 없이 바꿀 수 있다. */
@CircuitInject(NoticeScreen::class, ActivityRetainedComponent::class)
@Composable
fun NoticeUi(
    state: NoticeUiState,
    modifier: Modifier = Modifier,
) {
    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Box(modifier = Modifier.fillMaxWidth().height(52.dp)) {
                IconButton(
                    onClick = { state.eventSink(NoticeUiEvent.OnBackClick) },
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp),
                ) {
                    Icon(
                        painter = painterResource(com.wiseduck.squadbuilder.core.ui.R.drawable.ic_back),
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = stringResource(R.string.notice_title),
                    modifier = Modifier.align(Alignment.Center),
                    style = SquadBuilderTheme.typography.headline2SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (state.notices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    MascotEmptyState(
                        title = stringResource(R.string.notice_empty_title),
                        description = stringResource(R.string.notice_empty_description),
                        buttonText = null,
                        onButtonClick = {},
                    )
                }
            } else {
                LazyColumn {
                    items(state.notices, key = { it.id }) { notice ->
                        NoticeRow(notice = notice, onClick = { state.eventSink(NoticeUiEvent.OnNoticeClick(notice)) })
                        HorizontalDivider(color = SquadColorTokens.Line)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticeRow(notice: Notice, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (notice.url != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = notice.title,
            style = SquadBuilderTheme.typography.body1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (notice.body.isNotBlank()) {
            Text(
                text = notice.body,
                modifier = Modifier.padding(top = 4.dp),
                style = SquadBuilderTheme.typography.label1Medium,
                color = SquadColorTokens.TextSecondary,
            )
        }
        if (notice.date.isNotBlank()) {
            Text(
                text = notice.date,
                modifier = Modifier.padding(top = 6.dp),
                style = SquadBuilderTheme.typography.caption1Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }
    }
}

@DevicePreview
@Composable
private fun NoticeUiPreview() {
    SquadBuilderTheme {
        NoticeUi(state = noticeUiStateMock)
    }
}

@DevicePreview
@Composable
private fun NoticeUiEmptyPreview() {
    SquadBuilderTheme {
        NoticeUi(state = noticeUiStateMock.copy(notices = persistentListOf()))
    }
}
