# Guide de soutenance — RefugeAnimal

La note de démonstration vaut 10 points. Ce guide suit l'ordre à montrer au jury.

## 1. Architecture (1 minute)

Montrer Eureka : http://localhost:8761
Les services enregistrés doivent être visibles : AUTH-SERVICE, REFUGE-SERVICE, ANIMAL-SERVICE, ADOPTION-SERVICE, NOTIFICATION-SERVICE, API-GATEWAY.

Dire :
- chaque micro-service métier a sa propre base PostgreSQL ;
- le schéma est créé par Flyway, Hibernate est en `validate` ;
- la Gateway ne contient aucune route écrite en dur.

Preuve du routage dynamique :
http://localhost:8080/actuator/gateway/routes

Preuve du Config Server :
http://localhost:8888/animal-service/default

## 2. Sécurité JWT

1. Appeler `GET http://localhost:8080/animal-service/api/animals` sans token : l'accès est refusé.
2. Se connecter :

```http
POST http://localhost:8080/auth-service/api/auth/signin
Content-Type: application/json

{"username":"sami","password":"Sami123!"}
```

3. Recopier le champ `token`.
4. Rappeler la même URL avec `Authorization: Bearer <token>` : la liste est renvoyée.
5. Avec le compte `sami`, tenter `POST /refuge-service/api/refuges` : réponse 403, car seul ADMIN peut créer un refuge.

Comptes :
- admin / Admin123!
- sami / Sami123!

Inscription : `POST /auth-service/api/auth/signup`. Le nouveau compte reçoit le rôle ADOPTANT.

## 3. Communication synchrone OpenFeign

Connecté en tant que `sami` :

```http
POST http://localhost:8080/adoption-service/api/adoptions
Authorization: Bearer <token-sami>
Content-Type: application/json

{
  "animalId": 1,
  "demandeurEmail": "sami@refuges.local",
  "telephone": "22111000",
  "motivation": "Je dispose d un jardin et je souhaite adopter Nour."
}
```

À expliquer :
- adoption-service ne possède pas la table des animaux ;
- avant d'enregistrer la demande, il appelle animal-service pour vérifier que l'animal existe et qu'il est DISPONIBLE ;
- il appelle aussi refuge-service pour vérifier que le refuge existe ;
- ces appels sont synchrones : la demande échoue si le service distant refuse ou ne répond pas ;
- OpenFeign résout `animal-service` grâce à Eureka, sans URL en dur ;
- le JWT de l'appelant est propagé par `FeignAuthInterceptor`.

Vérifier ensuite que l'animal est passé à `EN_COURS_ADOPTION`.

## 4. Communication asynchrone RabbitMQ

Connecté en tant que `admin` :

```http
PUT http://localhost:8080/adoption-service/api/adoptions/1/decision
Authorization: Bearer <token-admin>
Content-Type: application/json

{"statut":"APPROUVEE"}
```

À expliquer :
- adoption-service est le producteur ;
- il publie un événement JSON sur l'exchange `refuge.events`, routing key `adoption.decision` ;
- notification-service est le consommateur de la file `notification.adoption.queue` ;
- l'administrateur n'attend pas l'envoi de l'e-mail : la décision revient tout de suite ;
- notification-service enregistre la notification en base et envoie un e-mail via Mailpit.

Preuves :
- animal passé à `ADOPTE`
- `GET /notification-service/api/notifications` avec le token admin
- e-mail visible sur http://localhost:8025
- message visible dans RabbitMQ : http://localhost:15672

## 5. Pattern DTO

Ouvrir `animal-service` :
- le contrôleur reçoit `AnimalRequest` et renvoie `AnimalResponse` ;
- l'entité `Animal` reste dans la couche métier et le repository ;
- le service convertit l'entité en DTO avant de répondre.

## 6. Questions probables

**Pourquoi une base par service ?**
Pour que chaque micro-service reste autonome. Une panne ou une migration d'un service ne bloque pas les autres.

**Pourquoi Flyway plutôt que ddl-auto=update ?**
Le schéma est versionné, reproductible, et Hibernate se contente de vérifier qu'il correspond aux entités.

**Pourquoi JWT et pas une session ?**
Les micro-services sont stateless. Chaque service vérifie la signature du jeton avec la clé partagée fournie par le Config Server, sans rappeler auth-service à chaque requête.

**Pourquoi RabbitMQ pour la notification ?**
L'envoi d'e-mail est lent et peut échouer. Il ne doit pas faire échouer la décision d'adoption.

**Que se passe-t-il si on ajoute un nouveau service dans Eureka ?**
La Gateway crée automatiquement une route `/{service-id}/**` grâce au Discovery Locator. C'est le routage dynamique.
