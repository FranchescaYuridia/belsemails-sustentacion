$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$cloudflared = Join-Path $env:TEMP "belse-hosting\cloudflared.exe"
if (-not (Test-Path $cloudflared)) {
    throw "No está cloudflared en $cloudflared. Vuelve a descargarlo antes de publicar."
}

docker compose -f hosting/compose.yaml --env-file hosting/.env up -d

$log = Join-Path $env:TEMP "belse-hosting\tunnel.log"
if (Test-Path $log) { Remove-Item $log -Force }
Start-Process -FilePath $cloudflared -ArgumentList @("tunnel", "--url", "http://127.0.0.1:15180", "--no-autoupdate") -RedirectStandardError $log -WindowStyle Hidden

$url = $null
for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Path $log) {
        $match = Select-String -Path $log -Pattern "https://[a-z0-9-]+\.trycloudflare\.com" | Select-Object -Last 1
        if ($match) {
            $url = $match.Matches[0].Value
            break
        }
    }
}
if (-not $url) { throw "Cloudflare no entregó una dirección pública." }

$lines = Get-Content ".\hosting\.env"
$lines | ForEach-Object {
    if ($_ -like "PUBLIC_ORIGIN=*") { "PUBLIC_ORIGIN=$url" } else { $_ }
} | Set-Content -Encoding ascii ".\hosting\.env"

docker compose -f hosting/compose.yaml --env-file hosting/.env up -d backend
Write-Output "PANEL=$url"
Write-Output "BANDEJA=$url/bandeja/"
