import { Column, CreateDateColumn, Entity, PrimaryGeneratedColumn } from 'typeorm';
import { decimal } from '../common/decimal.transformer';

/** Produit du catalogue (complement, accessoire, vetement, boisson...) */
@Entity('produit')
export class Produit {
  @PrimaryGeneratedColumn()
  id!: number;

  @Column({ length: 100, unique: true })
  nom!: string;

  @Column({ length: 50 })
  categorie!: string;

  @Column({ length: 500, nullable: true })
  description?: string;

  @Column('decimal', { precision: 10, scale: 2, transformer: decimal })
  prix!: number;

  @Column('int', { name: 'quantite_stock' })
  quantiteStock!: number;

  @Column({ name: 'photo_url', length: 500, nullable: true })
  photoUrl?: string;

  @CreateDateColumn({ name: 'cree_le' })
  creeLe!: Date;
}
