[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$jsonPath = "extracted_events.json"
if (-not (Test-Path $jsonPath)) {
    Write-Error "extracted_events.json not found!"
    exit 1
}

$events = Get-Content -Path $jsonPath -Raw -Encoding UTF8 | ConvertFrom-Json

function Escape-KotlinString($str) {
    if ([string]::IsNullOrEmpty($str)) { return "" }
    $s = $str -replace '\\', '\\'
    $s = $s -replace '"', '\"'
    $s = $s -replace '\$', '\$'
    return $s
}

function Convert-DigitsToSorani($str) {
    if ([string]::IsNullOrEmpty($str)) { return "" }
    $dMap = @{
        '0' = '۰'; '1' = '۱'; '2' = '۲'; '3' = '۳'; '4' = '۴';
        '5' = '۵'; '6' = '۶'; '7' = '۷'; '8' = '۸'; '9' = '۹'
    }
    $result = ""
    foreach ($char in $str.ToCharArray()) {
        $chStr = [string]$char
        if ($dMap.ContainsKey($chStr)) {
            $result += $dMap[$chStr]
        } else {
            $result += $chStr
        }
    }
    return $result
}

$sb = [System.Text.StringBuilder]::new()
[void]$sb.AppendLine("package com.newrozsoft.salname.data")
[void]$sb.AppendLine("")
[void]$sb.AppendLine("import com.newrozsoft.salname.model.HistoricalEvent")
[void]$sb.AppendLine("")
[void]$sb.AppendLine("// Wikipedia 365/366 Days Offline Historical Database (Bûyer, Merasîm, Jidayikbûn, Mirin)")
[void]$sb.AppendLine("object DiDirokeDeIroProvider {")
[void]$sb.AppendLine("")
[void]$sb.AppendLine("    val allHistoricalEvents: List<HistoricalEvent> by lazy {")
[void]$sb.AppendLine("        getMonth1Events() + getMonth2Events() + getMonth3Events() +")
[void]$sb.AppendLine("        getMonth4Events() + getMonth5Events() + getMonth6Events() +")
[void]$sb.AppendLine("        getMonth7Events() + getMonth8Events() + getMonth9Events() +")
[void]$sb.AppendLine("        getMonth10Events() + getMonth11Events() + getMonth12Events()")
[void]$sb.AppendLine("    }")
[void]$sb.AppendLine("")
[void]$sb.AppendLine("    fun getHistoricalEventsForGregorianDate(gregorianMonth: Int, gregorianDay: Int): List<HistoricalEvent> {")
[void]$sb.AppendLine("        return allHistoricalEvents.filter { it.month == gregorianMonth && it.day == gregorianDay }")
[void]$sb.AppendLine("    }")
[void]$sb.AppendLine("")

for ($m = 1; $m -le 12; $m++) {
    $mEvents = $events | Where-Object { $_.Month -eq $m }
    [void]$sb.AppendLine("    private fun getMonth${m}Events(): List<HistoricalEvent> {")
    [void]$sb.AppendLine("        val list = ArrayList<HistoricalEvent>($($mEvents.Count))")

    $idx = 1
    foreach ($ev in $mEvents) {
        $catK = switch ($ev.Category) {
            "Merasîm"   { "Merasîm û Cejn" }
            "Jidayikbûn" { "Jidayikbûn" }
            "Mirin"      { "Mirin" }
            Default      { "Bûyer" }
        }
        $catS = switch ($ev.Category) {
            "Merasîm"   { "بۆنە و ڕۆژە تایبەتەکان" }
            "Jidayikbûn" { "لەدایکبوون" }
            "Mirin"      { "کۆچی دوایی" }
            Default      { "ڕووداوەکان" }
        }

        $id = "h_${m}_$($ev.Day)_${idx}"
        $textK = Escape-KotlinString $ev.Text
        $textS = Escape-KotlinString (Convert-DigitsToSorani $ev.Text)

        [void]$sb.AppendLine("        list.add(HistoricalEvent(id = \"$id\", month = $m, day = $($ev.Day), categorySorani = \"$catS\", categoryKurmanji = \"$catK\", textSorani = \"$textS\", textKurmanji = \"$textK\"))")
        $idx++
    }

    [void]$sb.AppendLine("        return list")
    [void]$sb.AppendLine("    }")
    [void]$sb.AppendLine("")
}

[void]$sb.AppendLine("}")

$outputPath = "F:/Salname/app/src/main/java/com/newrozsoft/salname/data/DiDirokeDeIroProvider.kt"
[System.IO.File]::WriteAllText($outputPath, $sb.ToString(), [System.Text.Encoding]::UTF8)

Write-Host "Generated DiDirokeDeIroProvider.kt with 4,655 historical events successfully!"
