package com.wiseduck.squadbuilder.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class Page<T>(
    val items: List<T> = emptyList(),
    val totalCount: Int = 0,
    val hasNext: Boolean = false,
) {
    fun nextPage(size: Int): Int = items.size / size

    fun append(next: Page<T>, id: (T) -> Int): Page<T> = next.copy(items = (items + next.items).distinctBy(id))

    fun without(ids: Collection<Int>, id: (T) -> Int): Page<T> {
        val remaining = items.filterNot { id(it) in ids }
        return copy(items = remaining, totalCount = totalCount - (items.size - remaining.size))
    }
}
