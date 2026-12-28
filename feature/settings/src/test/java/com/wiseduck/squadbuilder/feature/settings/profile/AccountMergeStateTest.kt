package com.wiseduck.squadbuilder.feature.settings.profile

import com.wiseduck.squadbuilder.core.model.MergeChoice
import com.wiseduck.squadbuilder.core.model.MergeTeam
import com.wiseduck.squadbuilder.core.model.SocialProvider
import kotlinx.collections.immutable.toImmutableList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountMergeStateTest {

    private fun state(teamCount: Int) = AccountMergeState(
        mergeToken = "",
        provider = SocialProvider.GOOGLE,
        accountEmail = null,
        maxTeams = 2,
        teams = (1..teamCount).map { MergeTeam(it, "팀$it", isCurrentAccount = it <= 2) }.toImmutableList(),
    )

    @Test
    fun keepsEveryTeamWhenWithinLimit() {
        val state = state(2)

        assertFalse(state.needsTeamChoice)
        assertEquals(MergeChoice(setOf(1, 2), emptySet()), state.toChoice())
    }

    @Test
    fun requiresExactlyMaxTeams() {
        val state = state(4)

        assertTrue(state.needsTeamChoice)
        assertNull(state.toChoice())
        assertNull(state.toggle(1).toChoice())
        assertEquals(MergeChoice(setOf(1, 4), setOf(2, 3)), state.toggle(1).toggle(4).toChoice())
    }

    @Test
    fun ignoresSelectionOverLimitButAllowsUnselecting() {
        val full = state(3).toggle(1).toggle(2)

        assertEquals(full, full.toggle(3))
        assertEquals(setOf(2, 3), full.toggle(1).toggle(3).selectedTeamIds)
    }

    @Test
    fun labelsTeamsByAccount() {
        val state = state(3)

        assertEquals(SocialProvider.KAKAO, state.providerOf(state.teams[0]))
        assertEquals(SocialProvider.GOOGLE, state.providerOf(state.teams[2]))
    }
}
