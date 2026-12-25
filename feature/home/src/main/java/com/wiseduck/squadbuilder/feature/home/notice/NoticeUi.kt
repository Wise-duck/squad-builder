package com.wiseduck.squadbuilder.feature.home.notice

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.Notice
import com.wiseduck.squadbuilder.core.model.NoticeType
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBar
import com.wiseduck.squadbuilder.feature.home.R
import com.wiseduck.squadbuilder.feature.home.notice.mock.noticeUiStateMock
import com.wiseduck.squadbuilder.feature.screens.NoticeScreen
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import java.time.LocalDate
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

private val IconTileSize = 44.dp
private val MascotSize = 75.dp
private val MascotFaceOffsetX = (-17.3).dp
private val MascotFaceOffsetY = (-9.1).dp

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
            SquadTopBar(
                title = stringResource(R.string.notice_title),
                onNavigationClick = { state.eventSink(NoticeUiEvent.OnBackClick) },
            )
            when {
                state.isLoading -> Unit
                state.newNotices.isEmpty() && state.pastNotices.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        MascotEmptyState(
                            title = stringResource(R.string.notice_empty_title),
                            description = stringResource(R.string.notice_empty_description),
                            buttonText = null,
                            onButtonClick = {},
                        )
                    }
                }
                else -> NoticeList(
                    newNotices = state.newNotices,
                    pastNotices = state.pastNotices,
                    onNoticeClick = { state.eventSink(NoticeUiEvent.OnNoticeClick(it)) },
                )
            }
        }
    }
}

@Composable
private fun NoticeList(
    newNotices: ImmutableList<Notice>,
    pastNotices: ImmutableList<Notice>,
    onNoticeClick: (Notice) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)) {
        if (newNotices.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.notice_section_new)) }
            items(newNotices, key = { it.id }) { notice ->
                NoticeRow(notice = notice, isNew = true, onClick = { onNoticeClick(notice) })
            }
            if (pastNotices.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.notice_section_past)) }
            }
        }
        items(pastNotices, key = { it.id }) { notice ->
            NoticeRow(notice = notice, isNew = false, onClick = { onNoticeClick(notice) })
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .semantics { heading() }
            .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 10.dp, bottom = 4.dp),
        style = SquadBuilderTheme.typography.label2SemiBold,
        color = SquadColorTokens.TextTertiary,
    )
}

@Composable
private fun NoticeRow(notice: Notice, isNew: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (notice.url != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = SquadBuilderTheme.spacing.screenX, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NoticeIcon(type = notice.type)
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = notice.title,
                    modifier = Modifier.weight(1f, fill = false),
                    style = SquadBuilderTheme.typography.body15SemiBold,
                    color = SquadColorTokens.TextPrimary,
                )
                if (isNew) NewDot()
            }
            if (notice.body.isNotBlank()) {
                Text(
                    text = notice.body,
                    modifier = Modifier.padding(top = 3.dp),
                    style = SquadBuilderTheme.typography.label2Regular.copy(lineHeight = 19.sp),
                    color = SquadColorTokens.TextSecondary,
                )
            }
            NoticeMeta(notice = notice)
        }
    }
}

@Composable
private fun NoticeMeta(notice: Notice) {
    val date = noticeDateLabel(
        date = notice.date,
        today = LocalDate.now(),
        sameYearPattern = stringResource(R.string.notice_date_pattern),
        otherYearPattern = stringResource(R.string.notice_date_pattern_with_year),
        locale = LocalConfiguration.current.locales[0],
    )
    val detail = stringResource(R.string.notice_detail)
    if (date.isBlank() && notice.url == null) return
    Text(
        text = buildAnnotatedString {
            append(date)
            if (notice.url != null) {
                if (date.isNotBlank()) append(" · ")
                withStyle(SpanStyle(color = SquadColorTokens.TextPrimary, fontWeight = FontWeight.SemiBold)) { append(detail) }
            }
        },
        modifier = Modifier.padding(top = 6.dp),
        style = SquadBuilderTheme.typography.caption1Regular,
        color = SquadColorTokens.TextTertiary,
    )
}

@Composable
private fun NewDot() {
    val description = stringResource(R.string.notice_section_new)
    Box(
        modifier = Modifier
            .padding(start = 6.dp)
            .size(6.dp)
            .background(SquadColorTokens.Accent, CircleShape)
            .semantics { contentDescription = description },
    )
}

@Composable
private fun NoticeIcon(type: NoticeType) {
    val isUpdate = type == NoticeType.UPDATE
    Box(
        modifier = Modifier
            .size(IconTileSize)
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.md))
            .background(if (isUpdate) SquadColorTokens.AccentSoft else SquadColorTokens.Surface1),
        contentAlignment = Alignment.Center,
    ) {
        if (isUpdate) {
            Image(
                painter = painterResource(DesignSystemR.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                    .offset(x = MascotFaceOffsetX, y = MascotFaceOffsetY)
                    .size(MascotSize),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_megaphone),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = SquadColorTokens.TextSecondary,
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
        NoticeUi(state = noticeUiStateMock.copy(newNotices = persistentListOf(), pastNotices = persistentListOf()))
    }
}

@DevicePreview
@Composable
private fun NoticeUiAllSeenPreview() {
    SquadBuilderTheme {
        NoticeUi(
            state = noticeUiStateMock.copy(
                newNotices = persistentListOf(),
                pastNotices = (noticeUiStateMock.newNotices + noticeUiStateMock.pastNotices).toPersistentList(),
            ),
        )
    }
}
