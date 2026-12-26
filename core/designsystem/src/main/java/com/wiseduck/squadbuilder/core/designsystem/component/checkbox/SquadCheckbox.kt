package com.wiseduck.squadbuilder.core.designsystem.component.checkbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.R
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

private val BoxShape = RoundedCornerShape(7.dp)
private const val DISABLED_ALPHA = 0.4f

@Composable
fun SquadCheckbox(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(SquadBuilderTheme.radius.sm))
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(if (checked) Color.White else Color.Transparent, BoxShape)
                .border(1.5.dp, if (checked) Color.White else SquadColorTokens.TextTertiary, BoxShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color.Black,
                )
            }
        }
        Text(
            text = text,
            style = SquadBuilderTheme.typography.body15SemiBold,
            color = if (checked) SquadColorTokens.TextPrimary else SquadColorTokens.TextSecondary,
        )
    }
}

@ComponentPreview
@Composable
private fun SquadCheckboxPreview() {
    SquadBuilderTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SquadCheckbox(text = "용병", checked = false, onCheckedChange = {})
            SquadCheckbox(text = "용병", checked = true, onCheckedChange = {})
            SquadCheckbox(text = "용병", checked = false, onCheckedChange = {}, enabled = false)
        }
    }
}
