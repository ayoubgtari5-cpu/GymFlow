/**
 * Adresses du backend GymFlow.
 * Le frontend parle UNIQUEMENT a la Gateway (8087), jamais directement aux microservices.
 */
export const APP_CONFIG = {
  gatewayUrl: 'http://localhost:8087',
  keycloak: {
    url: 'http://localhost:8180',
    realm: 'GymFlow',
    clientId: 'gymflow-frontend', // client PUBLIC (navigateur) cree dans Keycloak
  },
  /**
   * Liste des coachs proposes dans le formulaire "Cours" (identifiants Keycloak).
   * Liste fixe : ajouter ici le nom d'utilisateur de chaque nouveau coach cree dans Keycloak.
   */
  coachs: ['sami', 'ahmed'],
};
