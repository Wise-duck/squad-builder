package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.ThumbnailPlayer
import com.wiseduck.squadbuilder.core.network.response.FormationResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class FormationThumbnailMapperTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `reads guests and treats players without the field as regular players`() {
        val model = json.decodeFromString<FormationResponse>(
            """{"formationId":1,"name":"4-4-2","createdAt":"2026-12-30T03:00:00Z","thumbnail":[
                {"coordX":500,"coordY":880,"backNumber":1,"position":"GK"},
                {"coordX":250,"coordY":500,"position":"MF","guest":true}]}""",
        ).toModel()

        assertEquals(
            listOf(ThumbnailPlayer(PitchPoint(0.5f, 0.88f)), ThumbnailPlayer(PitchPoint(0.25f, 0.5f), isGuest = true)),
            model.thumbnail,
        )
    }
}
