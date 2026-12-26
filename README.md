# RefugeAnimal — mini-projet Spring Boot micro-services

Plateforme de gestion d'un réseau de refuges animaliers.
Stack imposée : **Spring Boot 4.2.0**, Spring Cloud 2026.0.0, Java 21.

## Architecture

Services techniques :

| Service | Port | Rôle |
|---|---|---|
| discovery-server | 8761 | Annuaire Eureka |
| config-server | 8888 | Configuration centralisée (`config-repo`) |
| api-gateway | 8080 | Point d'entrée, routage **dynamique** via Eureka |

Services métier :

| Service | Port | Entité | Base |
|---|---|---|---|
| auth-service | 8081 | UserAccount | auth_db |
| refuge-service | 8082 | Refuge | refuge_db |
| animal-service | 8083 | Animal | animal_db |
| adoption-service | 8084 | Adoption | adoption_db |
| notification-service | 8085 | Notification | notification_db |

## Prérequis

- Java 21
- Maven 3.9+ (ou le Maven fourni avec IntelliJ)
- Docker Desktop démarré

## Lancement

```powershell
docker compose up -d
mvn -DskipTests package
powershell -ExecutionPolicy Bypass -File .\scripts\start-all.ps1
```

Arrêt des micro-services :

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop-all.ps1
```

Pour rejouer la démonstration avec les données initiales :

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\reset-demo.ps1
powershell -ExecutionPolicy Bypass -File .\scripts\start-all.ps1
```

## Comptes de démonstration

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| admin | Admin123! | ADMIN |
| sami | Sami123! | ADOPTANT |

## Parcours de démonstration

Toutes les URL passent par la Gateway : `http://localhost:8080/{nom-du-service}/...`

1. `POST /auth-service/api/auth/signin` avec `sami` / `Sami123!`
2. `GET /animal-service/api/animals` avec le header `Authorization: Bearer <token>`
3. `POST /adoption-service/api/adoptions` : adoption-service appelle animal-service et refuge-service (OpenFeign)
4. Connexion `admin`, puis `PUT /adoption-service/api/adoptions/{id}/decision`
5. RabbitMQ transmet la décision à notification-service
6. La notification est enregistrée et l'e-mail est visible sur http://localhost:8025

Script prêt :

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\demo-flow.ps1
```

Interfaces utiles :

- Eureka : http://localhost:8761
- RabbitMQ : http://localhost:15672 (`refuge` / `refuge`)
- Mailpit : http://localhost:8025
- Routes dynamiques : http://localhost:8080/actuator/gateway/routes
- Config d'un service : http://localhost:8888/animal-service/default

## Avant le dépôt

1. Compléter nom, prénom et groupe sur la page de garde du rapport.
2. Pousser le code dans un dépôt GitHub **public**.
3. Déposer sur Classroom un fichier texte contenant uniquement le lien GitHub, plus le PDF du rapport.
4. Relire le code : la soutenance porte sur la démonstration (10 points).
