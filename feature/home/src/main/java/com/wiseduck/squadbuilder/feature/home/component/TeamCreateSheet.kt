package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.textfield.SquadBuilderTextField
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetAction
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetContainer
import com.wiseduck.squadbuilder.core.ui.component.SquadBottomSheetLayout
import com.wiseduck.squadbuilder.feature.home.MAX_TEAMS
import com.wiseduck.squadbuilder.feature.home.R

/** 새 팀 이름을 입력하는 바텀시트. 열리면 바로 키보드가 올라온다. 추가에 실패해도 닫지 않아 이름이 남는다. */
@Composable
fun TeamCreateSheet(
    isCreating: Boolean,
    onCreate: (String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    SquadBottomSheetContainer(onDismissRequest = onDismissRequest) {
        TeamCreateContent(isCreating = isCreating, onCreate = onCreate)
    }
}

@Composable
private fun TeamCreateContent(
    isCreating: Boolean,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val canSubmit = name.isNotBlank() && !isCreating
    val submit = { if (canSubmit) onCreate(name.trim()) }

    SquadBottomSheetLayout(
        title = stringResource(R.string.team_create_section_title),
        action = SquadBottomSheetAction(
            text = stringResource(R.string.team_create_text_button),
            isEnabled = canSubmit,
            onClick = submit,
        ),
    ) {
        SquadBuilderTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            placeholder = stringResource(R.string.team_name_input_hint),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )
        Text(
            text = stringResource(R.string.team_limit_reached, MAX_TEAMS),
            modifier = Modifier.padding(top = 8.dp),
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.TextTertiary,
        )
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
}

@Preview(showBackground = true, backgroundColor = 0xFF121214)
@Composable
private fun TeamCreateContentPreview() {
    SquadBuilderTheme {
        TeamCreateContent(isCreating = false, onCreate = {})
    }
}
