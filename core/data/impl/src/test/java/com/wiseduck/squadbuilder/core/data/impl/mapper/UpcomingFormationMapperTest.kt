package com.wiseduck.squadbuilder.core.data.impl.mapper

import com.wiseduck.squadbuilder.core.network.response.UpcomingFormationResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class UpcomingFormationMapperTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `reads the server response and ignores fields home does not use`() {
        val model = json.decodeFromString<UpcomingFormationResponse>(
            """{"formationId":12,"name":"12/20 vs 강남","createdAt":"2026-12-19T03:00:00Z","thumbnail":[],
                "filledQuarters":3,"matchAt":"2026-12-19T23:00:00Z","opponent":" ","teamId":3,"teamName":"라인업 FC"}""",
        ).toModel()

        assertEquals(12, model.formationId)
        assertEquals("라인업 FC", model.teamName)
        assertEquals(Instant.parse("2026-12-19T23:00:00Z").toEpochMilli(), model.matchAtMillis)
        assertNull(model.opponent)
        assertNull(model.place)
    }
}
