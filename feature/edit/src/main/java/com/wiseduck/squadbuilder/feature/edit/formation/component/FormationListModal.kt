package com.wiseduck.squadbuilder.feature.edit.formation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.wiseduck.squadbuilder.core.designsystem.ComponentPreview
import com.wiseduck.squadbuilder.core.designsystem.component.button.ButtonColorStyle
import com.wiseduck.squadbuilder.core.designsystem.component.button.SquadBuilderButton
import com.wiseduck.squadbuilder.core.designsystem.component.button.smallButtonStyle
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.model.FormationListItem
import com.wiseduck.squadbuilder.core.ui.component.LoadMoreRow
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.mock.fakeFormationList
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

@Composable
fun FormationListModal(
    formationList: ImmutableList<FormationListItem>,
    hasMore: Boolean,
    isLoadMoreFailed: Boolean,
    onLoadMore: () -> Unit,
    onRetryLoadMoreClick: () -> Unit,
    onDismissRequest: () -> Unit,
    onFormationCardClick: (Int) -> Unit,
    onDeleteFormationClick: (Int) -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(size = SquadBuilderTheme.radius.md),
                )
                .padding(SquadBuilderTheme.spacing.spacing4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(
                    R.string.formation_list_modal_title,
                ),
                color = MaterialTheme.colorScheme.primary,
                style = SquadBuilderTheme.typography.title1Medium,
            )
            Spacer(modifier = Modifier.height(SquadBuilderTheme.spacing.spacing4))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = formationList, key = { it.formationId }) { formationItem ->
                    FormationCard(
                        formation = formationItem,
                        onClick = { onFormationCardClick(formationItem.formationId) },
                        onDeleteClick = { onDeleteFormationClick(formationItem.formationId) },
                    )
                }
                if (hasMore) {
                    item(key = "load-more") {
                        LoadMoreRow(
                            loadedCount = formationList.size,
                            isFailed = isLoadMoreFailed,
                            errorText = stringResource(R.string.formation_list_load_more_failed),
                            retryText = stringResource(R.string.formation_list_retry),
                            onLoadMore = onLoadMore,
                            onRetryClick = onRetryLoadMoreClick,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(SquadBuilderTheme.spacing.spacing4))

            SquadBuilderButton(
                onClick = { onDismissRequest() },
                text = stringResource(
                    R.string.formation_list_modal_close_button,
                ),
                sizeStyle = smallButtonStyle.copy(
                    paddingValues = PaddingValues(
                        horizontal = SquadBuilderTheme.spacing.spacing3,
                        vertical = 5.dp,
                    ),
                ),
                colorStyle = ButtonColorStyle.TEXT_WHITE,
            )
        }
    }
}

@ComponentPreview
@Composable
private fun FormationListModalPreview() {
    SquadBuilderTheme {
        FormationListModal(
            formationList = fakeFormationList.toPersistentList(),
            hasMore = true,
            isLoadMoreFailed = false,
            onLoadMore = {},
            onRetryLoadMoreClick = {},
            onDismissRequest = {},
            onFormationCardClick = {},
            onDeleteFormationClick = {},
        )
    }
}
