# GymFlow - Frontend Angular

Angular 20 + Angular Material + Keycloak (keycloak-angular).

## Lancer
```
cd frontend
npm install        (une seule fois)
npm start          (= ng serve) puis ouvrir http://localhost:4200
```
Prerequis : Keycloak (8180), Eureka, Config Server, les 6 microservices et la Gateway (8087) demarres.

## Fonctionnement
- A l'ouverture, redirection vers la page de login Keycloak (realm GymFlow, client public `gymflow-frontend`).
- Chaque appel part vers la Gateway avec `Authorization: Bearer <jeton>` (interceptor keycloak-angular).
- Les boutons Ajouter / Modifier / Supprimer s'affichent selon le role (admin, coach, membre).

## Structure
- `core/` : configuration, authentification, appels HTTP, gestion des erreurs
- `shared/` : dialogues (formulaire, resultat, confirmation)
- `pages/entities.ts` : description des 12 ecrans (endpoints, colonnes, formulaires, roles)
- `pages/crud-page.ts` : ecran CRUD generique ; `pages/dashboard.ts` : tableau de bord
