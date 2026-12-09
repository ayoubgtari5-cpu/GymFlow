# Abonnements

Microservice 1 de GymFlow (Ali Belhadj Ali). Il gère les formules de la salle et les abonnements des membres.

Spring Boot 4.0 sur Java 17, MySQL. Nom Eureka : `abonnement-service`. Port : `8081`.

## Entités

- **Formule** : nom (unique), description, prix, durée en mois, accès aux cours collectifs, active.
- **Abonnement** : membreId (identifiant Keycloak), e-mail, formule, date de début, date de fin, statut, renouvellement automatique.

Relation 1–N : une formule a plusieurs abonnements. La date de fin est calculée : un abonnement d'un mois qui commence le 08/12 se termine le 07/01.

Règle principale : un membre a au plus un abonnement en cours (`ACTIF` ou `SUSPENDU`). C'est vérifié par le service, et aussi par une contrainte unique en base (colonne `membre_en_cours`), pour bloquer deux souscriptions envoyées en même temps.

Cycle de vie :

```
ACTIF ⇄ SUSPENDU        (à la reprise, la fin est repoussée des jours suspendus)
ACTIF / SUSPENDU → RESILIE   (publie abonnement.resilie)
ACTIF → EXPIRE          (tâche planifiée, publie abonnement.expire)
```

## API

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/formules?active=` | Lister les formules | 200 |
| GET | `/api/formules/{id}` | Obtenir une formule | 200, 404 |
| POST | `/api/formules` | Créer | 201, 400, 409 |
| PUT | `/api/formules/{id}` | Modifier, désactiver | 200, 400, 404, 409 |
| DELETE | `/api/formules/{id}` | Supprimer (si jamais souscrite) | 204, 404, 409 |
| POST | `/api/abonnements` | Souscrire | 201, 400, 404, 409 |
| GET | `/api/abonnements?statut=&membreId=&formuleId=` | Lister et filtrer | 200, 400 |
| GET | `/api/abonnements/{id}` | Obtenir | 200, 404 |
| PUT | `/api/abonnements/{id}` | Modifier (formule, début, renouvellement) | 200, 400, 404, 409 |
| PATCH | `/api/abonnements/{id}/statut` | Suspendre, reprendre, résilier | 200, 404, 409 |
| DELETE | `/api/abonnements/{id}` | Supprimer | 204, 404 |
| GET | `/api/abonnements/membre/{membreId}/actif` | Abonnement actif du membre (appelé par Cours) | 200, 404 |

Les erreurs sont renvoyées en JSON (`ProblemDetail`). Swagger : [localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html).

## Interactions

- **Appelé par Cours** (OpenFeign) : `GET /api/abonnements/membre/{id}/actif` avant une inscription. 200 : l'inscription continue. 404 : Cours répond 403. Si Abonnements est arrêté, Cours répond 503 et le planning reste consultable.
- **Publie sur RabbitMQ** (échange topic `gymflow.abonnements`) :
  - `abonnement.expire` et `abonnement.resilie`, corps `{"membreId": "...", "survenuLe": "2026-12-08T10:00:00Z"}` ;
  - publiés après la validation de la transaction ; Cours annule alors les inscriptions à venir du membre.
- **N'appelle aucun service** : l'identité du membre viendra du jeton JWT (Keycloak).

## Fonctionnalités avancées

- Tâche planifiée quotidienne (`ABONNEMENTS_EXPIRATION_CRON`, 00:05 par défaut) :
  - expire les abonnements terminés ;
  - ou les renouvelle si le renouvellement automatique est activé et que la formule est encore proposée.
- Rappel par e-mail `ABONNEMENTS_RAPPEL_JOURS` jours avant la fin (7 par défaut), une seule fois par période. Sans serveur SMTP, le rappel est seulement écrit dans les logs.
- Suspension : la date de fin est repoussée du nombre de jours suspendus.
- Verrou ShedLock (table `shedlock`) : avec plusieurs instances, la tâche planifiée ne tourne que sur une seule, donc pas de double expiration ni de double message.

## Lancer en local

Démarrer MySQL, RabbitMQ et Mailpit :

```bash
docker compose up -d
```

Puis lancer le service :

```bash
ABONNEMENTS_DB_URL='jdbc:mysql://localhost:3307/gymflow_abonnements?useSSL=false&allowPublicKeyRetrieval=true' \
ABONNEMENTS_DB_PASSWORD=root ABONNEMENTS_RABBIT_ENABLED=true SPRING_MAIL_HOST=localhost EUREKA_ENABLED=false \
mvn spring-boot:run
```

- RabbitMQ : [localhost:15672](http://localhost:15672) (guest / guest).
- Mails de rappel : [localhost:8025](http://localhost:8025).
- Pour voir l'expiration tout de suite pendant une démo : `ABONNEMENTS_EXPIRATION_CRON='*/10 * * * * *'`.

Autres variables : `ABONNEMENTS_PORT`, `ABONNEMENTS_DB_USERNAME`, `EUREKA_URL`, `CONFIG_SERVER_URL`, `RABBITMQ_HOST`, `RABBITMQ_PORT`.

## Tests

```bash
mvn test
```

28 tests sur H2, sans MySQL ni RabbitMQ :

- API formules et abonnements, avec les cas d'erreur ;
- contrainte unique en base ;
- expiration et renouvellement ;
- rappel e-mail ;
- format du message RabbitMQ lu par Cours.

## Démo

1. `POST /api/formules` : `{"nom":"Mensuelle","prix":59.9,"dureeMois":1,"accesCoursCollectifs":true}`.
2. `POST /api/abonnements` : `{"membreId":"membre-demo-1","formuleId":1}`. La date de fin est calculée. Une deuxième souscription du même membre renvoie 409.
3. `GET /api/abonnements/membre/membre-demo-1/actif` renvoie 200. Après `PATCH .../statut` avec `{"statut":"SUSPENDU"}`, il renvoie 404.
4. `PATCH .../statut` avec `{"statut":"RESILIE"}` : le message `abonnement.resilie` apparaît dans RabbitMQ.
5. Souscrire avec `"dateDebut":"2026-11-01"` : à la prochaine exécution de la tâche, l'abonnement passe à `EXPIRE` et `abonnement.expire` est publié.

## Reste à faire

- Lire `membreId` dans le jeton JWT quand Keycloak sera branché (séance 8).
- Passer par la Gateway au lieu d'appeler le port 8081 directement.
