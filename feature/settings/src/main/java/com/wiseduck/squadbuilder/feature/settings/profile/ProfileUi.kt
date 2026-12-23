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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerBox
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerLine
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerProvider
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.core.ui.component.SquadTopBarHeight
import com.wiseduck.squadbuilder.feature.screens.ProfileScreen
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomBar
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomTab
import com.wiseduck.squadbuilder.feature.settings.R
import com.wiseduck.squadbuilder.feature.settings.profile.mock.profileUiStateMock
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.toImmutableList
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ProfileContent(
                state = state,
                modifier = Modifier.weight(1f),
            )
            AdBanner(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SquadBuilderTheme.spacing.spacing4),
                adUnitId = state.adUnitId,
            )
        }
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
            isDestructive = true,
        )
    }
}

private val KakaoLabel = Color(0xFF191600)

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appVersion = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    val screenX = SquadBuilderTheme.spacing.screenX

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SquadTopBarHeight)
                .padding(horizontal = screenX),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = stringResource(R.string.profile_screen_header_title),
                style = SquadBuilderTheme.typography.headline17Bold,
                color = SquadColorTokens.TextPrimary,
            )
        }

        Column(modifier = Modifier.padding(horizontal = screenX)) {
            if (state.isLoggedIn) {
                ProfileHeader(
                    userName = state.userName,
                    modifier = Modifier.padding(top = 12.dp),
                )
            } else {
                GuestLoginCard(
                    onLoginClick = { state.eventSink(ProfileUiEvent.OnLoginClick) },
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            SectionTitle(stringResource(R.string.profile_section_info))
            SettingsGroup {
                SettingsRow(
                    title = stringResource(R.string.privacy_policy_button),
                    onClick = { state.eventSink(ProfileUiEvent.OnPrivacyPolicyButtonClick) },
                ) {
                    Icon(
                        painter = painterResource(DesignSystemR.drawable.ic_chevron_right),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = SquadColorTokens.TextTertiary,
                    )
                }
                SettingsDivider()
                SettingsRow(title = stringResource(R.string.profile_app_version)) {
                    Text(
                        text = appVersion,
                        style = SquadBuilderTheme.typography.label1Medium,
                        color = SquadColorTokens.TextTertiary,
                    )
                }
            }

            if (state.isLoggedIn) {
                SectionTitle(stringResource(R.string.profile_section_account))
                SettingsGroup {
                    SettingsRow(
                        title = stringResource(R.string.logout_button),
                        onClick = { state.eventSink(ProfileUiEvent.OnLogoutButtonClick) },
                    )
                    SettingsDivider()
                    SettingsRow(
                        title = stringResource(R.string.withdraw_button),
                        titleColor = SquadColorTokens.Danger,
                        onClick = { state.eventSink(ProfileUiEvent.OnWithDrawButtonClick) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileHeader(
    userName: String?,
    modifier: Modifier = Modifier,
) {
    val avatarShape = RoundedCornerShape(SquadBuilderTheme.radius.lg)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (userName == null) {
            ShimmerProvider {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShimmerBox(modifier = Modifier.size(52.dp), shape = avatarShape)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 14.dp),
                    ) {
                        ShimmerLine(style = SquadBuilderTheme.typography.headline17Bold, widthFraction = 0.35f)
                        ShimmerLine(
                            style = SquadBuilderTheme.typography.label2Regular,
                            modifier = Modifier.padding(top = 3.dp),
                            widthFraction = 0.55f,
                        )
                    }
                }
            }
            return@Row
        }
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(avatarShape)
                .background(SquadColorTokens.Surface1),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = userName.take(1),
                style = SquadBuilderTheme.typography.headline19Bold,
                color = SquadColorTokens.AccentText,
            )
        }
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(
                text = userName,
                style = SquadBuilderTheme.typography.headline17Bold,
                color = SquadColorTokens.TextPrimary,
            )
            Row(
                modifier = Modifier.padding(top = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(SquadColorTokens.BrandKakao),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DesignSystemR.drawable.ic_kakao),
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
                        tint = KakaoLabel,
                    )
                }
                Text(
                    text = stringResource(R.string.profile_login_type),
                    modifier = Modifier.padding(start = 5.dp),
                    style = SquadBuilderTheme.typography.label2Regular,
                    color = SquadColorTokens.TextTertiary,
                )
            }
        }
    }
}

@Composable
private fun GuestLoginCard(
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.lg))
            .background(SquadColorTokens.Surface1)
            .padding(horizontal = 18.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.profile_guest_title),
            style = SquadBuilderTheme.typography.headline17Bold,
            color = SquadColorTokens.TextPrimary,
        )
        Text(
            text = stringResource(R.string.profile_guest_description),
            modifier = Modifier.padding(top = 6.dp),
            style = SquadBuilderTheme.typography.label2Regular,
            color = SquadColorTokens.TextTertiary,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = SquadColorTokens.BrandKakao, contentColor = KakaoLabel),
        ) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_kakao),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = KakaoLabel,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.profile_guest_button), style = SquadBuilderTheme.typography.body15Bold)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 26.dp, bottom = 12.dp),
        style = SquadBuilderTheme.typography.title16Bold,
        color = SquadColorTokens.TextPrimary,
    )
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.lg))
            .background(SquadColorTokens.Surface1),
    ) { content() }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = SquadColorTokens.Line)
}

@Composable
private fun SettingsRow(
    title: String,
    titleColor: Color = SquadColorTokens.TextPrimary,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = SquadBuilderTheme.typography.body2Medium,
            color = titleColor,
        )
        trailing?.invoke()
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

@DevicePreview
@Composable
private fun ProfileUiNameLoadingPreview() {
    ProfileUi(
        state = profileUiStateMock.copy(
            userName = null,
        ),
    )
}
