package com.wiseduck.squadbuilder.feature.login

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadLogo
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadLogoSize
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import com.wiseduck.squadbuilder.core.ui.SquadBuilderScaffold
import com.wiseduck.squadbuilder.core.ui.component.MiniPitch
import com.wiseduck.squadbuilder.feature.login.mock.loginUiStateMock
import com.wiseduck.squadbuilder.feature.screens.LoginScreen
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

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

// 시작 화면 미리보기용 4-3-3 배치와 등번호. 실제 보드와 같은 피치·셔츠로 앱이 무엇을 하는지 보여준다.
private val PreviewFormation = listOf(
    PitchPoint(0.5f, 0.9f),
    PitchPoint(0.14f, 0.71f), PitchPoint(0.37f, 0.74f), PitchPoint(0.63f, 0.74f), PitchPoint(0.86f, 0.71f),
    PitchPoint(0.25f, 0.5f), PitchPoint(0.5f, 0.55f), PitchPoint(0.75f, 0.5f),
    PitchPoint(0.17f, 0.24f), PitchPoint(0.5f, 0.18f), PitchPoint(0.83f, 0.24f),
).map { ThumbnailPlayer(it) }.toPersistentList()

// 시안(폭 340에서 296×250) 비율. 높이를 고정하면 넓은 화면에서 피치가 납작해지므로 비율로 맞춘다.
private const val PREVIEW_PITCH_ASPECT_RATIO = 296f / 250f

private val PreviewNumbers = persistentListOf("1", "2", "4", "5", "3", "8", "6", "10", "7", "9", "11")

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
            .padding(start = 22.dp, end = 22.dp, top = 32.dp, bottom = 38.dp),
    ) {
        SquadLogo(size = SquadLogoSize.Large)
        Text(
            text = stringResource(R.string.login_headline),
            modifier = Modifier.padding(top = 28.dp),
            style = SquadBuilderTheme.typography.display27Bold,
            color = SquadColorTokens.TextPrimary,
        )
        MiniPitch(
            players = PreviewFormation,
            numbers = PreviewNumbers,
            modifier = Modifier
                .padding(top = 28.dp)
                .fillMaxWidth()
                .aspectRatio(PREVIEW_PITCH_ASPECT_RATIO),
        )
        Spacer(modifier = Modifier.weight(1f))
        SocialLoginButton(
            icon = DesignSystemR.drawable.ic_kakao,
            text = stringResource(R.string.login_button_kakao_start),
            containerColor = SquadColorTokens.BrandKakao,
            contentColor = KakaoLabel,
            iconTint = KakaoLabel,
            onClick = { state.eventSink(LoginUiEvent.OnSocialLoginButtonClick(SocialProvider.KAKAO)) },
        )
        SocialLoginButton(
            icon = DesignSystemR.drawable.ic_google,
            text = stringResource(R.string.login_button_google_start),
            containerColor = Color.White,
            contentColor = Color.Black,
            iconTint = Color.Unspecified,
            onClick = { state.eventSink(LoginUiEvent.OnSocialLoginButtonClick(SocialProvider.GOOGLE)) },
            modifier = Modifier.padding(top = 8.dp),
        )
        TextButton(
            onClick = { state.eventSink(LoginUiEvent.OnBrowseAsGuestClick) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .height(44.dp),
        ) {
            Text(
                text = stringResource(R.string.login_browse_as_guest),
                style = SquadBuilderTheme.typography.label1Medium,
                color = SquadColorTokens.TextSecondary,
            )
        }
    }
}

@Composable
private fun SocialLoginButton(
    @DrawableRes icon: Int,
    text: String,
    containerColor: Color,
    contentColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = iconTint,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, style = SquadBuilderTheme.typography.body15Bold)
    }
}

// 카카오 로그인 버튼 라벨 색 (디자인 #191600)
private val KakaoLabel = Color(0xFF191600)

@ComponentPreview
@Composable
private fun LoginUiPreview() {
    SquadBuilderTheme {
        LoginUi(
            state = loginUiStateMock,
        )
    }
}
