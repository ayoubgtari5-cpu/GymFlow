import { ValueTransformer } from 'typeorm';

/** MySQL renvoie les DECIMAL en texte : on les convertit en nombre pour l'API */
export const decimal: ValueTransformer = {
  to: (v?: number | null) => v,
  from: (v?: string | null) => (v === null || v === undefined ? v : Number(v)),
};
