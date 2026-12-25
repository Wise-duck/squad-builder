package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.edit.R

/**
 * 보드 경기 정보 줄: "12.20 (일) 08:00 · 탄천 풋살장 ···· 심판 [이름]".
 * 피치 위에 떠 있던 심판 입력을 이 줄로 내려서 피치 칩을 가리지 않게 했다.
 *
 * @param matchLabel 경기 날짜·장소 요약. null이고 [onMatchClick]이 있으면 "경기 정보 추가"를 보여준다.
 * @param onMatchClick 경기 일정 기능이 꺼져 있으면 null. 왼쪽 요약을 숨기고 심판 입력만 남긴다.
 * @param refereeName 현재 쿼터의 심판.
 */
@Composable
fun MatchBar(
    matchLabel: String?,
    refereeName: String,
    onRefereeNameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onMatchClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 2.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onMatchClick != null) {
            val editDescription = stringResource(R.string.match_bar_edit_description)
            Box(modifier = Modifier.weight(1f)) {
                Text(
                    text = matchLabel ?: stringResource(R.string.match_header_add),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .semantics { contentDescription = editDescription }
                        .clickable(role = Role.Button, onClick = onMatchClick),
                    style = SquadBuilderTheme.typography.caption1Regular,
                    color = if (matchLabel != null) SquadColorTokens.TextSecondary else SquadColorTokens.AccentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        RefereeField(refereeName = refereeName, onRefereeNameChange = onRefereeNameChange)
    }
}

/** 점선 밑줄만 있는 작은 심판 이름 입력. 쿼터를 바꾸면 그 쿼터의 심판으로 바뀐다. */
@Composable
private fun RefereeField(
    refereeName: String,
    onRefereeNameChange: (String) -> Unit,
) {
    val textFieldState = rememberTextFieldState(initialText = refereeName)

    LaunchedEffect(refereeName) {
        if (textFieldState.text.toString() != refereeName) {
            textFieldState.setTextAndPlaceCursorAtEnd(refereeName)
        }
    }
    LaunchedEffect(textFieldState.text) {
        if (textFieldState.text.toString() != refereeName) {
            onRefereeNameChange(textFieldState.text.toString())
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.match_bar_referee),
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.TextSecondary,
        )
        BasicTextField(
            state = textFieldState,
            modifier = Modifier
                .widthIn(min = 44.dp, max = 88.dp)
                .dashedUnderline(),
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = SquadBuilderTheme.typography.caption1Regular.copy(color = SquadColorTokens.TextPrimary),
            cursorBrush = SolidColor(SquadColorTokens.TextPrimary),
            decorator = { innerTextField ->
                Box(modifier = Modifier.padding(vertical = 1.dp), contentAlignment = Alignment.CenterStart) {
                    if (textFieldState.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.referee_input_placeholder),
                            style = SquadBuilderTheme.typography.caption1Regular,
                            color = SquadColorTokens.TextTertiary,
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

private fun Modifier.dashedUnderline(): Modifier = drawBehind {
    val y = size.height - 0.5.dp.toPx()
    drawLine(
        color = SquadColorTokens.Surface3,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = 1.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.dp.toPx())),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MatchBarPreview() {
    SquadBuilderTheme {
        Column {
            MatchBar(matchLabel = "12.20 (일) 08:00 · 탄천 풋살장", refereeName = "장건우", onRefereeNameChange = {}, onMatchClick = {})
            MatchBar(matchLabel = null, refereeName = "", onRefereeNameChange = {}, onMatchClick = {})
            MatchBar(matchLabel = null, refereeName = "", onRefereeNameChange = {})
        }
    }
}
