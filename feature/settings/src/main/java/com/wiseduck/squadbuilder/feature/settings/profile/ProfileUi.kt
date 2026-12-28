package com.wiseduck.squadbuilder.feature.settings.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadMascot
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerBox
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerLine
import com.wiseduck.squadbuilder.core.designsystem.component.shimmer.ShimmerProvider
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.AdBanner
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderLoadingIndicator
import com.wiseduck.squadbuilder.feature.screens.ProfileScreen
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomBar
import com.wiseduck.squadbuilder.feature.screens.component.SquadBuilderBottomTab
import com.wiseduck.squadbuilder.feature.settings.R
import com.wiseduck.squadbuilder.feature.settings.profile.component.AccountMergeContent
import com.wiseduck.squadbuilder.feature.settings.profile.component.AccountMergeDialog
import com.wiseduck.squadbuilder.feature.settings.profile.component.SocialProviderBadge
import com.wiseduck.squadbuilder.feature.settings.profile.mock.profileUiStateMock
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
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

    val merge = state.merge
    if (merge != null && merge.needsTeamChoice) {
        BackHandler { state.eventSink(ProfileUiEvent.OnMergeCancel) }
        SquadBuilderScaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
            AccountMergeContent(
                merge = merge,
                onTeamClick = { state.eventSink(ProfileUiEvent.OnMergeTeamClick(it)) },
                onConfirm = { state.eventSink(ProfileUiEvent.OnMergeConfirm) },
                onCancel = { state.eventSink(ProfileUiEvent.OnMergeCancel) },
                modifier = Modifier.padding(innerPadding),
            )
            if (state.isLoading) {
                SquadBuilderLoadingIndicator()
            }
        }
        return
    }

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

    if (merge != null && !state.isLoading) {
        AccountMergeDialog(
            merge = merge,
            onConfirm = { state.eventSink(ProfileUiEvent.OnMergeConfirm) },
            onCancel = { state.eventSink(ProfileUiEvent.OnMergeCancel) },
        )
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
        Spacer(modifier = Modifier.height(14.dp))
        Column(modifier = Modifier.padding(horizontal = screenX)) {
            if (state.isLoggedIn) {
                ProfileHeader(
                    userName = state.userName,
                    loginProvider = state.loginProvider,
                    modifier = Modifier.padding(top = 12.dp),
                )
            } else {
                GuestHeader(
                    onLoginClick = { state.eventSink(ProfileUiEvent.OnLoginClick) },
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            if (state.isLoggedIn && state.linkedAccounts != null) {
                SectionTitle(stringResource(R.string.profile_section_linked))
                LinkedAccountsGroup(
                    accounts = state.linkedAccounts,
                    onLinkClick = { state.eventSink(ProfileUiEvent.OnLinkAccountClick(it)) },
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
    loginProvider: SocialProvider,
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
                SocialProviderBadge(provider = loginProvider, size = 16.dp)
                Text(
                    text = stringResource(loginProvider.loginTypeLabel),
                    modifier = Modifier.padding(start = 5.dp),
                    style = SquadBuilderTheme.typography.label2Regular,
                    color = SquadColorTokens.TextTertiary,
                )
            }
        }
    }
}

@Composable
private fun GuestHeader(
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(SquadBuilderTheme.radius.lg))
                .background(SquadColorTokens.Surface1),
            contentAlignment = Alignment.Center,
        ) {
            SquadMascot(height = 41.dp)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
        ) {
            Text(
                text = stringResource(R.string.profile_guest_title),
                style = SquadBuilderTheme.typography.headline17Bold,
                color = SquadColorTokens.TextPrimary,
            )
            Text(
                text = stringResource(R.string.profile_guest_description),
                modifier = Modifier.padding(top = 3.dp),
                style = SquadBuilderTheme.typography.label2Regular,
                color = SquadColorTokens.TextTertiary,
            )
        }
        SmallPillButton(text = stringResource(R.string.profile_guest_button), onClick = onLoginClick)
    }
}

@Composable
private fun SmallPillButton(
    text: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.height(34.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        contentPadding = PaddingValues(horizontal = 15.dp),
    ) {
        Text(text = text, style = SquadBuilderTheme.typography.label2SemiBold)
    }
}

@Composable
private fun LinkedAccountsGroup(
    accounts: ImmutableList<LinkedAccount>,
    onLinkClick: (SocialProvider) -> Unit,
) {
    SettingsGroup {
        SocialProvider.entries.forEachIndexed { index, provider ->
            if (index > 0) SettingsDivider()
            LinkedAccountRow(
                provider = provider,
                account = accounts.find { it.provider == provider },
                onLinkClick = { onLinkClick(provider) },
            )
        }
    }
}

@Composable
private fun LinkedAccountRow(
    provider: SocialProvider,
    account: LinkedAccount?,
    onLinkClick: () -> Unit,
) {
    val description = if (account == null) stringResource(provider.linkDescription) else account.email
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SocialProviderBadge(provider = provider, size = 28.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(provider.label),
                style = SquadBuilderTheme.typography.body2Medium,
                color = SquadColorTokens.TextPrimary,
            )
            description?.let {
                Text(
                    text = it,
                    style = SquadBuilderTheme.typography.caption1Regular,
                    color = SquadColorTokens.TextTertiary,
                )
            }
        }
        if (account == null) {
            SmallPillButton(text = stringResource(R.string.profile_link_button), onClick = onLinkClick)
        } else {
            Text(
                text = stringResource(R.string.profile_link_done),
                style = SquadBuilderTheme.typography.label2Regular,
                color = SquadColorTokens.TextTertiary,
            )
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

@DevicePreview
@Composable
private fun ProfileUiLinkedPreview() {
    ProfileUi(
        state = profileUiStateMock.copy(
            loginProvider = SocialProvider.GOOGLE,
            linkedAccounts = persistentListOf(
                LinkedAccount(SocialProvider.KAKAO, "squad@kakao.com"),
                LinkedAccount(SocialProvider.GOOGLE, "squad@gmail.com"),
            ),
        ),
    )
}
