// 자동 생성 파일 — squad-design 레포의 tokens/tokens.json 을 고친 뒤 npm run build 로 다시 만드세요. 직접 수정 금지.
package com.wiseduck.squadbuilder.core.designsystem.theme

import androidx.compose.ui.graphics.Color

object SquadColorTokens {
    /** 앱 배경. OLED에서 픽셀이 꺼져 배터리 절약, 야외 직사광에서 대비 확보 */
    val Bg = Color(0xFF000000)

    /** 카드, 시트, 벤치 타일 */
    val Surface1 = Color(0xFF111113)

    /** 칩, 보조 버튼, 입력창 */
    val Surface2 = Color(0xFF1B1B1F)

    /** 선택된 쿼터 탭, 빈 출전 칸 */
    val Surface3 = Color(0xFF26262B)

    val Line = Color(0xFF222226)

    val TextPrimary = Color(0xFFF4F4F6)

    val TextSecondary = Color(0xFFA2A2AB)

    val TextTertiary = Color(0xFF68686F)

    /** 저장, 선택 상태, 출전 바. 한 화면에 채운 버튼은 하나만 */
    val Accent = Color(0xFF9B5CFF)

    /** 검정 배경 위 보라 텍스트 (accent보다 밝게 해서 대비 확보) */
    val AccentText = Color(0xFFB68AFF)

    /** accent 16% — 태그, 추천 카드 배경 */
    val AccentSoft = Color(0x299B5CFF)

    /** 계정 탈퇴처럼 되돌릴 수 없는 동작의 텍스트 */
    val Danger = Color(0xFFFF6B5E)

    /** 필드 선수 기본 유니폼. 팀별 kitColor로 대체됨 */
    val KitField = Color(0xFF8E4DFF)

    val KitFieldNumber = Color(0xFFFFFFFF)

    /** 골키퍼 유니폼. 실제 경기처럼 필드와 확실히 다른 형광색 */
    val KitGk = Color(0xFFE8FF3A)

    val KitGkNumber = Color(0xFF111111)

    /** 용병이 유니폼 위에 입는 조끼 */
    val KitGuestVest = Color(0xFFF2F2F4)

    val KitTeam1 = Color(0xFF8E4DFF)

    val KitTeam2 = Color(0xFFF2F2F4)

    val KitTeam3 = Color(0xFF2F6BFF)

    val KitTeam4 = Color(0xFFE5484D)

    /** 야간 조명 경기장 톤. 보라 셔츠가 묻히지 않게 채도를 낮춤 */
    val PitchGrassA = Color(0xFF173A24)

    val PitchGrassB = Color(0xFF153521)

    val PitchChalk = Color(0x52FFFFFF)

    val PositionGk = Color(0xFFF2C94C)

    val PositionDf = Color(0xFF5AA9FF)

    val PositionMf = Color(0xFF3FD18B)

    val PositionFw = Color(0xFFFF6B5E)

    val BrandKakao = Color(0xFFFEE500)

    /** 공유 카드 배경. 중계 그래픽처럼 검정에 보라를 살짝 섞어 앱 화면과 구분되게 */
    val ShareBackground = Color(0xFF0F0A1C)

    /** 공유 카드의 팀명·등번호 같은 보조 강조 글자 */
    val ShareLabel = Color(0xFFC9A6FF)
}
