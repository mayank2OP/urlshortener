# Full benchmark pipeline (local JVM + k6 in Docker). Requires Docker only for k6 image pull/run.
param(
    [string]$AppBase = "http://localhost:8080",
    [string]$K6Base = "http://host.docker.internal:8080"
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$repo = Split-Path $root -Parent

function Wait-App {
    param([int]$MaxSeconds = 120)
    for ($i = 0; $i -lt $MaxSeconds; $i++) {
        try {
            Invoke-WebRequest -Uri $AppBase -UseBasicParsing -TimeoutSec 2 | Out-Null
            return
        } catch { Start-Sleep -Seconds 1 }
    }
    throw "App did not become ready at $AppBase"
}

Write-Host "=== Seed ==="
& (Join-Path $root "seed.ps1") -BaseUrl $AppBase

Write-Host "=== k6 run: baseline ==="
& (Join-Path $root "run-baseline.ps1") -BaseUrl $K6Base -Label baseline
