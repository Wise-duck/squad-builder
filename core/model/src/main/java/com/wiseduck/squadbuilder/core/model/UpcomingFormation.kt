package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class UpcomingFormation(
    val teamId: Int,
    val teamName: String,
    val formationId: Int,
    val name: String,
    val matchAtMillis: Long,
    val place: String?,
    val opponent: String?,
)
