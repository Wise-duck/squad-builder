package com.wiseduck.squadbuilder.feature.login

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.MiniPitch
import com.wiseduck.squadbuilder.feature.login.mock.loginUiStateMock
import com.wiseduck.squadbuilder.feature.screens.LoginScreen
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.persistentListOf

@CircuitInject(LoginScreen::class, ActivityRetainedComponent::class)
@Composable
fun LoginUi(
    modifier: Modifier = Modifier,
    state: LoginUiState,
) {
    HandleLoginSideEffect(
        state = state,
        eventSink = state.eventSink,
    )

    SquadBuilderScaffold(
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            LoginUiContent(
                state = state,
            )
        }
    }
}

// 로그인 화면 미리보기용 4-4-2 배치. 실제 보드와 같은 피치·셔츠로 앱이 무엇을 하는지 보여준다.
private val PreviewFormation = persistentListOf(
    PitchPoint(0.5f, 0.88f),
    PitchPoint(0.16f, 0.71f), PitchPoint(0.38f, 0.74f), PitchPoint(0.62f, 0.74f), PitchPoint(0.84f, 0.71f),
    PitchPoint(0.16f, 0.46f), PitchPoint(0.38f, 0.5f), PitchPoint(0.62f, 0.5f), PitchPoint(0.84f, 0.46f),
    PitchPoint(0.37f, 0.22f), PitchPoint(0.63f, 0.22f),
)

/**
 * 시작 화면 겸 로그인 화면. 온보딩 직후, 게스트 홈의 로그인 버튼, 세션 만료 때 열린다.
 * 무슨 앱인지 한 문장 + 실제 보드 모양을 보여주고, 로그인 없이 둘러보기 길도 함께 둔다.
 */
@Composable
private fun LoginUiContent(
    state: LoginUiState,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Icon(
            modifier = Modifier.width(150.dp),
            painter = painterResource(com.wiseduck.squadbuilder.core.designsystem.R.drawable.ic_app_name),
            contentDescription = "Squad Builder",
            tint = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.login_headline),
            style = SquadBuilderTheme.typography.title2SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            MiniPitch(points = PreviewFormation, modifier = Modifier.fillMaxHeight())
        }
        Button(
            onClick = { state.eventSink(LoginUiEvent.OnKakaoLoginButtonClick) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = KakaoYellow, contentColor = KakaoLabel),
        ) {
            Icon(
                painter = painterResource(com.wiseduck.squadbuilder.core.designsystem.R.drawable.ic_kakao),
                contentDescription = null,
                tint = KakaoLabel,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.login_button_kakao_start), style = SquadBuilderTheme.typography.body1Bold)
        }
        TextButton(
            onClick = { state.eventSink(LoginUiEvent.OnBrowseAsGuestClick) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.login_browse_as_guest),
                style = SquadBuilderTheme.typography.label1Medium,
                color = SquadColorTokens.TextSecondary,
            )
        }
    }
}

// 카카오 로그인 버튼 색 (카카오 디자인 가이드: 배경 #FEE500, 라벨 85% 검정)
private val KakaoYellow = Color(0xFFFEE500)
private val KakaoLabel = Color(0xD9000000)

@ComponentPreview
@Composable
private fun LoginUiPreview() {
    SquadBuilderTheme {
        LoginUi(
            state = loginUiStateMock,
        )
    }
}
