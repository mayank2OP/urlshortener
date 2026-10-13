param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Label = "after-warm"
)

& (Join-Path $PSScriptRoot "run-baseline.ps1") -BaseUrl $BaseUrl -Label $Label
