package com.wiseduck.squadbuilder.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DefaultTypography = SquadBuilderTypography()
private val DefaultSpacing = SquadBuilderSpacing()
private val DefaultRadius = SquadBuilderRadius()
private val DefaultBorder = SquadBuilderBorder()

private val LocalTypography = staticCompositionLocalOf { DefaultTypography }
private val LocalSpacing = staticCompositionLocalOf { DefaultSpacing }
private val LocalRadius = staticCompositionLocalOf { DefaultRadius }
private val LocalBorder = staticCompositionLocalOf { DefaultBorder }

/**
 * 다크 고정 색 구성. 값의 근거는 squad-design 레포 tokens/tokens.json 의 $description 참고.
 * 라이트 테마는 아직 디자인이 없어 제공하지 않는다.
 */
private val DarkColors = darkColorScheme(
    primary = SquadColorTokens.Accent,
    onPrimary = Color.White,
    primaryContainer = SquadColorTokens.AccentSoft,
    onPrimaryContainer = SquadColorTokens.AccentText,

    secondary = SquadColorTokens.AccentText,
    onSecondary = Color.Black,

    tertiary = SquadColorTokens.AccentText,
    onTertiary = Color.Black,
    tertiaryContainer = SquadColorTokens.AccentSoft,
    onTertiaryContainer = SquadColorTokens.AccentText,

    background = SquadColorTokens.Bg,
    onBackground = SquadColorTokens.TextPrimary,

    surface = SquadColorTokens.Surface1,
    onSurface = SquadColorTokens.TextPrimary,

    surfaceVariant = SquadColorTokens.Surface2,
    onSurfaceVariant = SquadColorTokens.TextSecondary,

    outline = SquadColorTokens.Surface3,
    outlineVariant = SquadColorTokens.Line,
    error = SquadColorTokens.PositionFw,
    onError = Color.White,
)

@Composable
fun SquadBuilderTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTypography provides DefaultTypography,
        LocalSpacing provides DefaultSpacing,
        LocalRadius provides DefaultRadius,
        LocalBorder provides DefaultBorder,
    ) {
        MaterialTheme(
            colorScheme = DarkColors,
            content = content,
        )
    }
}

object SquadBuilderTheme {
    val typography: SquadBuilderTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalTypography.current

    val spacing: SquadBuilderSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current

    val radius: SquadBuilderRadius
        @Composable
        @ReadOnlyComposable
        get() = LocalRadius.current

    val border: SquadBuilderBorder
        @Composable
        @ReadOnlyComposable
        get() = LocalBorder.current
}
