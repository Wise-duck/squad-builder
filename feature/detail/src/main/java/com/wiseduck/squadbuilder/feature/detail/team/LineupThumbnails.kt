package com.wiseduck.squadbuilder.feature.detail.team

import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.model.Placement

/**
 * 서버가 썸네일을 내려주지 않을 때(구버전 서버) 상세 API로 보충할 최대 개수.
 * 라인업은 팀당 최대 32개라 전부 부르면 요청이 너무 많아진다. 화면 첫 줄 몇 개만 채운다.
 */
const val MAX_THUMBNAIL_DETAIL_REQUESTS = 6

/** 목록을 최신순으로 정렬한다. createdAt은 ISO-8601 문자열이라 문자열 비교로 순서가 맞는다. */
fun List<FormationListItem>.sortedForLineupGrid(): List<FormationListItem> =
    sortedWith(compareByDescending<FormationListItem> { it.createdAt }.thenByDescending { it.formationId })

/** 썸네일이 비어 있는 라인업 중 상세를 불러올 id. 정렬된 목록의 앞에서부터 [limit]개까지. */
fun List<FormationListItem>.formationIdsNeedingDetail(limit: Int = MAX_THUMBNAIL_DETAIL_REQUESTS): List<Int> =
    filter { it.thumbnail.isEmpty() }.take(limit).map { it.formationId }

/** 상세 배치에서 1쿼터에 배정된 선수 위치만 뽑는다. 빈 자리는 썸네일에 그리지 않는다. */
fun List<Placement>.firstQuarterPoints(): List<PitchPoint> =
    filter { it.quarter == 1 && it.playerId != null }.map { PitchPoint(it.coordX, it.coordY) }
