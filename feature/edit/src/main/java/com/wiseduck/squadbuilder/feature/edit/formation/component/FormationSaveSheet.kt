package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.MatchInfo
import com.wiseduck.squadbuilder.feature.edit.R
import java.time.Instant
import java.time.ZoneId

/**
 * 라인업 저장 시트: 이름 + (경기 일정 기능이 켜져 있으면) 경기 정보.
 * 이름 칸 힌트는 경기 정보로 만든 제안이고, 비워 둔 채 저장하면 그 이름을 쓴다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormationSaveSheet(
    name: String,
    nameSuggestion: String?,
    isMatchScheduleEnabled: Boolean,
    matchInfo: MatchInfo?,
    onNameChange: (String) -> Unit,
    onMatchInfoChange: (MatchInfo?) -> Unit,
    onSave: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        MatchPickerHost(matchInfo = matchInfo, onMatchInfoChange = onMatchInfoChange) { openPicker ->
            FormationSaveContent(
                name = name,
                nameSuggestion = nameSuggestion,
                isMatchScheduleEnabled = isMatchScheduleEnabled,
                matchInfo = matchInfo,
                onNameChange = onNameChange,
                onMatchInfoChange = onMatchInfoChange,
                onPickDateTime = openPicker,
                onSave = onSave,
                modifier = Modifier.navigationBarsPadding().imePadding(),
            )
        }
    }
}

@Composable
private fun FormationSaveContent(
    name: String,
    nameSuggestion: String?,
    isMatchScheduleEnabled: Boolean,
    matchInfo: MatchInfo?,
    onNameChange: (String) -> Unit,
    onMatchInfoChange: (MatchInfo?) -> Unit,
    onPickDateTime: (MatchPickerStep) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text = stringResource(R.string.formation_save_confirm_dialog_title),
            style = SquadBuilderTheme.typography.headline1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(nameSuggestion ?: stringResource(R.string.formation_save_confirm_dialog_placeholder)) },
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                unfocusedBorderColor = SquadColorTokens.Surface3,
                focusedPlaceholderColor = SquadColorTokens.TextTertiary,
                unfocusedPlaceholderColor = SquadColorTokens.TextTertiary,
            ),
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
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onSave,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
            ) {
                Text(stringResource(R.string.dialog_save_text_button), style = SquadBuilderTheme.typography.body1Bold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** 보드에서 "경기 정보"만 따로 입력하는 시트. 라인업을 저장할 때 같이 저장된다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchInfoSheet(
    matchInfo: MatchInfo?,
    onMatchInfoChange: (MatchInfo?) -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        MatchPickerHost(matchInfo = matchInfo, onMatchInfoChange = onMatchInfoChange) { openPicker ->
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp),
            ) {
                Text(
                    text = stringResource(R.string.match_sheet_title),
                    style = SquadBuilderTheme.typography.headline1SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.match_sheet_description),
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                    style = SquadBuilderTheme.typography.label2Regular,
                    color = SquadColorTokens.TextTertiary,
                )
                MatchInfoForm(matchInfo = matchInfo, onChange = onMatchInfoChange, onPickDateTime = openPicker)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                ) {
                    Text(stringResource(R.string.match_sheet_done), style = SquadBuilderTheme.typography.body1Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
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
            nameSuggestion = "12/20 vs 강남 유나이티드",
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
            nameSuggestion = null,
            isMatchScheduleEnabled = false,
            matchInfo = null,
            onNameChange = {},
            onMatchInfoChange = {},
            onPickDateTime = {},
            onSave = {},
        )
    }
}
