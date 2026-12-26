package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.component.checkbox.SquadCheckbox
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadDimenTokens

private val SheetShape =
    RoundedCornerShape(topStart = SquadDimenTokens.RadiusSheet, topEnd = SquadDimenTokens.RadiusSheet)

@Immutable
data class SquadBottomSheetAction(
    val text: String,
    val onClick: () -> Unit,
    val isEnabled: Boolean = true,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquadBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    action: SquadBottomSheetAction? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = SquadColorTokens.Surface1,
        dragHandle = null,
    ) {
        SquadBottomSheetLayout(
            title = title,
            description = description,
            action = action,
            headerTrailing = headerTrailing,
            content = content,
        )
    }
}

@Composable
fun SquadBottomSheetLayout(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    action: SquadBottomSheetAction? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SquadColorTokens.Surface1, SheetShape)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = SquadBuilderTheme.spacing.screenX)
            .padding(bottom = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp, bottom = 8.dp)
                .size(width = 36.dp, height = 5.dp)
                .background(SquadColorTokens.Surface3, RoundedCornerShape(3.dp)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = SquadBuilderTheme.typography.headline18Bold,
                color = SquadColorTokens.TextPrimary,
            )
            headerTrailing?.invoke()
        }
        description?.let {
            Text(
                text = it,
                style = SquadBuilderTheme.typography.label2Regular,
                color = SquadColorTokens.TextSecondary,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            content = content,
        )
        action?.let {
            Button(
                onClick = it.onClick,
                enabled = it.isEnabled,
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SquadColorTokens.Accent,
                    contentColor = Color.White,
                    disabledContainerColor = SquadColorTokens.Surface2,
                    disabledContentColor = SquadColorTokens.TextTertiary,
                ),
            ) {
                Text(text = it.text, style = SquadBuilderTheme.typography.body1Bold)
            }
        }
    }
}

@Preview
@Composable
private fun SquadBottomSheetFullPreview() {
    SquadBuilderTheme {
        SquadBottomSheetLayout(
            title = "선수 추가",
            description = "설명이 필요하면 여기에 적어요",
            action = SquadBottomSheetAction(text = "추가", onClick = {}),
            headerTrailing = { SquadCheckbox(text = "용병", checked = true, onCheckedChange = {}) },
        ) {
            Text(text = "내용", color = SquadColorTokens.TextPrimary)
        }
    }
}

@Preview
@Composable
private fun SquadBottomSheetTitleOnlyPreview() {
    SquadBuilderTheme {
        SquadBottomSheetLayout(title = "출전 현황") {
            Text(text = "내용", color = SquadColorTokens.TextPrimary)
        }
    }
}
