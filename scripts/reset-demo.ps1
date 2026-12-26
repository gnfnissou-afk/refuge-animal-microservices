# Remet les bases à zéro pour rejouer la démonstration depuis le début.
# Les micro-services doivent être redémarrés ensuite, car Flyway recrée le schéma au démarrage.

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

Write-Host "Arrêt des micro-services..."
& (Join-Path $PSScriptRoot "stop-all.ps1")

Write-Host "Suppression des volumes Docker..."
docker compose down -v
docker compose up -d

Write-Host "Relancez ensuite : powershell -ExecutionPolicy Bypass -File .\scripts\start-all.ps1"
