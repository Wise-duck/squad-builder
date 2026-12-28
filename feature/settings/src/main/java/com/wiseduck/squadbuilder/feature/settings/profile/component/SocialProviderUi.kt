package com.wiseduck.squadbuilder.feature.settings.profile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

private const val ICON_RATIO = 0.62f
private val KakaoLabel = Color(0xFF191600)

@Composable
internal fun SocialProviderBadge(
    provider: SocialProvider,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val isKakao = provider == SocialProvider.KAKAO
    Box(
        modifier = modifier
            .size(size)
            .background(if (isKakao) SquadColorTokens.BrandKakao else Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (isKakao) DesignSystemR.drawable.ic_kakao else DesignSystemR.drawable.ic_google),
            contentDescription = null,
            modifier = Modifier.size(size * ICON_RATIO),
            tint = if (isKakao) KakaoLabel else Color.Unspecified,
        )
    }
}

@ComponentPreview
@Composable
private fun SocialProviderBadgePreview() {
    SquadBuilderTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SocialProviderBadge(provider = SocialProvider.KAKAO, size = 28.dp)
            SocialProviderBadge(provider = SocialProvider.GOOGLE, size = 28.dp)
        }
    }
}
