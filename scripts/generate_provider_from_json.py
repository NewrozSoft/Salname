import json
import os

def escape_kotlin_string(s):
    if not s:
        return ""
    s = s.replace('\\', '\\\\')
    s = s.replace('"', '\\"')
    s = s.replace('$', '\\$')
    return s

def generate_provider():
    json_path = 'translated_events_sorani.json'
    if not os.path.exists(json_path):
        print(f"Error: {json_path} does not exist!")
        return

    with open(json_path, 'r', encoding='utf-8') as f:
        events = json.load(f)

    print(f"Loaded {len(events)} translated events from {json_path}")

    lines = []
    lines.append("package com.newrozSoft.rojhejmer.data")
    lines.append("")
    lines.append("import com.newrozSoft.rojhejmer.model.HistoricalEvent")
    lines.append("")
    lines.append("// Wikipedia 365/366 Days Offline Historical Database (Bûyer, Merasîm, Jidayikbûn, Mirin)")
    lines.append("object DiDirokeDeIroProvider {")
    lines.append("")
    lines.append("    val allHistoricalEvents: List<HistoricalEvent> by lazy {")
    lines.append("        getMonth1Events() + getMonth2Events() + getMonth3Events() +")
    lines.append("        getMonth4Events() + getMonth5Events() + getMonth6Events() +")
    lines.append("        getMonth7Events() + getMonth8Events() + getMonth9Events() +")
    lines.append("        getMonth10Events() + getMonth11Events() + getMonth12Events()")
    lines.append("    }")
    lines.append("")
    lines.append("    private val eventsByDateMap: Map<Pair<Int, Int>, List<HistoricalEvent>> by lazy {")
    lines.append("        allHistoricalEvents.groupBy { Pair(it.month, it.day) }")
    lines.append("    }")
    lines.append("")
    lines.append("    fun getHistoricalEventsForGregorianDate(gregorianMonth: Int, gregorianDay: Int): List<HistoricalEvent> {")
    lines.append("        val list = eventsByDateMap[Pair(gregorianMonth, gregorianDay)]")
    lines.append("        if (!list.isNullOrEmpty()) return list")
    lines.append("        return listOf(")
    lines.append("            HistoricalEvent(")
    lines.append("                id = \"fallback_${gregorianMonth}_${gregorianDay}\",")
    lines.append("                month = gregorianMonth,")
    lines.append("                day = gregorianDay,")
    lines.append("                categorySorani = \"ڕووداوەکان\",")
    lines.append("                categoryKurmanji = \"Bûyer\",")
    lines.append("                textSorani = \"ڕووداوەکانی ئەم ڕۆژە لە مێژووی جیهاندا\",")
    lines.append("                textKurmanji = \"Bûyerên vê rojê di dîroka cîhanê de\"")
    lines.append("            )")
    lines.append("        )")
    lines.append("    }")
    lines.append("")

    events_by_month = {}
    for m in range(1, 13):
        events_by_month[m] = [e for e in events if e.get('Month') == m]

    for m in range(1, 13):
        m_events = events_by_month[m]
        lines.append(f"    private fun getMonth{m}Events(): List<HistoricalEvent> {{")
        lines.append(f"        val list = ArrayList<HistoricalEvent>({len(m_events)})")

        idx = 1
        for ev in m_events:
            cat = ev.get('Category', '')
            if cat == "Merasîm":
                cat_k = "Merasîm û Cejn"
                cat_s = "بۆنە و ڕۆژە تایبەتەکان"
            elif cat == "Jidayikbûn":
                cat_k = "Jidayikbûn"
                cat_s = "لەدایکبوون"
            elif cat == "Mirin":
                cat_k = "Mirin"
                cat_s = "کۆچی دوایی"
            else:
                cat_k = "Bûyer"
                cat_s = "ڕووداوەکان"

            day = ev.get('Day', 1)
            event_id = f"h_{m}_{day}_{idx}"
            text_k = escape_kotlin_string(ev.get('TextKurmanji', ''))
            text_s = escape_kotlin_string(ev.get('TextSorani', ''))

            if 'pkk' in text_k.lower() or 'pkk' in text_s.lower():
                lines.append(f'        // list.add(HistoricalEvent(id = "{event_id}", month = {m}, day = {day}, categorySorani = "{cat_s}", categoryKurmanji = "{cat_k}", textSorani = "{text_s}", textKurmanji = "{text_k}"))')
            else:
                lines.append(f'        list.add(HistoricalEvent(id = "{event_id}", month = {m}, day = {day}, categorySorani = "{cat_s}", categoryKurmanji = "{cat_k}", textSorani = "{text_s}", textKurmanji = "{text_k}"))')
            idx += 1

        lines.append("        return list")
        lines.append("    }")
        lines.append("")

    lines.append("}")

    output_path = "app/src/main/java/com/newrozSoft/rojhejmer/data/DiDirokeDeIroProvider.kt"
    with open(output_path, 'w', encoding='utf-8') as f:
        f.write("\n".join(lines) + "\n")

    print(f"Successfully generated {output_path} with {len(events)} historical events!")

if __name__ == '__main__':
    generate_provider()
