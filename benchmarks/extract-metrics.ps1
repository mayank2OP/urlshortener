param([string]$JsonPath)

$j = Get-Content $JsonPath -Raw | ConvertFrom-Json
$d = $j.metrics.http_req_duration.values
$reqs = $j.metrics.http_reqs.values
$failed = $j.metrics.http_req_failed.values
$hits = $j.metrics.cache_hits
$miss = $j.metrics.cache_miss

$p50 = if ($d.med) { $d.med } else { $d."p(50)" }
$p95 = $d."p(95)"
$p99 = $d."p(99)"
$rate = $reqs.rate
$err = $failed.rate
$hitCount = if ($hits) { $hits.values.count } else { 0 }
$missCount = if ($miss) { $miss.values.count } else { 0 }
$total = $hitCount + $missCount
$hitRatio = if ($total -gt 0) { [math]::Round(100 * $hitCount / $total, 2) } else { $null }

[PSCustomObject]@{
    file = $JsonPath
    p50_ms = $p50
    p95_ms = $p95
    p99_ms = $p99
    throughput_rps = $rate
    error_rate = $err
    cache_hit_pct = $hitRatio
}
