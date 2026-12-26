package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.textfield.SquadBuilderTextField
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetAction
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetContainer
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetLayout
import com.wiseduck.squadbuilder.feature.edit.R
import java.time.Instant
import java.time.ZoneId

/**
 * 라인업 저장 시트: 이름 + (경기 일정 기능이 켜져 있으면) 경기 정보.
 * 이름 칸 힌트는 경기 정보로 만든 제안이고, 비워 둔 채 저장하면 그 이름을 쓴다.
 */
@Composable
fun FormationSaveSheet(
    name: String,
    isMatchScheduleEnabled: Boolean,
    matchInfo: MatchInfo?,
    onNameChange: (String) -> Unit,
    onMatchInfoChange: (MatchInfo?) -> Unit,
    onSave: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    SquadBottomSheetContainer(onDismissRequest = onDismissRequest) {
        MatchPickerHost(matchInfo = matchInfo, onMatchInfoChange = onMatchInfoChange) { openPicker ->
            FormationSaveContent(
                name = name,
                isMatchScheduleEnabled = isMatchScheduleEnabled,
                matchInfo = matchInfo,
                onNameChange = onNameChange,
                onMatchInfoChange = onMatchInfoChange,
                onPickDateTime = openPicker,
                onSave = onSave,
            )
        }
    }
}

@Composable
private fun FormationSaveContent(
    name: String,
    isMatchScheduleEnabled: Boolean,
    matchInfo: MatchInfo?,
    onNameChange: (String) -> Unit,
    onMatchInfoChange: (MatchInfo?) -> Unit,
    onPickDateTime: (MatchPickerStep) -> Unit,
    onSave: () -> Unit,
) {
    SquadBottomSheetLayout(
        title = stringResource(R.string.formation_save_confirm_dialog_title),
        action = SquadBottomSheetAction(text = stringResource(R.string.dialog_save_text_button), onClick = onSave),
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            SquadBuilderTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = stringResource(R.string.formation_save_confirm_dialog_placeholder),
            )
            if (isMatchScheduleEnabled) {
                Text(
                    text = stringResource(R.string.match_section_title),
                    modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                    style = SquadBuilderTheme.typography.label2SemiBold,
                    color = SquadColorTokens.TextTertiary,
                )
                MatchInfoForm(matchInfo = matchInfo, onChange = onMatchInfoChange, onPickDateTime = onPickDateTime)
            }
        }
    }
}

/** 보드에서 "경기 정보"만 따로 입력하는 시트. 라인업을 저장할 때 같이 저장된다. */
@Composable
fun MatchInfoSheet(
    matchInfo: MatchInfo?,
    onMatchInfoChange: (MatchInfo?) -> Unit,
    onDismissRequest: () -> Unit,
) {
    SquadBottomSheetContainer(onDismissRequest = onDismissRequest) {
        MatchPickerHost(matchInfo = matchInfo, onMatchInfoChange = onMatchInfoChange) { openPicker ->
            SquadBottomSheetLayout(
                title = stringResource(R.string.match_sheet_title),
                description = stringResource(R.string.match_sheet_description),
                action = SquadBottomSheetAction(text = stringResource(R.string.match_sheet_done), onClick = onDismissRequest),
            ) {
                MatchInfoForm(
                    matchInfo = matchInfo,
                    onChange = onMatchInfoChange,
                    onPickDateTime = openPicker,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}

@Composable
private fun MatchPickerHost(
    matchInfo: MatchInfo?,
    onMatchInfoChange: (MatchInfo?) -> Unit,
    content: @Composable (openPicker: (MatchPickerStep) -> Unit) -> Unit,
) {
    var pickerStep by rememberSaveable { mutableStateOf<MatchPickerStep?>(null) }
    val openedStep = pickerStep
    if (openedStep == null) {
        content { pickerStep = it }
    } else {
        val zone = ZoneId.systemDefault()
        val matchAt = matchInfo?.matchAtMillis?.let { Instant.ofEpochMilli(it).atZone(zone) }
        BackHandler { pickerStep = null }
        MatchDateTimePicker(
            initialStep = openedStep,
            initialDate = matchAt?.toLocalDate(),
            initialTime = matchAt?.toLocalTime(),
            onBack = { pickerStep = null },
            onConfirm = { date, time ->
                val matchAtMillis = date.atTime(time).atZone(zone).toInstant().toEpochMilli()
                onMatchInfoChange((matchInfo ?: MatchInfo()).copy(matchAtMillis = matchAtMillis))
                pickerStep = null
            },
            onClear = {
                onMatchInfoChange(matchInfo?.copy(matchAtMillis = null)?.takeUnless { it.isEmpty })
                pickerStep = null
            },
            modifier = Modifier.navigationBarsPadding(),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun FormationSaveContentPreview() {
    SquadBuilderTheme {
        FormationSaveContent(
            name = "",
            isMatchScheduleEnabled = true,
            matchInfo = MatchInfo(matchAtMillis = 1_797_721_200_000L, place = "탄천 풋살장", opponent = "강남 유나이티드"),
            onNameChange = {},
            onMatchInfoChange = {},
            onPickDateTime = {},
            onSave = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun FormationSaveContentFlagOffPreview() {
    SquadBuilderTheme {
        FormationSaveContent(
            name = "자체 청백전",
            isMatchScheduleEnabled = false,
            matchInfo = null,
            onNameChange = {},
            onMatchInfoChange = {},
            onPickDateTime = {},
            onSave = {},
        )
    }
}
