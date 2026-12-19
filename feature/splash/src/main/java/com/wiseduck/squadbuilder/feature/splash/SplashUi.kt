package com.wiseduck.squadbuilder.feature.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.DevicePreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.ui.component.SquadBuilderDialog
import com.wiseduck.squadbuilder.feature.screens.SplashScreen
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
        Column(
            modifier = Modifier
                .padding(SquadBuilderTheme.spacing.spacing8),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                modifier = Modifier.width(200.dp),
                painter = painterResource(R.drawable.ic_app_name),
                contentDescription = "Squad Builder App Name",
                tint = MaterialTheme.colorScheme.onSurface,
            )
            Image(
                modifier = Modifier.size(250.dp),
                painter = painterResource(id = com.wiseduck.squadbuilder.core.designsystem.R.drawable.ic_launcher_foreground),
                contentDescription = "SquadBuilder App Logo",
            )
        }

        if (state.isUpdateDialogVisible) {
            SquadBuilderDialog(
                onConfirmRequest = {
                    state.eventSink(SplashUiEvent.OnUpdateButtonClick)
                },
                confirmButtonText = stringResource(R.string.update_dialog_confirm_text_button),
                title = stringResource(R.string.update_dialog_title),
                description = stringResource(R.string.update_dialog_description),
            )
        }

        if (state.isUpdateCheckFailedDialogVisible) {
            SquadBuilderDialog(
                onConfirmRequest = {
                    state.eventSink(SplashUiEvent.OnRetryUpdateCheckClick)
                },
                confirmButtonText = stringResource(R.string.update_check_failed_dialog_retry_button),
                title = stringResource(R.string.update_check_failed_dialog_title),
                description = stringResource(R.string.update_check_failed_dialog_description),
                properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            )
        }
    }
}

@DevicePreview
@Composable
fun SplashUiPreview() {
    SplashUi(
        state = splashUiStateMock,
    )
}

@DevicePreview
@Composable
fun SplashUiUpdatePreview() {
    SplashUi(
        state = splashUiStateMock.copy(
            isUpdateDialogVisible = true,
        ),
    )
}
