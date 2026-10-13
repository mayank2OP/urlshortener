param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Label = "baseline"
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
New-Item -ItemType Directory -Force -Path (Join-Path $root "results") | Out-Null

if (-not (Test-Path (Join-Path $root "data/codes.json"))) {
    Write-Error "Run seed.ps1 first"
}

$k6 = $env:K6_EXE
if (-not $k6) {
    $k6 = Get-Command k6 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source
}
if (-not $k6) {
    $fallback = "$env:TEMP\k6\k6-v0.57.0-windows-amd64\k6.exe"
    if (Test-Path $fallback) { $k6 = $fallback }
}
if (-not $k6) {
    Write-Host "k6 not found. Install k6 or set K6_EXE. Trying Docker..."
    docker run --rm -v "${root}:/scripts" -e BASE_URL=$BaseUrl -e SUMMARY_PATH="results/$Label.json" -e RATE=200 -e DURATION=60s grafana/k6 run /scripts/redirect.js
    exit $LASTEXITCODE
}

$env:BASE_URL = $BaseUrl
$env:SUMMARY_PATH = "results/$Label.json"
$env:RATE = "200"
$env:DURATION = "60s"
Push-Location $root
& $k6 run redirect.js
Pop-Location
