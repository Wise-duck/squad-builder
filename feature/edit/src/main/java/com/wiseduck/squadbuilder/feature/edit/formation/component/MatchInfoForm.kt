package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** 날짜만 고르고 시간을 안 골랐을 때의 기본 시각. 조기축구는 오전 경기가 많다. */
private val DefaultMatchTime: LocalTime = LocalTime.of(8, 0)

/**
 * 경기 정보 입력(날짜 · 시간 · 상대 팀 · 장소). 모두 선택 입력이다.
 * 저장 시트와 "경기 일정 만들기"로 여는 시트가 같은 폼을 쓴다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchInfoForm(
    matchInfo: MatchInfo?,
    onChange: (MatchInfo?) -> Unit,
    modifier: Modifier = Modifier,
    zone: ZoneId = ZoneId.systemDefault(),
) {
    val info = matchInfo ?: MatchInfo()
    val dateTime = info.matchAtMillis?.let { Instant.ofEpochMilli(it).atZone(zone) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    fun update(date: LocalDate?, time: LocalTime?) {
        val millis = date?.atTime(time ?: DefaultMatchTime)?.atZone(zone)?.toInstant()?.toEpochMilli()
        onChange(info.copy(matchAtMillis = millis))
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PickerField(
                label = stringResource(R.string.match_date),
                value = dateTime?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
                placeholder = stringResource(R.string.match_date_placeholder),
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1.3f),
            )
            PickerField(
                label = stringResource(R.string.match_time),
                value = dateTime?.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)),
                placeholder = stringResource(R.string.match_time_placeholder),
                onClick = { if (dateTime != null) showTimePicker = true else showDatePicker = true },
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedTextField(
            value = info.opponent.orEmpty(),
            onValueChange = { onChange(info.copy(opponent = it)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(stringResource(R.string.match_opponent)) },
            placeholder = { Text(stringResource(R.string.match_opponent_placeholder)) },
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = fieldColors(),
        )
        OutlinedTextField(
            value = info.place.orEmpty(),
            onValueChange = { onChange(info.copy(place = it)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(stringResource(R.string.match_place)) },
            placeholder = { Text(stringResource(R.string.match_place_placeholder)) },
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = fieldColors(),
        )
        if (!info.isEmpty) {
            TextButton(onClick = { onChange(null) }) {
                Text(text = stringResource(R.string.match_clear), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showDatePicker) {
        // DatePicker는 선택한 날짜를 UTC 자정 millis로 다룬다
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (dateTime?.toLocalDate() ?: LocalDate.now(zone)).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { utcMidnight ->
                        update(Instant.ofEpochMilli(utcMidnight).atZone(ZoneOffset.UTC).toLocalDate(), dateTime?.toLocalTime())
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.match_picker_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.match_picker_cancel)) }
            },
        ) { DatePicker(state = state) }
    }

    if (showTimePicker && dateTime != null) {
        val state = rememberTimePickerState(initialHour = dateTime.hour, initialMinute = dateTime.minute)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    update(dateTime.toLocalDate(), LocalTime.of(state.hour, state.minute))
                    showTimePicker = false
                }) { Text(stringResource(R.string.match_picker_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.match_picker_cancel)) }
            },
            text = { TimePicker(state = state) },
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
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
    unfocusedBorderColor = SquadColorTokens.Surface3,
    focusedPlaceholderColor = SquadColorTokens.TextTertiary,
    unfocusedPlaceholderColor = SquadColorTokens.TextTertiary,
)

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun MatchInfoFormEmptyPreview() {
    SquadBuilderTheme {
        MatchInfoForm(matchInfo = null, onChange = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun MatchInfoFormFilledPreview() {
    SquadBuilderTheme {
        MatchInfoForm(
            matchInfo = MatchInfo(matchAtMillis = 1_797_721_200_000L, place = "탄천 풋살장", opponent = "강남 유나이티드"),
            onChange = {},
            modifier = Modifier.padding(16.dp),
            zone = ZoneId.of("Asia/Seoul"),
        )
    }
}
