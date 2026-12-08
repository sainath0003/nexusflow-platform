$root = $PSScriptRoot
Set-Location $root

Write-Host "Stopping NexusFlow terminal windows..." -ForegroundColor Yellow
Get-Process powershell -ErrorAction SilentlyContinue |
    Where-Object { $_.MainWindowTitle -like "NexusFlow - *" } |
    Stop-Process -Force

Write-Host "Stopping Docker infrastructure..." -ForegroundColor Yellow
docker compose down

Write-Host "NexusFlow platform stopped cleanly." -ForegroundColor Green