function Clean-Wikitext($text) {
    if ([string]::IsNullOrWhiteSpace($text)) { return "" }
    $t = $text -replace '(?s)<ref[^>]*>.*?</ref>', '' -replace '<ref[^>]*/>', ''
    $t = [regex]::Replace($t, '\[\[[^\]\|]+\|([^\]]+)\]\]', '$1')
    $t = [regex]::Replace($t, '\[\[([^\]]+)\]\]', '$1')
    $t = [regex]::Replace($t, '\{\{[^\}]+\}\}', '')
    $t = $t -replace "'''", "" -replace "''", ""
    $t = $t -replace '^\s*[\*\-]\s*', ''
    $t = $t -replace '\s+', ' '
    return $t.Trim()
}

$janDays = (1..31) | ForEach-Object { "$($_)ê kanûna paşîn" }
$titleParam = [string]::Join("|", $janDays)
$encoded = [System.Uri]::EscapeDataString($titleParam)
$uri = "https://ku.wikipedia.org/w/api.php?action=query&titles=$encoded&prop=revisions&rvprop=content&rvslots=main&format=json"

$headers = @{ "User-Agent" = "SalnameCalendarApp/1.0 (salname@example.com)" }
$res = Invoke-RestMethod -Uri $uri -Headers $headers
$pages = $res.query.pages

$eventsList = @()
$daySuccessCount = 0

foreach ($p in $pages.PSObject.Properties) {
    $page = $p.Value
    if (-not $page.pageid) { continue }
    $title = $page.title
    if ($title -match "(\d+)ê kanûna paşîn") {
        $dayNum = [int]$Matches[1]
    } else {
        continue
    }

    $rawContent = $page.revisions[0].slots.main.'*'
    if ([string]::IsNullOrWhiteSpace($rawContent)) { continue }
    $daySuccessCount++

    $lines = $rawContent -split "\r?\n"
    $currentCategory = "Bûyer" # Default

    foreach ($line in $lines) {
        $trimLine = $line.Trim()
        if ($trimLine.StartsWith("==")) {
            if ($trimLine -match "Bûyer") { $currentCategory = "Bûyer" }
            elseif ($trimLine -match "Jidayikbûn") { $currentCategory = "Jidayikbûn" }
            elseif ($trimLine -match "Mirin") { $currentCategory = "Mirin" }
            elseif ($trimLine -match "Cejn|Merasîm|salveger|bîranîn") { $currentCategory = "Merasîm" }
            continue
        }

        if ($trimLine.StartsWith("*") -and $trimLine.Length -gt 3) {
            $cleaned = Clean-Wikitext $trimLine
            if ($cleaned.Length -gt 5) {
                $eventsList += [PSCustomObject]@{
                    Month = 1
                    Day = $dayNum
                    Category = $currentCategory
                    Text = $cleaned
                }
            }
        }
    }
}

Write-Host "=== JANUARY EXTRACTION VALIDATION REPORT ==="
Write-Host "Total Days Processed: 31"
Write-Host "Successful Days: $daySuccessCount"
Write-Host "Failed Days: $(31 - $daySuccessCount)"
Write-Host "Total Events Extracted: $($eventsList.Count)"

$byCat = $eventsList | Group-Object Category
foreach ($g in $byCat) {
    Write-Host "Category '$($g.Name)': $($g.Count) items"
}

Write-Host "`nSample January 1 Events:"
$eventsList | Where-Object { $_.Day -eq 1 } | Select-Object Category, Text -First 5 | Format-Table -Wrap
