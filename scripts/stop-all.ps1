# Arrête les processus Java des micro-services lancés par start-all.ps1.
Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" |
    Where-Object { $_.CommandLine -match "discovery-server|config-server|api-gateway|auth-service|refuge-service|animal-service|adoption-service|notification-service" } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force }

Write-Host "Micro-services arrêtés. L'infrastructure Docker reste démarrée (docker compose down pour l'arrêter)."
