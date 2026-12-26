package com.wiseduck.squadbuilder.feature.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadSplashLogo
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.feature.screens.SplashScreen
import com.wiseduck.squadbuilder.feature.splash.component.SplashDialog
import com.wiseduck.squadbuilder.feature.splash.mock.splashUiStateMock
import dagger.hilt.android.components.ActivityRetainedComponent

@CircuitInject(SplashScreen::class, ActivityRetainedComponent::class)
@Composable
fun SplashUi(
    modifier: Modifier = Modifier,
    state: SplashUiState,
) {
    HandleSplashSideEffect(
        state = state,
        eventSink = state.eventSink,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        if (!state.isUpdateDialogVisible && !state.isUpdateCheckFailedDialogVisible) {
            SquadSplashLogo()
        }

        if (state.isUpdateDialogVisible) {
            SplashDialog(
                title = stringResource(R.string.update_dialog_title),
                description = stringResource(R.string.update_dialog_description),
                confirmButtonText = stringResource(R.string.update_dialog_confirm_text_button),
                onConfirmClick = {
                    state.eventSink(SplashUiEvent.OnUpdateButtonClick)
                },
            )
        }

        if (state.isUpdateCheckFailedDialogVisible) {
            SplashDialog(
                title = stringResource(R.string.update_check_failed_dialog_title),
                description = stringResource(R.string.update_check_failed_dialog_description),
                confirmButtonText = stringResource(R.string.update_check_failed_dialog_retry_button),
                onConfirmClick = {
                    state.eventSink(SplashUiEvent.OnRetryUpdateCheckClick)
                },
            )
        }
    }
}

@DevicePreview
@Composable
fun SplashUiPreview() {
    SquadBuilderTheme {
        SplashUi(
            state = splashUiStateMock,
        )
    }
}

@DevicePreview
@Composable
fun SplashUiUpdatePreview() {
    SquadBuilderTheme {
        SplashUi(
            state = splashUiStateMock.copy(
                isUpdateDialogVisible = true,
            ),
        )
    }
}

@DevicePreview
@Composable
fun SplashUiUpdateCheckFailedPreview() {
    SquadBuilderTheme {
        SplashUi(
            state = splashUiStateMock.copy(
                isUpdateCheckFailedDialogVisible = true,
            ),
        )
    }
}
