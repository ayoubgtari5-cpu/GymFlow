import { ADMIN, ALL, COACH_ADMIN, EntityConfig, FieldDef, RefSource } from '../core/model';
import { formatValue } from '../core/format';
import { APP_CONFIG } from '../core/config';

/*
 * Description de chaque ecran : endpoints de la Gateway, colonnes, formulaires et roles.
 * Les roles reprennent les @PreAuthorize des microservices (le backend reste le vrai controle).
 */

const NIVEAUX = ['DEBUTANT', 'INTERMEDIAIRE', 'AVANCE'];
const moi = ({ username }: { username: string }) => username;

// ------------------------------------------------------------------ LISTES DEROULANTES
// L'utilisateur choisit un libelle ; l'id est envoye a l'API. Chaque liste vient du microservice
// proprietaire de la donnee, toujours via la Gateway.
const formuleLabel = (f: any) =>
  `${f.nom} - ${Number(f.prix).toFixed(2)} DT / ${f.dureeMois} mois${f.accesCoursCollectifs ? ' (cours collectifs)' : ''}`;
const exerciceLabel = (e: any) => `${e.nom} (${e.muscleCible}, ${e.niveau})`;

const REF_FORMULES_ACTIVES: RefSource = {
  endpoint: '/api/formules', query: { active: true }, label: formuleLabel,
  emptyHint: 'Aucune formule active : creez-en une dans Formules',
};
const REF_FORMULES: RefSource = { endpoint: '/api/formules', label: formuleLabel };
const REF_EQUIPEMENTS: RefSource = {
  endpoint: '/api/equipements', label: (e) => `${e.nom} (${e.categorie}) - ${e.etat}`,
  emptyHint: 'Aucun equipement : creez-en un dans Equipements',
};
const REF_COURS: RefSource = {
  endpoint: '/api/cours',
  label: (c) => `${c.titre} - ${formatValue(c.dateHeureDebut, 'datetime')} - salle ${c.salle}`,
  emptyHint: 'Aucun cours : creez-en un dans Cours collectifs',
};
const REF_EXERCICES: RefSource = {
  endpoint: '/api/exercices', label: exerciceLabel,
  emptyHint: 'Aucun exercice : creez-en un dans Exercices',
};
const REF_EXERCICES_DU_PROGRAMME: RefSource = {
  fromRow: (row) => row?.exercices ?? [], label: exerciceLabel,
  emptyHint: "Ce programme n'a pas encore d'exercice",
};
const REF_PRODUITS: RefSource = {
  endpoint: '/api/produits',
  label: (p) => `${p.nom} - ${Number(p.prix).toFixed(2)} DT (stock : ${p.quantiteStock})`,
  disabled: (p) => p.quantiteStock <= 0, // rupture de stock : non selectionnable
  prix: (p) => Number(p.prix),
  emptyHint: 'Aucun produit : l admin doit en ajouter dans Produits',
};
const CATEGORIES = ['complement', 'accessoire', 'vetement', 'boisson'];
const REF_PLANS: RefSource = {
  endpoint: '/api/plans', label: (p) => `${p.titre} - ${p.caloriesParJour} kcal/jour`,
  emptyHint: 'Aucun plan : creez-en un dans Plans nutritionnels',
};

// ------------------------------------------------------------------ ABONNEMENTS (8081)
const formules: EntityConfig = {
  key: 'formules', title: 'Formules', icon: 'sell', service: 'abonnement-service',
  endpoint: '/api/formules', description: "Offres d'abonnement de la salle.",
  columns: [
    { key: 'nom', label: 'Nom' }, { key: 'prix', label: 'Prix', format: 'money' },
    { key: 'dureeMois', label: 'Duree (mois)' }, { key: 'accesCoursCollectifs', label: 'Cours collectifs', format: 'bool' },
    { key: 'active', label: 'Active', format: 'bool' },
  ],
  fields: [
    { key: 'nom', label: 'Nom', required: true },
    { key: 'description', label: 'Description', type: 'textarea' },
    { key: 'prix', label: 'Prix (DT)', type: 'number', required: true, min: 0 },
    { key: 'dureeMois', label: 'Duree (mois)', type: 'number', required: true, min: 1, max: 36 },
    { key: 'accesCoursCollectifs', label: 'Acces aux cours collectifs', type: 'checkbox' },
    { key: 'active', label: 'Formule active', type: 'checkbox', default: () => true },
  ],
  createRoles: ADMIN, editRoles: ADMIN, deleteRoles: ADMIN,
  filters: [{ key: 'active', label: 'Active', type: 'select', options: ['true', 'false'] }],
};

const abonnements: EntityConfig = {
  key: 'abonnements', title: 'Abonnements', icon: 'card_membership', service: 'abonnement-service',
  endpoint: '/api/abonnements', description: 'Souscriptions des membres (suspendre / reprendre / resilier).',
  columns: [
    { key: 'membreId', label: 'Membre' }, { key: 'formuleNom', label: 'Formule' },
    { key: 'dateDebut', label: 'Debut', format: 'date' }, { key: 'dateFin', label: 'Fin', format: 'date' },
    { key: 'statut', label: 'Statut', format: 'badge' }, { key: 'joursRestants', label: 'Jours restants' },
  ],
  fields: [
    { key: 'membreId', label: 'Membre (identifiant)', required: true, hint: 'ex : amine' },
    { key: 'formuleId', label: 'Formule', type: 'ref', required: true, ref: REF_FORMULES_ACTIVES },
    { key: 'dateDebut', label: 'Date de debut', type: 'date', hint: "Aujourd'hui si vide" },
    { key: 'renouvellementAutomatique', label: 'Renouvellement automatique', type: 'checkbox' },
    { key: 'membreEmail', label: 'E-mail du membre' },
  ],
  editFields: [
    { key: 'formuleId', label: 'Formule', type: 'ref', required: true, ref: REF_FORMULES },
    { key: 'dateDebut', label: 'Date de debut', type: 'date', required: true },
    { key: 'renouvellementAutomatique', label: 'Renouvellement automatique', type: 'checkbox' },
    { key: 'membreEmail', label: 'E-mail du membre' },
  ],
  createRoles: ADMIN, editRoles: ADMIN, deleteRoles: ADMIN,
  filters: [
    { key: 'statut', label: 'Statut', type: 'select', options: ['ACTIF', 'SUSPENDU', 'RESILIE', 'EXPIRE'] },
    { key: 'membreId', label: 'Membre' },
  ],
  rowActions: [{
    label: 'Changer le statut', icon: 'swap_horiz', roles: ADMIN, method: 'PATCH',
    url: (r) => `/api/abonnements/${r.id}/statut`, tag: 'RabbitMQ si RESILIE',
    fields: [{ key: 'statut', label: 'Nouveau statut', type: 'select', required: true, options: ['SUSPENDU', 'ACTIF', 'RESILIE'] }],
  }],
  pageActions: [{
    label: "Abonnement actif d'un membre", icon: 'search', method: 'GET',
    url: (_r, f) => `/api/abonnements/membre/${encodeURIComponent(f.membreId)}/actif`,
    fields: [{ key: 'membreId', label: 'Membre', required: true, default: moi }],
  }],
};

// ------------------------------------------------------------------ EQUIPEMENTS (8082)
const equipements: EntityConfig = {
  key: 'equipements', title: 'Equipements', icon: 'fitness_center', service: 'equipement-service',
  endpoint: '/api/equipements', description: "Parc de machines. L'etat depend des maintenances ouvertes.",
  columns: [
    { key: 'nom', label: 'Nom' }, { key: 'categorie', label: 'Categorie' },
    { key: 'marque', label: 'Marque' }, { key: 'quantite', label: 'Quantite' },
    { key: 'etat', label: 'Etat', format: 'badge' }, { key: 'maintenancesOuvertes', label: 'Pannes ouvertes' },
  ],
  fields: [
    { key: 'nom', label: 'Nom', required: true },
    { key: 'categorie', label: 'Categorie', required: true, hint: 'cardio, musculation...' },
    { key: 'marque', label: 'Marque' },
    { key: 'quantite', label: 'Quantite', type: 'number', required: true, min: 0, max: 1000 },
    { key: 'photoUrl', label: 'URL de la photo' },
  ],
  createRoles: ADMIN, editRoles: ADMIN, deleteRoles: ADMIN,
  filters: [
    { key: 'etat', label: 'Etat', type: 'select', options: ['EN_SERVICE', 'HORS_SERVICE'] },
    { key: 'categorie', label: 'Categorie' },
  ],
  rowActions: [{ label: 'Historique des pannes', icon: 'history', method: 'GET', url: (r) => `/api/equipements/${r.id}/pannes` }],
};

const maintenances: EntityConfig = {
  key: 'maintenances', title: 'Maintenances', icon: 'build', service: 'equipement-service',
  endpoint: '/api/maintenances', description: 'Signaler une panne passe la machine HORS_SERVICE.',
  columns: [
    { key: 'equipementNom', label: 'Equipement' }, { key: 'descriptionPanne', label: 'Panne' },
    { key: 'dateSignalement', label: 'Signalee le', format: 'date' }, { key: 'dateReparation', label: 'Reparee le', format: 'date' },
    { key: 'statut', label: 'Statut', format: 'badge' },
  ],
  fields: [
    { key: 'equipementId', label: 'Equipement en panne', type: 'ref', required: true, ref: REF_EQUIPEMENTS },
    { key: 'descriptionPanne', label: 'Description de la panne', type: 'textarea', required: true },
    { key: 'dateSignalement', label: 'Date de signalement', type: 'date' },
  ],
  editFields: [
    { key: 'descriptionPanne', label: 'Description de la panne', type: 'textarea', required: true },
    { key: 'dateSignalement', label: 'Date de signalement', type: 'date' },
  ],
  createRoles: COACH_ADMIN, editRoles: COACH_ADMIN, deleteRoles: ADMIN,
  filters: [
    { key: 'statut', label: 'Statut', type: 'select', options: ['OUVERTE', 'EN_COURS', 'TERMINEE'] },
    { key: 'equipementId', label: 'Equipement', type: 'ref', ref: REF_EQUIPEMENTS },
  ],
  rowActions: [{
    label: 'Changer le statut', icon: 'swap_horiz', roles: COACH_ADMIN, method: 'PATCH',
    url: (r) => `/api/maintenances/${r.id}/statut`,
    fields: [{ key: 'statut', label: 'Nouveau statut', type: 'select', required: true, options: ['EN_COURS', 'TERMINEE'] }],
  }],
};

// ------------------------------------------------------------------ COURS (8083)
const cours: EntityConfig = {
  key: 'cours', title: 'Cours collectifs', icon: 'groups', service: 'cours-service',
  endpoint: '/api/cours', description: 'Planning des cours. Coach / admin creent, seul l\'admin supprime.',
  columns: [
    { key: 'titre', label: 'Titre' }, { key: 'discipline', label: 'Discipline' },
    { key: 'coachId', label: 'Coach' }, { key: 'salle', label: 'Salle' },
    { key: 'dateHeureDebut', label: 'Debut', format: 'datetime' }, { key: 'dureeMinutes', label: 'Duree (min)' },
    { key: 'capaciteMax', label: 'Places' },
  ],
  fields: [
    { key: 'titre', label: 'Titre', required: true },
    { key: 'discipline', label: 'Discipline', required: true, hint: 'yoga, crossfit...' },
    {
      key: 'coachId', label: 'Coach', type: 'select', required: true, options: APP_CONFIG.coachs,
      // pre-selectionne l'utilisateur connecte s'il fait partie des coachs
      default: ({ username }) => (APP_CONFIG.coachs.includes(username) ? username : null),
    },
    { key: 'salle', label: 'Salle', required: true },
    { key: 'dateHeureDebut', label: 'Date et heure de debut', type: 'datetime', required: true },
    { key: 'dureeMinutes', label: 'Duree (minutes)', type: 'number', required: true, min: 1 },
    { key: 'capaciteMax', label: 'Capacite maximale', type: 'number', required: true, min: 1 },
  ],
  createRoles: COACH_ADMIN, editRoles: COACH_ADMIN, deleteRoles: ADMIN,
  filters: [{ key: 'semaine', label: 'Semaine du', type: 'date' }],
  rowActions: [
    {
      label: "S'inscrire a ce cours", icon: 'how_to_reg', method: 'POST', url: () => '/api/inscriptions',
      tag: 'OpenFeign + RabbitMQ',
      fields: [{ key: 'membreId', label: 'Membre', required: true, default: moi }],
      body: (f, r) => ({ coursId: r.id, membreId: f.membreId }),
    },
    { label: 'Voir les inscrits', icon: 'list', method: 'GET', url: (r) => `/api/inscriptions?coursId=${r.id}` },
  ],
};

const inscriptions: EntityConfig = {
  key: 'inscriptions', title: 'Inscriptions', icon: 'event_available', service: 'cours-service',
  endpoint: '/api/inscriptions',
  description: "Avant d'inscrire, Cours verifie l'abonnement du membre aupres d'Abonnements (OpenFeign).",
  columns: [
    { key: 'coursId', label: 'Cours', ref: REF_COURS }, { key: 'membreId', label: 'Membre' },
    { key: 'dateInscription', label: 'Inscrit le', format: 'datetime' }, { key: 'statut', label: 'Statut', format: 'badge' },
    { key: 'presence', label: 'Present', format: 'bool' },
  ],
  fields: [
    { key: 'coursId', label: 'Cours', type: 'ref', required: true, ref: REF_COURS },
    { key: 'membreId', label: 'Membre', required: true, default: moi },
  ],
  createRoles: ALL, editRoles: [], deleteRoles: ALL,
  filters: [{ key: 'coursId', label: 'Cours', type: 'ref', ref: REF_COURS }],
  rowActions: [{
    label: 'Pointer la presence', icon: 'fact_check', roles: COACH_ADMIN, method: 'PATCH',
    url: (r) => `/api/inscriptions/${r.id}`,
    fields: [{ key: 'presence', label: 'Present au cours', type: 'checkbox', default: () => true }],
  }],
  pageActions: [{
    label: 'Abonnement du membre', icon: 'card_membership', method: 'GET', tag: 'OpenFeign -> Abonnements',
    url: (_r, f) => `/api/inscriptions/membre/${encodeURIComponent(f.membreId)}/abonnement`,
    fields: [{ key: 'membreId', label: 'Membre', required: true, default: moi }],
  }],
};

// ------------------------------------------------------------------ PROGRAMMES (8084)
const exercices: EntityConfig = {
  key: 'exercices', title: 'Exercices', icon: 'sports_gymnastics', service: 'programme-service',
  endpoint: '/api/exercices', description: "Bibliotheque d'exercices, liee aux equipements.",
  columns: [
    { key: 'nom', label: 'Nom' }, { key: 'muscleCible', label: 'Muscle' },
    { key: 'niveau', label: 'Niveau' }, { key: 'series', label: 'Series' }, { key: 'repetitions', label: 'Reps' },
    { key: 'tempsReposSecondes', label: 'Repos (s)' }, { key: 'equipementId', label: 'Equipement', ref: REF_EQUIPEMENTS },
    { key: 'etatEquipement', label: 'Etat equipement', format: 'badge' },
  ],
  fields: [
    { key: 'nom', label: 'Nom', required: true },
    { key: 'muscleCible', label: 'Muscle cible', required: true },
    { key: 'niveau', label: 'Niveau', type: 'select', required: true, options: NIVEAUX },
    { key: 'series', label: 'Series', type: 'number', required: true, min: 1, max: 20 },
    { key: 'repetitions', label: 'Repetitions', type: 'number', required: true, min: 1, max: 100 },
    { key: 'tempsReposSecondes', label: 'Repos (secondes)', type: 'number', required: true, min: 0, max: 600 },
    { key: 'mediaUrl', label: 'URL video / image' },
    { key: 'equipementId', label: 'Equipement utilise', type: 'ref', ref: REF_EQUIPEMENTS },
  ],
  createRoles: COACH_ADMIN, editRoles: COACH_ADMIN, deleteRoles: ADMIN,
  filters: [
    { key: 'muscle', label: 'Muscle' },
    { key: 'niveau', label: 'Niveau', type: 'select', options: NIVEAUX },
  ],
  rowActions: [{
    label: "Equipement de l'exercice", icon: 'fitness_center', method: 'GET', tag: 'OpenFeign -> Equipements',
    url: (r) => `/api/exercices/${r.id}/equipement`,
  }],
  pageActions: [{
    label: 'Equipements disponibles', icon: 'fitness_center', method: 'GET', tag: 'OpenFeign -> Equipements',
    url: () => '/api/exercices/equipements',
  }],
};

const programmes: EntityConfig = {
  key: 'programmes', title: "Programmes d'entrainement", icon: 'event_note', service: 'programme-service',
  endpoint: '/api/programmes', description: 'Programmes, seances realisees et avancement.',
  columns: [
    { key: 'titre', label: 'Titre' }, { key: 'objectif', label: 'Objectif' },
    { key: 'niveau', label: 'Niveau' }, { key: 'dureeSemaines', label: 'Semaines' },
    { key: 'coachId', label: 'Coach' }, { key: 'membreId', label: 'Membre' },
    { key: 'exercices', label: 'Exercices', format: 'count' },
  ],
  fields: [
    { key: 'titre', label: 'Titre', required: true },
    { key: 'objectif', label: 'Objectif', required: true },
    { key: 'niveau', label: 'Niveau', type: 'select', required: true, options: NIVEAUX },
    { key: 'dureeSemaines', label: 'Duree (semaines)', type: 'number', required: true, min: 1, max: 52 },
    { key: 'coachId', label: 'N° coach', type: 'number', required: true, min: 1 },
    { key: 'exerciceIds', label: 'Exercices du programme', type: 'ref', multiple: true, ref: REF_EXERCICES, hint: 'Choix multiple' },
  ],
  toForm: (r) => ({ ...r, exerciceIds: (r.exercices ?? []).map((e: any) => e.id) }),
  createRoles: COACH_ADMIN, editRoles: COACH_ADMIN, deleteRoles: ADMIN,
  filters: [
    { key: 'membreId', label: 'N° membre', type: 'number' },
    { key: 'coachId', label: 'N° coach', type: 'number' },
  ],
  rowActions: [
    { label: 'Voir les exercices', icon: 'list', method: 'GET', url: (r) => `/api/programmes/${r.id}` },
    {
      label: 'Affecter a un membre', icon: 'person_add', roles: COACH_ADMIN, method: 'PATCH',
      url: (r) => `/api/programmes/${r.id}/membre`,
      fields: [
        { key: 'membreId', label: 'N° membre', type: 'number', required: true, min: 1 },
        { key: 'coachId', label: 'N° coach', type: 'number', required: true, min: 1, default: ({ row }) => row?.coachId },
      ],
    },
    {
      label: 'Ajouter un exercice', icon: 'playlist_add', roles: COACH_ADMIN, method: 'POST',
      url: (r, f) => `/api/programmes/${r.id}/exercices/${f.exerciceId}`,
      fields: [{ key: 'exerciceId', label: 'Exercice', type: 'ref', required: true, ref: REF_EXERCICES }],
      body: () => ({}),
    },
    {
      label: 'Retirer un exercice', icon: 'playlist_remove', roles: COACH_ADMIN, method: 'DELETE',
      url: (r, f) => `/api/programmes/${r.id}/exercices/${f.exerciceId}`,
      fields: [{ key: 'exerciceId', label: 'Exercice a retirer', type: 'ref', required: true, ref: REF_EXERCICES_DU_PROGRAMME }],
    },
    {
      label: 'Cocher une seance', icon: 'task_alt', roles: COACH_ADMIN, method: 'POST',
      url: (r) => `/api/programmes/${r.id}/seances`,
      fields: [
        { key: 'exerciceId', label: 'Exercice realise', type: 'ref', required: true, ref: REF_EXERCICES_DU_PROGRAMME },
        { key: 'semaine', label: 'Semaine', type: 'number', required: true, min: 1 },
        { key: 'dateRealisation', label: 'Date de realisation', type: 'date' },
        { key: 'commentaire', label: 'Commentaire', type: 'textarea' },
      ],
    },
    { label: 'Seances realisees', icon: 'checklist', method: 'GET', url: (r) => `/api/programmes/${r.id}/seances` },
    { label: 'Avancement', icon: 'trending_up', method: 'GET', url: (r) => `/api/programmes/${r.id}/avancement` },
    { label: 'Exporter en PDF', icon: 'picture_as_pdf', method: 'GET', url: (r) => `/api/programmes/${r.id}/pdf`, pdf: 'programme-{id}.pdf' },
  ],
};

// ------------------------------------------------------------------ PERFORMANCE (8085)
const membreNum: FieldDef = { key: 'membreId', label: 'N° membre', type: 'number', required: true, min: 1 };

const mesures: EntityConfig = {
  key: 'mesures', title: 'Mesures', icon: 'monitor_weight', service: 'performance-service (MongoDB)',
  endpoint: '/api/mesures', description: "Poids, taille, tour de taille. L'IMC est calcule par le service.",
  columns: [
    { key: 'membreId', label: 'Membre' }, { key: 'date', label: 'Date', format: 'date' },
    { key: 'poids', label: 'Poids (kg)' }, { key: 'taille', label: 'Taille (cm)' },
    { key: 'tourDeTaille', label: 'Tour de taille' }, { key: 'imc', label: 'IMC' },
    { key: 'commentaireCoach', label: 'Commentaire du coach' },
  ],
  fields: [
    membreNum,
    { key: 'date', label: 'Date', type: 'date' },
    { key: 'poids', label: 'Poids (kg)', type: 'number', required: true, min: 20, max: 300 },
    { key: 'taille', label: 'Taille (cm)', type: 'number', required: true, min: 100, max: 250 },
    { key: 'tourDeTaille', label: 'Tour de taille (cm)', type: 'number', min: 30, max: 200 },
    { key: 'commentaireCoach', label: 'Commentaire du coach', type: 'textarea' },
  ],
  createRoles: ALL, editRoles: ALL, deleteRoles: COACH_ADMIN,
  filters: [{ key: 'membreId', label: 'N° membre', type: 'number' }],
};

const objectifs: EntityConfig = {
  key: 'objectifs', title: 'Objectifs', icon: 'flag', service: 'performance-service (MongoDB)',
  endpoint: '/api/objectifs', description: 'Objectifs des membres, avec pourcentage atteint.',
  columns: [
    { key: 'membreId', label: 'Membre' }, { key: 'titre', label: 'Titre' }, { key: 'type', label: 'Type' },
    { key: 'valeurInitiale', label: 'Depart' }, { key: 'valeurActuelle', label: 'Actuel' },
    { key: 'valeurCible', label: 'Cible' }, { key: 'pourcentageAtteinte', label: 'Atteint', format: 'percent' },
    { key: 'dateLimite', label: 'Date limite', format: 'date' }, { key: 'statut', label: 'Statut', format: 'badge' },
  ],
  fields: [
    membreNum,
    { key: 'titre', label: 'Titre', required: true, hint: 'ex : Perdre 5 kg' },
    { key: 'type', label: 'Type', type: 'select', required: true, options: ['POIDS', 'TOUR_DE_TAILLE', 'IMC'] },
    { key: 'valeurCible', label: 'Valeur cible', type: 'number', required: true },
    { key: 'dateLimite', label: 'Date limite', type: 'date', required: true },
    { key: 'valeurInitiale', label: 'Valeur initiale', type: 'number' },
  ],
  createRoles: ALL, editRoles: ALL, deleteRoles: COACH_ADMIN,
  filters: [
    { key: 'membreId', label: 'N° membre', type: 'number' },
    { key: 'statut', label: 'Statut', type: 'select', options: ['EN_COURS', 'ATTEINT', 'ABANDONNE'] },
  ],
  rowActions: [{
    label: 'Changer le statut', icon: 'swap_horiz', roles: ALL, method: 'PATCH',
    url: (r) => `/api/objectifs/${r.id}/statut`,
    fields: [{ key: 'statut', label: 'Nouveau statut', type: 'select', required: true, options: ['EN_COURS', 'ATTEINT', 'ABANDONNE'] }],
  }],
  pageActions: [{
    label: "Badges d'un membre", icon: 'military_tech', method: 'GET',
    url: (_r, f) => `/api/badges?membreId=${f.membreId}`, fields: [membreNum],
  }],
};

// ------------------------------------------------------------------ NUTRITION (8086)
const plans: EntityConfig = {
  key: 'plans', title: 'Plans nutritionnels', icon: 'restaurant_menu', service: 'nutrition-service',
  endpoint: '/api/plans', description: 'Plans alimentaires, totaux caloriques et objectifs du membre.',
  columns: [
    { key: 'titre', label: 'Titre' }, { key: 'objectif', label: 'Objectif' },
    { key: 'caloriesParJour', label: 'Kcal / jour' }, { key: 'duree', label: 'Duree' },
    { key: 'coachId', label: 'Coach' }, { key: 'membreId', label: 'Membre' },
  ],
  fields: [
    { key: 'titre', label: 'Titre', required: true },
    { key: 'objectif', label: 'Objectif', type: 'textarea', required: true },
    { key: 'caloriesParJour', label: 'Calories par jour', type: 'number', required: true, min: 1 },
    { key: 'duree', label: 'Duree (jours)', type: 'number', required: true, min: 1 },
  ],
  createRoles: COACH_ADMIN, editRoles: COACH_ADMIN, deleteRoles: ADMIN,
  filters: [{ key: 'objectif', label: 'Objectif' }],
  rowActions: [
    {
      label: 'Affecter a un membre', icon: 'person_add', roles: COACH_ADMIN, method: 'PATCH',
      url: (r) => `/api/plans/${r.id}/membre`,
      fields: [{ key: 'membreId', label: 'Membre', required: true, hint: 'N° du membre dans Performance (ex : 1)' }],
    },
    { label: 'Repas du plan', icon: 'lunch_dining', method: 'GET', url: (r) => `/api/repas?planId=${r.id}` },
    { label: 'Totaux caloriques', icon: 'calculate', method: 'GET', url: (r) => `/api/plans/${r.id}/totaux` },
    {
      label: 'Objectifs du membre', icon: 'flag', method: 'GET', tag: 'OpenFeign -> Performance',
      url: (r) => `/api/plans/${r.id}/objectifs`,
    },
    {
      label: 'Complements suggeres', icon: 'storefront', method: 'GET', tag: 'OpenFeign -> Boutique',
      url: (r) => `/api/plans/${r.id}/complements`,
    },
    { label: 'Exporter en PDF', icon: 'picture_as_pdf', method: 'GET', url: (r) => `/api/plans/${r.id}/pdf`, pdf: 'plan-{id}.pdf' },
  ],
};

const repas: EntityConfig = {
  key: 'repas', title: 'Repas', icon: 'lunch_dining', service: 'nutrition-service',
  endpoint: '/api/repas', description: "Repas d'un plan nutritionnel.",
  columns: [
    { key: 'planId', label: 'Plan', ref: REF_PLANS }, { key: 'type', label: 'Type' },
    { key: 'description', label: 'Description' }, { key: 'calories', label: 'Kcal' }, { key: 'proteines', label: 'Proteines (g)' },
  ],
  fields: [
    { key: 'planId', label: 'Plan nutritionnel', type: 'ref', required: true, ref: REF_PLANS },
    { key: 'type', label: 'Type', type: 'select', required: true, options: ['PETIT_DEJEUNER', 'DEJEUNER', 'DINER', 'COLLATION'] },
    { key: 'description', label: 'Description', type: 'textarea', required: true },
    { key: 'calories', label: 'Calories', type: 'number', required: true, min: 0 },
    { key: 'proteines', label: 'Proteines (g)', type: 'number', required: true, min: 0 },
  ],
  createRoles: COACH_ADMIN, editRoles: COACH_ADMIN, deleteRoles: ADMIN,
  filters: [{ key: 'planId', label: 'Plan', type: 'ref', ref: REF_PLANS }],
};

// ------------------------------------------------------------------ BOUTIQUE (8088, NestJS)
const produits: EntityConfig = {
  key: 'produits', title: 'Produits', icon: 'inventory_2', service: 'boutique-service (NestJS)',
  endpoint: '/api/produits', description: 'Catalogue de la boutique et stock. Alerte quand le stock devient faible.',
  columns: [
    { key: 'nom', label: 'Nom' }, { key: 'categorie', label: 'Categorie' }, { key: 'prix', label: 'Prix', format: 'money' },
    { key: 'quantiteStock', label: 'Stock' }, { key: 'stockFaible', label: 'Stock faible', format: 'bool' },
    { key: 'description', label: 'Description' },
  ],
  fields: [
    { key: 'nom', label: 'Nom', required: true },
    { key: 'categorie', label: 'Categorie', type: 'select', required: true, options: CATEGORIES },
    { key: 'description', label: 'Description', type: 'textarea' },
    { key: 'prix', label: 'Prix (DT)', type: 'number', required: true, min: 0 },
    { key: 'quantiteStock', label: 'Quantite en stock', type: 'number', required: true, min: 0 },
    { key: 'photoUrl', label: 'URL de la photo' },
  ],
  createRoles: ADMIN, editRoles: ADMIN, deleteRoles: ADMIN,
  filters: [{ key: 'categorie', label: 'Categorie', type: 'select', options: CATEGORIES }],
};

const commandes: EntityConfig = {
  key: 'commandes', title: 'Commandes', icon: 'shopping_cart', service: 'boutique-service (NestJS)',
  endpoint: '/api/commandes',
  description: 'Commande et baisse du stock dans une meme transaction (refus si stock insuffisant). Un membre ne voit que ses commandes.',
  columns: [
    { key: 'date', label: 'Date', format: 'datetime' }, { key: 'membreId', label: 'Membre' },
    { key: 'articles', label: 'Articles' }, { key: 'montantTotal', label: 'Total', format: 'money' },
    { key: 'statut', label: 'Statut', format: 'badge' },
  ],
  fields: [
    { key: 'lignes', label: 'Panier', type: 'lines', ref: REF_PRODUITS },
    { key: 'membreId', label: 'Pour le membre (coach / admin)', hint: 'Laisser vide : la commande est pour vous. Ignore pour un membre.' },
  ],
  toForm: (r) => ({ membreId: r.membreId, lignes: (r.lignes ?? []).filter((l: any) => l.produitId).map((l: any) => ({ produitId: l.produitId, quantite: l.quantite })) }),
  createRoles: ALL, editRoles: ADMIN, deleteRoles: ADMIN,
  filters: [
    { key: 'statut', label: 'Statut', type: 'select', options: ['EN_ATTENTE', 'VALIDEE', 'ANNULEE'] },
    { key: 'membreId', label: 'Membre' },
  ],
  rowActions: [
    { label: 'Detail de la commande', icon: 'receipt_long', method: 'GET', url: (r) => `/api/commandes/${r.id}` },
    {
      label: 'Valider / annuler', icon: 'swap_horiz', roles: ADMIN, method: 'PATCH',
      url: (r) => `/api/commandes/${r.id}/statut`,
      fields: [{ key: 'statut', label: 'Nouveau statut', type: 'select', required: true, options: ['VALIDEE', 'ANNULEE'], hint: 'ANNULEE rend le stock' }],
    },
  ],
};

export const ENTITIES: Record<string, EntityConfig> = {
  formules, abonnements, equipements, maintenances, cours, inscriptions,
  exercices, programmes, mesures, objectifs, plans, repas, produits, commandes,
};

/** Menu lateral, groupe par microservice. */
export const MENU: { group: string; port: number; items: string[] }[] = [
  { group: 'Abonnements', port: 8081, items: ['formules', 'abonnements'] },
  { group: 'Equipements', port: 8082, items: ['equipements', 'maintenances'] },
  { group: 'Cours', port: 8083, items: ['cours', 'inscriptions'] },
  { group: 'Programmes', port: 8084, items: ['exercices', 'programmes'] },
  { group: 'Performance', port: 8085, items: ['mesures', 'objectifs'] },
  { group: 'Nutrition', port: 8086, items: ['plans', 'repas'] },
  { group: 'Boutique', port: 8088, items: ['produits', 'commandes'] },
];
