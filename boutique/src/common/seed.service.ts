import { Injectable, OnApplicationBootstrap, Logger } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Produit } from '../produits/produit.entity';

/** Catalogue de depart (seulement si la table est vide), pour la demonstration. */
@Injectable()
export class SeedService implements OnApplicationBootstrap {
  private readonly log = new Logger('Seed');
  constructor(@InjectRepository(Produit) private readonly repo: Repository<Produit>) {}

  async onApplicationBootstrap() {
    if ((await this.repo.count()) > 0) return;
    await this.repo.save([
      { nom: 'Whey proteine 1 kg', categorie: 'complement', description: 'Proteine en poudre, gout vanille', prix: 89.9, quantiteStock: 20 },
      { nom: 'Creatine monohydrate 300 g', categorie: 'complement', description: 'Force et puissance', prix: 49.5, quantiteStock: 15 },
      { nom: 'BCAA 250 g', categorie: 'complement', description: 'Acides amines pour la recuperation', prix: 39.0, quantiteStock: 4 },
      { nom: 'Gants de musculation', categorie: 'accessoire', description: 'Taille M', prix: 25.0, quantiteStock: 30 },
      { nom: 'Shaker 600 ml', categorie: 'accessoire', prix: 12.0, quantiteStock: 40 },
      { nom: 'T-shirt GymFlow', categorie: 'vetement', description: 'Coton, taille L', prix: 35.0, quantiteStock: 25 },
      { nom: 'Boisson isotonique', categorie: 'boisson', prix: 4.5, quantiteStock: 60 },
    ]);
    this.log.log('Catalogue de depart cree (7 produits)');
  }
}
