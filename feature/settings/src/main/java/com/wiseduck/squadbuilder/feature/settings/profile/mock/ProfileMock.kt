package com.wiseduck.squadbuilder.feature.settings.profile.mock

import com.wiseduck.squadbuilder.core.model.LinkedAccount
import com.wiseduck.squadbuilder.core.model.MergeTeam
import com.wiseduck.squadbuilder.core.model.SocialProvider
import com.wiseduck.squadbuilder.feature.settings.profile.AccountMergeState
import com.wiseduck.squadbuilder.feature.settings.profile.ProfileUiState
import kotlinx.collections.immutable.persistentListOf

internal val profileUiStateMock = ProfileUiState(
    isLoading = false,
    isLoggedIn = true,
    userName = "송하람",
    linkedAccounts = persistentListOf(LinkedAccount(SocialProvider.KAKAO, "squad@kakao.com")),
    eventSink = {},
)

internal val accountMergeStateMock = AccountMergeState(
    mergeToken = "",
    provider = SocialProvider.GOOGLE,
    accountEmail = "squad@gmail.com",
    maxTeams = 2,
    teams = persistentListOf(
        MergeTeam(id = 1, name = "FC 새벽", isCurrentAccount = true),
        MergeTeam(id = 2, name = "회사 축구팀", isCurrentAccount = true),
        MergeTeam(id = 3, name = "주말 풋살", isCurrentAccount = false),
        MergeTeam(id = 4, name = "대학 동문 FC", isCurrentAccount = false),
    ),
)
