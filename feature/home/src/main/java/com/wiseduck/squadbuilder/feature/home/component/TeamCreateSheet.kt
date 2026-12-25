package com.wiseduck.squadbuilder.feature.home.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.home.MAX_TEAMS
import com.wiseduck.squadbuilder.feature.home.R

/** 새 팀 이름을 입력하는 바텀시트. 열리면 바로 키보드가 올라온다. 추가에 실패해도 닫지 않아 이름이 남는다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamCreateSheet(
    isCreating: Boolean,
    onCreate: (String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Text(
            text = stringResource(R.string.team_create_section_title),
            style = SquadBuilderTheme.typography.headline1SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            singleLine = true,
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            placeholder = { Text(stringResource(R.string.team_name_input_hint)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                unfocusedBorderColor = SquadColorTokens.Surface3,
                focusedPlaceholderColor = SquadColorTokens.TextTertiary,
                unfocusedPlaceholderColor = SquadColorTokens.TextTertiary,
            ),
        )
        Text(
            text = stringResource(R.string.team_limit_reached, MAX_TEAMS),
            modifier = Modifier.padding(top = 8.dp),
            style = SquadBuilderTheme.typography.caption1Regular,
            color = SquadColorTokens.TextTertiary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = submit,
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(text = stringResource(R.string.team_create_text_button), style = SquadBuilderTheme.typography.body1Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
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
