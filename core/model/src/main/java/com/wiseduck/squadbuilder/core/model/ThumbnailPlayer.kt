package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class ThumbnailPlayer(
    val point: PitchPoint,
    val isGuest: Boolean = false,
)
