$ErrorActionPreference = "Stop"

function Show($title, $value) {
    Write-Host "`n=== $title ==="
    $value | ConvertTo-Json -Depth 6
}

function Get-AnimalList($response) {
    # PowerShell 5 peut renvoyer soit un tableau, soit un seul objet, soit un tableau imbriqué.
    $items = @($response)
    if ($items.Count -eq 1 -and $items[0] -is [System.Array]) {
        $items = @($items[0])
    }
    return $items
}

function Get-SingleValue($value) {
    if ($value -is [System.Array]) {
        return $value[0]
    }
    return $value
}

$sami = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/auth-service/api/auth/signin" -ContentType "application/json" -Body '{"username":"sami","password":"Sami123!"}'
Show "CONNEXION SAMI" @{ username = $sami.username; role = $sami.role }
$samiHeaders = @{ Authorization = "Bearer $($sami.token)" }

$animals = Get-AnimalList (Invoke-RestMethod -Uri "http://localhost:8080/animal-service/api/animals?statut=DISPONIBLE" -Headers $samiHeaders)
Show "ANIMAUX DISPONIBLES" $animals
if ($animals.Count -eq 0) { throw "Aucun animal disponible. Relancez les bases si la démonstration a déjà été jouée." }

$first = $animals[0]
$animalId = [int](Get-SingleValue $first.id)
$animalName = [string](Get-SingleValue $first.nom)

$body = "{`"animalId`":$animalId,`"demandeurEmail`":`"sami@refuges.local`",`"telephone`":`"22111000`",`"motivation`":`"Je dispose d un jardin et je souhaite adopter $animalName.`"}"

$adoption = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/adoption-service/api/adoptions" -Headers $samiHeaders -ContentType "application/json" -Body $body
Show "DEMANDE CREEE" $adoption

$animal = Invoke-RestMethod -Uri "http://localhost:8080/animal-service/api/animals/$animalId" -Headers $samiHeaders
Show "ANIMAL APRES DEMANDE" $animal

$admin = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/auth-service/api/auth/signin" -ContentType "application/json" -Body '{"username":"admin","password":"Admin123!"}'
$adminHeaders = @{ Authorization = "Bearer $($admin.token)" }

$decision = Invoke-RestMethod -Method Put -Uri "http://localhost:8080/adoption-service/api/adoptions/$($adoption.id)/decision" -Headers $adminHeaders -ContentType "application/json" -Body '{"statut":"APPROUVEE"}'
Show "DECISION" $decision

Start-Sleep -Seconds 3

$animalAfter = Invoke-RestMethod -Uri "http://localhost:8080/animal-service/api/animals/$animalId" -Headers $adminHeaders
Show "ANIMAL APRES APPROBATION" $animalAfter

$notifications = Invoke-RestMethod -Uri "http://localhost:8080/notification-service/api/notifications" -Headers $adminHeaders
Show "NOTIFICATIONS" $notifications

$mails = Invoke-RestMethod -Uri "http://localhost:8025/api/v1/messages"
$subject = $null
$to = $null
if ($mails.messages -and $mails.messages.Count -gt 0) {
    $subject = $mails.messages[0].Subject
    $to = $mails.messages[0].To
}
Show "MAILPIT" @{ total = $mails.total; subject = $subject; to = $to }
