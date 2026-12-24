package com.wiseduck.squadbuilder.feature.home.notice

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.wiseduck.squadbuilder.core.model.Notice
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class NoticeUiState(
    val isLoading: Boolean = false,
    val newNotices: ImmutableList<Notice> = persistentListOf(),
    val pastNotices: ImmutableList<Notice> = persistentListOf(),
    val eventSink: (NoticeUiEvent) -> Unit,
) : CircuitUiState

sealed interface NoticeUiEvent : CircuitUiEvent {
    data object OnBackClick : NoticeUiEvent

    data class OnNoticeClick(val notice: Notice) : NoticeUiEvent
}
