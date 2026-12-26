# Démarre l'infrastructure Docker puis tous les micro-services.
# À lancer depuis la racine du projet :  powershell -ExecutionPolicy Bypass -File .\scripts\start-all.ps1

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$env:JAVA_HOME = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "C:\Program Files\Java\jdk-21.0.10" }
$env:CONFIG_REPO = Join-Path $root "config-repo"
$java = Join-Path $env:JAVA_HOME "bin\java.exe"

New-Item -ItemType Directory -Force -Path (Join-Path $root "logs") | Out-Null

Write-Host "Démarrage de PostgreSQL, RabbitMQ et Mailpit..."
docker compose up -d

function Wait-Port([int]$port, [int]$seconds = 90) {
    $deadline = (Get-Date).AddSeconds($seconds)
    while ((Get-Date) -lt $deadline) {
        try {
            $client = New-Object System.Net.Sockets.TcpClient
            $client.Connect("127.0.0.1", $port)
            $client.Close()
            return
        } catch {
            Start-Sleep -Seconds 2
        }
    }
    throw "Le port $port n'est pas disponible après $seconds secondes."
}

Wait-Port 5432 90
Wait-Port 5672 90

function Start-ServiceJar([string]$name) {
    $jar = Get-ChildItem (Join-Path $root "$name\target\$name-*.jar") | Select-Object -First 1
    if (-not $jar) { throw "Jar introuvable pour $name. Lancez d'abord : mvn -DskipTests package" }
    $log = Join-Path $root "logs\$name.log"
    $err = Join-Path $root "logs\$name.err.log"
    Start-Process -FilePath $java -ArgumentList "-jar", $jar.FullName -WorkingDirectory $root -RedirectStandardOutput $log -RedirectStandardError $err -WindowStyle Hidden
    Write-Host "Lancé : $name"
}

Start-ServiceJar "discovery-server"
Wait-Port 8761 60
Start-ServiceJar "config-server"
Wait-Port 8888 60

@(
    "auth-service",
    "refuge-service",
    "animal-service",
    "adoption-service",
    "notification-service"
) | ForEach-Object { Start-ServiceJar $_ }

Start-Sleep -Seconds 8
Start-ServiceJar "api-gateway"
Wait-Port 8080 60

Write-Host ""
Write-Host "Plateforme prête."
Write-Host "Gateway     : http://localhost:8080"
Write-Host "Eureka      : http://localhost:8761"
Write-Host "RabbitMQ    : http://localhost:15672  (refuge / refuge)"
Write-Host "Mailpit     : http://localhost:8025"
Write-Host "Routes      : http://localhost:8080/actuator/gateway/routes"
