# Full Year Ku Wikipedia Historical Events Extractor for Salname
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

function Clean-Wikitext($text) {
    if ([string]::IsNullOrWhiteSpace($text)) { return "" }
    # Remove HTML & ref tags
    $t = $text -replace '(?s)<ref[^>]*>.*?</ref>', '' -replace '<ref[^>]*/>', '' -replace '(?s)<[^>]+>', ''
    # Convert [[Link|Text]] -> Text
    $t = [regex]::Replace($t, '\[\[[^\]\|]+\|([^\]]+)\]\]', '$1')
    # Convert [[Link]] -> Link
    $t = [regex]::Replace($t, '\[\[([^\]]+)\]\]', '$1')
    # Remove {{...}} templates
    $t = [regex]::Replace($t, '\{\{[^\}]+\}\}', '')
    # Remove formatting ''' and ''
    $t = $t -replace "'''", "" -replace "''", ""
    # Trim bullet markers
    $t = $t -replace '^\s*[\*\-]\s*', ''
    # Clean whitespace
    $t = $t -replace '\s+', ' '
    return $t.Trim()
}

$monthsConfig = @(
    @{ Month = 1;  Name = "kanûna paşîn"; Days = 31 },
    @{ Month = 2;  Name = "sibatê";       Days = 29 },
    @{ Month = 3;  Name = "adarê";        Days = 31 },
    @{ Month = 4;  Name = "nîsanê";       Days = 30 },
    @{ Month = 5;  Name = "gulanê";       Days = 31 },
    @{ Month = 6;  Name = "hezîranê";     Days = 30 },
    @{ Month = 7;  Name = "tîrmehê";      Days = 31 },
    @{ Month = 8;  Name = "tebaxê";       Days = 31 },
    @{ Month = 9;  Name = "îlonê";        Days = 30 },
    @{ Month = 10; Name = "çiriya pêşîn"; Days = 31 },
    @{ Month = 11; Name = "çiriya paşîn"; Days = 30 },
    @{ Month = 12; Name = "kanûna pêşîn"; Days = 31 }
)

$allEvents = [System.Collections.Generic.List[PSCustomObject]]::new()
$processedDays = 0
$successfulDays = 0
$failedDays = 0

$headers = @{ "User-Agent" = "SalnameCalendarApp/1.0 (https://github.com/newrozsoft/salname; salname@example.com)" }

foreach ($m in $monthsConfig) {
    Write-Host "Extracting Month $($m.Month): $($m.Name) ($($m.Days) days)..."
    
    # We batch in chunks of 15 days to stay well within MediaWiki request limits
    $dayNumbers = 1..$m.Days
    $chunks = [System.Collections.Generic.List[Object]]::new()
    for ($i = 0; $i -lt $dayNumbers.Count; $i += 15) {
        $count = [Math]::Min(15, $dayNumbers.Count - $i)
        $chunks.Add($dayNumbers[$i..($i + $count - 1)])
    }

    foreach ($chunk in $chunks) {
        $titles = $chunk | ForEach-Object { "$($_)ê $($m.Name)" }
        $titleParam = [string]::Join("|", $titles)
        $encoded = [System.Uri]::EscapeDataString($titleParam)
        $uri = "https://ku.wikipedia.org/w/api.php?action=query&titles=$encoded&prop=revisions&rvprop=content&rvslots=main&format=json"

        $retries = 3
        $res = $null
        while ($retries -gt 0 -and $null -eq $res) {
            try {
                $res = Invoke-RestMethod -Uri $uri -Headers $headers -TimeoutSec 15
            } catch {
                $retries--
                Start-Sleep -Seconds 2
            }
        }

        Start-Sleep -Milliseconds 400

        if ($null -eq $res -or $null -eq $res.query -or $null -eq $res.query.pages) {
            $failedDays += $chunk.Count
            $processedDays += $chunk.Count
            continue
        }

        $pages = $res.query.pages
        foreach ($p in $pages.PSObject.Properties) {
            $page = $p.Value
            $processedDays++
            if (-not $page.pageid -or $page.pageid -le 0) {
                $failedDays++
                continue
            }

            $title = $page.title
            $dayNum = 0
            if ($title -match "(\d+)ê") {
                $dayNum = [int]$Matches[1]
            }
            if ($dayNum -eq 0) {
                $failedDays++
                continue
            }

            $rawContent = ""
            if ($page.revisions -and $page.revisions[0].slots -and $page.revisions[0].slots.main) {
                $rawContent = $page.revisions[0].slots.main.'*'
            }

            if ([string]::IsNullOrWhiteSpace($rawContent)) {
                $failedDays++
                continue
            }

            $successfulDays++
            $lines = $rawContent -split "\r?\n"
            $currentCategory = "Bûyer"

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
                    if ($cleaned.Length -gt 4 -and -not $cleaned.StartsWith("----")) {
                        $allEvents.Add([PSCustomObject]@{
                            Month = $m.Month
                            Day = $dayNum
                            Category = $currentCategory
                            Text = $cleaned
                        })
                    }
                }
            }
        }
    }
}

# Export collected raw events to JSON for inspection and Kotlin generator
$allEvents | ConvertTo-Json -Depth 3 | Set-Content -Path "extracted_events.json" -Encoding UTF8

Write-Host "`n=================== FULL YEAR EXTRACTION SUMMARY ==================="
Write-Host "Total Days Target: 366 (Including Feb 29)"
Write-Host "Total Days Processed: $processedDays"
Write-Host "Successful Days: $successfulDays"
Write-Host "Failed Days: $failedDays"
Write-Host "Total Events Extracted: $($allEvents.Count)"

$byCat = $allEvents | Group-Object Category
foreach ($g in $byCat) {
    Write-Host "Category '$($g.Name)': $($g.Count) events"
}
Write-Host "===================================================================="
