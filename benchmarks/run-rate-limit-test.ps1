param([string]$BaseUrl = "http://localhost:8080")

$root = $PSScriptRoot
$k6 = $env:K6_EXE
if (-not $k6) { $k6 = "$env:TEMP\k6\k6-v0.57.0-windows-amd64\k6.exe" }
$env:BASE_URL = $BaseUrl
Push-Location $root
& $k6 run rate-limit.js
Pop-Location
