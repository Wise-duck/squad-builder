package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

val PageDotSize = 5.dp
private val PageDotSpacing = 4.dp

@Composable
fun PageDots(
    pageCount: Int,
    currentPage: Int,
    description: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(PageDotSpacing),
    ) {
        repeat(pageCount) { page ->
            Box(
                modifier = Modifier
                    .size(PageDotSize)
                    .background(
                        color = if (page == currentPage) SquadColorTokens.Accent else SquadColorTokens.TextTertiary,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@ComponentPreview
@Composable
private fun PageDotsPreview() {
    SquadBuilderTheme {
        PageDots(pageCount = 4, currentPage = 1, description = "")
    }
}
