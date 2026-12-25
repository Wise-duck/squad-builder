package com.wiseduck.squadbuilder.feature.edit.formation.share

import androidx.compose.runtime.Immutable
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.Placement
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.formation.data.getPositionForCoordinates
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentSet
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 공유 카드에 그릴 선수. [position]은 지금 서 있는 자리에서 판단한 GK/DF/MF/FW. */
@Immutable
data class ShareCardPlayer(
    val number: String,
    val name: String,
    val position: String,
    val point: PitchPoint,
)

/** 한 쿼터 카드. [bench]는 이번 쿼터에 쉬는 선수 이름(등번호 순). */
@Immutable
data class QuarterShareCard(
    val quarter: Int,
    val players: ImmutableList<ShareCardPlayer>,
    val bench: ImmutableList<String>,
    val referee: String,
)

@Immutable
data class ShareContent(
    val teamName: String,
    val formationName: String,
    val quarters: ImmutableList<QuarterShareCard>,
    /** 경기 일정 기능이 켜져 있고 정보가 있을 때만. 카드 오른쪽 위 일시와 부제목 상대 팀에 쓴다. */
    val matchInfo: MatchInfo? = null,
)

/** 카드 오른쪽 위 일시: "SUN 12.20 · 08:00". 카드 그래픽 톤에 맞춰 영어 대문자로 고정한다. */
fun shareDateLabel(matchAtMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    DateTimeFormatter.ofPattern("EEE MM.dd · HH:mm", Locale.ENGLISH)
        .format(Instant.ofEpochMilli(matchAtMillis).atZone(zone))
        .uppercase(Locale.ENGLISH)

/**
 * 공유 방식. 쿼터별(켠 쿼터마다 카드 1장)과 4쿼터 모아보기(1장) 중 하나라 둘이 섞이지 않는다.
 */
@Immutable
sealed interface ShareSelection {
    data class Quarters(val quarters: ImmutableSet<Int>) : ShareSelection

    data object AllQuarters : ShareSelection
}

/** 쿼터 토글. 모아보기 상태에서 누르면 그 쿼터 하나만 켠 쿼터별 방식으로 바뀐다. */
fun ShareSelection.toggle(quarter: Int): ShareSelection = when (this) {
    ShareSelection.AllQuarters -> ShareSelection.Quarters(persistentSetOf(quarter))
    is ShareSelection.Quarters -> ShareSelection.Quarters(
        (if (quarter in quarters) quarters - quarter else quarters + quarter).toSortedSet().toPersistentSet(),
    )
}

/** 공유할 이미지 수. 0이면 공유 버튼을 막는다. */
val ShareSelection.imageCount: Int
    get() = when (this) {
        ShareSelection.AllQuarters -> 1
        is ShareSelection.Quarters -> quarters.size
    }

private val POSITION_ORDER = listOf("GK", "DF", "MF", "FW")

/**
 * 저장된 자리 키(LB, CDM, ST …)를 카드 명단용 GK/DF/MF/FW로 묶는다.
 * 키가 없으면(구역 밖) 선수 등록 포지션을 쓴다.
 */
fun slotGroup(slotKey: String, fallback: String): String = when {
    slotKey == "GK" -> "GK"
    slotKey.endsWith("B") -> "DF"
    slotKey.contains("M") -> "MF"
    slotKey.isNotEmpty() -> "FW"
    else -> fallback
}

/**
 * 4쿼터 공유 카드 데이터를 만든다. 명단은 GK → DF → MF → FW, 같은 줄은 왼쪽부터.
 * 빈 자리는 카드에 그리지 않는다.
 */
fun buildShareContent(
    teamName: String,
    formationName: String,
    placementsByQuarter: Map<Int, List<Placement>>,
    roster: List<TeamPlayer>,
    referees: Map<Int, String>,
): ShareContent = ShareContent(
    teamName = teamName,
    formationName = formationName,
    quarters = (1..4).map { quarter ->
        val assigned = placementsByQuarter[quarter].orEmpty().filter { it.playerId != null }
        val players = assigned
            .map { placement ->
                ShareCardPlayer(
                    number = placement.playerBackNumber,
                    name = placement.playerName,
                    position = slotGroup(
                        getPositionForCoordinates(placement.coordX, placement.coordY),
                        placement.playerPosition,
                    ),
                    point = PitchPoint(placement.coordX, placement.coordY),
                )
            }
            .sortedWith(compareBy({ POSITION_ORDER.indexOf(it.position).let { i -> if (i < 0) POSITION_ORDER.size else i } }, { it.point.x }))
        val playingIds = assigned.mapNotNull { it.playerId }.toSet()
        QuarterShareCard(
            quarter = quarter,
            players = players.toPersistentList(),
            bench = roster.filter { it.id !in playingIds }.sortedBy { it.backNumber }.map { it.name }.toPersistentList(),
            referee = referees[quarter].orEmpty(),
        )
    }.toPersistentList(),
)
