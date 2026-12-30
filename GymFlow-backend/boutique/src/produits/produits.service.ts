import { ConflictException, Injectable, NotFoundException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { QueryFailedError, Repository } from 'typeorm';
import { appConfig } from '../config/config-server';
import { AlerteStockService } from '../alertes/alerte-stock.service';
import { Produit } from './produit.entity';
import { ProduitRequest, ProduitResponse } from './dto/produit.dto';

@Injectable()
export class ProduitsService {
  constructor(
    @InjectRepository(Produit) private readonly repo: Repository<Produit>,
    private readonly alertes: AlerteStockService,
  ) {}

  async lister(categorie?: string): Promise<ProduitResponse[]> {
    const produits = await this.repo.find({
      where: categorie ? { categorie: categorie.trim().toLowerCase() } : {},
      order: { categorie: 'ASC', nom: 'ASC' },
    });
    return produits.map((p) => this.toResponse(p));
  }

  async lire(id: number): Promise<ProduitResponse> {
    return this.toResponse(await this.get(id));
  }

  async creer(req: ProduitRequest): Promise<ProduitResponse> {
    const p = this.repo.create({ ...req, categorie: req.categorie.trim().toLowerCase() });
    const saved = await this.sauver(p);
    await this.alertes.verifier([saved]);
    return this.toResponse(saved);
  }

  async modifier(id: number, req: ProduitRequest): Promise<ProduitResponse> {
    const p = await this.get(id);
    Object.assign(p, req, { categorie: req.categorie.trim().toLowerCase() });
    const saved = await this.sauver(p);
    await this.alertes.verifier([saved]);
    return this.toResponse(saved);
  }

  async supprimer(id: number): Promise<void> {
    const p = await this.get(id);
    await this.repo.remove(p); // les lignes de commande gardent le nom et le prix (produit_id -> NULL)
  }

  async get(id: number): Promise<Produit> {
    const p = await this.repo.findOneBy({ id });
    if (!p) throw new NotFoundException(`Produit ${id} introuvable`);
    return p;
  }

  toResponse(p: Produit): ProduitResponse {
    const { creeLe, ...reste } = p;
    return { ...reste, stockFaible: p.quantiteStock <= appConfig.getNumber('boutique.stock.seuil-alerte') };
  }

  private async sauver(p: Produit): Promise<Produit> {
    try {
      return await this.repo.save(p);
    } catch (e) {
      if (e instanceof QueryFailedError && (e as any).code === 'ER_DUP_ENTRY') {
        throw new ConflictException(`Un produit nomme "${p.nom}" existe deja`);
      }
      throw e;
    }
  }
}
