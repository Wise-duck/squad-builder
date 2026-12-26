package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.designsystem.R as DesignSystemR

@Composable
fun SquadSelectionMark(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    outlineColor: Color = Color.White.copy(alpha = 0.7f),
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .background(if (isSelected) SquadColorTokens.Accent else Color.Black.copy(alpha = 0.45f), CircleShape)
            .then(if (isSelected) Modifier else Modifier.border(1.5.dp, outlineColor, CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.White,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SquadSelectionMarkPreview() {
    SquadBuilderTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SquadSelectionMark(isSelected = false)
            SquadSelectionMark(isSelected = false, outlineColor = SquadColorTokens.TextTertiary)
            SquadSelectionMark(isSelected = true)
        }
    }
}
