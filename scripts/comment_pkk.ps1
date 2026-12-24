$filePath = "app/src/main/java/com/newrozSoft/rojhejmer/data/DiDirokeDeIroProvider.kt"
$lines = Get-Content -Path $filePath -Encoding UTF8
$newLines = foreach ($line in $lines) {
    if ($line -like "*list.add(HistoricalEvent(*" -and $line -match "(?i)pkk") {
        if (-not $line.TrimStart().StartsWith("//")) {
            "    // " + $line.TrimStart()
        } else {
            $line
        }
    } else {
        $line
    }
}
Set-Content -Path $filePath -Value $newLines -Encoding UTF8
Write-Host "Done commenting PKK events."
