param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$Count = 1000
)

$ErrorActionPreference = "Stop"
$dataDir = Join-Path $PSScriptRoot "data"
New-Item -ItemType Directory -Force -Path $dataDir | Out-Null

$email = "bench-$([DateTimeOffset]::UtcNow.ToUnixTimeSeconds())@linkforge.local"
$password = "BenchSeedPass123!"

$registerBody = @{ name = "Bench User"; email = $email; password = $password } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$BaseUrl/auth/register" -ContentType "application/json" -Body $registerBody | Out-Null

$loginBody = @{ email = $email; password = $password } | ConvertTo-Json
$login = Invoke-RestMethod -Method Post -Uri "$BaseUrl/auth/login" -ContentType "application/json" -Body $loginBody
$token = $login.token
if (-not $token) { throw "Login response did not include token" }

$headers = @{ Authorization = "Bearer $token"; "Content-Type" = "application/json" }
$codes = New-Object System.Collections.Generic.List[string]
for ($i = 0; $i -lt $Count; $i++) {
    $body = @{ longUrl = "https://example.com/bench/$i" } | ConvertTo-Json
    $res = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/url/shorten" -Headers $headers -Body $body
    $codes.Add($res.shortCode)
    if (($i + 1) % 100 -eq 0) { Write-Host "Seeded $($i + 1)/$Count" }
}

$outFile = Join-Path $dataDir "codes.json"
$utf8NoBom = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllText($outFile, ($codes | ConvertTo-Json), $utf8NoBom)
Write-Host "Wrote $($codes.Count) codes"
