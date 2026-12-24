package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

@Composable
fun SquadBuilderDialog(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onConfirmRequest: () -> Unit,
    dismissButtonText: String? = null,
    confirmButtonText: String,
    title: String? = null,
    description: String? = null,
    isDestructive: Boolean = false,
    properties: DialogProperties = DialogProperties(),
    onDismissButtonClick: () -> Unit = onDismissRequest,
) {
    SquadBuilderDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        onConfirmRequest = onConfirmRequest,
        dismissButtonText = dismissButtonText,
        confirmButtonText = confirmButtonText,
        title = title,
        isDestructive = isDestructive,
        content = {
            description?.let {
                Text(
                    text = it,
                    style = SquadBuilderTheme.typography.label1Medium,
                    color = SquadColorTokens.TextSecondary,
                )
            }
        },
        properties = properties,
        onDismissButtonClick = onDismissButtonClick,
    )
}

@Composable
fun SquadBuilderDialog(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onConfirmRequest: () -> Unit,
    dismissButtonText: String? = null,
    confirmButtonText: String,
    title: String? = null,
    isDestructive: Boolean = false,
    content: @Composable (() -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
    onDismissButtonClick: () -> Unit = onDismissRequest,
) {
    Dialog(
        onDismissRequest = { onDismissRequest() },
        properties = properties,
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(SquadColorTokens.Surface2, RoundedCornerShape(20.dp))
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 20.dp),
        ) {
            title?.let {
                Text(
                    text = it,
                    modifier = Modifier.padding(bottom = 8.dp),
                    style = SquadBuilderTheme.typography.headline18Bold,
                    color = SquadColorTokens.TextPrimary,
                )
            }
            content?.invoke()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                dismissButtonText?.let {
                    DialogButton(
                        text = it,
                        containerColor = SquadColorTokens.Surface3,
                        contentColor = SquadColorTokens.TextPrimary,
                        onClick = onDismissButtonClick,
                    )
                }
                DialogButton(
                    text = confirmButtonText,
                    containerColor = if (isDestructive) SquadColorTokens.Danger else Color.White,
                    contentColor = if (isDestructive) Color.White else Color.Black,
                    onClick = onConfirmRequest,
                )
            }
        }
    }
}

@Composable
private fun RowScope.DialogButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(46.dp),
        shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
    ) {
        Text(text = text, style = SquadBuilderTheme.typography.body15Bold, color = contentColor)
    }
}

@ComponentPreview
@Composable
private fun SquadBuilderDialogPreview() {
    SquadBuilderTheme {
        SquadBuilderDialog(
            onConfirmRequest = {},
            confirmButtonText = "로그아웃",
            dismissButtonText = "취소",
            title = "로그아웃",
            description = "로그아웃할까요?",
        )
    }
}

@ComponentPreview
@Composable
private fun SquadBuilderDialogDestructivePreview() {
    SquadBuilderTheme {
        SquadBuilderDialog(
            onConfirmRequest = {},
            confirmButtonText = "탈퇴하기",
            dismissButtonText = "취소",
            title = "계정 탈퇴",
            description = "탈퇴하면 이 계정으로 만든 팀과 라인업을\n더 이상 볼 수 없어요. 탈퇴할까요?",
            isDestructive = true,
        )
    }
}

@ComponentPreview
@Composable
private fun SquadBuilderDialogSingleButtonPreview() {
    SquadBuilderTheme {
        SquadBuilderDialog(
            onConfirmRequest = {},
            confirmButtonText = "업데이트",
            title = "업데이트가 필요해요",
            description = "새 버전이 나왔어요.\n업데이트 후 계속 사용할 수 있어요.",
        )
    }
}
