# -*- coding: utf-8 -*-
"""Génère le rapport PDF du mini-projet. Compléter NOM, PRENOM et GROUPE avant la génération."""

from pathlib import Path

from fpdf import FPDF

NOM = "Ganfoud"
PRENOM = "Neyssen"
GROUPE = "5ème GLB"

OUT = Path(__file__).with_name("Rapport_Mini_Projet_Spring_Boot.pdf")
FONT = Path(r"C:\Windows\Fonts\arial.ttf")
FONT_BOLD = Path(r"C:\Windows\Fonts\arialbd.ttf")


class Rapport(FPDF):
    def header(self):
        if self.page_no() == 1:
            return
        self.set_font("ArialDoc", size=9)
        self.set_text_color(80, 80, 80)
        self.cell(0, 8, "RefugeAnimal — Mini-projet Spring Boot 5ème GL", align="L")
        self.ln(10)
        self.set_text_color(0, 0, 0)

    def footer(self):
        self.set_y(-15)
        self.set_font("ArialDoc", size=9)
        self.set_text_color(80, 80, 80)
        self.cell(0, 8, f"Page {self.page_no()}", align="C")

    def titre(self, texte):
        self.ln(3)
        self.set_x(self.l_margin)
        self.set_font("ArialDoc", "B", 14)
        self.multi_cell(self.epw, 8, texte)
        self.ln(1)

    def sous_titre(self, texte):
        self.ln(2)
        self.set_x(self.l_margin)
        self.set_font("ArialDoc", "B", 12)
        self.multi_cell(self.epw, 7, texte)
        self.ln(1)

    def para(self, texte):
        self.set_x(self.l_margin)
        self.set_font("ArialDoc", size=11)
        self.multi_cell(self.epw, 6, texte)
        self.ln(1)

    def puce(self, texte):
        self.set_x(self.l_margin)
        self.set_font("ArialDoc", size=11)
        self.multi_cell(self.epw, 6, f"- {texte}")


def build():
    pdf = Rapport()
    pdf.set_auto_page_break(auto=True, margin=18)
    pdf.add_font("ArialDoc", "", str(FONT))
    pdf.add_font("ArialDoc", "B", str(FONT_BOLD))

    pdf.add_page()
    pdf.ln(35)
    pdf.set_font("ArialDoc", "B", 20)
    pdf.cell(0, 10, "Rapport technique", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(4)
    pdf.set_font("ArialDoc", "B", 16)
    pdf.cell(0, 9, "Mini-projet Spring Boot — Architecture micro-services", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(6)
    pdf.set_font("ArialDoc", size=13)
    pdf.cell(0, 8, "RefugeAnimal : gestion d'un réseau de refuges animaliers", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(18)
    pdf.set_font("ArialDoc", size=12)
    pdf.cell(0, 8, f"Nom : {NOM}", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 8, f"Prénom : {PRENOM}", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 8, f"Groupe : {GROUPE}", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(8)
    pdf.cell(0, 8, "5ème GL — Année universitaire 2026/2027", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 8, "Module Spring Boot", align="C", new_x="LMARGIN", new_y="NEXT")

    pdf.add_page()
    pdf.titre("1. Introduction")
    pdf.para(
        "Ce mini-projet réalise une application de gestion d'un réseau de refuges animaliers "
        "selon une architecture micro-services. Le sujet a été choisi parce qu'il est distinct "
        "des thèmes interdits et des entités classiques des travaux pratiques. Il permet néanmoins "
        "de montrer toutes les briques demandées : services techniques, bases séparées, Flyway, "
        "DTO, communication synchrone, communication asynchrone et sécurité JWT."
    )
    pdf.para(
        "L'application s'appelle RefugeAnimal. Un adoptant consulte les animaux disponibles et "
        "dépose une demande. Un administrateur accepte ou refuse cette demande. La décision "
        "déclenche une notification enregistrée en base et un e-mail."
    )

    pdf.titre("2. Architecture générale")
    pdf.para(
        "Trois services techniques sont obligatoires et ont été mis en place."
    )
    pdf.puce("discovery-server (port 8761) : annuaire Eureka. Chaque service s'y enregistre au démarrage.")
    pdf.puce("config-server (port 8888) : fournit la configuration depuis le dossier config-repo, en profil native.")
    pdf.puce("api-gateway (port 8080) : point d'entrée unique. Le routage est dynamique.")
    pdf.ln(1)
    pdf.para(
        "Le routage dynamique repose sur le Discovery Locator de Spring Cloud Gateway. "
        "Aucune route métier n'est écrite en dur. Lorsqu'un service est enregistré dans Eureka, "
        "la Gateway crée automatiquement une route de la forme /{service-id}/** et transfère "
        "l'appel vers une instance choisie par le load balancer, avec l'URI lb://service-id. "
        "L'option lower-case-service-id est activée, car Eureka publie les noms en majuscules. "
        "La liste des routes générées est consultable sur /actuator/gateway/routes."
    )
    pdf.para("Cinq micro-services métier complètent la plateforme :")
    pdf.puce("auth-service : comptes, inscription, connexion et émission du JWT.")
    pdf.puce("refuge-service : gestion des refuges.")
    pdf.puce("animal-service : gestion des animaux et de leur statut d'adoption.")
    pdf.puce("adoption-service : demandes d'adoption, orchestration synchrone et publication RabbitMQ.")
    pdf.puce("notification-service : consommation RabbitMQ, persistance de la notification et envoi d'e-mail.")
    pdf.para(
        "Chaque service métier possède sa propre base PostgreSQL : auth_db, refuge_db, animal_db, "
        "adoption_db et notification_db. Cette séparation respecte l'autonomie des micro-services. "
        "Les liens entre entités de services différents sont des références logiques par identifiant, "
        "et non des clés étrangères SQL."
    )

    pdf.titre("3. Entités et diagramme de classes")
    pdf.para(
        "Le diagramme ci-dessous modélise les entités métier. Les associations entre services "
        "sont logiques : Animal.refugeId désigne un Refuge, Adoption.animalId désigne un Animal, "
        "et Adoption.refugeId désigne le refuge de l'animal au moment de la demande."
    )
    pdf.sous_titre("Refuge")
    pdf.para("id, nom, ville, adresse, telephone, capacite, createdAt. Un refuge héberge plusieurs animaux.")
    pdf.sous_titre("Animal")
    pdf.para(
        "id, nom, espece, race, age, sexe, statut, refugeId, description, createdAt. "
        "Le statut vaut DISPONIBLE, EN_COURS_ADOPTION ou ADOPTE."
    )
    pdf.sous_titre("Adoption")
    pdf.para(
        "id, animalId, refugeId, demandeurUsername, demandeurEmail, telephone, motivation, statut, "
        "dateDemande, dateDecision. Le statut vaut EN_ATTENTE, APPROUVEE ou REFUSEE. "
        "Un animal peut faire l'objet de plusieurs demandes successives, mais une seule demande EN_ATTENTE à la fois."
    )
    pdf.sous_titre("Entités complémentaires")
    pdf.para(
        "UserAccount (id, username, email, password, role) appartient à auth-service. "
        "Notification (id, destinataireEmail, sujet, contenu, type, statutEmail, dateCreation) "
        "appartient à notification-service."
    )
    pdf.para(
        "Associations : Refuge 1 --- * Animal ; Animal 1 --- * Adoption ; "
        "une Adoption concerne un seul Animal. UserAccount n'est pas une entité métier du refuge, "
        "mais il porte le rôle utilisé pour autoriser les actions."
    )
    pdf.set_x(pdf.l_margin)
    pdf.set_font("ArialDoc", size=10)
    pdf.multi_cell(
        pdf.epw,
        5,
        "Refuge (1) -------- (*) Animal (1) -------- (*) Adoption\n"
        "   id                    id                      id\n"
        "   nom                   nom                     animalId\n"
        "   ville                 refugeId                refugeId\n"
        "   capacite              statut                  statut\n"
        "                                              demandeurEmail",
    )
    pdf.ln(2)

    pdf.titre("4. Migrations Flyway")
    pdf.para(
        "Dans chaque micro-service fonctionnel, le schéma est créé par Flyway et non par Hibernate. "
        "La propriété spring.jpa.hibernate.ddl-auto vaut validate : au démarrage, Hibernate vérifie "
        "seulement que les entités correspondent aux tables déjà migrées. Chaque service contient "
        "un script src/main/resources/db/migration/V1__....sql. Les données de démonstration des "
        "refuges et des animaux sont insérées par ces scripts. Les comptes admin et sami sont créés "
        "au démarrage d'auth-service, avec un mot de passe haché par BCrypt."
    )

    pdf.titre("5. Pattern DTO")
    pdf.para(
        "Le pattern DTO est appliqué entre la couche présentation et la couche métier. "
        "Dans animal-service, le contrôleur AnimalController reçoit AnimalRequest et renvoie "
        "AnimalResponse. L'entité Animal n'est jamais exposée par l'API. AnimalService effectue "
        "la conversion. Le même principe est utilisé dans refuge-service, adoption-service, "
        "auth-service et notification-service : les records Java servent de contrats d'entrée et de sortie, "
        "avec des contraintes de validation (@NotBlank, @Email, @Min)."
    )

    pdf.titre("6. Communication synchrone")
    pdf.sous_titre("Justification")
    pdf.para(
        "adoption-service ne stocke pas les animaux ni les refuges. Avant d'accepter une demande, "
        "il doit vérifier immédiatement trois faits : l'animal existe, son statut est DISPONIBLE, "
        "et le refuge associé existe encore. Si l'une de ces vérifications échoue, la demande ne doit "
        "pas être enregistrée. Cette cohérence immédiate impose une communication synchrone."
    )
    pdf.sous_titre("Contexte")
    pdf.para(
        "Le contexte est une vérification d'existence et un référencement pendant l'affichage du "
        "traitement d'une demande. Lors de la création, adoption-service lit l'animal, puis le refuge. "
        "Il demande ensuite à animal-service de passer l'animal à EN_COURS_ADOPTION, afin d'empêcher "
        "une seconde demande concurrente. Lors de la décision, il redemande à animal-service de passer "
        "l'animal à ADOPTE ou de le remettre à DISPONIBLE."
    )
    pdf.sous_titre("Implémentation")
    pdf.para(
        "L'implémentation utilise OpenFeign. Les interfaces AnimalClient et RefugeClient déclarent "
        "les appels HTTP. Le nom du client, animal-service ou refuge-service, est résolu par Eureka : "
        "aucune URL ni aucun port n'est écrit dans le code. Comme les API distantes sont protégées, "
        "FeignAuthInterceptor recopie l'en-tête Authorization de la requête entrante vers l'appel sortant. "
        "Sans cette propagation, animal-service répondrait 401."
    )
    pdf.para(
        "Le changement de statut utilise PUT et non PATCH, car le client HTTP par défaut d'OpenFeign "
        "ne prend pas en charge la méthode PATCH. Les erreurs Feign sont traduites par ApiExceptionHandler : "
        "un 404 distant devient une erreur métier, et une panne de communication devient une réponse 502."
    )

    pdf.titre("7. Communication asynchrone avec RabbitMQ")
    pdf.sous_titre("Dépendance")
    pdf.para(
        "adoption-service et notification-service utilisent spring-boot-starter-rabbitmq, "
        "starter de Spring Boot 4.2 pour le protocole AMQP 0.9.1. La sérialisation JSON utilise "
        "JacksonJsonMessageConverter, convertisseur Jackson 3 de Spring AMQP 4."
    )
    pdf.sous_titre("Justification")
    pdf.para(
        "Après la décision, l'adoptant doit être informé. L'envoi d'un e-mail est plus lent que "
        "la mise à jour métier et peut échouer si le serveur SMTP est indisponible. Cette étape "
        "ne doit pas bloquer ni annuler la décision déjà enregistrée. Elle est donc traitée de façon asynchrone."
    )
    pdf.sous_titre("Producteur, exchange, file et consommateur")
    pdf.puce("Producteur : adoption-service, après une décision APPROUVEE ou REFUSEE.")
    pdf.puce("Exchange : refuge.events, de type topic, durable.")
    pdf.puce("Routing key : adoption.decision.")
    pdf.puce("File : notification.adoption.queue, durable, liée à l'exchange.")
    pdf.puce("Consommateur : notification-service, via @RabbitListener.")
    pdf.ln(1)
    pdf.para(
        "Le message contient adoptionId, animalId, animalNom, demandeurEmail et decision. "
        "Les deux services n'ont pas de classe Java partagée : le contrat est le JSON, avec les mêmes noms de champs. "
        "À la réception, notification-service construit le sujet et le contenu, tente l'envoi SMTP, "
        "puis enregistre une Notification. Le statut d'e-mail vaut ENVOYE ou ECHEC. "
        "Le service ne se contente donc pas d'afficher le message dans la console."
    )
    pdf.para(
        "En développement, Mailpit joue le rôle de serveur SMTP sur le port 1025. "
        "Les e-mails se consultent sur http://localhost:8025. RabbitMQ est lancé par Docker Compose, "
        "avec l'interface d'administration sur le port 15672."
    )

    pdf.titre("8. Stratégie de sécurité JWT")
    pdf.sous_titre("Choix")
    pdf.para(
        "La sécurité est implémentée dans un micro-service dédié, auth-service, plutôt qu'avec Keycloak. "
        "Ce choix rend visibles l'inscription, la connexion, la génération du jeton et sa vérification "
        "dans les autres services, ce qui correspond aux points demandés dans le rapport."
    )
    pdf.sous_titre("Dépendances")
    pdf.para(
        "auth-service utilise spring-boot-starter-security, spring-boot-starter-oauth2-resource-server, "
        "Spring Data JPA et Flyway. Les autres services utilisent le module common-security, "
        "qui fournit le filtre de validation du JWT. La Gateway route les appels mais ne remplace pas "
        "la sécurité des micro-services : chaque API métier vérifie elle-même le jeton."
    )
    pdf.sous_titre("Entité de sécurité")
    pdf.para(
        "L'entité UserAccount contient username, email, password et role. "
        "Le mot de passe est haché avec BCrypt avant enregistrement. Deux rôles existent : "
        "ADMIN et ADOPTANT. L'inscription publique crée toujours un ADOPTANT. "
        "Le compte administrateur est fourni pour la démonstration."
    )
    pdf.sous_titre("Sign up et sign in")
    pdf.para(
        "POST /api/auth/signup valide le DTO, refuse un username ou un e-mail déjà utilisé, "
        "enregistre le compte et renvoie un JWT. POST /api/auth/signin retrouve l'utilisateur, "
        "compare le mot de passe au hash, puis renvoie un JWT. Ces deux routes sont publiques. "
        "GET /api/auth/me exige un jeton valide et sert à vérifier l'identité pendant la démonstration."
    )
    pdf.sous_titre("Génération du JWT")
    pdf.para(
        "JwtIssuer construit un jeton signé en HS256. Le sujet est le username. "
        "Le claim role contient ADMIN ou ADOPTANT. Le claim email est également présent. "
        "La durée de validité est de 24 heures. La clé secrète est fournie par le Config Server "
        "dans la propriété app.jwt.secret, commune à tous les services."
    )
    pdf.sous_titre("Protection des autres micro-services")
    pdf.para(
        "JwtAuthenticationFilter lit l'en-tête Authorization: Bearer. Il vérifie la signature "
        "et l'expiration avec la même clé. Si le jeton est valide, il place le username et l'autorité "
        "ROLE_ADMIN ou ROLE_ADOPTANT dans le contexte Spring Security. Les API métier sont stateless : "
        "aucune session HTTP n'est créée. Les lectures et les actions d'adoption exigent une authentification. "
        "Les créations, modifications et suppressions de refuges ou d'animaux, ainsi que la décision "
        "d'adoption et la consultation des notifications, sont réservées au rôle ADMIN grâce à @PreAuthorize."
    )

    pdf.titre("9. Configuration centralisée")
    pdf.para(
        "Les micro-services ne portent localement que leur nom et l'adresse du Config Server. "
        "Les ports, les URL JDBC, RabbitMQ, SMTP et la clé JWT sont lus dans config-repo. "
        "Le fichier application.yml contient la configuration commune. Chaque fichier "
        "{spring.application.name}.yml contient la configuration propre au service. "
        "Un changement de configuration ne nécessite pas de recompiler le code, seulement de redémarrer le service concerné."
    )

    pdf.titre("10. Organisation du code")
    pdf.para(
        "Le dépôt est un projet Maven multi-modules. Chaque micro-service suit le même découpage : "
        "entity, repository, dto, service, web, config. Les commentaires du code expliquent les choix "
        "de conception : références logiques entre bases, propagation du JWT, transitions de statut, "
        "et séparation entre appel synchrone et événement asynchrone."
    )

    pdf.titre("11. Démonstration")
    pdf.para("Le scénario de démonstration est le suivant.")
    pdf.puce("Vérifier dans Eureka que tous les services sont enregistrés.")
    pdf.puce("Montrer qu'un appel sans JWT vers /animal-service/api/animals est refusé.")
    pdf.puce("Se connecter avec sami et lister les animaux disponibles via la Gateway.")
    pdf.puce("Créer une demande d'adoption et montrer que l'animal passe à EN_COURS_ADOPTION.")
    pdf.puce("Se connecter avec admin et approuver la demande.")
    pdf.puce("Montrer que l'animal passe à ADOPTE.")
    pdf.puce("Montrer la notification enregistrée et l'e-mail reçu dans Mailpit.")
    pdf.para(
        "Les comptes de démonstration sont admin / Admin123! et sami / Sami123!. "
        "Le script scripts/demo-flow.ps1 rejoue ce parcours."
    )

    pdf.titre("12. Conclusion")
    pdf.para(
        "RefugeAnimal couvre les exigences du mini-projet : au moins trois micro-services métier "
        "avec des entités distinctes, Flyway, DTO, communication synchrone OpenFeign, communication "
        "asynchrone RabbitMQ, sécurité JWT, Gateway à routage dynamique, Discovery et Config. "
        "Le découpage retenu sépare clairement la vérification immédiate, faite de façon synchrone, "
        "et la notification, faite de façon asynchrone."
    )

    pdf.output(str(OUT))
    print(OUT)


if __name__ == "__main__":
    build()
