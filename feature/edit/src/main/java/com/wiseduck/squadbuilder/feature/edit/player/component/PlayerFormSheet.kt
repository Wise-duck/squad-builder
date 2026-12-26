package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.checkbox.SquadCheckbox
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheet
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetAction
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetLayout
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.player.MAX_GUEST_COUNT
import com.wiseduck.squadbuilder.feature.edit.player.PlayerFormInput
import com.wiseduck.squadbuilder.feature.edit.player.ROSTER_POSITIONS
import com.wiseduck.squadbuilder.feature.edit.player.playerWithSameNumber
import com.wiseduck.squadbuilder.feature.edit.player.toFormInput
import kotlinx.collections.immutable.ImmutableList

private const val MAX_BACK_NUMBER_DIGITS = 2

/**
 * 선수 추가·수정 공용 바텀시트. 추가와 수정이 같은 시트라 사용법이 하나다.
 * 같은 등번호가 있으면 미리 알려준다.
 */
@Composable
fun PlayerFormSheet(
    player: TeamPlayer?,
    roster: ImmutableList<TeamPlayer>,
    onSubmit: (name: String, position: String, backNumber: Int?, isGuest: Boolean) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var input by remember(player?.id) { mutableStateOf(player.toFormInput()) }
    val isAdding = player == null
    val isGuestFull = roster.count { it.isGuest } >= MAX_GUEST_COUNT

    SquadBottomSheet(
        title = stringResource(
            when {
                isAdding -> R.string.players_sheet_add_title
                input.isGuest -> R.string.players_sheet_edit_guest_title
                else -> R.string.players_sheet_edit_title
            },
        ),
        description = if (isAdding && isGuestFull) stringResource(R.string.players_sheet_guest_limit, MAX_GUEST_COUNT) else null,
        onDismissRequest = onDismissRequest,
        action = SquadBottomSheetAction(
            text = stringResource(if (isAdding) R.string.players_sheet_submit_add else R.string.players_sheet_submit_edit),
            isEnabled = input.isValid,
            onClick = {
                val position = input.position
                if (input.isValid && position != null) onSubmit(input.name.trim(), position, input.backNumber, input.isGuest)
            },
        ),
        headerTrailing = if (isAdding) {
            {
                SquadCheckbox(
                    text = stringResource(R.string.players_sheet_guest),
                    checked = input.isGuest,
                    onCheckedChange = { input = input.copy(isGuest = it) },
                    enabled = !isGuestFull,
                )
            }
        } else {
            null
        },
    ) {
        PlayerForm(
            input = input,
            onInputChange = { input = it },
            duplicate = input.backNumber?.let { roster.playerWithSameNumber(it, excludingPlayerId = player?.id) },
            isAutoFocusEnabled = isAdding,
        )
    }
}

@Composable
private fun PlayerForm(
    input: PlayerFormInput,
    onInputChange: (PlayerFormInput) -> Unit,
    duplicate: TeamPlayer?,
    isAutoFocusEnabled: Boolean,
) {
    val numberFocus = remember { FocusRequester() }
    val nameFocus = remember { FocusRequester() }

    LaunchedEffect(input.isGuest) {
        if (isAutoFocusEnabled) (if (input.isGuest) nameFocus else numberFocus).requestFocus()
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!input.isGuest) {
            Column(modifier = Modifier.width(84.dp)) {
                FieldLabel(stringResource(R.string.players_sheet_number))
                OutlinedTextField(
                    value = input.numberText,
                    onValueChange = { onInputChange(input.copy(numberText = it.filter(Char::isDigit).take(MAX_BACK_NUMBER_DIGITS))) },
                    modifier = Modifier.focusRequester(numberFocus),
                    singleLine = true,
                    textStyle = SquadBuilderTheme.typography.heading2SemiBold.copy(textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                    colors = fieldColors(),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            FieldLabel(stringResource(R.string.players_sheet_name))
            OutlinedTextField(
                value = input.name,
                onValueChange = { onInputChange(input.copy(name = it)) },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.players_sheet_name_hint)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                colors = fieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(nameFocus),
            )
        }
    }
    val duplicateNumber = duplicate?.backNumber
    if (duplicateNumber != null) {
        Text(
            text = stringResource(R.string.players_sheet_duplicate, duplicateNumber, duplicate.name),
            modifier = Modifier.padding(top = 6.dp),
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.PositionGk,
        )
    }
    FieldLabel(text = stringResource(R.string.players_sheet_position), modifier = Modifier.padding(top = 14.dp))
    PositionSelector(selectedPosition = input.position, onSelect = { onInputChange(input.copy(position = it)) })
}

@Composable
private fun PositionSelector(
    selectedPosition: String?,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.sm))
            .background(SquadColorTokens.Surface2)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ROSTER_POSITIONS.forEach { option ->
            val selected = option == selectedPosition
            Text(
                text = option,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) MaterialTheme.colorScheme.onSurface else SquadColorTokens.Surface2)
                    .semantics { this.selected = selected }
                    .clickable(role = Role.RadioButton) { onSelect(option) }
                    .padding(vertical = 10.dp),
                textAlign = TextAlign.Center,
                style = SquadBuilderTheme.typography.label1SemiBold,
                color = if (selected) MaterialTheme.colorScheme.background else SquadColorTokens.TextSecondary,
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(bottom = 4.dp),
        style = SquadBuilderTheme.typography.caption1Regular,
        color = SquadColorTokens.TextTertiary,
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
    unfocusedBorderColor = SquadColorTokens.Surface3,
    focusedPlaceholderColor = SquadColorTokens.TextTertiary,
    unfocusedPlaceholderColor = SquadColorTokens.TextTertiary,
)

@Preview
@Composable
private fun PlayerFormRegularPreview() {
    PlayerFormPreviewSheet(title = "선수 추가", input = PlayerFormInput())
}

@Preview
@Composable
private fun PlayerFormGuestPreview() {
    PlayerFormPreviewSheet(title = "선수 추가", input = PlayerFormInput(name = "신재원", position = "MF", isGuest = true))
}

@Composable
private fun PlayerFormPreviewSheet(title: String, input: PlayerFormInput) {
    SquadBuilderTheme {
        SquadBottomSheetLayout(
            title = title,
            action = SquadBottomSheetAction(text = "추가", onClick = {}, isEnabled = input.isValid),
            headerTrailing = { SquadCheckbox(text = "용병", checked = input.isGuest, onCheckedChange = {}) },
        ) {
            PlayerForm(input = input, onInputChange = {}, duplicate = null, isAutoFocusEnabled = false)
        }
    }
}
