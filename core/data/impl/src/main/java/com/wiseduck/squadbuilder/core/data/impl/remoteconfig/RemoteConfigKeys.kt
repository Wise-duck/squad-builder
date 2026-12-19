package com.wiseduck.squadbuilder.core.data.impl.remoteconfig

/** Firebase Remote Config 키. 콘솔의 매개변수 이름과 같아야 한다. */
internal object RemoteConfigKeys {
    const val LATEST_VERSION = "LatestVersion"
    const val MINIMUM_VERSION = "MinimumVersion"
    const val FEATURE_MATCH_SCHEDULE = "feature_match_schedule"
    const val FEATURE_CONTINUE_CARD = "feature_continue_card"
    const val HOME_NOTICES = "home_notices"

    /** 설정을 받아오지 못했을 때(첫 실행·오프라인)의 값. 앱 동작의 기준점이 된다. */
    val DEFAULTS: Map<String, Any> = mapOf(
        FEATURE_MATCH_SCHEDULE to false,
        FEATURE_CONTINUE_CARD to true,
        HOME_NOTICES to "[]",
    )
}
