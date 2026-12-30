import { ColumnDef } from './model';

/** Mise en forme d'une valeur pour l'affichage dans un tableau. */
export function formatValue(v: any, format?: ColumnDef['format']): string {
  if (v === null || v === undefined || v === '') return '—';
  switch (format) {
    case 'bool':
      return v ? 'Oui' : 'Non';
    case 'money':
      return Number(v).toFixed(2) + ' DT';
    case 'count':
      return Array.isArray(v) ? String(v.length) : String(v);
    case 'percent':
      return Math.round(Number(v)) + ' %';
    case 'date':
      return new Date(v).toLocaleDateString('fr-FR');
    case 'datetime':
      return new Date(v).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
  }
  if (typeof v === 'boolean') return v ? 'Oui' : 'Non';
  if (Array.isArray(v)) return v.length + ' element(s)';
  if (typeof v === 'object') return JSON.stringify(v);
  return String(v);
}

/** Libelle lisible a partir d'un nom de champ : dateHeureDebut -> Date heure debut. */
export function humanize(key: string): string {
  const s = key.replace(/([A-Z])/g, ' $1').replace(/_/g, ' ').toLowerCase().trim();
  return s.charAt(0).toUpperCase() + s.slice(1);
}

/** Couleur des pastilles de statut. */
export function badgeClass(v: any): string {
  const s = String(v ?? '');
  if (['ACTIF', 'EN_SERVICE', 'CONFIRMEE', 'TERMINEE', 'ATTEINT', 'VALIDEE', 'DISPONIBLE'].includes(s)) return 'badge ok';
  if (['SUSPENDU', 'EN_COURS', 'LISTE_ATTENTE', 'OUVERTE', 'EN_ATTENTE'].includes(s)) return 'badge warn';
  if (['RESILIE', 'EXPIRE', 'HORS_SERVICE', 'ABANDONNE', 'ANNULEE'].includes(s)) return 'badge ko';
  return 'badge';
}
