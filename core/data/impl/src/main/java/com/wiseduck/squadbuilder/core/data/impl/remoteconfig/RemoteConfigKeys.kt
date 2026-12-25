// 자동 생성 파일 — squad-contract 레포의 JSON 을 고친 뒤 npm run build 로 다시 만드세요. 직접 수정 금지.
package com.wiseduck.squadbuilder.core.data.impl.remoteconfig

internal object RemoteConfigKeys {
    const val LATEST_VERSION = "LatestVersion"
    const val MINIMUM_VERSION = "MinimumVersion"
    const val FEATURE_MATCH_SCHEDULE = "feature_match_schedule"
    const val FEATURE_CONTINUE_CARD = "feature_continue_card"
    const val HOME_NOTICES = "home_notices"

    val DEFAULTS: Map<String, Any> = mapOf(
        LATEST_VERSION to "",
        MINIMUM_VERSION to "",
        FEATURE_MATCH_SCHEDULE to false,
        FEATURE_CONTINUE_CARD to true,
        HOME_NOTICES to "[]",
    )
}
