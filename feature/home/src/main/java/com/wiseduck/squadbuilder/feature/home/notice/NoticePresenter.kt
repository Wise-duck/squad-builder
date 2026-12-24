package com.wiseduck.squadbuilder.feature.home.notice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.wiseduck.squadbuilder.core.data.api.repository.RemoteConfigRepository
import com.wiseduck.squadbuilder.core.data.api.repository.UserRepository
import com.wiseduck.squadbuilder.feature.screens.NoticeScreen
import com.wiseduck.squadbuilder.feature.screens.WebViewScreen
import com.wiseduck.squadbuilder.feature.screens.WebViewType
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.components.ActivityRetainedComponent
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.first

class NoticePresenter @AssistedInject constructor(
    @Assisted private val navigator: Navigator,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val userRepository: UserRepository,
) : Presenter<NoticeUiState> {

    @CircuitInject(NoticeScreen::class, ActivityRetainedComponent::class)
    @AssistedFactory
    fun interface Factory {
        fun create(navigator: Navigator): NoticePresenter
    }

    @Composable
    override fun present(): NoticeUiState {
        val notices = remember { remoteConfigRepository.getNotices().toPersistentList() }

        var seenNoticeId by rememberRetained { mutableStateOf<Int?>(null) }

        LaunchedEffect(Unit) {
            if (seenNoticeId == null) seenNoticeId = userRepository.lastSeenNoticeId.first()
            notices.maxOfOrNull { it.id }?.let { userRepository.setLastSeenNoticeId(it) }
        }

        val (newNotices, pastNotices) = remember(notices, seenNoticeId) {
            notices.partition { it.id > (seenNoticeId ?: Int.MAX_VALUE) }
        }

        return NoticeUiState(
            isLoading = seenNoticeId == null,
            newNotices = newNotices.toPersistentList(),
            pastNotices = pastNotices.toPersistentList(),
            eventSink = { event ->
                when (event) {
                    NoticeUiEvent.OnBackClick -> navigator.pop()
                    is NoticeUiEvent.OnNoticeClick -> event.notice.url?.let { url ->
                        navigator.goTo(WebViewScreen(url = url, type = WebViewType.NOTICE_DETAIL))
                    }
                }
            },
        )
    }
}
