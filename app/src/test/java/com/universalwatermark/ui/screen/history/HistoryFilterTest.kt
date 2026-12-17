package com.universalwatermark.ui.screen.history

import com.universalwatermark.data.local.db.entity.WatermarkHistoryEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryFilterTest {

    private val sample = listOf(
        WatermarkHistoryEntity(1, "content://a", "content://wa", 0, 100L, """{"project":"SiteAlpha","tags":"5g"}""", "SUCCESS"),
        WatermarkHistoryEntity(2, "content://b", "content://wb", 0, 200L, """{"project":"SiteBeta","tags":"lte"}""", "SUCCESS"),
        WatermarkHistoryEntity(3, "content://c", "", 0, 300L, """{"project":"SiteAlpha"}""", "FAILED")
    )

    @Test
    fun filter_byStatusAndQuery() {
        assertEquals(2, HistoryFilter.filter(sample, "", HistoryStatusFilter.SUCCESS).size)
        assertEquals(1, HistoryFilter.filter(sample, "", HistoryStatusFilter.FAILED).size)
        assertEquals(3, HistoryFilter.filter(sample, "", HistoryStatusFilter.ALL).size)

        val alphaSuccess = HistoryFilter.filter(sample, "alpha", HistoryStatusFilter.SUCCESS)
        assertEquals(listOf(1L), alphaSuccess.map { it.id })

        val lteAll = HistoryFilter.filter(sample, "LTE", HistoryStatusFilter.ALL)
        assertEquals(listOf(2L), lteAll.map { it.id })
    }
}
