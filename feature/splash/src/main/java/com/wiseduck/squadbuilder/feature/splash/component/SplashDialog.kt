package com.wiseduck.squadbuilder.feature.splash.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.component.logo.SquadMascot
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

private val MascotHeight = 120.dp
private val MascotOverlap = 28.dp

@Composable
internal fun SplashDialog(
    title: String,
    description: String,
    confirmButtonText: String,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .padding(top = MascotHeight - MascotOverlap)
                    .fillMaxWidth()
                    .background(SquadColorTokens.Surface2, RoundedCornerShape(20.dp))
                    .padding(start = 20.dp, end = 20.dp, top = 44.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = SquadBuilderTheme.typography.headline18Bold,
                    color = SquadColorTokens.TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = description,
                    modifier = Modifier.padding(top = 8.dp),
                    style = SquadBuilderTheme.typography.label1Medium,
                    color = SquadColorTokens.TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onConfirmClick,
                    modifier = Modifier
                        .padding(top = 22.dp)
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                ) {
                    Text(text = confirmButtonText, style = SquadBuilderTheme.typography.body15Bold)
                }
            }
            SquadMascot(height = MascotHeight)
        }
    }
}

@ComponentPreview
@Composable
private fun SplashDialogPreview() {
    SquadBuilderTheme {
        SplashDialog(
            title = "업데이트가 필요해요",
            description = "새 버전으로 업데이트하면\n계속 사용할 수 있어요.",
            confirmButtonText = "업데이트",
            onConfirmClick = {},
        )
    }
}
