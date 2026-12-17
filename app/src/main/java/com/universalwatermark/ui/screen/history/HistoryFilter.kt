package com.universalwatermark.ui.screen.history

import com.universalwatermark.data.local.db.entity.WatermarkHistoryEntity

enum class HistoryStatusFilter {
    ALL,
    SUCCESS,
    FAILED
}

object HistoryFilter {
    fun filter(
        items: List<WatermarkHistoryEntity>,
        query: String,
        status: HistoryStatusFilter
    ): List<WatermarkHistoryEntity> {
        val q = query.trim().lowercase()
        return items.filter { item ->
            val statusMatches = when (status) {
                HistoryStatusFilter.ALL -> true
                HistoryStatusFilter.SUCCESS -> item.status.equals("SUCCESS", ignoreCase = true)
                HistoryStatusFilter.FAILED -> !item.status.equals("SUCCESS", ignoreCase = true)
            }
            if (!statusMatches) return@filter false
            if (q.isEmpty()) return@filter true
            item.metadataJson.lowercase().contains(q) ||
                item.watermarkedUri.lowercase().contains(q) ||
                item.originalUri.lowercase().contains(q) ||
                item.status.lowercase().contains(q)
        }
    }
}
