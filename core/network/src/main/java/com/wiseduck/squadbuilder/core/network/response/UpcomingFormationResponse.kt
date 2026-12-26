package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.Serializable

@Serializable
data class UpcomingFormationResponse(
    val teamId: Int,
    val teamName: String,
    val formationId: Int,
    val name: String,
    val matchAt: String,
    val matchPlace: String? = null,
    val opponent: String? = null,
)
