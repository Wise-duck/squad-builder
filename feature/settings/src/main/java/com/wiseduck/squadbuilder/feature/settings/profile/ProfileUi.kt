package com.wiseduck.squadbuilder.feature.settings.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.MascotEmptyState
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.feature.screens.ProfileScreen
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomBar
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomTab
import com.wiseduck.squadbuilder.feature.settings.R
import com.wiseduck.squadbuilder.feature.settings.profile.mock.profileUiStateMock
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.toImmutableList

@CircuitInject(ProfileScreen::class, ActivityRetainedComponent::class)
@Composable
fun ProfileUi(
    modifier: Modifier = Modifier,
    state: ProfileUiState,
) {
    HandleProfileSideEffect(
        state = state,
        eventSink = state.eventSink,
    )

    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            SquadBuilderBottomBar(
                tabs = SquadBuilderBottomTab.entries.toImmutableList(),
                currentTab = SquadBuilderBottomTab.PROFILE,
                onTabSelected = {
                    state.eventSink(ProfileUiEvent.OnTabSelect(it.screen))
                },
            )
        },
    ) { innerPadding ->
        ProfileContent(
            state = state,
            modifier = Modifier.padding(innerPadding),
        )
        if (state.isLoading) {
            SquadBuilderLoadingIndicator()
        }
    }

    if (state.isLogoutDialogVisible) {
        SquadBuilderDialog(
            onDismissRequest = { state.eventSink(ProfileUiEvent.OnDismissDialog) },
            onConfirmRequest = { state.eventSink(ProfileUiEvent.OnLogoutConfirm) },
            dismissButtonText = stringResource(R.string.profile_dialog_cancel),
            confirmButtonText = stringResource(R.string.logout_button),
            title = stringResource(R.string.profile_logout_title),
            description = stringResource(R.string.profile_logout_description),
        )
    }
    if (state.isWithdrawDialogVisible) {
        SquadBuilderDialog(
            onDismissRequest = { state.eventSink(ProfileUiEvent.OnDismissDialog) },
            onConfirmRequest = { state.eventSink(ProfileUiEvent.OnWithdrawConfirm) },
            dismissButtonText = stringResource(R.string.profile_dialog_cancel),
            confirmButtonText = stringResource(R.string.withdraw_button),
            title = stringResource(R.string.profile_withdraw_title),
            description = stringResource(R.string.profile_withdraw_description),
        )
    }
}

/**
 * 프로필: 계정 → 정보 → 계정 동작 순서의 그룹 목록.
 * 계정 탈퇴는 되돌릴 수 없어서 빨간 글씨로 구분하고, 로그아웃·탈퇴 모두 확인을 받는다.
 */
@Composable
private fun ProfileContent(
    state: ProfileUiState,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appVersion = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = stringResource(R.string.profile_screen_header_title),
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 12.dp),
            style = SquadBuilderTheme.typography.title2SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        if (state.isLoggedIn) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(SquadColorTokens.Surface2),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.userName.take(1),
                        style = SquadBuilderTheme.typography.headline1SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Column(modifier = Modifier.padding(start = 14.dp)) {
                    Text(
                        text = state.userName,
                        style = SquadBuilderTheme.typography.headline1SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.profile_login_type),
                        style = SquadBuilderTheme.typography.caption1Regular,
                        color = SquadColorTokens.TextTertiary,
                    )
                }
            }
        } else {
            MascotEmptyState(
                title = stringResource(R.string.profile_guest_title),
                description = stringResource(R.string.profile_guest_description),
                buttonText = stringResource(R.string.profile_guest_button),
                onButtonClick = { state.eventSink(ProfileUiEvent.OnLoginClick) },
            )
        }

        SectionTitle(stringResource(R.string.profile_section_info))
        SettingsGroup {
            SettingsRow(
                title = stringResource(R.string.privacy_policy_button),
                trailing = "›",
                onClick = { state.eventSink(ProfileUiEvent.OnPrivacyPolicyButtonClick) },
            )
            SettingsRow(title = stringResource(R.string.profile_app_version), trailing = appVersion)
        }

        if (state.isLoggedIn) {
            SectionTitle(stringResource(R.string.profile_section_account))
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.logout_button),
                    onClick = { state.eventSink(ProfileUiEvent.OnLogoutButtonClick) },
                )
                SettingsRow(
                    title = stringResource(R.string.withdraw_button),
                    titleColor = MaterialTheme.colorScheme.error,
                    onClick = { state.eventSink(ProfileUiEvent.OnWithDrawButtonClick) },
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 8.dp),
        style = SquadBuilderTheme.typography.label2SemiBold,
        color = SquadColorTokens.TextTertiary,
    )
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
    ) { content() }
}

@Composable
private fun SettingsRow(
    title: String,
    trailing: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 52.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = SquadBuilderTheme.typography.body1Medium,
            color = titleColor,
        )
        if (trailing != null) {
            Text(text = trailing, style = SquadBuilderTheme.typography.label1Medium, color = SquadColorTokens.TextTertiary)
        }
    }
}

@DevicePreview
@Composable
private fun ProfileUiPreview() {
    ProfileUi(
        state = profileUiStateMock,
    )
}

@DevicePreview
@Composable
private fun ProfileUiGuestPreview() {
    ProfileUi(
        state = profileUiStateMock.copy(
            isLoggedIn = false,
        ),
    )
}
