$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
Set-Location $root

Write-Host "=== [1/4] Starting Docker Infrastructure (PostgreSQL, Redis, Kafka) ===" -ForegroundColor Cyan
docker compose up -d

Write-Host "Waiting for Kafka broker to become ready..." -ForegroundColor Yellow
$kafkaReady = $false
for ($i = 0; $i -lt 20; $i++) {
    try {
        docker exec nexusflow-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list 2>$null | Out-Null
        if ($LASTEXITCODE -eq 0) {
            $kafkaReady = $true
            break
        }
    } catch {}
    Start-Sleep -Seconds 2
}

if (-not $kafkaReady) {
    Write-Warning "Kafka took longer than expected; attempting topic creation anyway..."
}

docker exec nexusflow-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic nexusflow.order.events --partitions 3 --replication-factor 1 | Out-Null
docker exec nexusflow-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic nexusflow.order.events.dlq --partitions 1 --replication-factor 1 | Out-Null
Write-Host "Kafka topics verified." -ForegroundColor Green

Write-Host "=== [2/4] Building & Installing Shared Core + Microservices ===" -ForegroundColor Cyan
mvn clean install -DskipTests
if ($LASTEXITCODE -ne 0) { throw "Maven build failed." }

Write-Host "=== [3/4] Launching Spring Boot Microservices (Ports 8081, 8082, 8083) ===" -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='NexusFlow - TenantConfig (8081)'; Set-Location '$root'; mvn spring-boot:run -pl tenant-config-service"
Start-Sleep -Seconds 4
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='NexusFlow - OrderWorkflow (8082)'; Set-Location '$root'; mvn spring-boot:run -pl order-workflow-service"
Start-Sleep -Seconds 4
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='NexusFlow - NotificationWorker (8083)'; Set-Location '$root'; mvn spring-boot:run -pl notification-worker"

Write-Host "=== [4/4] Launching Angular 19 Dashboard (Port 4200) ===" -ForegroundColor Cyan
$uiDir = Join-Path $root "nexusflow-ui"
if (!(Test-Path (Join-Path $uiDir "node_modules"))) {
    Push-Location $uiDir
    npm install
    Pop-Location
}
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='NexusFlow - Angular UI (4200)'; Set-Location '$uiDir'; npm start"

Write-Host ""
Write-Host "All services launched!" -ForegroundColor Green
Write-Host "  - Angular Dashboard : http://localhost:4200"
Write-Host "  - Tenant Config API : http://localhost:8081"
Write-Host "  - Order Workflow API: http://localhost:8082"
Write-Host "  - Webhook Logs      : http://localhost:8083/mock-webhooks/logs"
Write-Host "  - Kafka UI          : http://localhost:8090"
Write-Host ""
Write-Host "Run .\stop-nexusflow.ps1 anytime to shut down all windows and Docker containers." -ForegroundColor Yellow

Start-Sleep -Seconds 8
Start-Process "http://localhost:4200"