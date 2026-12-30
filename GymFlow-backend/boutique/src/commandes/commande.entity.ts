import { Column, CreateDateColumn, Entity, JoinColumn, ManyToOne, OneToMany, PrimaryGeneratedColumn } from 'typeorm';
import { decimal } from '../common/decimal.transformer';
import { Produit } from '../produits/produit.entity';

/** Cycle de vie : EN_ATTENTE -> VALIDEE ; EN_ATTENTE ou VALIDEE -> ANNULEE (le stock est rendu) */
export enum StatutCommande {
  EN_ATTENTE = 'EN_ATTENTE',
  VALIDEE = 'VALIDEE',
  ANNULEE = 'ANNULEE',
}

@Entity('commande')
export class Commande {
  @PrimaryGeneratedColumn()
  id!: number;

  /** Identifiant Keycloak du membre (lu dans le jeton JWT) */
  @Column({ name: 'membre_id', length: 100 })
  membreId!: string;

  @CreateDateColumn({ name: 'date_commande' })
  date!: Date;

  @Column('decimal', { name: 'montant_total', precision: 10, scale: 2, transformer: decimal })
  montantTotal!: number;

  @Column({ type: 'enum', enum: StatutCommande, default: StatutCommande.EN_ATTENTE })
  statut!: StatutCommande;

  @OneToMany(() => LigneCommande, (l) => l.commande, { cascade: true, eager: true })
  lignes!: LigneCommande[];
}

/**
 * Ligne de commande. On garde une copie du nom et du prix du produit au moment de l'achat :
 * la commande reste juste meme si le produit change de prix ou est supprime.
 */
@Entity('ligne_commande')
export class LigneCommande {
  @PrimaryGeneratedColumn()
  id!: number;

  @ManyToOne(() => Commande, (c) => c.lignes, { onDelete: 'CASCADE' })
  @JoinColumn({ name: 'commande_id' })
  commande!: Commande;

  @ManyToOne(() => Produit, { nullable: true, onDelete: 'SET NULL' })
  @JoinColumn({ name: 'produit_id' })
  produit?: Produit | null;

  @Column({ name: 'produit_id', nullable: true })
  produitId?: number | null;

  @Column({ name: 'produit_nom', length: 100 })
  produitNom!: string;

  @Column('int')
  quantite!: number;

  @Column('decimal', { name: 'prix_unitaire', precision: 10, scale: 2, transformer: decimal })
  prixUnitaire!: number;
}
