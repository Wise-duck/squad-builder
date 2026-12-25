package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.feature.edit.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * 경기 정보 입력(날짜 · 시간 · 상대 팀 · 장소). 모두 선택 입력이다.
 * 저장 시트와 "경기 일정 만들기"로 여는 시트가 같은 폼을 쓴다.
 */
@Composable
fun MatchInfoForm(
    matchInfo: MatchInfo?,
    onChange: (MatchInfo?) -> Unit,
    onPickDateTime: (MatchPickerStep) -> Unit,
    modifier: Modifier = Modifier,
    zone: ZoneId = ZoneId.systemDefault(),
) {
    val info = matchInfo ?: MatchInfo()
    val dateTime = info.matchAtMillis?.let { Instant.ofEpochMilli(it).atZone(zone) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PickerField(
                label = stringResource(R.string.match_date),
                value = dateTime?.let { formatMatchDate(it.toLocalDate(), LocalDate.now(zone)) },
                placeholder = stringResource(R.string.match_date_placeholder),
                onClick = { onPickDateTime(MatchPickerStep.Date) },
                modifier = Modifier.weight(1.3f),
            )
            PickerField(
                label = stringResource(R.string.match_time),
                value = dateTime?.let { formatMatchTime(it.toLocalTime()) },
                placeholder = stringResource(R.string.match_time_placeholder),
                onClick = { onPickDateTime(MatchPickerStep.Time) },
                modifier = Modifier.weight(1f),
            )
        }
        MatchTextField(
            label = stringResource(R.string.match_opponent),
            value = info.opponent.orEmpty(),
            placeholder = stringResource(R.string.match_opponent_placeholder),
            onValueChange = { onChange(info.copy(opponent = it)) },
        )
        MatchTextField(
            label = stringResource(R.string.match_place),
            value = info.place.orEmpty(),
            placeholder = stringResource(R.string.match_place_placeholder),
            onValueChange = { onChange(info.copy(place = it)) },
        )
    }
}

@Composable
private fun PickerField(
    label: String,
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.md))
            .background(SquadColorTokens.Surface2)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(text = label, style = SquadBuilderTheme.typography.caption2Regular, color = SquadColorTokens.TextTertiary)
        Text(
            text = value ?: placeholder,
            style = SquadBuilderTheme.typography.body2Medium,
            color = if (value != null) MaterialTheme.colorScheme.onSurface else SquadColorTokens.TextTertiary,
        )
    }
}

@Composable
private fun MatchTextField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
) {
    val textStyle = SquadBuilderTheme.typography.body2Medium
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(SquadBuilderTheme.radius.md))
                    .background(SquadColorTokens.Surface2)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(text = label, style = SquadBuilderTheme.typography.caption2Regular, color = SquadColorTokens.TextTertiary)
                Box {
                    if (value.isEmpty()) Text(text = placeholder, style = textStyle, color = SquadColorTokens.TextTertiary)
                    innerTextField()
                }
            }
        },
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun MatchInfoFormEmptyPreview() {
    SquadBuilderTheme {
        MatchInfoForm(matchInfo = null, onChange = {}, onPickDateTime = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun MatchInfoFormFilledPreview() {
    SquadBuilderTheme {
        MatchInfoForm(
            matchInfo = MatchInfo(matchAtMillis = 1_797_721_200_000L, place = "탄천 풋살장", opponent = "강남 유나이티드"),
            onChange = {},
            onPickDateTime = {},
            modifier = Modifier.padding(16.dp),
            zone = ZoneId.of("Asia/Seoul"),
        )
    }
}
