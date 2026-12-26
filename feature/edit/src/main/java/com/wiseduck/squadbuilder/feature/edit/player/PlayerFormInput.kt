package com.wiseduck.squadbuilder.feature.edit.player

import androidx.compose.runtime.Immutable
import com.wiseduck.squadbuilder.core.model.TeamPlayer

@Immutable
data class PlayerFormInput(
    val numberText: String = "",
    val name: String = "",
    val position: String? = null,
    val isGuest: Boolean = false,
) {
    val backNumber: Int? get() = if (isGuest) null else numberText.toIntOrNull()?.takeIf { it > 0 }

    val isValid: Boolean get() = name.isNotBlank() && position != null && (isGuest || backNumber != null)
}

fun TeamPlayer?.toFormInput(): PlayerFormInput = PlayerFormInput(
    numberText = this?.backNumber?.toString().orEmpty(),
    name = this?.name.orEmpty(),
    position = this?.position?.takeIf { it in ROSTER_POSITIONS },
    isGuest = this?.isGuest ?: false,
)
