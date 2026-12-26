package com.wiseduck.squadbuilder.core.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

@Composable
fun LoadMoreRow(
    loadedCount: Int,
    isFailed: Boolean,
    errorText: String,
    retryText: String,
    onLoadMore: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    LaunchedEffect(loadedCount, isFailed) {
        if (!isFailed) currentOnLoadMore()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isFailed) {
            Text(
                text = errorText,
                style = SquadBuilderTheme.typography.label1Medium,
                color = SquadColorTokens.TextSecondary,
            )
            Text(
                text = retryText,
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onRetryClick)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                style = SquadBuilderTheme.typography.label1SemiBold,
                color = SquadColorTokens.AccentText,
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = SquadColorTokens.TextTertiary,
                strokeWidth = 2.dp,
            )
        }
    }
}

@ComponentPreview
@Composable
private fun LoadMoreRowLoadingPreview() {
    SquadBuilderTheme {
        LoadMoreRow(
            loadedCount = 20,
            isFailed = false,
            errorText = "라인업을 더 불러오지 못했어요",
            retryText = "다시 시도",
            onLoadMore = {},
            onRetryClick = {},
        )
    }
}

@ComponentPreview
@Composable
private fun LoadMoreRowFailedPreview() {
    SquadBuilderTheme {
        LoadMoreRow(
            loadedCount = 20,
            isFailed = true,
            errorText = "라인업을 더 불러오지 못했어요",
            retryText = "다시 시도",
            onLoadMore = {},
            onRetryClick = {},
        )
    }
}
