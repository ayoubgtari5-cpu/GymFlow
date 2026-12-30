# Cours collectifs

Service Spring Boot 4.0 sur Java 17, avec PostgreSQL. Il gère les cours, le planning et les inscriptions.

## Lancer depuis VS Code

Créer une base locale `gymflow_cours`. Dans le terminal du dossier `cours`, renseigner les variables `COURS_DB_USERNAME` et `COURS_DB_PASSWORD` avec le compte de cette base. Utiliser `COURS_DB_URL` si la base utilise un autre nom ou un autre port.

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Swagger est disponible sur [localhost:8083/swagger-ui/index.html](http://localhost:8083/swagger-ui/index.html). `COURS_PORT` permet de choisir un autre port. `mvn verify` exécute les tests avec H2.

## Démo

1. Créer un cours à venir avec une capacité de 1 via `POST /api/cours`. Vérifier son planning avec `GET /api/cours?semaine=AAAA-MM-JJ` en utilisant une journée de la semaine du cours.
2. Envoyer deux demandes vers `POST /api/inscriptions` avec le même `coursId` et deux `membreId` distincts. La première est `CONFIRMEE`, la seconde `LISTE_ATTENTE`. Une nouvelle demande du même membre renvoie `409`.
3. Annuler la place confirmée via `DELETE /api/inscriptions/{id}`. Vérifier que la première personne en attente est promue, puis envoyer `PATCH /api/inscriptions/{id}` avec `{"presence":true}`.

Le profil `demo` permet de tester les inscriptions avec des membres fictifs.

## Contrôle d'abonnement

Pour tester avec Abonnements, renseigner `COURS_ABONNEMENTS_URL` avec l'adresse du service et lancer `mvn spring-boot:run` sans le profil `demo`. Pour la future découverte via Eureka, le nom attendu est `abonnement-service`, configurable avec `COURS_ABONNEMENTS_SERVICE_ID`.

Le service appelle `GET /api/abonnements/membre/{id}/actif` avant de réserver une place. Une réponse `200` permet de continuer. Une réponse `404` donne `403` pour l'inscription. Les autres erreurs donnent `503` et le planning reste accessible.

## Événements RabbitMQ

Le service écoute les clés `abonnement.expire` et `abonnement.resilie` sur l'échange `gymflow.abonnements`. La file `cours-service.abonnements` est dédiée à Cours. Activer l'écoute avec `COURS_RABBIT_ENABLED=true` et configurer `COURS_RABBIT_HOST`, `COURS_RABBIT_PORT`, `COURS_RABBIT_USERNAME` et `COURS_RABBIT_PASSWORD` si nécessaire.

Dans la démo locale, redémarrer Cours après avoir activé RabbitMQ. Créer un cours à venir d'une place, puis deux inscriptions. Dans l'interface RabbitMQ, ouvrir `Exchanges` → `gymflow.abonnements` → `Publish message`. Choisir `abonnement.expire` comme clé et envoyer ce JSON avec l'heure UTC au moment de l'essai, postérieure à la création de l'inscription.

```json
{"membreId": "membre-demo-1", "survenuLe": "2026-12-06T23:30:00Z"}
```

Après publication, `GET /api/inscriptions?coursId=...` doit montrer que l'inscription du membre expiré a été retirée et que la personne en tête de liste d'attente est confirmée. Un message répété ne libère aucune place supplémentaire. Les inscriptions des cours déjà commencés et les nouvelles inscriptions créées après l'événement sont conservées. Les messages rejetés vont dans `cours-service.abonnements.echecs`.

Le rappel par e-mail et l'identité Keycloak sont à raccorder lors de l'intégration.
