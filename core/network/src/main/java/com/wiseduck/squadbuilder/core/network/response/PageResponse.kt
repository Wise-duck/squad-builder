package com.wiseduck.squadbuilder.core.network.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PageResponse<T>(
    @SerialName("content")
    val content: List<T>,
    @SerialName("hasNext")
    val hasNext: Boolean,
    @SerialName("totalCount")
    val totalCount: Int,
)
