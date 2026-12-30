/** Modele de configuration : chaque ecran CRUD est decrit par un EntityConfig (voir pages/entities.ts). */
export type Role = 'admin' | 'coach' | 'membre';
export const ALL: Role[] = ['admin', 'coach', 'membre'];
export const COACH_ADMIN: Role[] = ['coach', 'admin'];
export const ADMIN: Role[] = ['admin'];

export type FieldType = 'text' | 'textarea' | 'number' | 'date' | 'datetime' | 'select' | 'checkbox' | 'numberList' | 'ref' | 'lines';

/**
 * Source d'une liste deroulante "reference" : l'utilisateur voit un libelle,
 * le formulaire envoie l'id a l'API (aucune saisie d'id a la main).
 */
export interface RefSource {
  /** GET via la Gateway, ex : '/api/formules' (donnees du microservice proprietaire) */
  endpoint?: string;
  query?: Record<string, any>;
  /** Ou bien : elements deja presents dans la ligne (ex : exercices d'un programme) */
  fromRow?: (row: any) => any[];
  /** Libelle affiche dans la liste */
  label: (item: any) => string;
  /** Champ envoye a l'API (par defaut 'id') */
  value?: string;
  /** Message si la liste est vide */
  emptyHint?: string;
  /** Option grisee (ex : produit en rupture de stock) */
  disabled?: (item: any) => boolean;
  /** Prix de l'element (pour le total d'un panier, type 'lines') */
  prix?: (item: any) => number;
}

export interface FieldDef {
  key: string;
  label: string;
  type?: FieldType;
  required?: boolean;
  options?: string[];
  min?: number;
  max?: number;
  hint?: string;
  /** Pour type 'ref' : d'ou vient la liste */
  ref?: RefSource;
  /** Pour type 'ref' : choix multiple (tableau d'ids) */
  multiple?: boolean;
  /** Valeur par defaut (peut dependre de l'utilisateur connecte) */
  default?: (ctx: { username: string; row?: any }) => any;
}

export interface ColumnDef {
  key: string;
  label: string;
  format?: 'date' | 'datetime' | 'bool' | 'money' | 'count' | 'percent' | 'badge';
  /** La colonne contient l'id d'une autre donnee : on affiche son libelle a la place */
  ref?: RefSource;
}

export interface ActionDef {
  label: string;
  icon: string;
  roles?: Role[];
  method: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
  /** URL (relative a la Gateway) construite a partir de la ligne et/ou du formulaire */
  url: (row: any, form: any) => string;
  /** Petit formulaire affiche avant l'appel */
  fields?: FieldDef[];
  /** Corps de la requete (par defaut : valeurs du formulaire) */
  body?: (form: any, row: any) => any;
  /** Telecharger un PDF au lieu d'afficher le resultat */
  pdf?: string;
  /** Badge affiche a cote du libelle (ex : "OpenFeign") */
  tag?: string;
}

export interface EntityConfig {
  key: string;
  title: string;
  icon: string;
  service: string;
  endpoint: string;
  description?: string;
  idKey?: string;
  columns: ColumnDef[];
  fields: FieldDef[];
  /** Champs differents pour la modification (DTO UpdateRequest) */
  editFields?: FieldDef[];
  createRoles?: Role[];
  editRoles?: Role[];
  deleteRoles?: Role[];
  filters?: FieldDef[];
  rowActions?: ActionDef[];
  pageActions?: ActionDef[];
  /** Convertit une ligne en valeurs du formulaire de modification */
  toForm?: (row: any) => any;
}
