// 자동 생성 파일 — squad-design 레포의 tokens/tokens.json 을 고친 뒤 npm run build 로 다시 만드세요. 직접 수정 금지.
@file:Suppress("ktlint:standard:max-line-length", "MaxLineLength")

package com.wiseduck.squadbuilder.core.designsystem.theme

/** 유니폼 SVG 경로 (viewBox 0 0 40 40). Body만 팀 색, Cuffs·Collar는 검정 반투명으로 그린다. */
object SquadKitPaths {
    const val VIEWPORT = 40f

    object ShirtGk {
        const val Body = "M13.2 3.5 5.4 7.4Q3.4 8.4 3 10.6L.9 27.3l5.3.9 3.7-12.2V35a1.5 1.5 0 0 0 1.5 1.5h17.2a1.5 1.5 0 0 0 1.5-1.5V16l3.7 12.2 5.3-.9L37 10.6q-.4-2.2-2.4-3.2L26.8 3.5C25.6 6.3 23 8 20 8s-5.6-1.7-6.8-4.5Z"
        const val Cuffs = "M1.2 25l5.6.9-.6 2.3-5.3-.9ZM38.8 25l-5.6.9.6 2.3 5.3-.9Z"
        const val Collar = "M13.6 4.2C14.9 6.8 17.2 8.4 20 8.4s5.1-1.6 6.4-4.2"
    }

    object Shirt {
        const val Body = "M13.2 3.5 5.4 7.4Q3.6 8.3 2.8 10.2L1.5 14.6l6.3 3.1 2.1-2.2V35a1.5 1.5 0 0 0 1.5 1.5h17.2a1.5 1.5 0 0 0 1.5-1.5V15.5l2.1 2.2 6.3-3.1-1.3-4.4q-.8-1.9-2.6-2.8L26.8 3.5C25.6 6.3 23 8 20 8s-5.6-1.7-6.8-4.5Z"
        const val Cuffs = "M2.2 12.3l6.6 3.2-1 2.2-6.3-3.1ZM37.8 12.3l-6.6 3.2 1 2.2 6.3-3.1Z"
        const val Collar = "M13.6 4.2C14.9 6.8 17.2 8.4 20 8.4s5.1-1.6 6.4-4.2"
    }

    object Vest {
        const val Body = "M13.6 4.2 10.4 5.8Q12.4 11 9.9 15.8V35a1.5 1.5 0 0 0 1.5 1.5h17.2a1.5 1.5 0 0 0 1.5-1.5V15.8Q27.6 11 29.6 5.8L26.4 4.2C25.2 9 22.8 11.6 20 11.6S14.8 9 13.6 4.2Z"
    }
}
