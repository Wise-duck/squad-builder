package com.wiseduck.squadbuilder.feature.home.notice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.slack.circuit.codegen.annotations.CircuitInject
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

        // 목록을 열면 모두 읽은 것으로 보고 홈 알림 아이콘의 점을 끈다
        LaunchedEffect(notices) {
            notices.maxOfOrNull { it.id }?.let { userRepository.setLastSeenNoticeId(it) }
        }

        return NoticeUiState(
            notices = notices,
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
