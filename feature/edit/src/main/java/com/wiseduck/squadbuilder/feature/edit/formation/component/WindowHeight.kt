package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LowScreenHeight = 758.dp

@Composable
internal fun windowHeight(): Dp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }

@Composable
internal fun isLowScreen(): Boolean {
    val density = LocalDensity.current
    val systemBars = WindowInsets.systemBars
    val systemBarsHeight = with(density) { (systemBars.getTop(density) + systemBars.getBottom(density)).toDp() }
    return windowHeight() - systemBarsHeight < LowScreenHeight
}
