package com.wiseduck.squadbuilder.feature.edit.formation.share

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiseduck.squadbuilder.core.designsystem.component.kit.KitShirt
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.designsystem.theme.barlowCondensedDisplayFamily
import com.wiseduck.squadbuilder.core.designsystem.theme.barlowCondensedFamily
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.model.PitchPoint
import com.wiseduck.squadbuilder.core.ui.component.SoccerField
import com.wiseduck.squadbuilder.feature.edit.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/** 공유 카드 크기(4:5). 인스타그램 피드·단톡방 미리보기에서 잘리지 않는 비율. 캡처도 이 크기로 한다. */
val ShareCardWidth = 360.dp
val ShareCardHeight = 450.dp

private val SubtitleColor = Color(0xFFB7B0C8)
private val MutedColor = Color(0xFF7E7893)
private val NameLabelBackground = Color.Black.copy(alpha = 0.55f)

private val DisplayStyle = TextStyle(
    fontFamily = barlowCondensedDisplayFamily,
    fontWeight = FontWeight.ExtraBold,
    fontStyle = FontStyle.Italic,
    fontSize = 38.sp,
    lineHeight = 36.sp,
    letterSpacing = 0.38.sp,
    color = Color.White,
)

// 카드 좌우 여백·명단 열 폭 (디자인 공유 카드 기준)
private val CardPaddingX = 14.dp
private val RosterWidth = 92.dp
private val CardPitchRadius = 6.dp
private val SlotTagHeight = 8.dp
private val SlotTagOverlap = 2.dp
private val SlotTagShape = RoundedCornerShape(2.5.dp)

/**
 * 쿼터 공유 카드: 중계 화면 선발 라인업 그래픽 톤.
 * 피치(위치)와 명단(이름 찾기)을 함께 두고, 하단 띠에 심판을 넣는다.
 */
@Composable
fun QuarterShareCardView(
    content: ShareContent,
    card: QuarterShareCard,
    modifier: Modifier = Modifier,
) {
    CardFrame(
        teamName = content.teamName,
        title = stringResource(R.string.share_card_title_starting),
        subtitle = stringResource(
            R.string.share_card_subtitle,
            card.quarter,
            content.matchInfo?.opponent?.let { stringResource(R.string.share_card_vs, it) } ?: content.formationName,
        ),
        dateLabel = content.matchInfo?.matchAtMillis?.let { shareDateLabel(it) },
        modifier = modifier,
        footer = card.referee.takeIf { it.isNotBlank() }?.let { stringResource(R.string.share_card_referee, it) },
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = CardPaddingX),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                SharePitch(players = card.players, shirtSize = 20.dp, showLabels = true, modifier = Modifier.fillMaxHeight())
            }
            Column(
                modifier = Modifier.width(RosterWidth).fillMaxHeight().padding(vertical = 2.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                card.players.forEach { player ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.width(16.dp), contentAlignment = Alignment.CenterEnd) {
                            if (player.isGuest) {
                                KitShirt(
                                    number = null,
                                    isGoalkeeper = player.position == "GK",
                                    isGuest = true,
                                    modifier = Modifier.size(12.dp),
                                )
                            } else {
                                Text(
                                    text = player.number,
                                    style = TextStyle(fontFamily = barlowCondensedFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                    color = SquadColorTokens.ShareLabel,
                                )
                            }
                        }
                        Text(
                            text = player.name,
                            modifier = Modifier.weight(1f).padding(start = 6.dp),
                            fontSize = 10.5.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(text = player.position, fontSize = 9.sp, color = MutedColor)
                    }
                }
            }
        }
    }
}

/** 4쿼터 모아보기 카드: 2×2 피치에 등번호 셔츠. 단톡방에 한 장으로 올리기 좋다. */
@Composable
fun AllQuartersShareCardView(
    content: ShareContent,
    modifier: Modifier = Modifier,
) {
    CardFrame(
        teamName = content.teamName,
        title = stringResource(R.string.share_card_title_all),
        subtitle = content.matchInfo?.opponent?.let { stringResource(R.string.share_card_vs, it) } ?: content.formationName,
        dateLabel = content.matchInfo?.matchAtMillis?.let { shareDateLabel(it) },
        modifier = modifier,
        footer = null,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = CardPaddingX),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            content.quarters.chunked(2).forEach { rowCards ->
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowCards.forEach { card ->
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            Text(
                                text = stringResource(R.string.share_card_quarter_label, card.quarter),
                                style = TextStyle(fontFamily = barlowCondensedFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                                color = SquadColorTokens.ShareLabel,
                            )
                            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                SharePitch(players = card.players, shirtSize = 14.dp, showLabels = false, modifier = Modifier.fillMaxHeight())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardFrame(
    teamName: String,
    title: String,
    subtitle: String,
    dateLabel: String?,
    footer: String?,
    modifier: Modifier = Modifier,
    body: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .size(ShareCardWidth, ShareCardHeight)
            .background(SquadColorTokens.ShareBackground),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = CardPaddingX, end = CardPaddingX, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = teamName.uppercase(),
                modifier = Modifier.weight(1f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = SquadColorTokens.ShareLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (dateLabel != null) {
                Text(
                    text = dateLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = SquadColorTokens.ShareLabel,
                )
            } else {
                Text(text = "squad builder", fontSize = 9.sp, color = MutedColor)
            }
        }
        Text(text = title, modifier = Modifier.padding(start = CardPaddingX, top = 6.dp), style = DisplayStyle)
        Text(
            text = subtitle,
            modifier = Modifier.padding(start = CardPaddingX, end = CardPaddingX, top = 2.dp, bottom = 10.dp),
            fontSize = 11.sp,
            color = SubtitleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(modifier = Modifier.weight(1f)) { body() }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .background(if (footer != null) SquadColorTokens.Accent else Color.Transparent)
                .padding(horizontal = CardPaddingX),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = footer.orEmpty(),
                modifier = Modifier.weight(1f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 공유 카드용 피치: 보드와 같은 잔디·라인 위에 셔츠(+ 포지션 태그와 이름표). */
@Composable
private fun SharePitch(
    players: ImmutableList<ShareCardPlayer>,
    shirtSize: Dp,
    showLabels: Boolean,
    modifier: Modifier = Modifier,
) {
    val shirtTop = if (showLabels) SlotTagHeight - SlotTagOverlap else 0.dp
    SoccerField(modifier = modifier, cornerRadius = CardPitchRadius) {
        players.forEach { player ->
            Column(
                modifier = Modifier
                    .wrapContentSize(unbounded = true)
                    .offset(x = maxWidth * player.point.x - shirtSize, y = maxHeight * player.point.y - shirtSize / 2 - shirtTop)
                    .width(shirtSize * 2),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.TopCenter) {
                    KitShirt(
                        number = player.number,
                        isGoalkeeper = player.position == "GK",
                        isGuest = player.isGuest,
                        modifier = Modifier
                            .padding(top = shirtTop)
                            .size(shirtSize),
                    )
                    if (showLabels && player.slot.isNotEmpty()) {
                        Text(
                            text = player.slot,
                            modifier = Modifier
                                .height(SlotTagHeight)
                                .background(NameLabelBackground, SlotTagShape)
                                .padding(horizontal = 2.5.dp),
                            fontSize = 6.sp,
                            lineHeight = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1,
                        )
                    }
                }
                if (showLabels) {
                    Text(
                        text = player.name,
                        modifier = Modifier
                            .background(NameLabelBackground)
                            .padding(horizontal = 2.dp),
                        fontSize = 7.sp,
                        lineHeight = 9.sp,
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

internal val previewContent = ShareContent(
    teamName = "FC 와이즈덕",
    formationName = "12/20 vs 강남 유나이티드",
    quarters = persistentListOf(
        QuarterShareCard(
            quarter = 1,
            players = persistentListOf(
                ShareCardPlayer("1", "박서준", "GK", "GK", PitchPoint(0.5f, 0.86f)),
                ShareCardPlayer("2", "김도윤", "LB", "DF", PitchPoint(0.16f, 0.72f)),
                ShareCardPlayer("4", "이하준", "LCB", "DF", PitchPoint(0.38f, 0.76f)),
                ShareCardPlayer("10", "장건우", "CM", "MF", PitchPoint(0.5f, 0.5f)),
                ShareCardPlayer("", "신재원", "LCM", "MF", PitchPoint(0.25f, 0.5f), isGuest = true),
                ShareCardPlayer("9", "한유찬", "LF", "FW", PitchPoint(0.38f, 0.2f)),
                ShareCardPlayer("11", "오태민", "RF", "FW", PitchPoint(0.62f, 0.2f)),
            ),
            referee = "장건우",
        ),
    ),
)

@Preview(widthDp = 360, heightDp = 450)
@Composable
private fun QuarterShareCardPreview() {
    SquadBuilderTheme {
        QuarterShareCardView(content = previewContent, card = previewContent.quarters.first())
    }
}

@Preview(widthDp = 360, heightDp = 450)
@Composable
private fun QuarterShareCardMatchPreview() {
    SquadBuilderTheme {
        val content = previewContent.copy(
            matchInfo = MatchInfo(matchAtMillis = 1_797_721_200_000L, place = "탄천 풋살장", opponent = "강남 유나이티드"),
        )
        QuarterShareCardView(content = content, card = content.quarters.first())
    }
}

@Preview(widthDp = 360, heightDp = 450)
@Composable
private fun AllQuartersShareCardPreview() {
    SquadBuilderTheme {
        AllQuartersShareCardView(
            content = previewContent.copy(
                quarters = (1..4).map { previewContent.quarters.first().copy(quarter = it) }.toPersistentList(),
            ),
        )
    }
}
