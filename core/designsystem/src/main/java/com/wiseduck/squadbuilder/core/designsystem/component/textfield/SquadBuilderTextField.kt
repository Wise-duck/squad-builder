package com.wiseduck.squadbuilder.core.designsystem.component.textfield

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

@Composable
fun SquadBuilderTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    textStyle: TextStyle = SquadBuilderTheme.typography.body1Regular,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        textStyle = textStyle.copy(color = SquadColorTokens.TextPrimary),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(SquadColorTokens.Accent),
        decorationBox = { innerTextField ->
            FilledField(isFocused = isFocused, label = label) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        modifier = Modifier.fillMaxWidth(),
                        style = textStyle,
                        color = SquadColorTokens.TextTertiary,
                        maxLines = 1,
                    )
                }
                Box(modifier = Modifier.fillMaxWidth(), propagateMinConstraints = true) {
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun FilledField(isFocused: Boolean, label: String?, content: @Composable () -> Unit) {
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) SquadColorTokens.Surface3 else SquadColorTokens.Surface2,
        label = "textFieldContainer",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(containerColor, RoundedCornerShape(SquadBuilderTheme.radius.md))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        label?.let {
            Text(text = it, style = SquadBuilderTheme.typography.caption2Regular, color = SquadColorTokens.TextTertiary)
        }
        Box { content() }
    }
}

@ComponentPreview
@Composable
private fun SquadBuilderTextFieldPreview() {
    SquadBuilderTheme {
        Column(
            modifier = Modifier
                .background(SquadColorTokens.Surface1)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SquadBuilderTextField(value = "", onValueChange = {}, placeholder = "예: 손흥민")
            SquadBuilderTextField(value = "신재원", onValueChange = {})
            SquadBuilderTextField(value = "", onValueChange = {}, label = "장소", placeholder = "예: 탄천 풋살장")
            FilledField(isFocused = true, label = null) {
                Text(text = "포커스", style = SquadBuilderTheme.typography.body1Regular, color = SquadColorTokens.TextPrimary)
            }
        }
    }
}
