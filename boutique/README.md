# GymFlow - Microservice 7 : Boutique

**NestJS + TypeORM + MySQL** - catalogue de produits, stock et commandes.

| Element | Valeur |
|---|---|
| Port | 8088 |
| Nom Eureka | BOUTIQUE-SERVICE |
| Base | MySQL `boutique_db` (creee automatiquement) |
| Configuration | Config Server : `config/boutique-service.properties` + `config/application.properties` |
| Securite | Jeton JWT Keycloak (realm GymFlow), roles admin / coach / membre |
| Swagger | http://localhost:8088/swagger-ui.html (et dans le Swagger de la Gateway) |

## Lancer
```
npm install          (une seule fois)
npm run start:dev
```
Ordre : Keycloak, Eureka, Config Server, MySQL (XAMPP), puis la Boutique.

## API (via la Gateway http://localhost:8087)
| Methode | URL | Role | Description |
|---|---|---|---|
| GET | /api/produits?categorie= | tous | Lister et filtrer (Nutrition appelle categorie=complement) |
| GET | /api/produits/{id} | tous | Un produit |
| POST / PUT / DELETE | /api/produits | admin | Gerer le catalogue |
| GET | /api/commandes | tous | Un membre ne voit que ses commandes |
| POST | /api/commandes | tous | Passer une commande (409 si stock insuffisant) |
| PUT | /api/commandes/{id} | admin | Modifier une commande EN_ATTENTE |
| PATCH | /api/commandes/{id}/statut | admin | VALIDEE ou ANNULEE (le stock est rendu) |
| DELETE | /api/commandes/{id} | admin | Supprimer (stock rendu si non annulee) |

## Regles metier
- La commande et le decrement du stock se font dans **une seule transaction** (verrou `SELECT ... FOR UPDATE`).
- Stock sous le seuil (`boutique.stock.seuil-alerte`) : **alerte** dans la console, et e-mail si `boutique.smtp.host` est configure.
- Equivalents Spring : `/welcome`, `/actuator/health`, `POST /actuator/refresh`.
