package com.wiseduck.squadbuilder.feature.edit.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.model.TeamPlayer
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.player.ROSTER_POSITIONS
import com.wiseduck.squadbuilder.feature.edit.player.playerWithSameNumber
import kotlinx.collections.immutable.ImmutableList

private const val MAX_BACK_NUMBER_DIGITS = 2

/**
 * 선수 추가·수정 공용 바텀시트. 추가와 수정이 같은 시트라 사용법이 하나다.
 * 같은 등번호가 있으면 경고만 하고 저장은 허용한다(조기축구에서는 게스트가 같은 번호를 입기도 한다).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerFormSheet(
    player: TeamPlayer?,
    roster: ImmutableList<TeamPlayer>,
    onSubmit: (name: String, position: String, backNumber: Int) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var numberText by remember(player?.id) { mutableStateOf(player?.backNumber?.toString().orEmpty()) }
    var name by remember(player?.id) { mutableStateOf(player?.name.orEmpty()) }
    var position by remember(player?.id) { mutableStateOf(player?.position?.takeIf { it in ROSTER_POSITIONS }) }
    val number = numberText.toIntOrNull()
    val duplicate = number?.let { roster.playerWithSameNumber(it, excludingPlayerId = player?.id) }
    val isValid = number != null && number > 0 && name.isNotBlank() && position != null
    val numberFocus = remember { FocusRequester() }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Text(
                text = stringResource(if (player == null) R.string.players_sheet_add_title else R.string.players_sheet_edit_title),
                style = SquadBuilderTheme.typography.headline1SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.width(84.dp)) {
                    FieldLabel(stringResource(R.string.players_sheet_number))
                    OutlinedTextField(
                        value = numberText,
                        onValueChange = { input -> numberText = input.filter(Char::isDigit).take(MAX_BACK_NUMBER_DIGITS) },
                        modifier = Modifier.focusRequester(numberFocus),
                        singleLine = true,
                        textStyle = SquadBuilderTheme.typography.heading2SemiBold.copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                        colors = fieldColors(),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(stringResource(R.string.players_sheet_name))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.players_sheet_name_hint)) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (duplicate != null) {
                Text(
                    text = stringResource(R.string.players_sheet_duplicate, duplicate.backNumber, duplicate.name),
                    modifier = Modifier.padding(top = 6.dp),
                    style = SquadBuilderTheme.typography.caption1Regular,
                    color = SquadColorTokens.PositionGk,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            FieldLabel(stringResource(R.string.players_sheet_position))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(SquadBuilderTheme.radius.sm))
                    .background(SquadColorTokens.Surface2)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                ROSTER_POSITIONS.forEach { option ->
                    val selected = option == position
                    Text(
                        text = option,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) MaterialTheme.colorScheme.onSurface else SquadColorTokens.Surface2)
                            .semantics { this.selected = selected }
                            .clickable(role = Role.RadioButton) { position = option }
                            .padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        style = SquadBuilderTheme.typography.label1SemiBold,
                        color = if (selected) MaterialTheme.colorScheme.background else SquadColorTokens.TextSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { if (isValid) onSubmit(name.trim(), position!!, number!!) },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text(
                    text = stringResource(if (player == null) R.string.players_sheet_submit_add else R.string.players_sheet_submit_edit),
                    style = SquadBuilderTheme.typography.body1Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // 추가할 때는 등번호부터 입력하도록 바로 키보드를 올린다
    LaunchedEffect(Unit) { if (player == null) numberFocus.requestFocus() }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(bottom = 4.dp),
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
