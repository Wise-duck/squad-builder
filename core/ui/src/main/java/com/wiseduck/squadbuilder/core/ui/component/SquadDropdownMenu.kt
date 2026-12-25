package com.wiseduck.squadbuilder.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.core.ui.R

private val MenuWidth = 148.dp

@Composable
fun SquadDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.width(MenuWidth),
        offset = DpOffset(x = (-10).dp, y = 0.dp),
        shape = RoundedCornerShape(SquadBuilderTheme.radius.lg),
        containerColor = SquadColorTokens.Surface2,
        border = BorderStroke(1.dp, SquadColorTokens.Surface3),
        content = content,
    )
}

@Composable
fun SquadDropdownMenuItem(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false,
) {
    val color = if (isDestructive) SquadColorTokens.Danger else SquadColorTokens.TextPrimary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, style = SquadBuilderTheme.typography.label14Bold, color = color)
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = color,
        )
    }
}

@Composable
fun SquadDropdownMenuDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(SquadColorTokens.Surface3),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF1B1B1F, widthDp = 148)
@Composable
private fun SquadDropdownMenuItemsPreview() {
    SquadBuilderTheme {
        Column {
            SquadDropdownMenuItem(text = "수정", icon = R.drawable.ic_menu_edit, onClick = {})
            SquadDropdownMenuDivider()
            SquadDropdownMenuItem(text = "삭제", icon = R.drawable.ic_menu_delete, onClick = {}, isDestructive = true)
        }
    }
}
