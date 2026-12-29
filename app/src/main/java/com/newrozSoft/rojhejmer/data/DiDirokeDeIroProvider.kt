package com.newrozSoft.rojhejmer.data

import com.newrozSoft.rojhejmer.model.HistoricalEvent

/**
 * Offline historical events, read from resources/history/events.tsv.
 * Columns: enabled (1/0), id, month, day, category (Sorani), category (Kurmanji),
 * text (Sorani), text (Kurmanji). Set enabled to 0 to hide an entry.
 */
object DiDirokeDeIroProvider {

    private const val RESOURCE = "history/events.tsv"

    val allHistoricalEvents: List<HistoricalEvent> by lazy { load() }

    private val eventsByDateMap: Map<Pair<Int, Int>, List<HistoricalEvent>> by lazy {
        allHistoricalEvents.groupBy { Pair(it.month, it.day) }
    }

    private fun load(): List<HistoricalEvent> {
        val stream = checkNotNull(javaClass.classLoader?.getResourceAsStream(RESOURCE)) {
            "Missing resource $RESOURCE"
        }
        return stream.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.mapNotNull { line ->
                val f = line.split('\t')
                if (f.size != 8 || f[0] != "1") return@mapNotNull null
                HistoricalEvent(
                    id = f[1],
                    month = f[2].toInt(),
                    day = f[3].toInt(),
                    categorySorani = f[4],
                    categoryKurmanji = f[5],
                    textSorani = f[6],
                    textKurmanji = f[7]
                )
            }.toList()
        }
    }

    fun getHistoricalEventsForGregorianDate(gregorianMonth: Int, gregorianDay: Int): List<HistoricalEvent> {
        val list = eventsByDateMap[Pair(gregorianMonth, gregorianDay)]
        if (!list.isNullOrEmpty()) return list
        return listOf(
            HistoricalEvent(
                id = "fallback_${gregorianMonth}_${gregorianDay}",
                month = gregorianMonth,
                day = gregorianDay,
                categorySorani = "ڕووداوەکان",
                categoryKurmanji = "Bûyer",
                textSorani = "ڕووداوەکانی ئەم ڕۆژە لە مێژووی جیهاندا",
                textKurmanji = "Bûyerên vê rojê di dîroka cîhanê de"
            )
        )
    }
}
