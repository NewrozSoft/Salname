package com.newrozSoft.rojhejmer.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MonthHeaderSceneTest {

    @Test
    fun kurdishMonthsMapToTheirSeasonalResources() {
        val expected = listOf(
            MonthHeaderScene.ADAR,
            MonthHeaderScene.NISAN,
            MonthHeaderScene.GULAN,
            MonthHeaderScene.HEZIRAN,
            MonthHeaderScene.TIRMEH,
            MonthHeaderScene.TEBAX,
            MonthHeaderScene.ILON,
            MonthHeaderScene.COTMEH,
            MonthHeaderScene.MIJDAR,
            MonthHeaderScene.KANUN,
            MonthHeaderScene.REBENDAN,
            MonthHeaderScene.RESEME
        )

        for (month in 1..12) {
            assertEquals(expected[month - 1], MonthHeaderScene.forKurdishCalendarMonth(month))
        }
    }

    @Test
    fun everySceneHasAUniqueStableId() {
        val ids = MonthHeaderScene.entries.map { it.stableId }
        assertEquals(12, ids.size)
        assertEquals(12, ids.toSet().size)
        assertTrue(ids.all { it.isNotBlank() })
    }
}
