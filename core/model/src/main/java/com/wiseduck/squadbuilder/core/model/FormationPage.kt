package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class FormationPage(
    val items: List<FormationListItem> = emptyList(),
    val totalCount: Int = 0,
    val hasNext: Boolean = false,
) {
    val formationIds: List<Int>
        get() = items.map { it.formationId }

    fun nextPage(size: Int): Int = items.size / size

    fun append(next: FormationPage): FormationPage = next.copy(items = (items + next.items).distinctBy { it.formationId })

    fun without(formationIds: Collection<Int>): FormationPage {
        val remaining = items.filterNot { it.formationId in formationIds }
        return copy(items = remaining, totalCount = totalCount - (items.size - remaining.size))
    }
}
